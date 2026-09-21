import { useState } from "react";
import { useAuth, getCookie } from "./AuthContext.jsx";

export default function Dashboard({ onNavigate }) {
  const { token, authData, logout, renewJwt, authFetch } = useAuth();
  const [validationState, setValidationState] = useState({
    loading: false,
    status: null, // e.g. 200, 401, etc.
    message: null,
    ok: null,
    wasRenewed: false,
    actionType: null, // 'validate' | 'renew'
  });

  async function handleValidateJwt() {
    const tokenBefore = getCookie("access_token");

    setValidationState({
      loading: true,
      status: null,
      message: null,
      ok: null,
      wasRenewed: false,
      actionType: "validate",
    });

    try {
      // authFetch automatically checks for 401 / X-Token-Expired,
      // hits POST /auth/v1/renew-jwt with { "refresh_token": "" },
      // updates cookies, and retries validate-token seamlessly!
      const response = await authFetch("http://localhost:22468/auth/v1/validate-token");
      const statusCode = response.status;
      const text = await response.text();

      const tokenAfter = getCookie("access_token");
      const autoRenewed = Boolean(tokenBefore && tokenAfter && tokenBefore !== tokenAfter);

      setValidationState({
        loading: false,
        status: statusCode,
        message: text,
        ok: response.ok,
        wasRenewed: autoRenewed,
        actionType: "validate",
      });
    } catch (err) {
      console.error("Token validation error:", err);
      setValidationState({
        loading: false,
        status: "Network Error",
        message: err.message || "Failed to reach backend server",
        ok: false,
        wasRenewed: false,
        actionType: "validate",
      });
    }
  }

  async function handleManualRenew() {
    setValidationState({
      loading: true,
      status: null,
      message: null,
      ok: null,
      wasRenewed: false,
      actionType: "renew",
    });

    try {
      const newToken = await renewJwt();
      if (newToken) {
        setValidationState({
          loading: false,
          status: 200,
          message: "Token successfully renewed via POST /auth/v1/renew-jwt! New access token stored in cookies.",
          ok: true,
          wasRenewed: true,
          actionType: "renew",
        });
      } else {
        setValidationState({
          loading: false,
          status: 401,
          message: "Failed to renew token. Refresh token might be expired or invalid.",
          ok: false,
          wasRenewed: false,
          actionType: "renew",
        });
      }
    } catch (err) {
      setValidationState({
        loading: false,
        status: "Error",
        message: err.message || "Unexpected renewal failure",
        ok: false,
        wasRenewed: false,
        actionType: "renew",
      });
    }
  }

  return (
    <div
      style={{
        minHeight: "100vh",
        display: "flex",
        flexDirection: "column",
        justifyContent: "center",
        alignItems: "center",
        padding: "20px",
        textAlign: "center",
      }}
    >
      <div
        className="onboarding-card"
        style={{
          maxWidth: "560px",
          display: "flex",
          flexDirection: "column",
          alignItems: "center",
          textAlign: "center",
          padding: "40px 32px",
        }}
      >
        <h1
          style={{
            fontSize: "2.6rem",
            fontWeight: "800",
            letterSpacing: "-0.03em",
            background: "linear-gradient(135deg, #6366f1 0%, #a855f7 50%, #ec4899 100%)",
            WebkitBackgroundClip: "text",
            WebkitTextFillColor: "transparent",
            marginBottom: "12px",
          }}
        >
          WELCOME USER
        </h1>

        {authData?.userEmail && (
          <p
            style={{
              color: "var(--text-muted)",
              fontSize: "0.95rem",
              marginBottom: "24px",
            }}
          >
            Signed in as:{" "}
            <span style={{ color: "var(--text-main)", fontWeight: 600 }}>
              {authData.userEmail}
            </span>
            {authData.role ? ` (${authData.role})` : ""}
          </p>
        )}

        <div
          style={{
            display: "flex",
            gap: "10px",
            justifyContent: "center",
            flexWrap: "wrap",
            width: "100%",
            marginBottom: validationState.status ? "20px" : "12px",
          }}
        >
          <button
            id="validate-jwt-btn"
            onClick={handleValidateJwt}
            disabled={validationState.loading}
            className="submit-button"
            style={{
              width: "auto",
              padding: "10px 20px",
              background: "linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%)",
            }}
          >
            {validationState.loading && validationState.actionType === "validate" ? (
              <>
                <span className="spinner" />
                <span>Validating...</span>
              </>
            ) : (
              <span>validate jwt</span>
            )}
          </button>

          <button
            id="renew-jwt-btn"
            onClick={handleManualRenew}
            disabled={validationState.loading}
            style={{
              background: "rgba(99, 102, 241, 0.15)",
              border: "1px solid rgba(99, 102, 241, 0.35)",
              color: "#c7d2fe",
              borderRadius: "8px",
              padding: "10px 18px",
              cursor: "pointer",
              fontSize: "0.9rem",
              fontWeight: 600,
              transition: "all 0.2s ease",
            }}
          >
            {validationState.loading && validationState.actionType === "renew" ? (
              <span>Renewing...</span>
            ) : (
              <span>renew jwt</span>
            )}
          </button>

          <button
            onClick={() => {
              logout();
              if (onNavigate) {
                onNavigate("/login");
              } else {
                window.history.pushState({}, "", "/login");
                window.dispatchEvent(new PopStateEvent("popstate"));
              }
            }}
            style={{
              background: "rgba(255, 255, 255, 0.08)",
              border: "1px solid rgba(255, 255, 255, 0.15)",
              color: "#cbd5e1",
              borderRadius: "8px",
              padding: "10px 18px",
              cursor: "pointer",
              fontSize: "0.9rem",
              fontWeight: 500,
              transition: "all 0.2s ease",
            }}
          >
            Sign Out
          </button>
        </div>

        {/* Validation Result Box */}
        {validationState.status !== null && (
          <div
            className={`status-alert ${validationState.ok ? "success" : "error"}`}
            style={{
              width: "100%",
              flexDirection: "column",
              alignItems: "flex-start",
              textAlign: "left",
              gap: "8px",
              marginTop: "8px",
            }}
          >
            <div
              style={{
                display: "flex",
                alignItems: "center",
                justifyContent: "space-between",
                width: "100%",
              }}
            >
              <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
                <span style={{ fontWeight: 700, fontSize: "0.85rem", textTransform: "uppercase", letterSpacing: "0.05em" }}>
                  Status: {validationState.status}
                </span>
                {validationState.wasRenewed && (
                  <span
                    style={{
                      fontSize: "0.75rem",
                      background: "rgba(99, 102, 241, 0.3)",
                      color: "#c7d2fe",
                      padding: "2px 8px",
                      borderRadius: "6px",
                      fontWeight: 600,
                    }}
                  >
                    ⚡ JWT Renewed
                  </span>
                )}
              </div>
              <span
                style={{
                  fontSize: "0.75rem",
                  padding: "2px 8px",
                  borderRadius: "9999px",
                  background: validationState.ok ? "rgba(16, 185, 129, 0.2)" : "rgba(239, 68, 68, 0.2)",
                  fontWeight: 600,
                }}
              >
                {validationState.ok ? "SUCCESS" : "FAILED"}
              </span>
            </div>
            <div
              style={{
                color: "var(--text-main)",
                fontSize: "0.9rem",
                wordBreak: "break-word",
                fontFamily: "monospace",
                background: "rgba(0, 0, 0, 0.25)",
                padding: "8px 12px",
                borderRadius: "6px",
                width: "100%",
                boxSizing: "border-box",
              }}
            >
              {validationState.message || "(empty response message)"}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
