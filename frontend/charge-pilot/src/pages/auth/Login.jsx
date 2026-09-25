import { useState } from "react";
import { useAuth } from "../../context/AuthContext.jsx";

export default function Login({ onNavigate }) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [status, setStatus] = useState("idle"); // 'idle' | 'loading' | 'failure'
  const [errorMessage, setErrorMessage] = useState("");
  const { saveAuth } = useAuth();

  async function handleLogin(e) {
    e.preventDefault();
    setStatus("loading");
    setErrorMessage("");

    try {
      const response = await fetch("http://localhost:22468/auth/v1/login", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ email, password }),
      });

      if (response.ok) {
        try {
          const data = await response.json();
          // Save all 4 fields (access_token, refresh_token, user_email, role) into cookies
          saveAuth(data);
        } catch (parseErr) {
          console.error("Failed to parse JSON response:", parseErr);
        }

        if (onNavigate) {
          onNavigate("/dashboard");
        } else {
          window.history.pushState({}, "", "/dashboard");
          window.dispatchEvent(new PopStateEvent("popstate"));
        }
      } else {
        setStatus("failure");
        setErrorMessage("Invalid credentials or login failed. Please try again.");
      }
    } catch (err) {
      console.error("Login request error:", err);
      setStatus("failure");
      setErrorMessage("Network error: Could not reach login server.");
    }
  }

  return (
    <div className="page-container">
      <div className="onboarding-card" style={{ maxWidth: "440px" }}>
        <div className="header-badge">
          <span className="header-badge-dot"></span>
          Tenant Portal
        </div>
        <h1 className="onboarding-title">Sign In</h1>
        <p className="onboarding-subtitle">
          Enter your organization credentials to access your dashboard.
        </p>

        <form onSubmit={handleLogin} id="login-form">
          <div style={{ display: "flex", flexDirection: "column", gap: "18px" }}>
            <div className="form-group">
              <label className="form-label" htmlFor="login-email">
                Email Address
              </label>
              <input
                id="login-email"
                type="email"
                className="form-input"
                placeholder="name@company.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                disabled={status === "loading"}
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="login-password">
                Password
              </label>
              <input
                id="login-password"
                type="password"
                className="form-input"
                placeholder="••••••••••••"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                disabled={status === "loading"}
              />
            </div>
          </div>

          <div className="action-row" style={{ marginTop: "24px" }}>
            <button
              id="login-submit-btn"
              type="submit"
              className="submit-button"
              disabled={status === "loading"}
            >
              {status === "loading" ? (
                <>
                  <span className="spinner" />
                  <span>Signing in...</span>
                </>
              ) : (
                <span>Sign In</span>
              )}
            </button>

            {status === "failure" && (
              <div className="status-alert error" id="login-failure-msg">
                <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                </svg>
                <span>{errorMessage || "Invalid credentials. Please try again."}</span>
              </div>
            )}
          </div>
        </form>
      </div>
    </div>
  );
}
