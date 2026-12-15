package com.example.demo.model.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "posts")
@Getter @Setter
public class Post {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member author;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt;
    private int viewCount;
    private Integer capacity;
    private String posterFile;

    @Column(nullable = false, columnDefinition = "int default 0")
    private int appliedCount;

    public boolean isRecruit() { return capacity != null; }
    public boolean isFull() { return isRecruit() && appliedCount >= capacity; }
    public int getRemaining() { return isRecruit() ? capacity - appliedCount : 0; }

    @OneToMany(mappedBy = "post", cascade = CascadeType.REMOVE)
    private java.util.List<Comment> comments = new java.util.ArrayList<>();
}
