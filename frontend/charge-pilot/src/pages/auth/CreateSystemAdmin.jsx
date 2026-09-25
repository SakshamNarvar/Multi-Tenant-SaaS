import { useState } from "react";

export default function CreateSystemAdmin({ onNavigate }) {
  const [email, setEmail] = useState("");
  const [secureKey, setSecureKey] = useState("");
  const [showSecureKey, setShowSecureKey] = useState(false);
  const [status, setStatus] = useState("idle"); // 'idle' | 'loading' | 'success' | 'failure'
  const [message, setMessage] = useState("");
  const [httpStatus, setHttpStatus] = useState(null);
  const [createdData, setCreatedData] = useState(null);

  const handleNavigate = (path) => {
    if (onNavigate) {
      onNavigate(path);
    } else {
      window.history.pushState({}, "", path);
      window.dispatchEvent(new PopStateEvent("popstate"));
    }
  };

  async function handleGenerate(e) {
    e.preventDefault();
    if (!email.trim() || !secureKey.trim()) {
      setStatus("failure");
      setMessage("Please fill in both Email and Secure Key.");
      return;
    }

    setStatus("loading");
    setMessage("");
    setHttpStatus(null);
    setCreatedData(null);

    try {
      const url = `http://localhost:22468/system-admin/create-platform-admin?email=${encodeURIComponent(
        email.trim()
      )}`;

      const response = await fetch(url, {
        method: "POST",
        headers: {
          "X-Secure-Key": secureKey.trim(),
        },
      });

      const statusCode = response.status;
      setHttpStatus(statusCode);

      let responseData = null;
      let text = "";
      const contentType = response.headers.get("content-type") || "";

      if (contentType.includes("application/json")) {
        try {
          responseData = await response.json();
        } catch {
          responseData = null;
        }
      } else {
        text = await response.text().catch(() => "");
      }

      if (response.ok) {
        setStatus("success");
        setCreatedData(responseData);
        setMessage(
          text ||
            (responseData?.email
              ? `System administrator account created for ${responseData.email}`
              : "System administrator generated successfully!")
        );
      } else {
        setStatus("failure");
        const errMsg =
          responseData?.message ||
          text ||
          `Failed with HTTP status ${statusCode}`;
        setMessage(errMsg);
      }
    } catch (err) {
      console.error("Create system admin error:", err);
      setStatus("failure");
      setMessage(err.message || "Network error: Failed to connect to server.");
    }
  }

  return (
    <div className="page-container">
      <div className="onboarding-card" style={{ maxWidth: "480px" }}>
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "8px" }}>
          <div className="header-badge">
            <span className="header-badge-dot"></span>
            Bootstrap Admin
          </div>
          <button
            type="button"
            onClick={() => handleNavigate("/system-login")}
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
            ← Back to Admin Login
          </button>
        </div>

        <h1 className="onboarding-title">Create System Admin</h1>
        <p className="onboarding-subtitle">
          Generate a new platform administrator account using your system secure key.
        </p>

        <form onSubmit={handleGenerate} id="create-system-admin-form">
          <div style={{ display: "flex", flexDirection: "column", gap: "18px" }}>
            <div className="form-group">
              <label className="form-label" htmlFor="admin-email">
                Email
              </label>
              <input
                id="admin-email"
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
              <label className="form-label" htmlFor="admin-secure-key">
                Secure Key
              </label>
              <div style={{ position: "relative", width: "100%" }}>
                <input
                  id="admin-secure-key"
                  type={showSecureKey ? "text" : "password"}
                  className="form-input"
                  placeholder="Enter system secure key"
                  value={secureKey}
                  onChange={(e) => setSecureKey(e.target.value)}
                  required
                  disabled={status === "loading"}
                  style={{ paddingRight: "44px" }}
                />
                <button
                  type="button"
                  onClick={() => setShowSecureKey((prev) => !prev)}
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
                  title={showSecureKey ? "Hide key" : "Show key"}
                >
                  {showSecureKey ? "Hide" : "Show"}
                </button>
              </div>
            </div>
          </div>

          <div className="action-row" style={{ marginTop: "24px" }}>
            <button
              id="generate-admin-btn"
              type="submit"
              className="submit-button"
              disabled={status === "loading"}
            >
              {status === "loading" ? (
                <>
                  <span className="spinner" />
                  <span>Generating Admin...</span>
                </>
              ) : (
                <span>Generate</span>
              )}
            </button>

            {status === "success" && (
              <div className="status-alert success" id="create-admin-success-msg" style={{ flexDirection: "column", alignItems: "flex-start" }}>
                <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
                  <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                  </svg>
                  <span style={{ fontWeight: 600 }}>
                    Success {httpStatus ? `(HTTP ${httpStatus})` : ""}
                  </span>
                </div>
                <div style={{ fontSize: "0.875rem", marginTop: "4px" }}>{message}</div>
                {createdData && (
                  <div
                    style={{
                      marginTop: "8px",
                      background: "rgba(0, 0, 0, 0.25)",
                      padding: "8px 12px",
                      borderRadius: "6px",
                      fontFamily: "monospace",
                      fontSize: "0.8rem",
                      width: "100%",
                      wordBreak: "break-all",
                    }}
                  >
                    <div><strong>Email:</strong> {createdData.email}</div>
                    {createdData.role && <div><strong>Role:</strong> {createdData.role}</div>}
                    {createdData.id && <div><strong>ID:</strong> {createdData.id}</div>}
                  </div>
                )}
                <button
                  type="button"
                  onClick={() => handleNavigate("/system-login")}
                  className="btn-primary-sm"
                  style={{ marginTop: "10px", width: "100%", justifyContent: "center" }}
                >
                  Proceed to System Login →
                </button>
              </div>
            )}

            {status === "failure" && (
              <div className="status-alert error" id="create-admin-failure-msg">
                <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                </svg>
                <div style={{ display: "flex", flexDirection: "column", gap: "2px" }}>
                  <span style={{ fontWeight: 600 }}>
                    {httpStatus ? `HTTP Error ${httpStatus}` : "Generation Failed"}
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
