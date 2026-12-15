package com.example.demo.controller;

import com.example.demo.model.service.EnrollmentService;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final EnrollmentService service;

    @SuppressWarnings("unchecked")
    private Set<Long> cart(HttpSession session) {
        synchronized (session) {
            if (session.getAttribute("cart") == null)
                session.setAttribute("cart", Collections.synchronizedSet(new LinkedHashSet<Long>()));
            return (Set<Long>) session.getAttribute("cart");
        }
    }

    @GetMapping
    public String show(HttpSession session, Principal user, Model model) {
        var basket = cart(session);
        var snapshot = new ArrayList<>(basket);
        var items = service.cartPosts(snapshot);
        if (items.size() != snapshot.size()) {
            items.forEach(p -> snapshot.remove(p.getId()));
            basket.removeAll(snapshot);
            if (!model.containsAttribute("error")) model.addAttribute("error", "삭제된 모집글을 바구니에서 제외했습니다.");
        }
        model.addAttribute("cartPosts", items);
        model.addAttribute("enrollments", service.history(user.getName()));
        return "cart";
    }

    @PostMapping("/{id}")
    public String add(@PathVariable("id") Long id, HttpSession session, Principal user, RedirectAttributes flash) {
        service.checkCartItem(user.getName(), id);
        flash.addFlashAttribute("message", cart(session).add(id) ? "바구니에 담았습니다." : "이미 담은 모집글입니다.");
        return "redirect:/cart";
    }

    @PostMapping("/{id}/remove")
    public String remove(@PathVariable("id") Long id, HttpSession session) {
        cart(session).remove(id);
        return "redirect:/cart";
    }

    @PostMapping("/confirm")
    public String confirm(HttpSession session, Principal user, RedirectAttributes flash) {
        var basket = cart(session);
        var snapshot = new ArrayList<>(basket);
        int count = service.confirm(user.getName(), snapshot);
        basket.removeAll(snapshot);
        flash.addFlashAttribute("message", count + "건 신청이 완료되었습니다.");
        return "redirect:/cart";
    }

    @PostMapping("/enrollments/{id}/cancel")
    public String cancel(@PathVariable("id") Long id, Principal user, RedirectAttributes flash) {
        service.cancel(user.getName(), id);
        flash.addFlashAttribute("message", "신청이 취소되었습니다.");
        return "redirect:/cart";
    }

    @ExceptionHandler({IllegalStateException.class, DataIntegrityViolationException.class})
    public String failed(RuntimeException e, RedirectAttributes flash) {
        flash.addFlashAttribute("error", e instanceof DataIntegrityViolationException ? "신청 내역이 변경되었습니다. 다시 확인하세요." : e.getMessage());
        return "redirect:/cart";
    }
}
