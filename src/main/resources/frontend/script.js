// 전역 변수
let currentDocument = null;
let currentPage = 0;
const pageSize = 12;

// API 기본 URL
const API_BASE_URL = '/api/documents';
const SEARCH_API_URL = '/api/search';

// 페이지 로드 시 초기화
document.addEventListener('DOMContentLoaded', function() {
    loadCategories(); // 카테고리 목록 먼저 로드
    loadAllDocuments();
    setupEventListeners();
});

// 카테고리 목록 로드 (SearchController - GET /api/search/categories)
async function loadCategories() {
    try {
        const response = await fetch(`${SEARCH_API_URL}/categories`);
        if (!response.ok) {
            throw new Error('카테고리를 불러오는데 실패했습니다.');
        }
        
        const categories = await response.json();
        updateCategorySelects(categories);
        
    } catch (error) {
        console.error('Error loading categories:', error);
        // 오류 발생 시 기본 카테고리 사용
        const defaultCategories = ['국토도시', '환경', '교통'];
        updateCategorySelects(defaultCategories);
    }
}

// 카테고리 선택 박스들 업데이트
function updateCategorySelects(categories) {
    // 검색 폼의 카테고리 선택 박스
    const searchCategorySelect = document.getElementById('searchCategory');
    searchCategorySelect.innerHTML = '<option value="">전체</option>';
    
    // 문서 추가/수정 모달의 카테고리 선택 박스
    const documentCategorySelect = document.getElementById('conceptName');
    documentCategorySelect.innerHTML = '<option value="">선택하세요</option>';
    
    // 카테고리 목록 추가
    categories.forEach(category => {
        // 검색용 선택 박스
        const searchOption = document.createElement('option');
        searchOption.value = category;
        searchOption.textContent = category;
        searchCategorySelect.appendChild(searchOption);
        
        // 문서 추가/수정용 선택 박스
        const documentOption = document.createElement('option');
        documentOption.value = category;
        documentOption.textContent = category;
        documentCategorySelect.appendChild(documentOption);
    });
}

// 이벤트 리스너 설정
function setupEventListeners() {
    // 검색 폼 이벤트
    document.getElementById('searchForm').addEventListener('submit', function(e) {
        e.preventDefault();
        searchDocuments();
    });

    // CSV 업로드 폼 이벤트
    document.getElementById('csvUploadForm').addEventListener('submit', function(e) {
        e.preventDefault();
        uploadCsvFile();
    });

    // 모달 이벤트
    const documentModal = document.getElementById('documentModal');
    documentModal.addEventListener('hidden.bs.modal', function() {
        resetDocumentForm();
    });
}

// 모든 문서 로드 (DocumentController - GET /api/documents)
async function loadAllDocuments() {
    try {
        showLoading();
        
        const response = await fetch(API_BASE_URL);
        if (!response.ok) {
            throw new Error('문서를 불러오는데 실패했습니다.');
        }
        
        const documents = await response.json();
        displayDocuments(documents);
        
    } catch (error) {
        console.error('Error:', error);
        showError('문서를 불러오는데 실패했습니다.');
    } finally {
        hideLoading();
    }
}

// 문서 검색 (SearchController - POST /api/search)
async function searchDocuments() {
    try {
        const query = document.getElementById('searchQuery').value.trim();
        const category = document.getElementById('searchCategory').value;
        
        if (!query && !category) {
            loadAllDocuments();
            return;
        }
        
        showLoading();
        
        const searchRequest = {
            query: query,
            category: category,
            page: currentPage,
            size: pageSize
        };
        
        const response = await fetch(SEARCH_API_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(searchRequest)
        });
        
        if (!response.ok) {
            throw new Error('검색에 실패했습니다.');
        }
        
        const searchResult = await response.json();
        displaySearchResults(searchResult);
        
    } catch (error) {
        console.error('Error:', error);
        showError('검색에 실패했습니다.');
    } finally {
        hideLoading();
    }
}

