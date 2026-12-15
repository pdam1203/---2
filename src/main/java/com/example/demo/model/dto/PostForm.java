package com.example.demo.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class PostForm {
    private String title;
    private String content;
    private Integer capacity;
    private org.springframework.web.multipart.MultipartFile poster;
}
