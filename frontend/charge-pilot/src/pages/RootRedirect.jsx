import { useEffect } from "react";
import { useAuth, getCookie } from "../context/AuthContext.jsx";

export default function RootRedirect({ onNavigate }) {
  const { authData, logout, renewJwt, saveAuth } = useAuth();

  useEffect(() => {
    let isCancelled = false;

    async function evaluateAuth() {
      // 1. Check for stored jwt in cookie
      const jwt = getCookie("access_token");

      if (!jwt) {
        if (!isCancelled) {
          onNavigate("/welcome", true);
        }
        return;
      }

      // 2. JWT found: validate it using existing API "validate-token"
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
          try {
            const data = await valRes.json();
            if (data && (data.role || data.access_token)) {
              saveAuth(data);
            }
          } catch {
            // Response may be plain text or empty body
          }
        }
      } catch (err) {
        console.warn("Root redirect: validate-token request failed:", err);
        isValid = false;
      }

      // 3. If not valid, hit "renew-jwt" api to renew jwt
      if (!isValid) {
        try {
          const renewedToken = await renewJwt();
          if (renewedToken) {
            isValid = true;
          }
        } catch (err) {
          console.warn("Root redirect: renewJwt request failed:", err);
        }
      }

      if (isCancelled) return;

      // 4. If found valid, redirect to "/dashboard" if role is not system admin and to "/system-admin-dashboard" if role is system admin
      if (isValid) {
        const role = getCookie("role") || authData?.role;
        const isSystemAdmin =
          role === "SYSTEM_ADMIN" || (typeof role === "string" && role.toUpperCase() === "SYSTEM_ADMIN");

        if (isSystemAdmin) {
          onNavigate("/system-admin-dashboard", true);
        } else {
          onNavigate("/dashboard", true);
        }
        return;
      }

      // 5. If renew-jwt api also fails, redirect to "/welcome" page
      logout();
      onNavigate("/welcome", true);
    }

    evaluateAuth();

    return () => {
      isCancelled = true;
    };
  }, [onNavigate, renewJwt, logout, saveAuth, authData?.role]);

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
