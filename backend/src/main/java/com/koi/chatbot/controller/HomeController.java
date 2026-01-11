package com.koi.chatbot.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "<h2>KOI Chatbot Backend is Running</h2>"
            + "<p>Your backend is active and listening at <b>/api/chat</b>.</p>";
    }
}
