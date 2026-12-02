package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DemoController {
    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/week2")
    public String week2() {
        return "week2";
    }

    @GetMapping("/hello")
    public String hello(Model model) {
        model.addAttribute("data", "반갑습니다.");
        return "hello";
    }

    @GetMapping("/hello2")
    public String hello2(Model model) {
        model.addAttribute("name", "홍길동님.");
        model.addAttribute("greeting", "반갑습니다.");
        model.addAttribute("day", "오늘.");
        model.addAttribute("subject", "날씨는.");
        model.addAttribute("weather", "매우 좋습니다.");
        return "hello2";
    }
}
