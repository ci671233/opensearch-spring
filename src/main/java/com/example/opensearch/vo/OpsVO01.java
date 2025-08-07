package com.example.opensearch.vo;

public class OpsVO01 {
    private String query;      // 검색어
    private String category;   // 카테고리 (concept_name)
    private int page;          // 페이지 번호 (0부터 시작)
    private int size;          // 페이지 크기

    // 기본 생성자
    public OpsVO01() {
        this.page = 0;
        this.size = 12;
    }

    // 모든 필드를 받는 생성자
    public OpsVO01(String query, String category, int page, int size) {
        this.query = query;
        this.category = category;
        this.page = page;
        this.size = size;
    }

    // Getter 메서드들
    public String getQuery() {
        return query;
    }

    public String getCategory() {
        return category;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    // Setter 메서드들
    public void setQuery(String query) {
        this.query = query;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public void setSize(int size) {
        this.size = size;
    }

    @Override
    public String toString() {
        return "OpsVO01{" +
                "query='" + query + '\'' +
                ", category='" + category + '\'' +
                ", page=" + page +
                ", size=" + size +
                '}';
    }
}