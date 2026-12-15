package com.example.demo.model.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.domain.Member;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByUsername(String username);
    java.util.List<Member> findByUsernameContainingOrNameContainingOrderByIdAsc(String username, String name);
    boolean existsByUsername(String username);
}
