package com.example.demo.controller;

import com.example.demo.model.service.MemberService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final MemberService service;

    public AdminController(MemberService service) {
        this.service = service;
    }

    @GetMapping("/members-api")
    public String apiPage() {
        return "admin/members-api";
    }

    @GetMapping("/members")
    public String members(Model model) {
        model.addAttribute("members", service.findAll());
        return "admin/members";
    }

    @PostMapping("/members/{id}/role")
    public String changeRole(@PathVariable("id") Long id, @RequestParam("role") String role, RedirectAttributes redirect) {
        try {
            service.changeRole(id, role);
            redirect.addFlashAttribute("message", "권한을 " + role + "(으)로 변경했습니다.");
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/admin/members";
    }

    @PostMapping("/members/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            service.deleteMember(id);
            redirect.addFlashAttribute("message", "회원을 삭제했습니다.");
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/admin/members";
    }
}
