package com.example.demo.model.repository;

import com.example.demo.model.domain.Comment;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface CommentRepository extends JpaRepository<Comment,Long> {
    @EntityGraph(attributePaths = "author")
    List<Comment> findByPostIdOrderByIdAsc(Long postId);
    Optional<Comment> findByIdAndPostId(Long id, Long postId);
    boolean existsByAuthorId(Long memberId);

    interface Total {
        Long getPostId();
        Long getAmount();
    }

    @Query("select c.post.id as postId, count(c) as amount from Comment c where c.post.id in ?1 group by c.post.id")
    List<Total> countForPosts(List<Long> ids);
}
