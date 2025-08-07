# OpenSearch Spring Boot Demo

OpenSearch와 Spring Boot를 연동한 실무용 검색 애플리케이션입니다.

## 🏗️ 프로젝트 구조

```
src/main/java/com/example/opensearch/
├── OpenSearchApplication.java          # 메인 애플리케이션
├── config/
│   └── OpenSearchConfig.java          # OpenSearch 설정
├── controller/
│   └── SearchController.java          # REST API 컨트롤러
├── service/
│   ├── SearchService.java             # 검색 비즈니스 로직
│   └── IndexService.java              # 인덱스 관리
├── repository/
│   └── OpenSearchRepository.java      # 데이터 접근 계층
├── model/
│   ├── dto/
│   │   ├── SearchRequest.java         # 검색 요청 DTO
│   │   └── SearchResponse.java        # 검색 응답 DTO
│   └── entity/
│       └── Document.java              # 문서 엔티티
└── exception/
    └── OpenSearchException.java       # 예외 처리
```

## 🚀 기술 스택

- **Spring Boot 3.2.0**
- **Java 17**
- **OpenSearch 2.11.0**
- **Gradle**
- **Spring Data Elasticsearch**

## 📋 요구사항

- Java 17 이상
- OpenSearch 2.x (로컬 또는 원격)
- Gradle 7.x 이상

## ⚙️ 설정

### 1. OpenSearch 설정

`src/main/resources/application.yml`에서 OpenSearch 연결 정보를 설정하세요:

```yaml
opensearch:
  host: localhost
  port: 9200
  username: admin  # 보안이 활성화된 경우
  password: admin  # 보안이 활성화된 경우
```

### 2. 애플리케이션 실행

```bash
# 프로젝트 빌드
./gradlew build

# 애플리케이션 실행
./gradlew bootRun
```

## 🔍 API 엔드포인트

### 검색 API

- `POST /api/search/search` - 문서 검색
- `POST /api/search/opsVO00s` - 문서 저장
- `GET /api/search/opsVO00s/{id}` - 문서 조회
- `GET /api/search/opsVO00s` - 모든 문서 조회
- `DELETE /api/search/opsVO00s/{id}` - 문서 삭제
- `GET /api/search/health` - 헬스 체크

### 검색 요청 예시

```json
{
  "query": "검색어",
  "category": "기술",
  "author": "작성자",
  "page": 0,
  "size": 10,
  "sortBy": "createdAt",
  "sortOrder": "desc"
}
```

### 문서 저장 예시

```json
{
  "title": "제목",
  "content": "내용",
  "category": "기술",
  "author": "작성자"
}
```

## 🏭 실무 아키텍처 특징

### 1. 계층형 아키텍처
- **Controller**: REST API 엔드포인트 제공
- **Service**: 비즈니스 로직 처리
- **Repository**: 데이터 접근 계층
- **Model**: DTO와 엔티티 분리

### 2. 의존성 주입
- Spring의 DI 컨테이너 활용
- 느슨한 결합으로 테스트 용이성 확보

### 3. 예외 처리
- 커스텀 예외 클래스 정의
- 일관된 에러 응답 처리

### 4. 설정 관리
- 외부 설정 파일 활용
- 환경별 설정 분리 가능

## 🔧 개발 환경 설정

### 1. OpenSearch 설치 (Docker)

```bash
# OpenSearch 실행
docker run -d \
  --name opensearch \
  -p 9200:9200 \
  -p 9600:9600 \
  -e "discovery.type=single-node" \
  -e "OPENSEARCH_JAVA_OPTS=-Xms512m -Xmx512m" \
  opensearchproject/opensearch:2.11.0
```

### 2. 프로젝트 실행

```bash
# 의존성 다운로드
./gradlew dependencies

# 애플리케이션 실행
./gradlew bootRun
```

## 📊 모니터링

- 애플리케이션 로그: `src/main/resources/application.yml`에서 로그 레벨 설정
- OpenSearch 대시보드: `http://localhost:9200/_cat/indices`

## 🧪 테스트

```bash
# 단위 테스트 실행
./gradlew test

# 통합 테스트 실행
./gradlew integrationTest
```

## �� 라이센스

MIT License