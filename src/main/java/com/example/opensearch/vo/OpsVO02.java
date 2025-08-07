package com.example.opensearch.vo;

import java.util.List;

public class OpsVO02 {
    private List<OpsVO00> documents;  // 검색된 문서들
    private long totalCount;          // 전체 검색 결과 수
    private String query;             // 검색어
    private boolean success;          // 성공 여부

    // 기본 생성자
    public OpsVO02() {
        this.success = true;
    }

    // 모든 필드를 받는 생성자
    public OpsVO02(List<OpsVO00> documents, long totalCount, String query) {
        this.documents = documents;
        this.totalCount = totalCount;
        this.query = query;
        this.success = true;
    }

    // Getter 메서드들
    public List<OpsVO00> getDocuments() {
        return documents;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public String getQuery() {
        return query;
    }

    public boolean isSuccess() {
        return success;
    }

    // Setter 메서드들
    public void setDocuments(List<OpsVO00> documents) {
        this.documents = documents;
    }

    public void setTotalCount(long totalCount) {
        this.totalCount = totalCount;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    @Override
    public String toString() {
        return "OpsVO02{" +
                "documents=" + documents +
                ", totalCount=" + totalCount +
                ", query='" + query + '\'' +
                ", success=" + success +
                '}';
    }
}