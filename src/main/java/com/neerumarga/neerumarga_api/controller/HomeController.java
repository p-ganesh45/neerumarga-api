package com.neerumarga.neerumarga_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Welcome to NeeruMarga AI API!";
    }

    @GetMapping("/api/health")
    public String health() {
        return "NeeruMarga AI Backend is Running!";
    }
}