package com.example.demo.controller;

import com.example.demo.model.dto.PostForm;
import com.example.demo.model.service.*;
import com.example.demo.model.domain.Post;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/board")
@RequiredArgsConstructor
public class BoardController {
    private final PostService service;

    private final CommentService comments;

    private String listView(Page<Post> result, Model model) {
        model.addAttribute("page", result);
        model.addAttribute("posts", result.getContent());
        model.addAttribute("counts", comments.counts(result.getContent()));
        return "board/list";
    }

    @GetMapping
    public String list(@RequestParam(name="page", defaultValue="0") int page,
                       @RequestParam(name="keyword", defaultValue="") String keyword,
                       @RequestParam(name="type", defaultValue="all") String type, Model model) {
        String term = keyword.strip();
        String scope = "writer".equals(type) ? "writer" : "all";
        model.addAttribute("keyword", term);
        model.addAttribute("type", scope);
        return listView(service.list(page, term, scope), model);
    }

    @GetMapping("/my")
    public String mine(@RequestParam(name="page", defaultValue="0") int page, Model model) {
        model.addAttribute("listTitle", "내가 쓴 글");
        model.addAttribute("pageUrl", "/board/my");
        return listView(service.mine(page), model);
    }

    @PostMapping("/{id}/comments")
    public String comment(@PathVariable("id") Long id, @RequestParam(value="content", required=false) String content, Authentication user) {
        try {
            comments.write(id, content, user);
            return "redirect:/board/" + id + "#comments";
        } catch (IllegalArgumentException e) {
            return "redirect:/board/" + id + "?commentError#comments";
        }
    }

    @PostMapping("/{id}/comments/{cid}/delete")
    public String deleteComment(@PathVariable("id") Long id, @PathVariable("cid") Long cid, Authentication user) {
        comments.delete(id, cid, user);
        return "redirect:/board/" + id + "?commentDeleted#comments";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("post", service.read(id));
        model.addAttribute("comments", comments.list(id));
        return "board/detail";
    }

    @GetMapping("/write")
    public String writeForm(PostForm postForm) { return "board/form"; }

    @PostMapping("/write")
    public String write(PostForm postForm, org.springframework.validation.BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("error", "정원은 1~100 사이의 정수로 입력하세요.");
            return "board/form";
        }
        try {
            return "redirect:/board/" + service.create(postForm).getId();
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "board/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, PostForm postForm, Model model) {
        var post = service.findForEdit(id);
        postForm.setTitle(post.getTitle());
        postForm.setContent(post.getContent());
        model.addAttribute("postId", id);
        return "board/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable("id") Long id, PostForm postForm, Model model) {
        try {
            service.update(id, postForm);
            return "redirect:/board/" + id;
        } catch (IllegalArgumentException e) {
            model.addAttribute("postId", id);
            model.addAttribute("error", e.getMessage());
            return "board/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        try {
            service.delete(id);
        } catch (IllegalStateException e) {
            return "redirect:/board/" + id + "?deleteError";
        }
        return "redirect:/board?deleted";
    }
}
