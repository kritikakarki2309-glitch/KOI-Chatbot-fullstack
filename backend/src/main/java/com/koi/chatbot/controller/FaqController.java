package com.koi.chatbot.controller;

import com.koi.chatbot.model.Faq;
import com.koi.chatbot.service.FaqService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/faqs")
public class FaqController {

    private final FaqService faqService;

    public FaqController(FaqService faqService) {
        this.faqService = faqService;
    }

    @GetMapping
    public List<Faq> getFaqs() {
        return faqService.findAll();
    }

    @PostMapping
    public Faq createFaq(@RequestBody Faq faq) {
        return faqService.save(faq);
    }
}
