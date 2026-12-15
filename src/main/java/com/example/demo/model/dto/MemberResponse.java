package com.example.demo.model.dto;

import com.example.demo.model.domain.Member;

public record MemberResponse(Long id, String username, String name, String role) {
    public static MemberResponse from(Member m) {
        return new MemberResponse(m.getId(), m.getUsername(), m.getName(), m.getRole());
    }
}
