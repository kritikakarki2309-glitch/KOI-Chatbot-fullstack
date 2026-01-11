import React, { useState, useEffect, useRef } from "react";
import { useNavigate } from "react-router-dom";
import Sidebar from "../components/Sidebar";
import ChatMessage from "../components/ChatMessage";

const INITIAL_MESSAGES = [
  { from: "bot", text: "👋 Hello! I'm KOI Chatbot. How can I assist you today?" },
  { from: "bot", text: "✅ Connected. Ask me a question!" },
];

const FAQ_QUESTIONS = [
  "What are my upcoming assignments?",
  "When is the next class due?",
  "What is the grade for my last assignment?",
];

const PROFILE_SECTION_TITLES = {
  preferences: "Preferences",
  editProfile: "Edit Profile",
  changePassword: "Change Password",
  linkedAccounts: "Linked Accounts",
  accessibility: "Accessibility Options",
};

function renderProfileDescription(sectionKey) {
  switch (sectionKey) {
    case "preferences":
      return "Update chatbot and notification preferences.";
    case "editProfile":
      return "View and edit your basic profile details.";
    case "changePassword":
      return "Change your KOI account password (redirect to reset portal).";
    case "linkedAccounts":
      return "Manage linked accounts such as Moodle and library.";
    case "accessibility":
      return "Adjust accessibility options such as font size and contrast.";
    default:
      return "";
  }
}

export default function Chatbot() {
  const [messages, setMessages] = useState(INITIAL_MESSAGES);
  const [input, setInput] = useState("");
  const [isLoading, setIsLoading] = useState(false);

  const [recentQuestions, setRecentQuestions] = useState([
    "What are my upcoming assignments?",
    "When is the next class due?",
  ]);

  const [rating, setRating] = useState(0);
  const [selectedProfileSection, setSelectedProfileSection] = useState(null);

  const chatEndRef = useRef(null);
  const navigate = useNavigate();

  // ✅ MUST be logged in to use chatbot
  useEffect(() => {
    const email = localStorage.getItem("koiUserEmail");
    if (!email) {
      navigate("/", { replace: true });
    }
  }, [navigate]);

  const userEmail = localStorage.getItem("koiUserEmail") || "demo-student-1";

  useEffect(() => {
    if (chatEndRef.current) {
      chatEndRef.current.scrollIntoView({ behavior: "smooth" });
    }
  }, [messages]);

  const callBackend = async (userMessage) => {
    try {
      const response = await fetch("http://localhost:8080/api/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          userId: userEmail,
          message: userMessage,
        }),
      });

      if (!response.ok) {
        const text = await response.text();
        throw new Error(`Backend error ${response.status}: ${text}`);
      }

      const data = await response.json();
      return data.reply || data.answer || data.message || "No reply from backend.";
    } catch (error) {
      console.error("Backend call failed:", error);
      return "⚠️ Cannot reach backend. Make sure Spring Boot is running on http://localhost:8080 and CORS is allowed.";
    }
  };

  const updateRecentQuestions = (question) => {
    const trimmed = question.trim();
    if (!trimmed) return;

    setRecentQuestions((prev) => {
      const withoutDup = prev.filter((q) => q !== trimmed);
      return [trimmed, ...withoutDup].slice(0, 5);
    });
  };

  const sendMessageToBackend = async (text) => {
    if (!text.trim() || isLoading) return;

    const trimmed = text.trim();
    updateRecentQuestions(trimmed);

    setMessages((prev) => [
      ...prev,
      { from: "user", text: trimmed },
      { from: "bot", text: "⏳ Let me check that for you..." },
    ]);

    setIsLoading(true);

    const reply = await callBackend(trimmed);

    setMessages((prev) => {
      const updated = [...prev];
      updated[updated.length - 1] = { from: "bot", text: reply };
      return updated;
    });

    setIsLoading(false);
  };

  const handleSend = async (e) => {
    e.preventDefault();
    if (!input.trim()) return;
    const current = input;
    setInput("");
    await sendMessageToBackend(current);
  };

  const handleQuickMessage = async (text) => {
    if (isLoading) return;
    await sendMessageToBackend(text);
  };

  const handleLogout = () => {
    localStorage.removeItem("koiUserEmail");
    navigate("/", { replace: true });
  };

  const handleRate = (value) => {
    setRating(value);
    alert(`⭐ Thanks for rating ${value} star${value > 1 ? "s" : ""}!`);
  };

  const renderStars = () => {
    const stars = [];
    for (let i = 1; i <= 5; i++) {
      stars.push(
        <span
          key={i}
          onClick={() => handleRate(i)}
          style={{ cursor: "pointer", fontSize: "18px" }}
        >
          {i <= rating ? "⭐" : "☆"}
        </span>
      );
    }
    return stars;
  };

  return (
    <div className="chatbot-container">
      <Sidebar onLogout={handleLogout} onProfileSelect={setSelectedProfileSection} />

      <div className="chat-section">
        <h2>KOI Chatbot</h2>

        <div className="chat-box">
          {messages.map((msg, index) => (
            <ChatMessage key={index} from={msg.from} text={msg.text} />
          ))}
          <div ref={chatEndRef} />
        </div>

        <form className="chat-input" onSubmit={handleSend}>
          <input
            type="text"
            placeholder={isLoading ? "Waiting for response..." : "Type your message..."}
            value={input}
            onChange={(e) => setInput(e.target.value)}
            disabled={isLoading}
          />
          <button type="submit" disabled={isLoading || !input.trim()}>
            {isLoading ? "Sending..." : "Send"}
          </button>
        </form>
      </div>

      <div className="right-panel">
        {selectedProfileSection && (
          <div className="panel-box">
            <h3>Profile – {PROFILE_SECTION_TITLES[selectedProfileSection]}</h3>
            <p>{renderProfileDescription(selectedProfileSection)}</p>
          </div>
        )}

        <div className="panel-box">
          <h3>Recent Chats</h3>
          {recentQuestions.map((q, idx) => (
            <p key={idx} onClick={() => handleQuickMessage(q)}>
              {q}
            </p>
          ))}
        </div>

        <div className="panel-box">
          <h3>FAQs</h3>
          {FAQ_QUESTIONS.map((q, idx) => (
            <p key={idx} onClick={() => handleQuickMessage(q)}>
              {q}
            </p>
          ))}
        </div>

        <div className="panel-box">
          <h3>Rate Us</h3>
          <div>{renderStars()}</div>
        </div>
      </div>
    </div>
  );
}