// CSV 파일 업로드 (DocumentController - POST /api/documents/upload-csv)
async function uploadCsvFile() {
    try {
        const fileInput = document.getElementById('csvFile');
        const file = fileInput.files[0];
        
        if (!file) {
            showError('파일을 선택해주세요.');
            return;
        }
        
        if (!file.name.toLowerCase().endsWith('.csv')) {
            showError('CSV 파일만 업로드 가능합니다.');
            return;
        }
        
        // 파일 크기 확인
        if (file.size > 15 * 1024 * 1024) { // 15MB
            showError('파일 크기가 너무 큽니다. 15MB 이하의 파일을 선택해주세요.');
            return;
        }
        
        const formData = new FormData();
        formData.append('file', file);
        
        // 업로드 버튼 비활성화
        const uploadButton = document.querySelector('#csvUploadForm button[type="submit"]');
        const originalText = uploadButton.innerHTML;
        uploadButton.disabled = true;
        uploadButton.innerHTML = '<i class="fas fa-spinner fa-spin me-1"></i>업로드 중...';
        
        showLoading();
        
        const response = await fetch(`${API_BASE_URL}/upload-csv`, {
            method: 'POST',
            body: formData
        });
        
        let result;
        const contentType = response.headers.get('content-type');
        
        if (contentType && contentType.includes('application/json')) {
            result = await response.json();
        } else {
            // JSON이 아닌 경우 텍스트로 읽기
            const textResponse = await response.text();
            console.error('Non-JSON response:', textResponse);
            throw new Error('서버에서 올바른 응답을 받지 못했습니다.');
        }
        
        if (!response.ok) {
            throw new Error(result.error || '업로드에 실패했습니다.');
        }
        
        showCsvUploadResult(result);
        
        // 파일 입력 초기화
        fileInput.value = '';
        
        // 문서 목록 새로고침 및 카테고리 목록 업데이트
        loadAllDocuments();
        loadCategories(); // CSV 업로드 후 새로운 카테고리가 추가될 수 있으므로 카테고리 목록도 새로고침
        
    } catch (error) {
        console.error('CSV Upload Error:', error);
        showError('CSV 업로드에 실패했습니다: ' + error.message);
    } finally {
        hideLoading();
        
        // 업로드 버튼 다시 활성화
        const uploadButton = document.querySelector('#csvUploadForm button[type="submit"]');
        uploadButton.disabled = false;
        uploadButton.innerHTML = '<i class="fas fa-upload me-1"></i>업로드';
    }
}

// CSV 업로드 결과 표시
function showCsvUploadResult(result) {
    const resultContent = document.getElementById('csvResultContent');
    
    let resultHTML = `
        <div class="row">
            <div class="col-12">
                <div class="alert ${result.success ? 'alert-success' : 'alert-warning'}">
                    <h6><i class="fas fa-info-circle me-2"></i>업로드 결과</h6>
                    <ul class="mb-0">
                        <li>총 처리 건수: ${result.totalCount}건</li>
                        <li>성공: ${result.successCount}건</li>
                        <li>실패: ${result.errorCount}건</li>
                    </ul>
                </div>
            </div>
        </div>
    `;
    
    if (result.errors && result.errors.length > 0) {
        resultHTML += `
            <div class="row">
                <div class="col-12">
                    <h6 class="text-danger"><i class="fas fa-exclamation-triangle me-2"></i>오류 목록</h6>
                    <div class="alert alert-danger" style="max-height: 200px; overflow-y: auto;">
                        <ul class="mb-0">
                            ${result.errors.map(error => `<li>${error}</li>`).join('')}
                        </ul>
                    </div>
                </div>
            </div>
        `;
    }
    
    resultContent.innerHTML = resultHTML;
    
    // 모달 표시
    const modal = new bootstrap.Modal(document.getElementById('csvResultModal'));
    modal.show();
}

