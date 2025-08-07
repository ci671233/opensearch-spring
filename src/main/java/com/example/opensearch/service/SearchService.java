package com.example.opensearch.service;

import com.example.opensearch.vo.OpsVO00;
import com.example.opensearch.vo.OpsVO01;
import com.example.opensearch.vo.OpsVO02;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@Service
public class SearchService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private String openSearchUrl;

    @Autowired
    private String openSearchAuth;

    @Value("${opensearch.index.name}")
    private String indexName;

    /**
     * 검색 기능
     */
    public OpsVO02 search(OpsVO01 request) {
        try {
            String url = openSearchUrl + "/" + indexName + "/_search";
            
            // 검색 쿼리 생성
            String searchQuery = buildSearchQuery(request);
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", openSearchAuth);
            headers.set("Content-Type", "application/json");
            
            HttpEntity<String> httpRequest = new HttpEntity<>(searchQuery, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.POST, httpRequest, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> result = response.getBody();
                if (result != null && result.containsKey("hits")) {
                    Map<String, Object> hits = (Map<String, Object>) result.get("hits");
                    List<Map<String, Object>> hitsList = (List<Map<String, Object>>) hits.get("hits");
                    
                    // 수정된 안전한 코드
                    long totalCount = 0;
                    Map<String, Object> total = (Map<String, Object>) hits.get("total");
                    if (total != null && total.get("value") != null) {
                        Object value = total.get("value");
                        if (value instanceof Number) {
                            totalCount = ((Number) value).longValue();  // Integer든 Long이든 안전하게 변환
                        }
                    }
                    
                    List<OpsVO00> documents = new ArrayList<>();
                    for (Map<String, Object> hit : hitsList) {
                        Map<String, Object> source = (Map<String, Object>) hit.get("_source");
                        documents.add(convertMapToDocument(source));
                    }
                    
                    return new OpsVO02(documents, totalCount, request.getQuery());
                }
            }
            return new OpsVO02(new ArrayList<>(), 0, request.getQuery());
        } catch (Exception e) {
            e.printStackTrace();
            OpsVO02 errorResponse = new OpsVO02();
            errorResponse.setSuccess(false);
            return errorResponse;
        }
    }

    /**
     * 카테고리 목록 조회 (concept_name 집계)
     */
    public List<String> getCategories() {
        try {
            String url = openSearchUrl + "/" + indexName + "/_search";
            
            // aggregation 쿼리로 concept_name 목록 가져오기
            String aggregationQuery = buildCategoryAggregationQuery();
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", openSearchAuth);
            headers.set("Content-Type", "application/json");
            
            HttpEntity<String> httpRequest = new HttpEntity<>(aggregationQuery, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.POST, httpRequest, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> result = response.getBody();
                if (result != null && result.containsKey("aggregations")) {
                    Map<String, Object> aggregations = (Map<String, Object>) result.get("aggregations");
                    Map<String, Object> categories = (Map<String, Object>) aggregations.get("categories");
                    List<Map<String, Object>> buckets = (List<Map<String, Object>>) categories.get("buckets");
                    
                    Set<String> categorySet = new TreeSet<>(); // 자동 정렬을 위해 TreeSet 사용
                    for (Map<String, Object> bucket : buckets) {
                        String categoryName = (String) bucket.get("key");
                        if (categoryName != null && !categoryName.trim().isEmpty()) {
                            categorySet.add(categoryName.trim());
                        }
                    }
                    return new ArrayList<>(categorySet);
                }
            }
            return new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 검색 쿼리 생성 (개선된 버전)
     */
    private String buildSearchQuery(OpsVO01 request) {
        StringBuilder query = new StringBuilder();
        query.append("{");
        query.append("\"query\": {");
        
        // 검색어나 카테고리가 모두 없는 경우 match_all 사용
        if ((request.getQuery() == null || request.getQuery().trim().isEmpty()) && 
            (request.getCategory() == null || request.getCategory().trim().isEmpty())) {
            query.append("\"match_all\": {}");
        } else {
            query.append("\"bool\": {");
            query.append("\"must\": [");
            
            boolean hasCondition = false;
            
            // 검색어가 있으면 추가
            if (request.getQuery() != null && !request.getQuery().trim().isEmpty()) {
                query.append("{");
                query.append("\"multi_match\": {");
                query.append("\"query\": \"").append(request.getQuery().trim()).append("\",");
                query.append("\"fields\": [\"title^3\", \"keyword^2\", \"description^1\", \"concept_name^1.5\"],");
                query.append("\"type\": \"best_fields\",");
                query.append("\"fuzziness\": \"AUTO\",");
                query.append("\"operator\": \"and\"");
                query.append("}");
                query.append("}");
                hasCondition = true;
            }
            
            // 카테고리 필터가 있으면 추가
            if (request.getCategory() != null && !request.getCategory().trim().isEmpty()) {
                if (hasCondition) {
                    query.append(",");
                }
                query.append("{");
                query.append("\"term\": {");
                query.append("\"concept_name.keyword\": \"").append(request.getCategory().trim()).append("\"");
                query.append("}");
                query.append("}");
            }
            
            query.append("]");
            query.append("}");
        }
        
        query.append("},");
        
        // 정렬 기준 수정: modified 필드 제거하고 스코어와 resource_seq로만 정렬
        query.append("\"sort\": [");
        query.append("{ \"_score\": { \"order\": \"desc\" } },");
        query.append("{ \"resource_seq.keyword\": { \"order\": \"desc\" } }");  // resource_seq로 정렬
        query.append("],");
        
        query.append("\"from\": ").append(request.getPage() * request.getSize()).append(",");
        query.append("\"size\": ").append(request.getSize());
        query.append("}");
        
        return query.toString();
    }

    /**
     * 카테고리 집계 쿼리 생성
     */
    private String buildCategoryAggregationQuery() {
        StringBuilder query = new StringBuilder();
        query.append("{");
        query.append("\"size\": 0,"); // 실제 문서는 가져오지 않음
        query.append("\"aggs\": {");
        query.append("\"categories\": {");
        query.append("\"terms\": {");
        query.append("\"field\": \"concept_name.keyword\","); // .keyword는 정확한 매칭을 위해 사용
        query.append("\"size\": 1000,"); // 최대 1000개 카테고리
        query.append("\"order\": { \"_key\": \"asc\" }"); // 알파벳 순서로 정렬
        query.append("}");
        query.append("}");
        query.append("}");
        query.append("}");
        
        return query.toString();
    }

    /**
     * Map을 Document로 변환
     */
    private OpsVO00 convertMapToDocument(Map<String, Object> source) {
        OpsVO00 document = new OpsVO00();
        document.setKeyword((String) source.get("keyword"));
        document.setResource_seq((String) source.get("resource_seq"));
        document.setTitle((String) source.get("title"));
        document.setDescription((String) source.get("description"));
        document.setIssued((String) source.get("issued"));
        document.setModified((String) source.get("modified"));
        document.setLanding_page((String) source.get("landing_page"));
        document.setConcept_seq((String) source.get("concept_seq"));
        document.setConcept_name((String) source.get("concept_name"));
        return document;
    }
}