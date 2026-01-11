package com.koi.chatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.koi.chatbot.dto.ChatRequest;
import com.koi.chatbot.dto.ChatResponse;
import com.koi.chatbot.model.ChatMessage;
import com.koi.chatbot.model.ChatSession;
import com.koi.chatbot.model.Faq;
import com.koi.chatbot.repository.ChatMessageRepository;
import com.koi.chatbot.repository.ChatSessionRepository;
import com.koi.chatbot.repository.FaqRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class ChatService {

    private static final String FALLBACK_PREFIX = "I received:";
    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";
    private static final String OLLAMA_MODEL = "mistral";

    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final FaqRepository faqRepository;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ChatService(ChatSessionRepository sessionRepository,
                       ChatMessageRepository messageRepository,
                       FaqRepository faqRepository) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.faqRepository = faqRepository;
    }

    @Transactional
    public ChatResponse handleChat(ChatRequest request) {
        // 1. Find or create a session for this user
        ChatSession session = sessionRepository
                .findTopByUserIdOrderByStartedAtDesc(request.getUserId())
                .orElseGet(() -> sessionRepository.save(
                        new ChatSession(request.getUserId(), LocalDateTime.now())
                ));

        // 2. Save the user message
        ChatMessage userMessage = new ChatMessage(
                session.getId(),
                "user",
                request.getMessage(),
                LocalDateTime.now()
        );
        messageRepository.save(userMessage);

        // 3. Generate reply using rules + FAQ + calendar + ICT302
        String replyText = generateRuleBasedReply(request);

        // 3b. If rule-based reply is only the generic fallback, try AI (Ollama)
        if (replyText.startsWith(FALLBACK_PREFIX)) {
            String aiReply = generateAiReplyWithOllama(request);
            if (aiReply != null && !aiReply.isBlank()) {
                replyText = aiReply;
            }
        }

        // 4. Save the bot reply
        ChatMessage botMessage = new ChatMessage(
                session.getId(),
                "bot",
                replyText,
                LocalDateTime.now()
        );
        messageRepository.save(botMessage);

        return new ChatResponse(replyText);
    }

    /**
     * Rule-based KOI Moodle chatbot + FAQ + KOI calendar + ICT302 assessments.
     */
    private String generateRuleBasedReply(ChatRequest request) {
        String original = request.getMessage();
        String q = original.toLowerCase().trim();

        // 1. Greeting and small-talk
        if (q.matches("hi|hello|hey|hi there|hello there|hey there")) {
            return "Hi. I am the KOI Moodle chatbot.\n\n"
                    + "You can ask me about:\n"
                    + "- Moodle login and navigation\n"
                    + "- Lecture notes and slides\n"
                    + "- Grades in Moodle\n"
                    + "- ICT302 assessments\n"
                    + "- KOI 2025 academic calendar dates\n"
                    + "- Where to get support at KOI.\n\n"
                    + "What would you like help with?";
        }

        if (q.contains("how are you")) {
            return "I am running normally on the KOI Moodle system. "
                    + "How can I support you with your units or assessments today?";
        }

        // 2. Login / navigation
        if (q.contains("login") || q.contains("log in") || q.contains("sign in")) {
            return "To log in to KOI Moodle:\n"
                    + "1. Go to https://moodle.koi.edu.au/moodle/\n"
                    + "2. Click on 'Log in' in the top-right corner.\n"
                    + "3. Use your KOI student username and password.\n\n"
                    + "If you have forgotten your password, click "
                    + "'Forgotten your username or password?' on the login page and follow the instructions.";
        }

        if (q.contains("moodle") && (q.contains("where") || q.contains("how to use") || q.contains("navigate"))) {
            return "KOI Moodle is your main learning platform.\n\n"
                    + "After logging in at https://moodle.koi.edu.au/moodle/:\n"
                    + "- Go to 'Dashboard' or 'My courses' to see your enrolled units.\n"
                    + "- Click on a unit name, for example ICT301, to open that course.\n"
                    + "- Inside the course you will see sections for weeks, assessments, announcements and resources.";
        }

        // 3. Assignment / due date (generic)
        if (q.contains("assignment") || q.contains("assessment") || q.contains("due") || q.contains("deadline")) {
            // ICT302 specific questions are handled separately below
            return "To check your assignment details and due dates in KOI Moodle:\n\n"
                    + "1. Log in at https://moodle.koi.edu.au/moodle/\n"
                    + "2. Go to 'My courses' and select the relevant unit.\n"
                    + "3. Look for the 'Assessment' or 'Assignments' section.\n"
                    + "4. Click on the specific assignment name to view the description, rubric and due date.\n\n"
                    + "In the future version of this chatbot, this answer will be generated using real data from "
                    + "the KOI Moodle REST API so that your upcoming assessments and due dates can be listed directly in the chat.";
        }

        // 4. Lecture notes / materials
        if (q.contains("lecture") || q.contains("slides") || q.contains("notes") || q.contains("materials")) {
            return "Lecture notes and slides are usually uploaded by your lecturer in your KOI Moodle unit:\n\n"
                    + "1. Log in to Moodle and open your unit.\n"
                    + "2. Scroll through the weekly sections, for example Week 1, Week 2 and so on.\n"
                    + "3. Look for files labelled 'Lecture Slides', 'Lecture Notes' or similar.\n\n"
                    + "If you cannot see the materials, they may not have been uploaded yet. "
                    + "You can check the Announcements section or email your lecturer for clarification.";
        }

        // 5. Grades
        if (q.contains("grade") || q.contains("marks") || q.contains("result")) {
            return "To view your grades in KOI Moodle:\n\n"
                    + "1. Log in at https://moodle.koi.edu.au/moodle/\n"
                    + "2. Open the unit you are interested in.\n"
                    + "3. Click on 'Grades' in the left-hand navigation menu.\n\n"
                    + "There you will see marks for individual assessments. "
                    + "Final official results are confirmed by KOI and appear on your official transcript and student portal.";
        }

        // 6. Support / help
        if (q.contains("help") || q.contains("support") || q.contains("contact")) {
            return "For support at KOI:\n\n"
                    + "- Academic questions: contact your lecturer or tutor using Moodle messages or the unit announcements.\n"
                    + "- Technical issues with Moodle: contact KOI IT support via the KOI website or student services.\n"
                    + "- General study support: check KOI academic skills resources or speak to student services.\n\n"
                    + "You can also ask me questions such as 'Where do I find my lecture slides?' "
                    + "or 'How do I see my assignment due dates in Moodle?'.";
        }

        // 7. Timetable / schedule
        if (q.contains("timetable") || q.contains("class time") || q.contains("schedule")) {
            return "Class times and timetables are usually provided in your unit outline and sometimes inside Moodle announcements.\n\n"
                    + "Please check:\n"
                    + "- Your unit outline, often posted in Week 1 resources on Moodle\n"
                    + "- Announcements from your lecturer\n"
                    + "- KOI official timetable information from the student portal or KOI website.\n\n"
                    + "In a future version, this chatbot could pull your timetable automatically from KOI systems.";
        }

        // 8. KOI 2025 calendar questions (trimester start, public holidays, Easter)
        String calendarAnswer = handleCalendarQuestions(q);
        if (calendarAnswer != null) {
            return calendarAnswer;
        }

        // 9. ICT302 assessment questions
        String ict302Answer = handleIct302AssessmentQuestions(q);
        if (ict302Answer != null) {
            return ict302Answer;
        }

        // 10. FAQ knowledge base matching (database-driven)
        String faqAnswer = searchFaqKnowledgeBase(q);
        if (faqAnswer != null) {
            return "Here is something from the KOI FAQ knowledge base:\n\n" + faqAnswer;
        }

        // 11. Default / fallback
        return FALLBACK_PREFIX + " \"" + original + "\".\n\n"
                + "I am a KOI Moodle prototype chatbot. At the moment I use simple rules and a small FAQ knowledge base, "
                + "but in the final system I will use an AI model together with real data from "
                + "https://moodle.koi.edu.au/moodle/ to answer questions about your specific units, assessments and grades.";
    }

    /**
     * KOI 2025 calendar logic using dates from the KOI 2025 Academic Calendar.
     */
    private String handleCalendarQuestions(String q) {
        // T125 start
        if (q.contains("t125") && (q.contains("start") || q.contains("commence") || q.contains("begin"))) {
            return "Trimester T125 teaching period at KOI commences on Monday 3 March 2025.";
        }

        // T225 start
        if (q.contains("t225") && (q.contains("start") || q.contains("commence") || q.contains("begin"))) {
            return "Trimester T225 teaching period at KOI commences on Monday 30 June 2025.";
        }

        // T325 start
        if (q.contains("t325") && (q.contains("start") || q.contains("commence") || q.contains("begin"))) {
            return "Trimester T325 teaching period at KOI commences on Monday 27 October 2025.";
        }

        // Labour Day 2025 in NSW
        if (q.contains("labour day") || q.contains("labor day")) {
            return "In New South Wales, Labour Day in 2025 is on Monday 6 October 2025.";
        }

        // King's Birthday 2025 in NSW
        if (q.contains("king") && q.contains("birthday")) {
            return "In New South Wales, the public holiday for the King's Birthday in 2025 is on Monday 9 June 2025.";
        }

        // Easter break 2025 (Good Friday to Easter Monday)
        if (q.contains("easter break") || (q.contains("easter") && q.contains("2025"))) {
            return "In 2025, the main Easter public holidays are:\n"
                    + "- Good Friday: 18 April 2025\n"
                    + "- Easter Saturday: 19 April 2025\n"
                    + "- Easter Sunday: 20 April 2025\n"
                    + "- Easter Monday: 21 April 2025.\n\n"
                    + "KOI teaching weeks around this period follow the KOI 2025 Academic Calendar.";
        }

        return null;
    }

    /**
     * ICT302 T325 assessment information based on the ICT302 unit outline.
     */
    private String handleIct302AssessmentQuestions(String q) {
        boolean mentionsIct302 = q.contains("ict302") || q.contains("ict 302");

        // General "what are the ICT302 assessments"
        if (mentionsIct302 && q.contains("assessment") && (q.contains("what") || q.contains("how many"))) {
            return "In ICT302 (Information Technology Project 2, T325) there are three main assessment tasks:\n\n"
                    + "1. Assessment 1: Weekly Progress Reports (Weeks 2 to 11) worth 20 percent.\n"
                    + "2. Assessment 2: Final Report (40 percent) and Group Activity Log (10 percent), due in Week 11.\n"
                    + "3. Assessment 3: Presentation (20 percent) and Demonstration (10 percent), scheduled in Week 12.";
        }

        // Assessment 1 details
        if (mentionsIct302 && q.contains("assessment 1")) {
            return "ICT302 Assessment 1 is Weekly Progress Reports. "
                    + "You submit short reports from Week 2 to Week 11. The total weight is 20 percent of the unit mark.";
        }

        // Assessment 2 details
        if (mentionsIct302 && q.contains("assessment 2")) {
            return "ICT302 Assessment 2 is the Final Report and Group Activity Log. "
                    + "The Final Report is worth 40 percent and the Group Activity Log is worth 10 percent. "
                    + "Both are due in Week 11.";
        }

        // Assessment 3 details
        if (mentionsIct302 && q.contains("assessment 3")) {
            return "ICT302 Assessment 3 is the Presentation and Demonstration. "
                    + "The Presentation is worth 20 percent and the Demonstration is worth 10 percent. "
                    + "They are scheduled in Week 12.";
        }

        return null;
    }

    /**
     * Very simple FAQ matcher.
     */
    private String searchFaqKnowledgeBase(String normalisedQuestion) {
        List<String> tokens = Arrays.stream(normalisedQuestion.split("\\s+"))
                .filter(t -> t.length() > 2)
                .toList();

        List<Faq> faqs = faqRepository.findAll();
        String bestAnswer = null;
        int bestScore = 0;

        for (Faq faq : faqs) {
            String faqQ = faq.getQuestion();
            if (faqQ == null) {
                continue;
            }

            String faqLower = faqQ.toLowerCase();
            int score = 0;
            for (String token : tokens) {
                if (faqLower.contains(token)) {
                    score++;
                }
            }

            if (score > bestScore) {
                bestScore = score;
                bestAnswer = faq.getAnswer();
            }
        }

        if (bestScore >= 2 && bestAnswer != null && !bestAnswer.isBlank()) {
            return bestAnswer;
        }

        return null;
    }

    /**
     * AI integration using Ollama (local mistral model).
     * This is only used if the rule-based system cannot answer.
     */
    private String generateAiReplyWithOllama(ChatRequest request) {
        try {
            String prompt =
                    "You are the KOI Moodle chatbot assistant for King's Own Institute in Sydney.\n"
                            + "Always answer like a helpful KOI student support assistant, using Australian academic context.\n"
                            + "Keep the answer short, clear and professional.\n\n"
                            + "Student ID or email: " + request.getUserId() + "\n\n"
                            + "Student question: \"" + request.getMessage() + "\"\n\n"
                            + "If you are not sure of exact dates, tell the student to check the KOI Moodle course page, "
                            + "the KOI 2025 Academic Calendar PDF or contact Student Services.";

            String jsonBody = "{"
                    + "\"model\":\"" + OLLAMA_MODEL + "\","
                    + "\"prompt\":" + escapeJson(prompt) + ","
                    + "\"stream\":false"
                    + "}";

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(OLLAMA_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                return "AI engine is offline (HTTP " + response.statusCode() + "). The system is using rule-based mode only.";
            }

            JsonNode root = objectMapper.readTree(response.body());
            String content = root.path("response").asText();

            if (content == null || content.isBlank()) {
                return "The AI engine returned an empty response. Please ask your question again in a slightly different way.";
            }

            return "AI Answer (Ollama)\n\n" + content.trim();

        } catch (Exception e) {
            e.printStackTrace();
            return "AI engine error: " + e.getMessage() + ". The system is using rule-based mode only.";
        }
    }

    /**
     * Simple JSON string escaper for building the request body.
     */
    private String escapeJson(String text) {
        if (text == null) {
            return "\"\"";
        }
        String escaped = text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
        return "\"" + escaped + "\"";
    }
}