// 샘플 CSV 다운로드
function downloadSampleCsv() {
    const csvContent = `keyword,resource_seq,title,description,issued,modified,landing_page,concept_seq,concept_name
건축물,2836,건축물 면적별 에너지 사용량 (광주, 2019),건물에너지 면적별 데이터 제공 정보년도 : 2019년제공지역 : 광주단위 :전기 사용량 : kWh도시가스 사용량 : kWh,2020-05-27 00:00:00.000 +0900,2020-05-27 00:00:00.000 +0900,http://open.eais.go.kr/nbemifm/OpenInfoDetail.do?ntcGbId=PIL0001990,9,국토도시
환경,2837,환경 데이터 분석 (서울, 2020),환경 관련 데이터 분석 결과 제공,2020-06-15 00:00:00.000 +0900,2020-06-15 00:00:00.000 +0900,http://example.com/env-data,10,환경
교통,2838,교통량 통계 (부산, 2021),부산 지역 교통량 통계 데이터,2021-03-20 00:00:00.000 +0900,2021-03-20 00:00:00.000 +0900,http://example.com/traffic-data,11,교통`;
    
    // UTF-8 BOM 추가
    const BOM = '\uFEFF';
    const contentWithBOM = BOM + csvContent;
    
    const blob = new Blob([contentWithBOM], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    
    if (link.download !== undefined) {
        const url = URL.createObjectURL(blob);
        link.setAttribute('href', url);
        link.setAttribute('download', 'sample_documents.csv');
        link.style.visibility = 'hidden';
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
    }
}

// 문서 상세 조회 (OpsController00 - GET /api/documents/{resource_seq})
async function loadDocumentDetail(resourceSeq) {
    try {
        const response = await fetch(`${API_BASE_URL}/${resourceSeq}`);
        if (!response.ok) {
            throw new Error('문서를 불러오는데 실패했습니다.');
        }
        
        const document = await response.json();
        showDocumentDetail(document);
        
    } catch (error) {
        console.error('Error:', error);
        showError('문서를 불러오는데 실패했습니다.');
    }
}

// 새 문서 추가 모달 표시
function showAddDocumentModal() {
    resetDocumentForm();
    document.getElementById('modalTitle').textContent = '새 문서 추가';
    const modal = new bootstrap.Modal(document.getElementById('documentModal'));
    modal.show();
}

// 문서 폼 초기화
function resetDocumentForm() {
    document.getElementById('documentForm').reset();
    currentDocument = null;
}

// 문서 폼 데이터 가져오기
function getDocumentFormData() {
    return {
        resource_seq: document.getElementById('resourceSeq').value.trim(),
        keyword: document.getElementById('keyword').value.trim(),
        title: document.getElementById('title').value.trim(),
        description: document.getElementById('description').value.trim(),
        landing_page: document.getElementById('landingPage').value.trim(),
        concept_name: document.getElementById('conceptName').value.trim(),
        issued: new Date().toISOString(),
        modified: new Date().toISOString(),
        concept_seq: document.getElementById('conceptName').value.trim() ? '1' : ''
    };
}

// 문서 저장 (OpsController01 - POST /api/documents)
async function saveDocument() {
    try {
        const documentData = getDocumentFormData();
        
        if (!documentData.resource_seq || !documentData.keyword || !documentData.title) {
            showError('필수 필드를 입력해주세요.');
            return;
        }
        
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(documentData)
        });
        
        if (!response.ok) {
            throw new Error('문서 저장에 실패했습니다.');
        }
        
        const savedDocument = await response.json();
        showSuccess('문서가 성공적으로 저장되었습니다.');
        
        // 모달 닫기
        const modal = bootstrap.Modal.getInstance(document.getElementById('documentModal'));
        modal.hide();
        
        // 문서 목록 및 카테고리 목록 새로고침
        loadAllDocuments();
        loadCategories(); // 새 카테고리가 추가될 수 있으므로
        
    } catch (error) {
        console.error('Error:', error);
        showError('문서 저장에 실패했습니다.');
    }
}

