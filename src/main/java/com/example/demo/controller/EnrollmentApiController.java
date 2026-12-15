package com.example.demo.controller;

import com.example.demo.model.service.EnrollmentService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class EnrollmentApiController {
    private final EnrollmentService service;

    @PostMapping("/api/enrollments")
    public Map<String,String> confirm(@RequestParam("postIds") List<Long> ids, Principal user) {
        int count = service.confirm(user.getName(), ids);
        return Map.of("message", count + "건 신청 완료");
    }

    @ExceptionHandler({IllegalStateException.class, DataIntegrityViolationException.class})
    public ResponseEntity<Map<String,String>> conflict(RuntimeException error) {
        String message = error instanceof DataIntegrityViolationException ? "중복 신청 또는 신청 정보 변경" : error.getMessage();
        return ResponseEntity.status(409).body(Map.of("error", message));
    }
}
