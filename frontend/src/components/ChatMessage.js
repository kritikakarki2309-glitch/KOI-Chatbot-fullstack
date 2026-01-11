import React from "react";

export default function ChatMessage({ from, text }) {
  const isUser = from === "user";

  return (
    <div className={`chat-message ${isUser ? "from-user" : "from-bot"}`}>
      <div className="chat-bubble">
        {text}
      </div>
    </div>
  );
}
