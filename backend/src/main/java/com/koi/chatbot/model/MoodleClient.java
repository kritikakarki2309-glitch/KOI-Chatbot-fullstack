package com.koi.chatbot.model;

import org.springframework.stereotype.Component;

/**
 * Dummy MoodleClient to satisfy ChatService dependencies.
 * This does NOT connect to real Moodle – it just returns placeholder data.
 */
@Component
public class MoodleClient {

    /**
     * Example method if ChatService asks Moodle for user courses.
     */
    public String getUserCourses(String userId) {
        return "Moodle integration not implemented yet for user: " + userId;
    }

    /**
     * Generic method for any Moodle-related query that ChatService might call.
     */
    public String fetchData(String query) {
        return "Moodle data placeholder for query: " + query;
    }

    /**
     * 🔴 This is the method the compiler is complaining about:
     * getAssignmentsSummary(int, String)
     *
     * It matches the call in ChatService:
     * moodleClient.getAssignmentsSummary(int, String)
     */
    public String getAssignmentsSummary(int courseId, String userId) {
        return "Moodle assignments summary not implemented yet for course "
                + courseId + " and user " + userId + ".";
    }

    // 💡 If you get new errors like:
    // "cannot find symbol method someOtherMethod(...)"
    // just add more dummy methods here with the exact same name and parameters.
}
