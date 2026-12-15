package com.example.demo.controller;

import com.example.demo.model.dto.MemberForm;
import java.security.Principal;
import com.example.demo.model.service.MemberService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class MemberController {
    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/mypage")
    public String mypage(Principal principal, Model model) {
        model.addAttribute("member", service.findByUsername(principal.getName()));
        return "mypage";
    }

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(MemberForm memberForm, Model model) {
        try {
            service.signup(memberForm);
        } catch (IllegalArgumentException error) {
            memberForm.setPassword(null);
            memberForm.setPasswordConfirm(null);
            model.addAttribute("error", error.getMessage());
            return "signup";
        }
        return "redirect:/login?signup";
    }
}
