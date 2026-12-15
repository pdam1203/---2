package com.example.demo.model.repository;

import com.example.demo.model.domain.Enrollment;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface EnrollmentRepository extends JpaRepository<Enrollment,Long> {
    @EntityGraph(attributePaths = "post")
    List<Enrollment> findByMemberUsernameOrderByIdDesc(String username);
    boolean existsByMemberId(Long id);
    boolean existsByMemberIdAndPostId(Long memberId, Long postId);

    @Query("select e.post.id from Enrollment e where e.id = ?1")
    Optional<Long> postIdFor(Long enrollmentId);

    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Enrollment e where e.id = ?1")
    Optional<Enrollment> lockEnrollment(Long id);
}
