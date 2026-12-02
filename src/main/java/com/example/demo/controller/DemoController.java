package com.example.demo.controller;

import com.example.demo.model.service.TestService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DemoController {
    private final TestService testService;

    public DemoController(TestService testService) {
        this.testService = testService;
    }

    @GetMapping("/testdb")
    public String users(Model model) {
        model.addAttribute("single", false);
        model.addAttribute("users", testService.findAll());
        return "testdb";
    }

    @GetMapping("/testdb/single")
    public String singleUser(Model model) {
        model.addAttribute("single", true);
        model.addAttribute("data4", testService.findByName("홍길동").orElse(null));
        return "testdb";
    }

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
