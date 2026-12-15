package com.example.demo.model.dto;

import com.example.demo.model.domain.*;
import org.springframework.context.ApplicationEventPublisher;

public record Notification(String to, String text, Long postId) {
    public static void notifyWriter(ApplicationEventPublisher events, Post post, Member actor, String action) {
        if (actor.getId().equals(post.getAuthor().getId())) return;
        String text = actor.getName() + "님이 ‘" + post.getTitle() + "’" + action;
        events.publishEvent(new Notification(post.getAuthor().getUsername(), text, post.getId()));
    }
}
