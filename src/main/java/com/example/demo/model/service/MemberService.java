package com.example.demo.model.service;

import java.nio.charset.StandardCharsets;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.demo.model.domain.Member;
import com.example.demo.model.dto.MemberForm;
import com.example.demo.model.repository.MemberRepository;

@Service
public class MemberService implements UserDetailsService {
    private final MemberRepository repository;
    private final PasswordEncoder encoder;

    public MemberService(MemberRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public void signup(MemberForm form) {
        String username = form.getUsername();
        String password = form.getPassword();
        String name = form.getName();
        if (username == null || !username.matches("[A-Za-z0-9]{4,20}")) {
            throw new IllegalArgumentException("아이디는 영문 또는 숫자 4~20자로 입력하세요.");
        }
        if (password == null || !password.equals(form.getPasswordConfirm())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }
        if (password.isBlank() || password.length() < 4 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("비밀번호는 4자 이상, UTF-8 기준 72바이트 이하로 입력하세요.");
        }
        if (name == null || name.isBlank() || name.strip().length() > 50) {
            throw new IllegalArgumentException("이름은 1~50자로 입력하세요.");
        }
        if (repository.existsByUsername(username)) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        Member member = new Member();
        member.setUsername(username);
        member.setName(name.strip());
        member.setPassword(encoder.encode(password));
        member.setRole("USER");
        try {
            repository.saveAndFlush(member);
        } catch (DataIntegrityViolationException error) {
            if (repository.existsByUsername(username)) {
                throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
            }
            throw error;
        }
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Member member = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("회원을 찾을 수 없습니다."));
        return User.withUsername(member.getUsername()).password(member.getPassword())
                .roles(member.getRole()).build();
    }
}
