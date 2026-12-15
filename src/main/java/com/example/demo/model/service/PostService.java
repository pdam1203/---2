package com.example.demo.model.service;

import com.example.demo.model.domain.Post;
import com.example.demo.model.dto.PostForm;
import com.example.demo.model.repository.PostRepository;
import java.time.LocalDateTime;
import org.springframework.transaction.support.*;
import org.springframework.data.domain.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {
    private final PostRepository posts;
    private final MemberService members;
    private final FileStore files;

    private void cleanAfterCompletion(String name, int outcome) {
        if (name == null) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == outcome) files.delete(name);
            }
        });
    }

    private String username() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private org.springframework.data.domain.Pageable pageable(int index) {
        return PageRequest.of(Math.max(0, index), 10, Sort.by(Sort.Direction.DESC, "id"));
    }

    public Page<Post> list(int index, String keyword, String type) {
        var request = pageable(index);
        if (keyword.isBlank()) return posts.findAll(request);
        if ("writer".equals(type)) return posts.findByAuthor_NameContaining(keyword, request);
        return posts.search(keyword, request);
    }

    public Page<Post> mine(int index) {
        return posts.findByAuthor_Username(username(), pageable(index));
    }

    private Post find(Long id) {
        return posts.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public Post read(Long id) {
        posts.incrementViews(id);
        return find(id);
    }

    private void apply(Post post, PostForm form) {
        if (form.getTitle() == null || form.getTitle().isBlank())
            throw new IllegalArgumentException("제목을 입력하세요.");
        if (form.getTitle().strip().length() > 100)
            throw new IllegalArgumentException("제목은 100자까지 입력할 수 있습니다.");
        if (form.getContent() == null || form.getContent().isBlank())
            throw new IllegalArgumentException("내용을 입력하세요.");
        if (form.getContent().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 65535)
            throw new IllegalArgumentException("본문이 너무 깁니다. 내용을 줄여 주세요.");
        post.setTitle(form.getTitle().strip());
        post.setContent(form.getContent());
    }

    @Transactional
    public Post create(PostForm form) {
        Post post = new Post();
        apply(post, form);
        post.setAuthor(members.findByUsername(username()));
        Integer capacity = form.getCapacity();
        if (capacity != null && (capacity < 1 || capacity > 100))
            throw new IllegalArgumentException("정원은 1~100명으로 입력하세요.");
        post.setCapacity(capacity);
        post.setPosterFile(files.save(form.getPoster()));
        cleanAfterCompletion(post.getPosterFile(), TransactionSynchronization.STATUS_ROLLED_BACK);
        return posts.save(post);
    }

    private void checkWriter(Post post) {
        if (!post.getAuthor().getUsername().equals(username()))
            throw new AccessDeniedException("작성자만 변경할 수 있습니다.");
    }

    public Post findForEdit(Long id) {
        Post post = find(id);
        checkWriter(post);
        return post;
    }

    @Transactional
    public void update(Long id, PostForm form) {
        Post post = lockedPost(id);
        checkWriter(post);
        apply(post, form);
        post.setUpdatedAt(LocalDateTime.now());
    }

    private Post lockedPost(Long id) {
        return posts.findForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public void delete(Long id) {
        Post post = lockedPost(id);
        boolean admin = SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                .stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!admin) checkWriter(post);
        if (post.getAppliedCount() > 0) throw new IllegalStateException("신청자가 있습니다.");
        posts.delete(post);
        cleanAfterCompletion(post.getPosterFile(), TransactionSynchronization.STATUS_COMMITTED);
    }
}
