import { useState, useEffect, useCallback } from "react";
import { useAuth, getCookie } from "./AuthContext.jsx";

export default function SystemAdminDashboard({ onNavigate }) {
  const { authData, logout, authFetch } = useAuth();
  // View states: 'CHECKING' | 'AUTHORIZED' | 'UNAUTHORIZED' | 'UNAUTHENTICATED'
  const [viewState, setViewState] = useState("CHECKING");
  const [userRole, setUserRole] = useState(null);

  const handleNavigate = (path) => {
    if (onNavigate) {
      onNavigate(path);
    } else {
      window.history.pushState({}, "", path);
      window.dispatchEvent(new PopStateEvent("popstate"));
    }
  };

  const checkAccess = useCallback(async () => {
    setViewState("CHECKING");

    const initialToken = getCookie("access_token") || authData?.accessToken;
    const initialRefreshToken = getCookie("refresh_token") || authData?.refreshToken;

    // If no JWT/refresh token exists at all, user is unauthenticated
    if (!initialToken && !initialRefreshToken) {
      setViewState("UNAUTHENTICATED");
      return;
    }

    try {
      // Validate token: authFetch automatically hits POST /auth/v1/renew-jwt if expired!
      const response = await authFetch("http://localhost:22468/auth/v1/validate-token", {
        skipAuthRedirect: true,
      });

      if (response.ok) {
        // Token is valid (or successfully renewed) -> check role
        const role = getCookie("role") || authData?.role;
        setUserRole(role);

        if (role === "SYSTEM_ADMIN") {
          setViewState("AUTHORIZED");
        } else {
          setViewState("UNAUTHORIZED");
        }
      } else {
        // Token validation failed & renewal failed
        logout();
        setViewState("UNAUTHENTICATED");
      }
    } catch (err) {
      console.error("System admin access check error:", err);
      logout();
      setViewState("UNAUTHENTICATED");
    }
  }, [authFetch, authData, logout]);

  useEffect(() => {
    checkAccess();
  }, [checkAccess]);

  const handleLogout = () => {
    logout();
    handleNavigate("/system-login");
  };

  // State 1: Checking credentials / validating token
  if (viewState === "CHECKING") {
    return (
      <div className="page-container" style={{ textAlign: "center" }}>
        <div className="onboarding-card" style={{ maxWidth: "420px", display: "flex", flexDirection: "column", alignItems: "center", gap: "16px", padding: "40px" }}>
          <span className="spinner" style={{ width: "32px", height: "32px" }} />
          <p style={{ color: "var(--text-muted)", fontSize: "0.95rem" }}>
            Validating system administrator access...
          </p>
        </div>
      </div>
    );
  }

  // State 2: No role / JWT stored -> provide "Login Admin" & "Create System Admin" buttons
  if (viewState === "UNAUTHENTICATED") {
    return (
      <div className="page-container" style={{ textAlign: "center" }}>
        <div className="onboarding-card" style={{ maxWidth: "480px", textAlign: "center" }}>
          <div className="header-badge" style={{ marginBottom: "16px" }}>
            <span className="header-badge-dot"></span>
            System Administration
          </div>
          <h1 className="onboarding-title" style={{ marginBottom: "12px" }}>
            Admin Access Required
          </h1>
          <p className="onboarding-subtitle" style={{ marginBottom: "28px" }}>
            No active administrator credentials found. Please sign in with your admin account or generate a new system admin.
          </p>
          <div style={{ display: "flex", gap: "12px", justifyContent: "center", flexWrap: "wrap" }}>
            <button
              id="admin-login-btn"
              className="submit-button"
              onClick={() => handleNavigate("/system-login")}
              style={{ width: "auto", padding: "12px 24px" }}
            >
              Login Admin
            </button>
            <button
              id="create-admin-btn"
              className="submit-button"
              onClick={() => handleNavigate("/create-system-admin")}
              style={{
                width: "auto",
                padding: "12px 24px",
                background: "rgba(255, 255, 255, 0.08)",
                border: "1px solid rgba(255, 255, 255, 0.15)",
                boxShadow: "none",
              }}
            >
              Create System Admin
            </button>
          </div>
        </div>
      </div>
    );
  }

  // State 3: User authorized with valid JWT, but role is NOT SYSTEM_ADMIN
  if (viewState === "UNAUTHORIZED") {
    return (
      <div className="page-container" style={{ textAlign: "center" }}>
        <div className="onboarding-card" style={{ maxWidth: "480px", textAlign: "center" }}>
          <div className="header-badge" style={{ marginBottom: "16px", borderColor: "rgba(239, 68, 68, 0.4)", color: "#f87171" }}>
            <span className="header-badge-dot" style={{ backgroundColor: "#ef4444", boxShadow: "0 0 8px #ef4444" }}></span>
            Access Denied
          </div>
          <h1 className="onboarding-title" style={{ marginBottom: "12px" }}>
            User Not Authorized
          </h1>
          <div
            className="status-alert error"
            style={{
              marginBottom: "24px",
              textAlign: "left",
              flexDirection: "column",
              alignItems: "flex-start",
              gap: "6px",
            }}
          >
            <div style={{ display: "flex", alignItems: "center", gap: "8px", fontWeight: 600 }}>
              <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
              </svg>
              <span>Insufficient Privileges</span>
            </div>
            <div style={{ fontSize: "0.85rem", opacity: 0.9 }}>
              You are signed in with role:{" "}
              <strong style={{ color: "#ffffff" }}>{userRole || "UNKNOWN"}</strong>.
              Only <strong>SYSTEM_ADMIN</strong> accounts can access this console.
            </div>
          </div>
          <div style={{ display: "flex", gap: "12px", justifyContent: "center", flexWrap: "wrap" }}>
            <button
              onClick={handleLogout}
              className="submit-button"
              style={{ width: "auto", padding: "10px 20px" }}
            >
              Sign In as Admin
            </button>
            <button
              onClick={() => handleNavigate("/dashboard")}
              className="submit-button"
              style={{
                width: "auto",
                padding: "10px 20px",
                background: "rgba(255, 255, 255, 0.08)",
                border: "1px solid rgba(255, 255, 255, 0.15)",
                boxShadow: "none",
              }}
            >
              Back to Tenant Dashboard
            </button>
          </div>
        </div>
      </div>
    );
  }

  // State 4: AUTHORIZED as SYSTEM_ADMIN
  // Requirement: "on the dashboard, show only 'welcome admin' and a logout button."
  return (
    <div className="page-container" style={{ textAlign: "center" }}>
      <div
        className="onboarding-card"
        style={{
          maxWidth: "480px",
          textAlign: "center",
          display: "flex",
          flexDirection: "column",
          alignItems: "center",
          gap: "24px",
          padding: "48px 36px",
        }}
      >
        <h1
          id="admin-welcome-heading"
          style={{
            fontSize: "2.4rem",
            fontWeight: "800",
            letterSpacing: "-0.03em",
            background: "linear-gradient(135deg, #6366f1 0%, #a855f7 50%, #ec4899 100%)",
            WebkitBackgroundClip: "text",
            WebkitTextFillColor: "transparent",
            textTransform: "lowercase",
          }}
        >
          welcome admin
        </h1>

        <button
          id="admin-logout-btn"
          onClick={handleLogout}
          className="submit-button"
          style={{
            maxWidth: "200px",
            background: "rgba(255, 255, 255, 0.08)",
            border: "1px solid rgba(255, 255, 255, 0.15)",
            color: "#f87171",
            boxShadow: "none",
          }}
        >
          Logout
        </button>
      </div>
    </div>
  );
}
