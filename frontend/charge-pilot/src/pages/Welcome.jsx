import React from "react";

export default function Welcome({ onNavigate }) {
  const handleNavigate = (path) => {
    if (onNavigate) {
      onNavigate(path);
    } else {
      window.history.pushState({}, "", path);
      window.dispatchEvent(new PopStateEvent("popstate"));
    }
  };

  return (
    <div className="page-container" style={{ textAlign: "center" }}>
      <div className="onboarding-card" style={{ textAlign: "center", maxWidth: "560px" }}>
        <div className="header-badge" style={{ marginBottom: "16px" }}>
          <span className="header-badge-dot"></span>
          Multi-Tenant Platform
        </div>
        <h1 className="onboarding-title" style={{ marginBottom: "16px" }}>
          Multi-Tenant SaaS Portal
        </h1>
        <p className="onboarding-subtitle" style={{ marginBottom: "28px" }}>
          Welcome! Get started by setting up your organization or signing in.
        </p>
        <div style={{ display: "flex", gap: "12px", justifyContent: "center", flexWrap: "wrap" }}>
          <button
            id="welcome-company-onboarding-btn"
            className="submit-button"
            onClick={() => handleNavigate("/company-onboarding")}
            style={{ width: "auto", padding: "12px 24px" }}
          >
            Company Onboarding
          </button>
          <button
            id="welcome-signin-btn"
            className="submit-button"
            onClick={() => handleNavigate("/login")}
            style={{
              width: "auto",
              padding: "12px 24px",
              background: "rgba(255, 255, 255, 0.08)",
              border: "1px solid rgba(255, 255, 255, 0.15)",
              boxShadow: "none",
            }}
          >
            Sign In
          </button>
          <button
            id="welcome-system-admin-btn"
            className="submit-button"
            onClick={() => handleNavigate("/system-admin-dashboard")}
            style={{
              width: "auto",
              padding: "12px 24px",
              background: "rgba(99, 102, 241, 0.12)",
              border: "1px solid rgba(99, 102, 241, 0.35)",
              color: "#a5b4fc",
              boxShadow: "none",
            }}
          >
            login as system admin
          </button>
        </div>
      </div>
    </div>
  );
}
