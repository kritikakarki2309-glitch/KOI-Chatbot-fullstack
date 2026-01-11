package com.koi.chatbot.service;

import com.koi.chatbot.model.Faq;
import com.koi.chatbot.repository.FaqRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FaqService {

    private final FaqRepository faqRepository;

    public FaqService(FaqRepository faqRepository) {
        this.faqRepository = faqRepository;
    }

    public List<Faq> findAll() {
        return faqRepository.findAll();
    }

    public Faq save(Faq faq) {
        return faqRepository.save(faq);
    }
}
