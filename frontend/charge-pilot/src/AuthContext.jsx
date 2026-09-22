import React, { createContext, useContext, useState, useRef } from "react";

// Cookie helper utilities
export function setCookie(name, value, days = 7) {
  if (value === undefined || value === null) return;
  const date = new Date();
  date.setTime(date.getTime() + days * 24 * 60 * 60 * 1000);
  const expires = "; expires=" + date.toUTCString();
  document.cookie = `${name}=${encodeURIComponent(value)}${expires}; path=/; SameSite=Lax`;
}

export function getCookie(name) {
  const nameEQ = name + "=";
  const ca = document.cookie.split(";");
  for (let i = 0; i < ca.length; i++) {
    let c = ca[i];
    while (c.charAt(0) === " ") c = c.substring(1, c.length);
    if (c.indexOf(nameEQ) === 0) {
      return decodeURIComponent(c.substring(nameEQ.length, c.length));
    }
  }
  return null;
}

export function deleteCookie(name) {
  document.cookie = `${name}=; expires=Thu, 01 Jan 1970 00:00:00 UTC; path=/; SameSite=Lax`;
}

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [authData, setAuthData] = useState(() => ({
    accessToken: getCookie("access_token") || null,
    refreshToken: getCookie("refresh_token") || null,
    userEmail: getCookie("user_email") || null,
    role: getCookie("role") || null,
  }));

  // Ref to hold any in-flight renewal promise to prevent duplicate simultaneous refresh calls
  const renewalPromiseRef = useRef(null);

  const saveAuth = (data) => {
    const accessToken = data?.access_token || data?.accessToken;
    const refreshToken = data?.refresh_token || data?.refreshToken;
    const userEmail = data?.user_email || data?.userEmail;
    const role = data?.role;

    if (accessToken) setCookie("access_token", accessToken);
    if (refreshToken) setCookie("refresh_token", refreshToken);
    if (userEmail) setCookie("user_email", userEmail);
    if (role) setCookie("role", role);

    localStorage.removeItem("jwt_token");

    const updated = {
      accessToken: accessToken || getCookie("access_token"),
      refreshToken: refreshToken || getCookie("refresh_token"),
      userEmail: userEmail || getCookie("user_email"),
      role: role || getCookie("role"),
    };
    setAuthData(updated);
    return updated;
  };

  const logout = () => {
    deleteCookie("access_token");
    deleteCookie("refresh_token");
    deleteCookie("user_email");
    deleteCookie("role");
    localStorage.removeItem("jwt_token");

    setAuthData({
      accessToken: null,
      refreshToken: null,
      userEmail: null,
      role: null,
    });
  };

  // Dedicated token renewal function hitting POST /auth/v1/renew-jwt with { "refresh_token": "" }
  const renewJwt = async () => {
    // If a renewal is already in-flight, reuse the same promise
    if (renewalPromiseRef.current) {
      return renewalPromiseRef.current;
    }

    const currentRefreshToken = authData.refreshToken || getCookie("refresh_token");
    if (!currentRefreshToken) {
      console.warn("renewJwt: No refresh token found in cookies.");
      return null;
    }

    renewalPromiseRef.current = (async () => {
      try {
        const res = await fetch("http://localhost:22468/auth/v1/renew-jwt", {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({ refresh_token: currentRefreshToken }),
        });

        if (res.ok) {
          const data = await res.json();
          const updated = saveAuth(data);
          return updated.accessToken;
        } else {
          console.error("renewJwt: Renewal endpoint returned status", res.status);
          logout();
          return null;
        }
      } catch (err) {
        console.error("renewJwt error:", err);
        logout();
        return null;
      } finally {
        renewalPromiseRef.current = null;
      }
    })();

    return renewalPromiseRef.current;
  };

  // Helper for authorized fetches across the app with autonomous token refresh
  const authFetch = async (url, options = {}) => {
    const { skipAuthRedirect = false, ...fetchOptions } = options;
    let currentToken = authData.accessToken || getCookie("access_token");
    const headers = {
      ...(fetchOptions.headers || {}),
    };
    if (currentToken) {
      headers["Authorization"] = `Bearer ${currentToken}`;
    }

    let response = await fetch(url, { ...fetchOptions, headers });

    // Detect if token expired:
    // 1) Explicit header from JwtAuthFilter: X-Token-Expired: true
    // 2) Or standard 401 on protected route (in case browser CORS hides custom headers)
    const isExpiredHeader = response.headers.get("X-Token-Expired") === "true";
    const isAuthEndpoint =
      url.includes("/auth/v1/login") ||
      url.includes("/auth/v1/renew-jwt") ||
      url.includes("/tenant/v1/tenant-signup");

    if (response.status === 401 && !isAuthEndpoint && (isExpiredHeader || true)) {
      const currentRefreshToken = authData.refreshToken || getCookie("refresh_token");
      if (currentRefreshToken) {
        console.info("authFetch: 401 received (token expired). Autonomously renewing JWT...");
        const newAccessToken = await renewJwt();

        if (newAccessToken) {
          // Retry the original request with the new access token
          headers["Authorization"] = `Bearer ${newAccessToken}`;
          response = await fetch(url, { ...fetchOptions, headers });
        } else {
          // Renewal failed -> redirect to login if not suppressed
          if (!skipAuthRedirect) {
            window.history.pushState({}, "", "/login");
            window.dispatchEvent(new PopStateEvent("popstate"));
          }
        }
      } else {
        logout();
        if (!skipAuthRedirect) {
          window.history.pushState({}, "", "/login");
          window.dispatchEvent(new PopStateEvent("popstate"));
        }
      }
    }

    return response;
  };

  return (
    <AuthContext.Provider
      value={{
        token: authData.accessToken,
        authData,
        saveAuth,
        logout,
        renewJwt,
        authFetch,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}
