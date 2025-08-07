package com.example.opensearch.controller;

import com.example.opensearch.service.SearchService;
import com.example.opensearch.vo.OpsVO01;
import com.example.opensearch.vo.OpsVO02;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@CrossOrigin(origins = "*")
public class SearchController {

    @Autowired
    private SearchService searchService;

    /**
     * 검색 API
     */
    @PostMapping
    public ResponseEntity<OpsVO02> search(@RequestBody OpsVO01 request) {
        OpsVO02 response = searchService.search(request);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 카테고리 목록 조회 API
     */
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        try {
            List<String> categories = searchService.getCategories();
            return ResponseEntity.ok(categories);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}