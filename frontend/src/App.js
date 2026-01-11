import React from "react";
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import Login from "./pages/Login";
import Chatbot from "./components/Chatbot";

/* ✅ Protect chatbot page: must have koiUserEmail in localStorage */
function ProtectedRoute({ children }) {
  const email = localStorage.getItem("koiUserEmail");
  if (!email) {
    return <Navigate to="/" replace />;
  }
  return children;
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* ✅ Default route shows Login */}
        <Route path="/" element={<Login />} />

        {/* ✅ Chatbot route (protected) */}
        <Route
          path="/chatbot"
          element={
            <ProtectedRoute>
              <Chatbot />
            </ProtectedRoute>
          }
        />

        {/* ✅ Any unknown route goes back to Login */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
