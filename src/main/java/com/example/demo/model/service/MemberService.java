package com.example.demo.model.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.demo.model.domain.Member;
import com.example.demo.model.dto.MemberForm;
import com.example.demo.model.repository.*;

@Service
public class MemberService implements UserDetailsService {
    private static final List<String> ROLES = List.of("USER", "MANAGER", "ADMIN");
    private final MemberRepository repository;
    private final PasswordEncoder encoder;

    private final PostRepository posts;
    private final CommentRepository comments;
    private final EnrollmentRepository enrollments;

    public MemberService(MemberRepository repository, PasswordEncoder encoder, PostRepository posts, CommentRepository comments, EnrollmentRepository enrollments) {
        this.enrollments = enrollments;
        this.posts = posts;
        this.comments = comments;
        this.repository = repository;
        this.encoder = encoder;
    }

    public Member signup(MemberForm form) {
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
            return repository.saveAndFlush(member);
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

    public Member findByUsername(String username) {
        return repository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<Member> findAll() {
        return repository.findAll(Sort.by("id"));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Member changeRole(Long id, String role) {
        if (role == null || !ROLES.contains(role)) {
            throw new IllegalArgumentException("허용되지 않는 권한입니다.");
        }
        Member target = editableMember(id);
        target.setRole(role);
        return target;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public java.util.Optional<Member> findById(Long id) {
        return repository.findById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<Member> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return findAll();
        String term = keyword.strip();
        return repository.findByUsernameContainingOrNameContainingOrderByIdAsc(term, term);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteMember(Long id) {
        Member target = editableMember(id);
        if (posts.existsByAuthorId(id) || comments.existsByAuthorId(id))
            throw new IllegalArgumentException("작성한 글이나 댓글이 있는 회원은 삭제할 수 없습니다.");
        if (enrollments.existsByMemberId(id))
            throw new IllegalArgumentException("신청 내역이 있는 회원은 삭제할 수 없습니다.");
        repository.delete(target);
    }

    private Member editableMember(Long id) {
        Member target = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다."));
        String current = SecurityContextHolder.getContext().getAuthentication().getName();
        if (target.getUsername().equals(current)) {
            throw new IllegalArgumentException("자기 자신의 권한 변경·삭제는 할 수 없습니다.");
        }
        return target;
    }
}
