package com.example.opensearch.controller;

import com.example.opensearch.service.DocumentService;
import com.example.opensearch.vo.OpsVO00;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    /**
     * 모든 문서 조회 API
     */
    @GetMapping
    public ResponseEntity<List<OpsVO00>> getAllDocuments() {
        List<OpsVO00> documents = documentService.findAll();
        return ResponseEntity.ok(documents);
    }

    /**
     * 단일 문서 조회 API
     */
    @GetMapping("/{resource_seq}")
    public ResponseEntity<OpsVO00> getDocument(@PathVariable String resource_seq) {
        OpsVO00 document = documentService.findById(resource_seq);
        if (document != null) {
            return ResponseEntity.ok(document);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 문서 저장 API
     */
    @PostMapping
    public ResponseEntity<OpsVO00> saveDocument(@RequestBody OpsVO00 document) {
        OpsVO00 savedDocument = documentService.saveDocument(document);
        if (savedDocument != null) {
            return ResponseEntity.ok(savedDocument);
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * CSV 파일로 문서 일괄 저장 API
     */
    @PostMapping("/upload-csv")
    public ResponseEntity<Map<String, Object>> uploadCsv(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new java.util.HashMap<>();
        
        try {
            if (file.isEmpty()) {
                response.put("error", "파일이 비어있습니다.");
                response.put("success", false);
                return ResponseEntity.badRequest().body(response);
            }
            
            if (!file.getOriginalFilename().toLowerCase().endsWith(".csv")) {
                response.put("error", "CSV 파일만 업로드 가능합니다.");
                response.put("success", false);
                return ResponseEntity.badRequest().body(response);
            }
            
            Map<String, Object> result = documentService.saveDocumentsFromCsv(file);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("error", "서버 오류가 발생했습니다: " + e.getMessage());
            response.put("success", false);
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 문서 삭제 API
     */
    @DeleteMapping("/{resource_seq}")
    public ResponseEntity<String> deleteDocument(@PathVariable String resource_seq) {
        boolean deleted = documentService.deleteDocument(resource_seq);
        if (deleted) {
            return ResponseEntity.ok("문서가 삭제되었습니다.");
        } else {
            return ResponseEntity.notFound().build();
        }
    }
} 