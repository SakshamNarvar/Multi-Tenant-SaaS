import { useState, useEffect, useCallback } from "react";
import { useAuth, getCookie } from "../../context/AuthContext.jsx";
import TenantMemberTable from "../../components/tenant/TenantMemberTable.jsx";
import PlanTable from "../../components/tenant/PlanTable.jsx";
import { Customers, Invoices, Subscriptions } from "../../components/tenant/BillingSections.jsx";

const NAV_ITEMS = [
  { label: "Auth Users",     path: "auth-users",     url: "/auth-users",     icon: "👤", desc: "Manage authenticated users in your organization." },
  { label: "Customers",      path: "customers",      url: "/customers",      icon: "🧑‍💼", desc: "Manage customer profiles and client accounts." },
  { label: "Invoices",       path: "invoices",       url: "/invoices",       icon: "🧾", desc: "View and manage billing invoices." },
  { label: "Tenant Members", path: "tenant-member",  url: "/tenant-member",  icon: "🏢", desc: "Team members and organizational permissions." },
  { label: "Plans",          path: "plans",          url: "/plans",          icon: "📋", desc: "Subscription tiers and available plans." },
  { label: "Subscriptions",  path: "subscriptions",  url: "/subscriptions",  icon: "🔄", desc: "Active tenant subscriptions and billing cycles." },
];

