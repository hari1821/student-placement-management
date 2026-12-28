package com.mits.student_placment.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Welcome to Student Placement Management System!";
    }

    @GetMapping("/about")
    public String about() {
        return "This application manages student placements and company recruitment.";
    }
}