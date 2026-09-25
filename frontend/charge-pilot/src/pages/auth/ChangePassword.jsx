import { useState } from "react";
import { useAuth } from "../../context/AuthContext.jsx";

export default function ChangePassword({ onNavigate }) {
  const [newPassword, setNewPassword] = useState("");
  const [status, setStatus] = useState("idle"); // 'idle' | 'loading' | 'success' | 'failure'
  const [httpStatus, setHttpStatus] = useState(null);
  const [message, setMessage] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const { authFetch } = useAuth();

  const handleNavigate = (path) => {
    if (onNavigate) {
      onNavigate(path);
    } else {
      window.history.pushState({}, "", path);
      window.dispatchEvent(new PopStateEvent("popstate"));
    }
  };

  async function handleSubmit(e) {
    e.preventDefault();
    if (!newPassword.trim()) {
      setStatus("failure");
      setMessage("Please enter a new password.");
      return;
    }

    setStatus("loading");
    setHttpStatus(null);
    setMessage("");

    try {
      const url = `http://localhost:22468/auth-users/change-password?new_password=${encodeURIComponent(
        newPassword
      )}`;

      const response = await authFetch(url, {
        method: "POST",
      });

      const statusCode = response.status;
      setHttpStatus(statusCode);

      let responseText = "";
      try {
        responseText = await response.text();
      } catch {
        responseText = "";
      }

      if (response.ok) {
        setStatus("success");
        setMessage(
          responseText || `Password successfully changed! (HTTP ${statusCode})`
        );
        setNewPassword("");
      } else {
        setStatus("failure");
        setMessage(
          `Request failed with HTTP status ${statusCode}${
            responseText ? `: ${responseText}` : ""
          }`
        );
      }
    } catch (err) {
      console.error("Change password error:", err);
      setStatus("failure");
      setHttpStatus(null);
      setMessage(err.message || "Network error: Failed to reach server.");
    }
  }

  return (
    <div className="page-container">
      <div className="onboarding-card" style={{ maxWidth: "460px" }}>
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "8px" }}>
          <div className="header-badge">
            <span className="header-badge-dot"></span>
            Security Settings
          </div>
          <button
            type="button"
            onClick={() => handleNavigate("/dashboard")}
            style={{
              background: "transparent",
              border: "none",
              color: "var(--text-muted)",
              cursor: "pointer",
              fontSize: "0.85rem",
              display: "flex",
              alignItems: "center",
              gap: "4px",
              padding: "4px 8px",
              borderRadius: "6px",
              transition: "var(--transition)",
            }}
            onMouseOver={(e) => (e.currentTarget.style.color = "var(--text-main)")}
            onMouseOut={(e) => (e.currentTarget.style.color = "var(--text-muted)")}
          >
            ← Back to Dashboard
          </button>
        </div>

        <h1 className="onboarding-title">Change Password</h1>
        <p className="onboarding-subtitle">
          Enter a new secure password for your account.
        </p>

        <form onSubmit={handleSubmit} id="change-password-form">
          <div className="form-group" style={{ marginBottom: "20px" }}>
            <label className="form-label" htmlFor="new-password">
              New Password
            </label>
            <div style={{ position: "relative", width: "100%" }}>
              <input
                id="new-password"
                name="new_password"
                type={showPassword ? "text" : "password"}
                className="form-input"
                placeholder="Enter new password"
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                required
                disabled={status === "loading"}
                style={{ paddingRight: "44px" }}
              />
              <button
                type="button"
                onClick={() => setShowPassword((prev) => !prev)}
                tabIndex={-1}
                style={{
                  position: "absolute",
                  right: "10px",
                  top: "50%",
                  transform: "translateY(-50%)",
                  background: "transparent",
                  border: "none",
                  color: "var(--text-muted)",
                  cursor: "pointer",
                  fontSize: "0.8rem",
                  padding: "4px",
                }}
                title={showPassword ? "Hide password" : "Show password"}
              >
                {showPassword ? "Hide" : "Show"}
              </button>
            </div>
          </div>

          <div className="action-row">
            <button
              id="change-password-submit-btn"
              type="submit"
              className="submit-button"
              disabled={status === "loading"}
            >
              {status === "loading" ? (
                <>
                  <span className="spinner" />
                  <span>Updating Password...</span>
                </>
              ) : (
                <span>Change Password</span>
              )}
            </button>

            {status === "success" && (
              <div className="status-alert success" id="change-password-success-msg">
                <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                </svg>
                <div style={{ display: "flex", flexDirection: "column", gap: "2px" }}>
                  <span style={{ fontWeight: 600 }}>
                    Success {httpStatus ? `(HTTP ${httpStatus})` : ""}
                  </span>
                  <span style={{ fontSize: "0.85rem", opacity: 0.9 }}>{message}</span>
                </div>
              </div>
            )}

            {status === "failure" && (
              <div className="status-alert error" id="change-password-error-msg">
                <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                </svg>
                <div style={{ display: "flex", flexDirection: "column", gap: "2px" }}>
                  <span style={{ fontWeight: 600 }}>
                    {httpStatus ? `HTTP Error ${httpStatus}` : "Operation Failed"}
                  </span>
                  <span style={{ fontSize: "0.85rem", opacity: 0.9 }}>{message}</span>
                </div>
              </div>
            )}
          </div>
        </form>
      </div>
    </div>
  );
}
