import { useState } from "react";
import { useAuth } from "../../context/AuthContext.jsx";

export default function SystemLogin({ onNavigate }) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [status, setStatus] = useState("idle"); // 'idle' | 'loading' | 'failure'
  const [errorMessage, setErrorMessage] = useState("");
  const { saveAuth } = useAuth();

  const handleNavigate = (path) => {
    if (onNavigate) {
      onNavigate(path);
    } else {
      window.history.pushState({}, "", path);
      window.dispatchEvent(new PopStateEvent("popstate"));
    }
  };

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
          // Save all fields (access_token, refresh_token, user_email, role) into cookies
          saveAuth(data);
        } catch (parseErr) {
          console.error("Failed to parse JSON response:", parseErr);
        }

        // On success redirect to /system-admin-dashboard
        handleNavigate("/system-admin-dashboard");
      } else {
        const errText = await response.text().catch(() => "");
        setStatus("failure");
        setErrorMessage(
          errText || `Invalid admin credentials (HTTP ${response.status}). Please try again.`
        );
      }
    } catch (err) {
      console.error("System login request error:", err);
      setStatus("failure");
      setErrorMessage("Network error: Could not reach authentication server.");
    }
  }

  return (
    <div className="page-container">
      <div className="onboarding-card" style={{ maxWidth: "440px" }}>
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "8px" }}>
          <div className="header-badge">
            <span className="header-badge-dot"></span>
            System Admin
          </div>
          <button
            type="button"
            onClick={() => handleNavigate("/create-system-admin")}
            style={{
              background: "transparent",
              border: "none",
              color: "#818cf8",
              cursor: "pointer",
              fontSize: "0.85rem",
              padding: "4px 8px",
            }}
          >
            Create Admin →
          </button>
        </div>

        <h1 className="onboarding-title">Admin Sign In</h1>
        <p className="onboarding-subtitle">
          Enter your system administrator credentials to access the administration console.
        </p>

        <form onSubmit={handleLogin} id="system-login-form">
          <div style={{ display: "flex", flexDirection: "column", gap: "18px" }}>
            <div className="form-group">
              <label className="form-label" htmlFor="system-login-email">
                Admin Email
              </label>
              <input
                id="system-login-email"
                type="email"
                className="form-input"
                placeholder="admin@system.local"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                disabled={status === "loading"}
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="system-login-password">
                Password
              </label>
              <input
                id="system-login-password"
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
              id="system-login-submit-btn"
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
                <span>Sign In as Admin</span>
              )}
            </button>

            <button
              id="system-login-signin-tenant-btn"
              type="button"
              onClick={() => handleNavigate("/login")}
              className="submit-button"
              style={{
                background: "rgba(255, 255, 255, 0.08)",
                border: "1px solid rgba(255, 255, 255, 0.15)",
                boxShadow: "none",
              }}
            >
              sign in as tenant
            </button>

            {status === "failure" && (
              <div className="status-alert error" id="system-login-failure-msg">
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
