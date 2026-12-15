package com.example.demo.controller;

import com.example.demo.model.dto.*;
import com.example.demo.model.service.MemberService;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/members")
public class AdminApiController {
    private final MemberService service;

    public AdminApiController(MemberService service) {
        this.service = service;
    }

    @GetMapping
    public List<MemberResponse> members(@RequestParam(value="keyword", required=false) String keyword) {
        return service.search(keyword).stream().map(MemberResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MemberResponse> member(@PathVariable("id") Long id) {
        return ResponseEntity.of(service.findById(id).map(MemberResponse::from));
    }

    @PostMapping
    public ResponseEntity<MemberResponse> create(@RequestBody MemberForm form) {
        var saved = service.signup(form);
        return ResponseEntity.created(URI.create("/api/admin/members/" + saved.getId()))
                .body(MemberResponse.from(saved));
    }

    @PatchMapping("/{id}/role")
    public MemberResponse changeRole(@PathVariable("id") Long id, @RequestBody RoleRequest request) {
        return MemberResponse.from(service.changeRole(id, request.role()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.deleteMember(id);
        return ResponseEntity.noContent().build();
    }
}
