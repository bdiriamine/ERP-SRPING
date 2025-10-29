package com.segular.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    @GetMapping("/public")
    public String publicTest() {
        log.info("✅ Endpoint public appelé avec succès");
        return "Public endpoint works!";
    }

    @GetMapping("/secure")
    public String secureTest() {
        log.info("✅ Endpoint sécurisé appelé avec succès");
        return "Secure endpoint works!";
    }
}