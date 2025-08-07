package com.example.opensearch.vo;

public class OpsVO00 {
    private String keyword;          // 문서 키워드(예: 건축물, 광주, 건축물 면적별 에너지 사용량)
    private String resource_seq;     // 고유 id 역할(예: 2836)
    private String title;            // 문서 이름(예: 건축물 면적별 에너지 사용량 (광주, 2019))
    private String description;      // 문서 설명(예: 건물에너지 면적별 데이터 제공 정보년도 : 2019년제공지역 : 광주단위 :전기 사용량 : kWh도시가스 사용량 : kWh~~)
    private String issued;           // 문서 등록 TIMESTAMP(예: 2020-05-27 00:00:00.000 +0900)
    private String modified;         // 문서 수정 TIMESTAMP(예: 2020-05-27 00:00:00.000 +0900)
    private String landing_page;     // 문서 페이지 랜딩 url(예: http://open.eais.go.kr/nbemifm/OpenInfoDetail.do?ntcGbId=PIL0001990)
    private String concept_seq;      // 문서 콘셉 아이디(예: 9)
    private String concept_name;     // 문서 콘셉 테마 이름(예: 국토도시)

    // 기본 생성자
    public OpsVO00() {}

    // 모든 필드를 받는 생성자
    public OpsVO00(String keyword, String resource_seq, String title, String description,
                   String issued, String modified, String landing_page, String concept_seq, String concept_name) {
        this.keyword = keyword;
        this.resource_seq = resource_seq;
        this.title = title;
        this.description = description;
        this.issued = issued;
        this.modified = modified;
        this.landing_page = landing_page;
        this.concept_seq = concept_seq;
        this.concept_name = concept_name;
    }

    // Getter 메서드들
    public String getKeyword() {
        return keyword;
    }

    public String getResource_seq() {
        return resource_seq;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getIssued() {
        return issued;
    }

    public String getModified() {
        return modified;
    }

    public String getLanding_page() {
        return landing_page;
    }

    public String getConcept_seq() {
        return concept_seq;
    }

    public String getConcept_name() {
        return concept_name;
    }

    // Setter 메서드들
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public void setResource_seq(String resource_seq) {
        this.resource_seq = resource_seq;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setIssued(String issued) {
        this.issued = issued;
    }

    public void setModified(String modified) {
        this.modified = modified;
    }

    public void setLanding_page(String landing_page) {
        this.landing_page = landing_page;
    }

    public void setConcept_seq(String concept_seq) {
        this.concept_seq = concept_seq;
    }

    public void setConcept_name(String concept_name) {
        this.concept_name = concept_name;
    }

    @Override
    public String toString() {
        return "Document{" +
                "keyword='" + keyword + '\'' +
                ", resource_seq='" + resource_seq + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", issued='" + issued + '\'' +
                ", modified='" + modified + '\'' +
                ", landing_page='" + landing_page + '\'' +
                ", concept_seq='" + concept_seq + '\'' +
                ", concept_name='" + concept_name + '\'' +
                '}';
    }
}