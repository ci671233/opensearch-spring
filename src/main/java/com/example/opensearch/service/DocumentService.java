package com.example.opensearch.service;

import com.example.opensearch.vo.OpsVO00;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DocumentService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private String openSearchUrl;

    @Autowired
    private String openSearchAuth;

    @Value("${opensearch.index.name}")
    private String indexName;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 모든 문서 조회
     */
    public List<OpsVO00> findAll() {
        try {
            String url = openSearchUrl + "/" + indexName + "/_search";
            
            String searchQuery = "{\"query\": {\"match_all\": {}}, \"size\": 100}";
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", openSearchAuth);
            headers.set("Content-Type", "application/json");
            
            HttpEntity<String> request = new HttpEntity<>(searchQuery, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.POST, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> result = response.getBody();
                if (result != null && result.containsKey("hits")) {
                    Map<String, Object> hits = (Map<String, Object>) result.get("hits");
                    List<Map<String, Object>> hitsList = (List<Map<String, Object>>) hits.get("hits");
                    
                    List<OpsVO00> documents = new ArrayList<>();
                    for (Map<String, Object> hit : hitsList) {
                        Map<String, Object> source = (Map<String, Object>) hit.get("_source");
                        documents.add(convertMapToDocument(source));
                    }
                    return documents;
                }
            }
            return new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 단일 문서 조회
     */
    public OpsVO00 findById(String resource_seq) {
        try {
            String url = openSearchUrl + "/" + indexName + "/_doc/" + resource_seq;
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", openSearchAuth);
            
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.GET, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> result = response.getBody();
                if (result != null && result.containsKey("_source")) {
                    Map<String, Object> source = (Map<String, Object>) result.get("_source");
                    return convertMapToDocument(source);
                }
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 문서 저장
     */
    public OpsVO00 saveDocument(OpsVO00 document) {
        try {
            String url = openSearchUrl + "/" + indexName + "/_doc/" + document.getResource_seq();
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", openSearchAuth);
            headers.set("Content-Type", "application/json");
            
            HttpEntity<OpsVO00> request = new HttpEntity<>(document, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.PUT, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return document;
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 배치로 문서 저장 (성능 향상)
     */
    private boolean saveDocumentsBatch(List<OpsVO00> documents) {
        try {
            String url = openSearchUrl + "/" + indexName + "/_bulk";
            
            StringBuilder bulkBody = new StringBuilder();
            for (OpsVO00 doc : documents) {
                // 인덱스 액션
                bulkBody.append("{\"index\":{\"_id\":\"").append(doc.getResource_seq()).append("\"}}\n");
                // 문서 데이터
                bulkBody.append(objectMapper.writeValueAsString(doc)).append("\n");
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", openSearchAuth);
            headers.set("Content-Type", "application/json");
            
            HttpEntity<String> request = new HttpEntity<>(bulkBody.toString(), headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.POST, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> responseBody = response.getBody();
                if (responseBody != null && responseBody.containsKey("errors") && (Boolean) responseBody.get("errors")) {
                    // 일부 문서에서 오류가 발생한 경우
                    System.err.println("Bulk API 오류: " + responseBody);
                    return false;
                }
                return true;
            } else {
                System.err.println("Bulk API HTTP 오류: " + response.getStatusCode());
                return false;
            }
            
        } catch (Exception e) {
            System.err.println("배치 저장 오류: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * CSV 파일로 문서 일괄 저장
     */
    public Map<String, Object> saveDocumentsFromCsv(MultipartFile file) {
        Map<String, Object> result = new java.util.HashMap<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int totalCount = 0;
        
        try {
            // BOM(Byte Order Mark) 감지 및 처리
            byte[] bytes = file.getBytes();
            String content;
            
            if (bytes.length >= 3 && 
                bytes[0] == (byte) 0xEF && 
                bytes[1] == (byte) 0xBB && 
                bytes[2] == (byte) 0xBF) {
                // UTF-8 BOM이 있는 경우
                content = new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8);
            } else {
                // BOM이 없는 경우
                content = new String(bytes, StandardCharsets.UTF_8);
            }
            
            String[] lines = content.split("\n");
            boolean isFirstLine = true;
            List<OpsVO00> documents = new ArrayList<>();
            final int BATCH_SIZE = 100; // 배치 크기
            
            for (String line : lines) {
                totalCount++;
                
                // 빈 줄 건너뛰기
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                // 첫 번째 줄은 헤더로 건너뛰기
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                try {
                    OpsVO00 document = parseCsvLine(line);
                    if (document != null) {
                        documents.add(document);
                        
                        // 배치 크기에 도달하면 저장
                        if (documents.size() >= BATCH_SIZE) {
                            if (saveDocumentsBatch(documents)) {
                                successCount += documents.size();
                            } else {
                                errors.add("배치 " + (totalCount / BATCH_SIZE) + ": 저장 실패");
                            }
                            documents.clear();
                        }
                    } else {
                        errors.add("라인 " + totalCount + ": 파싱 실패");
                    }
                } catch (Exception e) {
                    errors.add("라인 " + totalCount + ": " + e.getMessage());
                }
            }
            
            // 남은 문서들 저장
            if (!documents.isEmpty()) {
                if (saveDocumentsBatch(documents)) {
                    successCount += documents.size();
                } else {
                    errors.add("마지막 배치: 저장 실패");
                }
            }
            
        } catch (IOException e) {
            errors.add("파일 읽기 오류: " + e.getMessage());
        }
        
        result.put("successCount", successCount);
        result.put("totalCount", totalCount - 1); // 헤더 제외
        result.put("errorCount", errors.size());
        result.put("errors", errors);
        result.put("success", errors.isEmpty());
        
        return result;
    }

    /**
     * CSV 라인을 OpsVO00 객체로 파싱 (개선된 버전)
     */
    private OpsVO00 parseCsvLine(String line) {
        try {
            // 빈 줄 체크
            if (line.trim().isEmpty()) {
                throw new IllegalArgumentException("빈 줄입니다.");
            }
            
            // CSV 파싱 (쉼표로 구분, 따옴표 처리)
            String[] fields = parseCsvFields(line);
            
            if (fields.length < 9) {
                throw new IllegalArgumentException("필수 필드가 부족합니다. 현재 " + fields.length + "개, 최소 9개 필요.");
            }
            
            // 필드 검증
            if (fields[1] == null || fields[1].trim().isEmpty()) {
                throw new IllegalArgumentException("resource_seq는 필수입니다.");
            }
            
            OpsVO00 document = new OpsVO00();
            document.setKeyword(fields[0] != null ? fields[0].trim() : "");
            document.setResource_seq(fields[1].trim());
            document.setTitle(fields[2] != null ? fields[2].trim() : "");
            document.setDescription(fields[3] != null ? fields[3].trim() : "");
            document.setIssued(fields[4] != null ? fields[4].trim() : "");
            document.setModified(fields[5] != null ? fields[5].trim() : "");
            document.setLanding_page(fields[6] != null ? fields[6].trim() : "");
            document.setConcept_seq(fields[7] != null ? fields[7].trim() : "");
            document.setConcept_name(fields[8] != null ? fields[8].trim() : "");
            
            return document;
            
        } catch (Exception e) {
            throw new IllegalArgumentException("CSV 파싱 오류: " + e.getMessage() + " (라인: " + line.substring(0, Math.min(50, line.length())) + "...)");
        }
    }

    /**
     * CSV 필드 파싱 (쉼표로 구분, 따옴표 처리)
     */
    private String[] parseCsvFields(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;
        boolean escapeNext = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (escapeNext) {
                currentField.append(c);
                escapeNext = false;
                continue;
            }
            
            if (c == '\\') {
                escapeNext = true;
                continue;
            }
            
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(currentField.toString().trim());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        
        // 마지막 필드 추가
        fields.add(currentField.toString().trim());
        
        return fields.toArray(new String[0]);
    }

    /**
     * 문서 삭제
     */
    public boolean deleteDocument(String resource_seq) {
        try {
            String url = openSearchUrl + "/" + indexName + "/_doc/" + resource_seq;
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", openSearchAuth);
            
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.DELETE, request, Map.class);
            
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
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