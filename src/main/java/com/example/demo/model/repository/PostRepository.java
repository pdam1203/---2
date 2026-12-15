package com.example.demo.model.repository;

import com.example.demo.model.domain.Post;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface PostRepository extends JpaRepository<Post, Long> {
    @EntityGraph(attributePaths = "author")
    Page<Post> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "author")
    @Query("select p from Post p where p.title like %?1% or p.content like %?1%")
    Page<Post> search(String keyword, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    Page<Post> findByAuthor_NameContaining(String name, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    Page<Post> findByAuthor_Username(String username, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "author")
    Optional<Post> findById(Long id);

    @Modifying
    @Query("update Post p set p.viewCount = p.viewCount + 1 where p.id = ?1")
    int incrementViews(Long id);

    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Post p where p.id = ?1")
    Optional<Post> findForUpdate(Long id);

    boolean existsByAuthorId(Long id);
}
