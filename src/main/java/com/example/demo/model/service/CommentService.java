package com.example.demo.model.service;

import com.example.demo.model.domain.*;
import com.example.demo.model.repository.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {
    private final org.springframework.context.ApplicationEventPublisher events;
    private final PostRepository posts;
    private final CommentRepository comments;
    private final MemberRepository members;

    public List<Comment> list(Long postId) {
        return comments.findByPostIdOrderByIdAsc(postId);
    }

    public Map<Long,Long> counts(List<Post> page) {
        Map<Long,Long> counts = new HashMap<>();
        if (!page.isEmpty()) {
            var ids = page.stream().map(Post::getId).toList();
            for (var row : comments.countForPosts(ids)) counts.put(row.getPostId(), row.getAmount());
        }
        return counts;
    }

    @Transactional
    public void write(Long postId, String content, Authentication user) {
        if (content == null || content.isBlank() || content.length() > 500)
            throw new IllegalArgumentException("댓글은 1~500자로 입력하세요.");
        var comment = new Comment();
        comment.setPost(posts.findById(postId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        comment.setAuthor(members.findByUsername(user.getName()).orElseThrow(() -> new AccessDeniedException("회원 정보 없음")));
        comment.setContent(content.strip());
        comments.save(comment);
        com.example.demo.model.dto.Notification.notifyWriter(events, comment.getPost(), comment.getAuthor(), "에 댓글을 남겼습니다.");
    }

    @Transactional
    public void delete(Long postId, Long id, Authentication user) {
        var comment = comments.findByIdAndPostId(id, postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean admin = user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!admin && !comment.getAuthor().getUsername().equals(user.getName()))
            throw new AccessDeniedException("댓글 삭제 권한이 없습니다.");
        comments.delete(comment);
    }
}
