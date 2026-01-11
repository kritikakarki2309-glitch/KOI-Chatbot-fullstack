import React, { useState } from "react";

export default function Sidebar({ onLogout, onProfileSelect }) {
  const [activeTab, setActiveTab] = useState("about");
  const [showProfileOptions, setShowProfileOptions] = useState(true);

  // Default email or stored email
  const email = localStorage.getItem("koiUserEmail") || "john.doe@koi.edu.au";

  const handleProfileOption = (key) => {
    if (onProfileSelect) onProfileSelect(key);
  };

  return (
    <div className="sidebar">

      {/* KOI Logo */}
      <div className="logo-box">
        <img
          src={require("../assets/koi-logo.png")}
          alt="KOI Logo"
          className="koi-logo"
        />
      </div>

      {/* Profile Card */}
      <div className="profile-box">
        <div
          className="profile-header"
          onClick={() => setShowProfileOptions(!showProfileOptions)}
        >
          {/* FREE PROFILE PHOTO */}
          <img
            src="https://i.imgur.com/6VBx3io.png"
            alt="Profile"
          />

          {/* FIXED USER NAME */}
          <h3>John Doe</h3>

          <div className="role">Student</div>
          <div className="email">{email}</div>
        </div>

        {showProfileOptions && (
          <div id="profile-options-box">
            <ul>
              <li>
                <button onClick={() => handleProfileOption("preferences")}>
                  Preferences
                </button>
              </li>
              <li>
                <button onClick={() => handleProfileOption("editProfile")}>
                  Edit Profile
                </button>
              </li>
              <li>
                <button onClick={() => handleProfileOption("changePassword")}>
                  Change Password
                </button>
              </li>
              <li>
                <button onClick={() => handleProfileOption("linkedAccounts")}>
                  Linked Accounts
                </button>
              </li>
              <li>
                <button onClick={() => handleProfileOption("accessibility")}>
                  Accessibility Options
                </button>
              </li>
              <li>
                <button
                  className="danger"
                  onClick={() => {
                    localStorage.removeItem("koiUserEmail");
                    onLogout && onLogout();
                  }}
                >
                  Log out
                </button>
              </li>
            </ul>
          </div>
        )}
      </div>

      {/* Tabs */}
      <div className="sidebar-tabs">
        <button onClick={() => setActiveTab("about")}>About</button>
        <button onClick={() => setActiveTab("help")}>Help</button>
        <button onClick={() => setActiveTab("contact")}>Contact</button>
      </div>

      {/* Tab Content */}
      <div className="sidebar-content">

        {activeTab === "about" && (
          <div className="about-section">
            <h4>About KOI Chatbot</h4>
            <p>
              KOI Chatbot helps students access Moodle information, ICT302
              assessments, KOI 2025 calendar dates, and general study support.
            </p>
          </div>
        )}

        {activeTab === "help" && (
          <div className="help-section">
            <h4>How to Use</h4>
            <ul>
              <li>Ask about Moodle login and navigation.</li>
              <li>Check ICT302 assessments and deadlines.</li>
              <li>Request KOI trimester dates & holidays.</li>
              <li>Get help with lecture notes, grades, support contacts.</li>
            </ul>
          </div>
        )}

        {activeTab === "contact" && (
          <div className="contact-section">
            <h4>Contact KOI</h4>
            <p>Email: <strong>studentservices@koi.edu.au</strong></p>
            <p>IT Support: <strong>itsupport@koi.edu.au</strong></p>
            <p>Always check KOI website and Moodle for official updates.</p>
          </div>
        )}
      </div>
    </div>
  );
}
