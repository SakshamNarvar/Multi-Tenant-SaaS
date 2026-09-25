import { useState, useEffect } from "react";
import CompanyOnboarding from "./pages/auth/CompanyOnboarding.jsx";
import Login from "./pages/auth/Login.jsx";
import Dashboard from "./pages/tenant/Dashboard.jsx";
import ChangePassword from "./pages/auth/ChangePassword.jsx";
import SystemAdminDashboard from "./pages/admin/SystemAdminDashboard.jsx";
import SystemLogin from "./pages/auth/SystemLogin.jsx";
import CreateSystemAdmin from "./pages/auth/CreateSystemAdmin.jsx";
import Welcome from "./pages/Welcome.jsx";
import RootRedirect from "./pages/RootRedirect.jsx";
import TenantProfile from "./pages/tenant/TenantProfile.jsx";
import { AuthProvider } from "./context/AuthContext.jsx";

export default function App() {
  const [currentPath, setCurrentPath] = useState(window.location.pathname);

  useEffect(() => {
    const handlePopState = () => {
      setCurrentPath(window.location.pathname);
    };
    window.addEventListener("popstate", handlePopState);
    return () => window.removeEventListener("popstate", handlePopState);
  }, []);

  const navigateTo = (path, replace = false) => {
    if (replace) {
      window.history.replaceState({}, "", path);
    } else {
      window.history.pushState({}, "", path);
    }
    setCurrentPath(path);
  };

  const renderContent = () => {
    if (currentPath === "/welcome") {
      return <Welcome onNavigate={navigateTo} />;
    }

    if (currentPath === "/company-onboarding") {
      return <CompanyOnboarding onNavigate={navigateTo} />;
    }

    if (currentPath === "/login") {
      return <Login onNavigate={navigateTo} />;
    }

    if (currentPath === "/tenant-profile") {
      return <TenantProfile onNavigate={navigateTo} />;
    }

    if (
      currentPath === "/dashboard" ||
      currentPath.startsWith("/dashboard/") ||
      currentPath === "/auth-users" ||
      currentPath === "/customers" ||
      currentPath === "/invoices" ||
      currentPath === "/tenant-member" ||
      currentPath === "/tenant-members" ||
      currentPath === "/plans" ||
      currentPath === "/subscriptions"
    ) {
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

    if (currentPath === "/") {
      return <RootRedirect onNavigate={navigateTo} />;
    }

    return <RootRedirect onNavigate={navigateTo} />;
  };

  return <AuthProvider>{renderContent()}</AuthProvider>;
}