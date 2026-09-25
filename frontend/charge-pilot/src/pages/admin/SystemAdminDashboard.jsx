import { useState, useEffect, useCallback } from "react";
import { useAuth, getCookie } from "../../context/AuthContext.jsx";
import AuthUsers from "../../components/admin/AuthUsers.jsx";
import TenantMembers from "../../components/admin/TenantMembers.jsx";
import Plans from "../../components/admin/Plans.jsx";
import Customers from "../../components/admin/Customers.jsx";
import Invoices from "../../components/admin/Invoices.jsx";
import Payments from "../../components/admin/Payments.jsx";
import Tenants from "../../components/admin/Tenants.jsx";
import Subscriptions from "../../components/admin/Subscriptions.jsx";

const NAV_ITEMS = [
  { label: "Auth Users",      path: "auth-users",     icon: "👤" },
  { label: "Tenant Members",  path: "tenant-members", icon: "🏢" },
  { label: "Plans",           path: "plans",          icon: "📋" },
  { label: "Customers",       path: "customers",      icon: "🧑‍💼" },
  { label: "Invoices",        path: "invoices",       icon: "🧾" },
  { label: "Payments",        path: "payments",       icon: "💳" },
  { label: "Tenants",         path: "tenants",        icon: "🏗️" },
  { label: "Subscriptions",   path: "subscriptions",  icon: "🔄" },
];

