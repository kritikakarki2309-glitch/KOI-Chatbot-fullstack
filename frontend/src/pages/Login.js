import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import koiLogo from "../assets/koi-logo.png";

export default function Login() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const navigate = useNavigate();

  const handleLogin = (e) => {
    e.preventDefault();

    const trimmedEmail = email.trim().toLowerCase();

    if (!trimmedEmail.endsWith("@koi.edu.au")) {
      alert("Please use a valid KOI email (must end with @koi.edu.au).");
      return;
    }

    if (!password.trim()) {
      alert("Password cannot be empty.");
      return;
    }

    localStorage.setItem("koiUserEmail", trimmedEmail);
    navigate("/chatbot");
  };

  return (
    <div className="login-page">
      <div className="login-card">
        {/* KOI LOGO ONLY */}
        <img className="login-logo" src={koiLogo} alt="KOI Logo" />

        <form className="login-form" onSubmit={handleLogin}>
          <input
            className="login-input"
            type="email"
            placeholder="Enter your KOI Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />

          <input
            className="login-input"
            type="password"
            placeholder="Enter Password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />

          <button className="login-btn" type="submit">
            Login
          </button>
        </form>

        <button className="login-forgot" type="button">
          Forgot Password?
        </button>
      </div>
    </div>
  );
}
