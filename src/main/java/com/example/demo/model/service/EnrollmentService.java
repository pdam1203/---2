package com.example.demo.model.service;

import com.example.demo.model.domain.*;
import com.example.demo.model.dto.*;
import com.example.demo.model.repository.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnrollmentService {
    private final PostRepository posts;
    private final MemberRepository members;
    private final EnrollmentRepository enrollments;
    private final ApplicationEventPublisher events;

    public List<Post> cartPosts(Collection<Long> ids) {
        Map<Long,Post> found = new HashMap<>();
        posts.findAllById(ids).forEach(post -> found.put(post.getId(), post));
        return ids.stream().map(found::get).filter(Objects::nonNull).toList();
    }

    public List<Enrollment> history(String username) {
        return enrollments.findByMemberUsernameOrderByIdDesc(username);
    }

    private Member member(String username) {
        return members.findByUsername(username).orElseThrow(() -> new AccessDeniedException("회원 정보가 없습니다."));
    }

    private void validate(Post post, Member member) {
        if (!post.isRecruit()) throw new IllegalStateException("모집글만 신청할 수 있습니다.");
        if (post.isFull()) throw new IllegalStateException(post.getTitle() + " 모집이 마감되었습니다.");
        if (enrollments.existsByMemberIdAndPostId(member.getId(), post.getId()))
            throw new IllegalStateException("이미 신청한 모집글입니다.");
    }

    public void checkCartItem(String username, Long id) {
        validate(posts.findById(id).orElseThrow(() -> new IllegalStateException("삭제된 글입니다.")), member(username));
    }

    private Post lock(Long id) {
        return posts.findForUpdate(id).orElseThrow(() -> new IllegalStateException("삭제된 모집글이 있습니다."));
    }

    @Transactional
    public int confirm(String username, Collection<Long> postIds) {
        if (postIds == null || postIds.isEmpty() || postIds.stream().anyMatch(id -> id == null || id < 1))
            throw new IllegalStateException("신청할 모집글을 선택하세요.");
        Member applicant = member(username);
        // 모든 요청이 같은 순서로 행 잠금을 획득한다.
        var ids = new TreeSet<>(postIds);
        for (Long id : ids) {
            Post post = lock(id);
            validate(post, applicant);
            enrollments.save(new Enrollment(applicant, post));
            post.setAppliedCount(post.getAppliedCount() + 1);
            events.publishEvent(SeatMessage.from(post));
            Notification.notifyWriter(events, post, applicant, "에 신청했습니다.");
        }
        return ids.size();
    }

    @Transactional
    public void cancel(String username, Long id) {
        Long postId = enrollments.postIdFor(id).orElseThrow(() -> new IllegalStateException("신청 내역이 없습니다."));
        Post post = lock(postId);
        Enrollment entry = enrollments.lockEnrollment(id).orElseThrow(() -> new IllegalStateException("이미 취소된 신청입니다."));
        Member applicant = entry.getMember();
        if (!applicant.getUsername().equals(username)) throw new AccessDeniedException("본인 신청만 취소할 수 있습니다.");
        if (post.getAppliedCount() < 1) throw new IllegalStateException("신청 인원을 확인하세요.");
        enrollments.delete(entry);
        post.setAppliedCount(post.getAppliedCount() - 1);
        events.publishEvent(SeatMessage.from(post));
        Notification.notifyWriter(events, post, applicant, " 신청을 취소했습니다.");
    }
}