export default function SystemAdminDashboard({ onNavigate }) {
  const { authData, logout, authFetch } = useAuth();
  // View states: 'CHECKING' | 'AUTHORIZED' | 'UNAUTHORIZED' | 'UNAUTHENTICATED'
  const [viewState, setViewState] = useState("CHECKING");
  const [userRole, setUserRole] = useState(null);
  const [currentPath, setCurrentPath] = useState(window.location.pathname);

  // Keep currentPath in sync with browser navigation
  useEffect(() => {
    const onPop = () => setCurrentPath(window.location.pathname);
    window.addEventListener("popstate", onPop);
    return () => window.removeEventListener("popstate", onPop);
  }, []);

  const handleNavigate = (path) => {
    if (onNavigate) {
      onNavigate(path);
    } else {
      window.history.pushState({}, "", path);
      window.dispatchEvent(new PopStateEvent("popstate"));
    }
    setCurrentPath(path);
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

  // ─── State 1: Checking credentials ───────────────────────────────────────────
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

  // ─── State 2: Unauthenticated ─────────────────────────────────────────────────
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

  // ─── State 3: Unauthorized role ───────────────────────────────────────────────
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

  // ─── State 4: AUTHORIZED as SYSTEM_ADMIN ─────────────────────────────────────
  const subPath = currentPath.replace("/system-admin-dashboard", "") || "/";
  const activeKey = subPath.replace("/", ""); // e.g. "auth-users"

  const renderSubPage = () => {
    switch (subPath) {
      case "/auth-users":      return <AuthUsers />;
      case "/tenant-members":  return <TenantMembers />;
      case "/plans":           return <Plans />;
      case "/customers":       return <Customers />;
      case "/invoices":        return <Invoices />;
      case "/payments":        return <Payments />;
      case "/tenants":         return <Tenants />;
      case "/subscriptions":   return <Subscriptions />;
      default:
        return (
          <div style={{ display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", height: "100%", gap: "20px" }}>
            <h1
              id="admin-welcome-heading"
              style={{
                fontSize: "2.6rem",
                fontWeight: "800",
                letterSpacing: "-0.03em",
                background: "linear-gradient(135deg, #6366f1 0%, #a855f7 50%, #ec4899 100%)",
                WebkitBackgroundClip: "text",
                WebkitTextFillColor: "transparent",
                textTransform: "lowercase",
              }}
            >
              welcome, admin
            </h1>
            <p style={{ color: "var(--text-muted)", fontSize: "1rem" }}>
              Select a section from the sidebar to get started.
            </p>
          </div>
        );
    }
  };

  return (
    <div style={{ display: "flex", height: "100vh", overflow: "hidden", background: "var(--bg-primary, #0f0f1a)" }}>
      {/* ── Sidebar ─────────────────────────────────────────────────────────── */}
      <aside style={{
        width: "260px",
        flexShrink: 0,
        background: "rgba(255,255,255,0.03)",
        borderRight: "1px solid rgba(255,255,255,0.08)",
        display: "flex",
        flexDirection: "column",
        padding: "0",
        overflowY: "auto",
      }}>
        {/* Brand header */}
        <div style={{
          padding: "28px 24px 20px",
          borderBottom: "1px solid rgba(255,255,255,0.06)",
        }}>
          <div style={{
            fontSize: "0.7rem",
            fontWeight: "700",
            letterSpacing: "0.12em",
            textTransform: "uppercase",
            color: "rgba(99,102,241,0.8)",
            marginBottom: "6px",
          }}>
            System Console
          </div>
          <div style={{
            fontSize: "1.1rem",
            fontWeight: "700",
            color: "#fff",
            letterSpacing: "-0.02em",
          }}>
            Admin Dashboard
          </div>
        </div>

        {/* Nav items */}
        <nav style={{ flex: 1, padding: "12px 12px" }}>
          <ul style={{ listStyle: "none", margin: 0, padding: 0, display: "flex", flexDirection: "column", gap: "2px" }}>
            {NAV_ITEMS.map((item) => {
              const isActive = activeKey === item.path;
              return (
                <li key={item.path}>
                  <button
                    id={`nav-${item.path}`}
                    onClick={() => handleNavigate(`/system-admin-dashboard/${item.path}`)}
                    style={{
                      width: "100%",
                      display: "flex",
                      alignItems: "center",
                      gap: "12px",
                      padding: "10px 14px",
                      borderRadius: "10px",
                      border: "none",
                      cursor: "pointer",
                      fontSize: "0.9rem",
                      fontWeight: isActive ? "600" : "400",
                      textAlign: "left",
                      transition: "all 0.18s ease",
                      background: isActive
                        ? "linear-gradient(135deg, rgba(99,102,241,0.25) 0%, rgba(168,85,247,0.18) 100%)"
                        : "transparent",
                      color: isActive ? "#c4b5fd" : "rgba(255,255,255,0.6)",
                      boxShadow: isActive ? "inset 0 0 0 1px rgba(99,102,241,0.35)" : "none",
                    }}
                    onMouseEnter={(e) => {
                      if (!isActive) {
                        e.currentTarget.style.background = "rgba(255,255,255,0.06)";
                        e.currentTarget.style.color = "rgba(255,255,255,0.9)";
                      }
                    }}
                    onMouseLeave={(e) => {
                      if (!isActive) {
                        e.currentTarget.style.background = "transparent";
                        e.currentTarget.style.color = "rgba(255,255,255,0.6)";
                      }
                    }}
                  >
                    <span style={{ fontSize: "1rem", lineHeight: 1 }}>{item.icon}</span>
                    {item.label}
                    {isActive && (
                      <span style={{
                        marginLeft: "auto",
                        width: "6px",
                        height: "6px",
                        borderRadius: "50%",
                        background: "#a855f7",
                        boxShadow: "0 0 8px #a855f7",
                        flexShrink: 0,
                      }} />
                    )}
                  </button>
                </li>
              );
            })}
          </ul>
        </nav>

        {/* Logout */}
        <div style={{ padding: "16px 12px 20px", borderTop: "1px solid rgba(255,255,255,0.06)" }}>
          <button
            id="admin-logout-btn"
            onClick={handleLogout}
            style={{
              width: "100%",
              display: "flex",
              alignItems: "center",
              gap: "10px",
              padding: "10px 14px",
              borderRadius: "10px",
              border: "1px solid rgba(248,113,113,0.2)",
              cursor: "pointer",
              fontSize: "0.88rem",
              fontWeight: "500",
              background: "rgba(239,68,68,0.08)",
              color: "#f87171",
              transition: "all 0.18s ease",
            }}
            onMouseEnter={(e) => {
              e.currentTarget.style.background = "rgba(239,68,68,0.16)";
              e.currentTarget.style.borderColor = "rgba(248,113,113,0.4)";
            }}
            onMouseLeave={(e) => {
              e.currentTarget.style.background = "rgba(239,68,68,0.08)";
              e.currentTarget.style.borderColor = "rgba(248,113,113,0.2)";
            }}
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
              <polyline points="16 17 21 12 16 7"/>
              <line x1="21" y1="12" x2="9" y2="12"/>
            </svg>
            Logout
          </button>
        </div>
      </aside>

      {/* ── Main content ─────────────────────────────────────────────────────── */}
      <main style={{
        flex: 1,
        overflowY: "auto",
        display: "flex",
        flexDirection: "column",
      }}>
        {renderSubPage()}
      </main>
    </div>
  );
}
