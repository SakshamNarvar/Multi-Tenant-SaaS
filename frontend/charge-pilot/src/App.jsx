import { useState, useEffect } from "react";
import CompanyOnboarding from "./CompanyOnboarding.jsx";
import Login from "./Login.jsx";
import Dashboard from "./Dashboard.jsx";
import ChangePassword from "./ChangePassword.jsx";
import SystemAdminDashboard from "./SystemAdminDashboard.jsx";
import SystemLogin from "./SystemLogin.jsx";
import CreateSystemAdmin from "./CreateSystemAdmin.jsx";
import { AuthProvider } from "./AuthContext.jsx";

export default function App() {
  const [currentPath, setCurrentPath] = useState(window.location.pathname);

  useEffect(() => {
    const handlePopState = () => {
      setCurrentPath(window.location.pathname);
    };
    window.addEventListener("popstate", handlePopState);
    return () => window.removeEventListener("popstate", handlePopState);
  }, []);

  const navigateTo = (path) => {
    window.history.pushState({}, "", path);
    setCurrentPath(path);
  };

  const renderContent = () => {
    if (currentPath === "/company-onboarding") {
      return <CompanyOnboarding onNavigate={navigateTo} />;
    }

    if (currentPath === "/login") {
      return <Login onNavigate={navigateTo} />;
    }

    if (currentPath === "/dashboard") {
      return <Dashboard onNavigate={navigateTo} />;
    }

    if (currentPath === "/change-password") {
      return <ChangePassword onNavigate={navigateTo} />;
    }

    if (currentPath.startsWith("/system-admin-dashboard")) {
      return <SystemAdminDashboard onNavigate={navigateTo} />;
    }

    if (currentPath === "/system-login") {
      return <SystemLogin onNavigate={navigateTo} />;
    }

    if (currentPath === "/create-system-admin") {
      return <CreateSystemAdmin onNavigate={navigateTo} />;
    }

    return (
      <div className="page-container" style={{ textAlign: "center" }}>
        <div className="onboarding-card" style={{ textAlign: "center", maxWidth: "520px" }}>
          <h1 className="onboarding-title" style={{ marginBottom: "16px" }}>
            Multi-Tenant SaaS Portal
          </h1>
          <p className="onboarding-subtitle" style={{ marginBottom: "28px" }}>
            Welcome! Get started by setting up your organization or signing in.
          </p>
          <div style={{ display: "flex", gap: "12px", justifyContent: "center", flexWrap: "wrap" }}>
            <button
              className="submit-button"
              onClick={() => navigateTo("/company-onboarding")}
              style={{ width: "auto", padding: "12px 24px" }}
            >
              Company Onboarding
            </button>
            <button
              className="submit-button"
              onClick={() => navigateTo("/login")}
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
          </div>
        </div>
      </div>
    );
  };

  return <AuthProvider>{renderContent()}</AuthProvider>;
}