// 문서 삭제 (OpsController01 - DELETE /api/documents/{resource_seq})
async function deleteDocument() {
    if (!currentDocument || !currentDocument.resource_seq) {
        showError('삭제할 문서가 선택되지 않았습니다.');
        return;
    }
    
    if (!confirm('정말로 이 문서를 삭제하시겠습니까?')) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/${currentDocument.resource_seq}`, {
            method: 'DELETE'
        });
        
        if (!response.ok) {
            throw new Error('문서 삭제에 실패했습니다.');
        }
        
        showSuccess('문서가 성공적으로 삭제되었습니다.');
        
        // 모달 닫기
        const modal = bootstrap.Modal.getInstance(document.getElementById('documentDetailModal'));
        modal.hide();
        
        // 문서 목록 및 카테고리 목록 새로고침
        loadAllDocuments();
        loadCategories(); // 카테고리가 삭제될 수 있으므로
        
    } catch (error) {
        console.error('Error:', error);
        showError('문서 삭제에 실패했습니다.');
    }
}

// 문서 목록 표시
function displayDocuments(documents) {
    const documentList = document.getElementById('documentList');
    
    if (!documents || documents.length === 0) {
        documentList.innerHTML = `
            <div class="col-12">
                <div class="empty-state">
                    <i class="fas fa-file-alt"></i>
                    <h5>등록된 문서가 없습니다</h5>
                    <p>새 문서를 추가하거나 CSV 파일을 업로드해보세요.</p>
                </div>
            </div>
        `;
        return;
    }
    
    const documentsHTML = documents.map(document => createDocumentCard(document)).join('');
    documentList.innerHTML = documentsHTML;
    
    // 카드 클릭 이벤트 추가
    document.querySelectorAll('.document-card').forEach(card => {
        card.addEventListener('click', function() {
            const resourceSeq = this.dataset.resourceSeq;
            loadDocumentDetail(resourceSeq);
        });
    });
}

// 검색 결과 표시
function displaySearchResults(searchResult) {
    const documentList = document.getElementById('documentList');
    
    // 검색 통계 표시
    if (searchResult.totalCount !== undefined) {
        const statsHTML = `
            <div class="col-12">
                <div class="search-stats">
                    <i class="fas fa-search me-2"></i>
                    "${searchResult.query}" 검색 결과: ${searchResult.totalCount}건
                </div>
            </div>
        `;
        documentList.innerHTML = statsHTML;
    }
    
    if (!searchResult.documents || searchResult.documents.length === 0) {
        documentList.innerHTML += `
            <div class="col-12">
                <div class="empty-state">
                    <i class="fas fa-search"></i>
                    <h5>검색 결과가 없습니다</h5>
                    <p>다른 검색어를 시도해보세요.</p>
                </div>
            </div>
        `;
        return;
    }
    
    const documentsHTML = searchResult.documents.map(document => createDocumentCard(document)).join('');
    documentList.innerHTML += documentsHTML;
    
    // 카드 클릭 이벤트 추가
    document.querySelectorAll('.document-card').forEach(card => {
        card.addEventListener('click', function() {
            const resourceSeq = this.dataset.resourceSeq;
            loadDocumentDetail(resourceSeq);
        });
    });
}

// 문서 카드 HTML 생성
function createDocumentCard(document) {
    const description = document.description || '설명이 없습니다.';
    const truncatedDescription = description.length > 100 ? description.substring(0, 100) + '...' : description;
    
    return `
        <div class="col-md-6 col-lg-4 mb-3">
            <div class="card document-card fade-in" data-resource-seq="${document.resource_seq}">
                <div class="card-body d-flex flex-column">
                    <div class="document-keyword">${document.keyword || '키워드 없음'}</div>
                    <h6 class="document-title">${document.title || '제목 없음'}</h6>
                    <p class="document-description">${truncatedDescription}</p>
                    <div class="document-meta mt-auto">
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="document-category">${document.concept_name || '카테고리 없음'}</span>
                            <small class="text-muted">ID: ${document.resource_seq}</small>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    `;
}

// 문서 상세 정보 표시
function showDocumentDetail(document) {
    currentDocument = document;
    
    const detailContent = document.getElementById('documentDetailContent');
    detailContent.innerHTML = `
        <div class="row">
            <div class="col-12">
                <div class="document-detail-item">
                    <div class="document-detail-label">제목</div>
                    <div class="document-detail-value">${document.title || '제목 없음'}</div>
                </div>
                
                <div class="document-detail-item">
                    <div class="document-detail-label">키워드</div>
                    <div class="document-detail-value">${document.keyword || '키워드 없음'}</div>
                </div>
                
                <div class="document-detail-item">
                    <div class="document-detail-label">설명</div>
                    <div class="document-detail-value">${document.description || '설명 없음'}</div>
                </div>
                
                <div class="row">
                    <div class="col-md-6">
                        <div class="document-detail-item">
                            <div class="document-detail-label">카테고리</div>
                            <div class="document-detail-value">${document.concept_name || '카테고리 없음'}</div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="document-detail-item">
                            <div class="document-detail-label">리소스 ID</div>
                            <div class="document-detail-value">${document.resource_seq}</div>
                        </div>
                    </div>
                </div>
                
                ${document.landing_page ? `
                <div class="document-detail-item">
                    <div class="document-detail-label">랜딩 페이지</div>
                    <div class="document-detail-value">
                        <a href="${document.landing_page}" target="_blank" class="btn btn-outline-primary btn-sm">
                            <i class="fas fa-external-link-alt me-1"></i>페이지 열기
                        </a>
                    </div>
                </div>
                ` : ''}
                
                <div class="row">
                    <div class="col-md-6">
                        <div class="document-detail-item">
                            <div class="document-detail-label">발행일</div>
                            <div class="document-detail-value">${document.issued || '정보 없음'}</div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="document-detail-item">
                            <div class="document-detail-label">수정일</div>
                            <div class="document-detail-value">${document.modified || '정보 없음'}</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    `;
    
    // 모달 표시
    const modal = new bootstrap.Modal(document.getElementById('documentDetailModal'));
    modal.show();
}

// 유틸리티 함수들
function showLoading() {
    // 로딩 스피너 표시 로직
    const documentList = document.getElementById('documentList');
    documentList.innerHTML = `
        <div class="col-12 text-center">
            <div class="spinner-border text-primary" role="status">
                <span class="visually-hidden">로딩 중...</span>
            </div>
            <p class="mt-2">데이터를 불러오는 중입니다...</p>
        </div>
    `;
}

function hideLoading() {
    // 로딩 숨기기는 데이터 표시에서 처리됨
}

function showError(message) {
    // 에러 토스트 표시
    console.error('Error:', message);
    alert(message); // 간단한 alert으로 대체, 실제로는 toast나 notification 사용 권장
}

function showSuccess(message) {
    // 성공 토스트 표시
    console.log('Success:', message);
    alert(message); // 간단한 alert으로 대체, 실제로는 toast나 notification 사용 권장
}