export default function Dashboard({ onNavigate }) {
  const { authData, logout, renewJwt } = useAuth();
  const [isVerifying, setIsVerifying] = useState(true);
  const [currentPath, setCurrentPath] = useState(window.location.pathname);

  // Sync currentPath on browser back/forward
  useEffect(() => {
    const handlePopState = () => {
      setCurrentPath(window.location.pathname);
    };
    window.addEventListener("popstate", handlePopState);
    return () => window.removeEventListener("popstate", handlePopState);
  }, []);

  const handleNavigate = useCallback(
    (path) => {
      if (onNavigate) {
        onNavigate(path);
      } else {
        window.history.pushState({}, "", path);
        window.dispatchEvent(new PopStateEvent("popstate"));
      }
      setCurrentPath(path);
    },
    [onNavigate]
  );

  // Auth guard: Check JWT from cookie on page load
  useEffect(() => {
    let isMounted = true;

    async function checkAuth() {
      const jwt = getCookie("access_token");

      if (!jwt) {
        logout();
        handleNavigate("/login");
        return;
      }

      let isValid = false;
      try {
        const valRes = await fetch("http://localhost:22468/auth/v1/validate-token", {
          method: "GET",
          headers: {
            Authorization: `Bearer ${jwt}`,
          },
        });

        if (valRes.ok) {
          isValid = true;
        }
      } catch (err) {
        console.warn("Validate-token call failed:", err);
        isValid = false;
      }

      if (isValid) {
        if (isMounted) {
          setIsVerifying(false);
        }
        return;
      }

      // If token is invalid, attempt renewal
      try {
        const refreshedToken = await renewJwt();
        if (refreshedToken) {
          if (isMounted) {
            setIsVerifying(false);
          }
          return;
        }
      } catch (err) {
        console.warn("Renew-jwt call failed:", err);
      }

      // Renewal failed -> redirect to login
      logout();
      handleNavigate("/login");
    }

    checkAuth();

    return () => {
      isMounted = false;
    };
  }, [logout, renewJwt, handleNavigate]);

  const handleLogout = () => {
    logout();
    handleNavigate("/login");
  };

  // Determine active section from URL path
  const getActiveKey = (path) => {
    if (path.includes("auth-users")) return "auth-users";
    if (path.includes("customers")) return "customers";
    if (path.includes("invoices")) return "invoices";
    if (path.includes("tenant-member")) return "tenant-member";
    if (path.includes("plans")) return "plans";
    if (path.includes("subscriptions")) return "subscriptions";
    return "";
  };

  const activeKey = getActiveKey(currentPath);
  const activeItem = NAV_ITEMS.find((item) => item.path === activeKey);

  // Loading / Verifying state
  if (isVerifying) {
    return (
      <div className="page-container" style={{ textAlign: "center" }}>
        <div
          className="onboarding-card"
          style={{
            maxWidth: "420px",
            display: "flex",
            flexDirection: "column",
            alignItems: "center",
            gap: "16px",
            padding: "40px",
          }}
        >
          <span className="spinner" style={{ width: "32px", height: "32px" }} />
          <p style={{ color: "var(--text-muted)", fontSize: "0.95rem" }}>
            Verifying session...
          </p>
        </div>
      </div>
    );
  }

  // Render subpage content: empty with welcome message
  const renderContent = () => {
    if (!activeItem) {
      // Default welcome page for /dashboard
      return (
        <div
          style={{
            display: "flex",
            flexDirection: "column",
            alignItems: "center",
            justifyContent: "center",
            height: "100%",
            gap: "20px",
            textAlign: "center",
            padding: "40px",
          }}
        >
          <div className="header-badge" style={{ marginBottom: 0 }}>
            <span className="header-badge-dot"></span>
            Tenant Portal
          </div>
          <h1
            id="tenant-welcome-heading"
            style={{
              fontSize: "2.8rem",
              fontWeight: "800",
              letterSpacing: "-0.03em",
              background: "linear-gradient(135deg, #6366f1 0%, #a855f7 50%, #ec4899 100%)",
              WebkitBackgroundClip: "text",
              WebkitTextFillColor: "transparent",
              textTransform: "lowercase",
              margin: 0,
            }}
          >
            welcome, tenant
          </h1>
          <p style={{ color: "var(--text-muted)", fontSize: "1.05rem", maxWidth: "480px", margin: 0 }}>
            Select a section from the sidebar to get started.
          </p>
          <div style={{ display: "flex", gap: "12px", marginTop: "12px", flexWrap: "wrap", justifyContent: "center" }}>
            <button
              id="dashboard-tenant-profile-btn"
              onClick={() => handleNavigate("/tenant-profile")}
              className="btn-primary-sm"
              style={{ padding: "10px 22px", fontSize: "0.9rem" }}
            >
              <span>View Tenant Profile</span>
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                <path d="M5 12h14M12 5l7 7-7 7" />
              </svg>
            </button>
          </div>
        </div>
      );
    }

    // Tenant Member page: render real table fetching from /tenant-member/v1/all
    if (activeKey === "tenant-member") {
      return <TenantMemberTable />;
    }

    // Plans page: render real table fetching from /plan/v1
    if (activeKey === "plans") {
      return <PlanTable />;
    }

    if (activeKey === "customers") return <Customers />;
    if (activeKey === "subscriptions") return <Subscriptions onInvoices={() => handleNavigate("/invoices")} />;
    if (activeKey === "invoices") return <Invoices />;

    // Subpage: Welcome message with empty state
    return (
      <div style={{ padding: "36px 40px", minHeight: "100%", display: "flex", flexDirection: "column" }}>
        {/* Header */}
        <div style={{ marginBottom: "28px" }}>
          <div style={{ display: "flex", alignItems: "center", gap: "12px", marginBottom: "6px" }}>
            <span style={{ fontSize: "1.8rem" }}>{activeItem.icon}</span>
            <h1
              style={{
                fontSize: "1.75rem",
                fontWeight: "800",
                letterSpacing: "-0.03em",
                background: "linear-gradient(135deg, #6366f1 0%, #a855f7 60%, #ec4899 100%)",
                WebkitBackgroundClip: "text",
                WebkitTextFillColor: "transparent",
                margin: 0,
              }}
            >
              {activeItem.label}
            </h1>
          </div>
          <p style={{ color: "rgba(255,255,255,0.4)", margin: 0, fontSize: "0.9rem" }}>
            {activeItem.desc}
          </p>
        </div>

        {/* Empty Page Container with Welcome Message */}
        <div
          className="onboarding-card"
          style={{
            maxWidth: "580px",
            textAlign: "center",
            display: "flex",
            flexDirection: "column",
            alignItems: "center",
            gap: "16px",
            padding: "48px 36px",
            margin: "40px auto 0",
          }}
        >
          <div
            style={{
              width: "60px",
              height: "60px",
              borderRadius: "16px",
              background: "rgba(99, 102, 241, 0.12)",
              border: "1px solid rgba(99, 102, 241, 0.3)",
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              fontSize: "1.8rem",
            }}
          >
            {activeItem.icon}
          </div>
          <h2 style={{ fontSize: "1.4rem", fontWeight: "700", color: "var(--text-main)", margin: 0 }}>
            Welcome to {activeItem.label}
          </h2>
          <p style={{ color: "var(--text-muted)", fontSize: "0.95rem", margin: 0, maxWidth: "420px", lineHeight: 1.6 }}>
            Welcome to the {activeItem.label} dashboard. This page is currently empty.
          </p>
        </div>
      </div>
    );
  };

  return (
    <div style={{ display: "flex", height: "100vh", overflow: "hidden", background: "var(--bg-primary, #0f0f1a)" }}>
      {/* ── Left Sidebar ──────────────────────────────────────────────────────── */}
      <aside
        style={{
          width: "260px",
          flexShrink: 0,
          background: "rgba(255,255,255,0.03)",
          borderRight: "1px solid rgba(255,255,255,0.08)",
          display: "flex",
          flexDirection: "column",
          padding: "0",
          overflowY: "auto",
        }}
      >
        {/* Brand header */}
        <div
          style={{
            padding: "28px 24px 20px",
            borderBottom: "1px solid rgba(255,255,255,0.06)",
            cursor: "pointer",
          }}
          onClick={() => handleNavigate("/dashboard")}
        >
          <div
            style={{
              fontSize: "0.7rem",
              fontWeight: "700",
              letterSpacing: "0.12em",
              textTransform: "uppercase",
              color: "rgba(99,102,241,0.8)",
              marginBottom: "6px",
            }}
          >
            Tenant Console
          </div>
          <div
            style={{
              fontSize: "1.1rem",
              fontWeight: "700",
              color: "#fff",
              letterSpacing: "-0.02em",
            }}
          >
            Dashboard
          </div>
        </div>

        {/* Navigation items */}
        <nav style={{ flex: 1, padding: "12px 12px" }}>
          <ul style={{ listStyle: "none", margin: 0, padding: 0, display: "flex", flexDirection: "column", gap: "2px" }}>
            {NAV_ITEMS.map((item) => {
              const isActive = activeKey === item.path;
              return (
                <li key={item.path}>
                  <button
                    id={`nav-${item.path}`}
                    onClick={() => handleNavigate(item.url)}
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
                      <span
                        style={{
                          marginLeft: "auto",
                          width: "6px",
                          height: "6px",
                          borderRadius: "50%",
                          background: "#a855f7",
                          boxShadow: "0 0 8px #a855f7",
                          flexShrink: 0,
                        }}
                      />
                    )}
                  </button>
                </li>
              );
            })}
          </ul>
        </nav>

        {/* Sidebar Footer: Tenant Profile link & Logout */}
        <div
          style={{
            padding: "16px 12px 20px",
            borderTop: "1px solid rgba(255,255,255,0.06)",
            display: "flex",
            flexDirection: "column",
            gap: "8px",
          }}
        >
          <button
            id="sidebar-tenant-profile-btn"
            onClick={() => handleNavigate("/tenant-profile")}
            style={{
              width: "100%",
              display: "flex",
              alignItems: "center",
              gap: "10px",
              padding: "10px 14px",
              borderRadius: "10px",
              border: "1px solid rgba(99,102,241,0.25)",
              cursor: "pointer",
              fontSize: "0.88rem",
              fontWeight: "500",
              background: "rgba(99,102,241,0.08)",
              color: "#a5b4fc",
              transition: "all 0.18s ease",
            }}
            onMouseEnter={(e) => {
              e.currentTarget.style.background = "rgba(99,102,241,0.18)";
              e.currentTarget.style.borderColor = "rgba(99,102,241,0.45)";
            }}
            onMouseLeave={(e) => {
              e.currentTarget.style.background = "rgba(99,102,241,0.08)";
              e.currentTarget.style.borderColor = "rgba(99,102,241,0.25)";
            }}
          >
            <span style={{ fontSize: "1rem", lineHeight: 1 }}>⚙️</span>
            Tenant Profile
          </button>

          <button
            id="tenant-logout-btn"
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
            <svg
              width="16"
              height="16"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              strokeLinecap="round"
              strokeLinejoin="round"
            >
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
              <polyline points="16 17 21 12 16 7" />
              <line x1="21" y1="12" x2="9" y2="12" />
            </svg>
            Logout
          </button>
        </div>
      </aside>

      {/* ── Main Content Area ─────────────────────────────────────────────────── */}
      <main
        style={{
          flex: 1,
          overflowY: "auto",
          display: "flex",
          flexDirection: "column",
        }}
      >
        {/* Top Navbar */}
        <header
          style={{
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            padding: "16px 36px",
            borderBottom: "1px solid rgba(255, 255, 255, 0.06)",
            background: "rgba(255, 255, 255, 0.015)",
            flexShrink: 0,
          }}
        >
          <div style={{ display: "flex", alignItems: "center", gap: "10px" }}>
            <span style={{ fontSize: "0.85rem", color: "var(--text-muted)" }}>
              Signed in:{" "}
              <strong style={{ color: "var(--text-main)" }}>
                {authData?.userEmail || "Tenant User"}
              </strong>
              {authData?.role ? ` (${authData.role})` : ""}
            </span>
          </div>

          <div style={{ display: "flex", alignItems: "center", gap: "10px" }}>
            <button
              onClick={() => handleNavigate("/tenant-profile")}
              className="btn-secondary"
              style={{ fontSize: "0.82rem", padding: "6px 12px" }}
            >
              ⚙️ Organization Settings
            </button>
          </div>
        </header>

        {/* Page View */}
        <div style={{ flex: 1, overflowY: "auto" }}>{renderContent()}</div>
      </main>
    </div>
  );
}
