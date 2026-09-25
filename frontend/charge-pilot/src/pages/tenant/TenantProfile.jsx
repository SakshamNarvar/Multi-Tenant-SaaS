import { useState, useEffect, useCallback } from "react";
import { useAuth, getCookie } from "../../context/AuthContext.jsx";

export default function TenantProfile({ onNavigate }) {
  const { token, authData, logout, renewJwt, authFetch } = useAuth();

  // Tenant details state
  const [tenantData, setTenantData] = useState(null);
  const [tenantLoading, setTenantLoading] = useState(true);
  const [tenantError, setTenantError] = useState(null);
  const [copiedId, setCopiedId] = useState(false);

  // Edit tenant hovering modal state
  const [isEditModalOpen, setIsEditModalOpen] = useState(false);
  const [editFormData, setEditFormData] = useState({
    name: "",
    country: "",
    timezone: "",
    currency: "",
    billing_address: "",
    contact_number: "",
    website: "",
    email_domain: "",
    logo_url: "",
  });
  const [editLoading, setEditLoading] = useState(false);
  const [editError, setEditError] = useState(null);
  const [editSuccess, setEditSuccess] = useState(null);

  // JWT validation / renew action state (from previous test flow)
  const [validationState, setValidationState] = useState({
    loading: false,
    status: null,
    message: null,
    ok: null,
    wasRenewed: false,
    actionType: null,
  });

  // Auth verification state
  const [isVerifying, setIsVerifying] = useState(true);

  const handleNavigate = useCallback((path) => {
    if (onNavigate) {
      onNavigate(path);
    } else {
      window.history.pushState({}, "", path);
      window.dispatchEvent(new PopStateEvent("popstate"));
    }
  }, [onNavigate]);

  // Auth guard: Check JWT from cookie on page load
  useEffect(() => {
    let isMounted = true;

    async function checkAuth() {
      const jwt = getCookie("access_token");

      // 1. Immediately redirect to login page if jwt not found
      if (!jwt) {
        logout();
        handleNavigate("/login");
        return;
      }

      // 2. Hit "validate-token"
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

      // If validate-token is unsuccessful, hit "renew-jwt" api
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

      // If renew-jwt too is unsuccessful, redirect to login page
      logout();
      handleNavigate("/login");
    }

    checkAuth();

    return () => {
      isMounted = false;
    };
  }, [logout, renewJwt, handleNavigate]);

  // Fetch tenant details from GET http://localhost:22468/tenant/v1
  const fetchTenantDetails = useCallback(async () => {
    setTenantLoading(true);
    setTenantError(null);

    try {
      const response = await authFetch("http://localhost:22468/tenant/v1");

      if (response.ok) {
        const data = await response.json();
        setTenantData(data);
      } else {
        const errText = await response.text().catch(() => "");
        setTenantError(
          `Failed to load tenant details (HTTP ${response.status})${
            errText ? `: ${errText}` : ""
          }`
        );
      }
    } catch (err) {
      console.error("Error fetching tenant details:", err);
      setTenantError(err.message || "Failed to connect to tenant service.");
    } finally {
      setTenantLoading(false);
    }
  }, [authFetch]);

  // Fetch tenant details only after auth is confirmed
  useEffect(() => {
    if (!isVerifying) {
      fetchTenantDetails();
    }
  }, [isVerifying, fetchTenantDetails]);

  // Open edit modal and populate with current tenant data
  const handleOpenEditModal = () => {
    setEditFormData({
      name: tenantData?.name || "",
      country: tenantData?.country || "",
      timezone: tenantData?.timezone || "",
      currency: tenantData?.currency || "",
      billing_address: tenantData?.billing_address || tenantData?.billingAddress || "",
      contact_number: tenantData?.contact_number || tenantData?.contactNumber || "",
      website: tenantData?.website || "",
      email_domain: tenantData?.email_domain || tenantData?.emailDomain || "",
      logo_url: tenantData?.logo_url || tenantData?.logoUrl || "",
    });
    setEditError(null);
    setEditSuccess(null);
    setIsEditModalOpen(true);
  };

  const handleCloseEditModal = () => {
    if (editLoading) return;
    setIsEditModalOpen(false);
    setEditError(null);
    setEditSuccess(null);
  };

  const handleInputChange = (field, value) => {
    setEditFormData((prev) => ({
      ...prev,
      [field]: value,
    }));
  };

  // Close modal on Escape key
  useEffect(() => {
    if (!isEditModalOpen) return;
    const handleKeyDown = (e) => {
      if (e.key === "Escape" && !editLoading) {
        setIsEditModalOpen(false);
      }
    };
    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [isEditModalOpen, editLoading]);

  // Submit PATCH request to update tenant fields
  const handleSaveTenant = async (e) => {
    e.preventDefault();
    setEditLoading(true);
    setEditError(null);
    setEditSuccess(null);

    const payload = {
      name: editFormData.name,
      country: editFormData.country,
      timezone: editFormData.timezone,
      currency: editFormData.currency,
      billing_address: editFormData.billing_address,
      contact_number: editFormData.contact_number,
      website: editFormData.website,
      email_domain: editFormData.email_domain,
      logo_url: editFormData.logo_url,
    };

    try {
      const response = await authFetch("http://localhost:22468/tenant/v1", {
        method: "PATCH",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(payload),
      });

      if (response.ok) {
        let updatedData = null;
        try {
          updatedData = await response.json();
        } catch {
          // Response may not be JSON body
        }

        if (updatedData && typeof updatedData === "object") {
          setTenantData((prev) => ({ ...prev, ...updatedData }));
        } else {
          setTenantData((prev) => ({ ...prev, ...payload }));
        }

        setEditSuccess("Tenant fields updated successfully!");
        fetchTenantDetails();

        setTimeout(() => {
          setIsEditModalOpen(false);
          setEditSuccess(null);
        }, 1200);
      } else {
        const errText = await response.text().catch(() => "");
        setEditError(errText || `Failed to update tenant (HTTP ${response.status})`);
      }
    } catch (err) {
      console.error("Error updating tenant fields:", err);
      setEditError(err.message || "Failed to reach server to update tenant fields.");
    } finally {
      setEditLoading(false);
    }
  };

  const handleCopyId = (id) => {
    if (!id) return;
    navigator.clipboard.writeText(id);
    setCopiedId(true);
    setTimeout(() => setCopiedId(false), 2000);
  };

  const formatDate = (dateStr) => {
    if (!dateStr) return "N/A";
    try {
      const d = new Date(dateStr);
      if (isNaN(d.getTime())) return dateStr;
      return d.toLocaleDateString(undefined, {
        year: "numeric",
        month: "short",
        day: "numeric",
        hour: "2-digit",
        minute: "2-digit",
      });
    } catch {
      return dateStr;
    }
  };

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

  const getStatusBadgeClass = (status) => {
    const s = String(status || "").toUpperCase();
    if (s === "ACTIVE") return "status-badge active";
    if (s === "PENDING") return "status-badge pending";
    return "status-badge inactive";
  };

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

  return (
    <div className="dashboard-page">
      <div className="dashboard-container">
        {/* Top Navigation Bar */}
        <header className="dashboard-top-nav">
          <div style={{ display: "flex", alignItems: "center", gap: "12px", flexWrap: "wrap" }}>
            <button
              id="tenant-profile-back-dashboard-btn"
              onClick={() => handleNavigate("/dashboard")}
              className="btn-secondary"
              style={{ display: "flex", alignItems: "center", gap: "6px", padding: "6px 12px" }}
              title="Return to Dashboard"
            >
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                <path d="M19 12H5M12 19l-7-7 7-7"/>
              </svg>
              <span>Dashboard</span>
            </button>
            <div className="header-badge" style={{ marginBottom: 0 }}>
              <span className="header-badge-dot"></span>
              Tenant Profile
            </div>
            {authData?.userEmail && (
              <span style={{ fontSize: "0.85rem", color: "var(--text-muted)" }}>
                Signed in:{" "}
                <strong style={{ color: "var(--text-main)" }}>{authData.userEmail}</strong>
                {authData.role ? ` (${authData.role})` : ""}
              </span>
            )}
          </div>

          {/* Action Buttons: Includes Change Password and Edit Tenant buttons */}
          <div className="dashboard-actions">
            <button
              id="topbar-edit-tenant-btn"
              onClick={handleOpenEditModal}
              className="btn-primary-sm"
              title="Edit Tenant Details"
              disabled={!tenantData || tenantLoading}
              style={{
                background: "linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%)",
              }}
            >
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" />
                <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z" />
              </svg>
              <span>Edit Tenant</span>
            </button>

            <button
              id="dashboard-change-password-btn"
              onClick={() => handleNavigate("/change-password")}
              className="btn-primary-sm"
              title="Change Account Password"
            >
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                <path d="M7 11V7a5 5 0 0 1 10 0v4" />
              </svg>
              <span>Change Password</span>
            </button>

            <button
              id="validate-jwt-btn"
              onClick={handleValidateJwt}
              disabled={validationState.loading}
              className="btn-secondary"
            >
              {validationState.loading && validationState.actionType === "validate" ? (
                <>
                  <span className="spinner" style={{ width: "12px", height: "12px" }} />
                  <span>Validating...</span>
                </>
              ) : (
                <span>Validate JWT</span>
              )}
            </button>

            <button
              id="renew-jwt-btn"
              onClick={handleManualRenew}
              disabled={validationState.loading}
              className="btn-secondary"
            >
              {validationState.loading && validationState.actionType === "renew" ? (
                <span>Renewing...</span>
              ) : (
                <span>Renew JWT</span>
              )}
            </button>

            <button
              onClick={() => {
                logout();
                handleNavigate("/login");
              }}
              className="btn-secondary"
              style={{ color: "#f87171" }}
            >
              Sign Out
            </button>
          </div>
        </header>

        {/* Validation Result Alert (if Validate or Renew was clicked) */}
        {validationState.status !== null && (
          <div
            className={`status-alert ${validationState.ok ? "success" : "error"}`}
            style={{
              flexDirection: "column",
              alignItems: "flex-start",
              gap: "8px",
            }}
          >
            <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", width: "100%" }}>
              <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
                <span style={{ fontWeight: 700, fontSize: "0.85rem", textTransform: "uppercase" }}>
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
                fontSize: "0.85rem",
                wordBreak: "break-word",
                fontFamily: "monospace",
                background: "rgba(0, 0, 0, 0.25)",
                padding: "8px 12px",
                borderRadius: "6px",
                width: "100%",
              }}
            >
              {validationState.message || "(empty response message)"}
            </div>
          </div>
        )}

        {/* Tenant Details Main Section */}
        <div className="tenant-section" id="tenant-details-section">
          {tenantLoading ? (
            <div
              style={{
                display: "flex",
                flexDirection: "column",
                alignItems: "center",
                justifyContent: "center",
                padding: "60px 20px",
                gap: "16px",
              }}
            >
              <span className="spinner" style={{ width: "32px", height: "32px" }} />
              <p style={{ color: "var(--text-muted)", fontSize: "0.95rem" }}>
                Fetching organization details...
              </p>
            </div>
          ) : tenantError ? (
            <div style={{ display: "flex", flexDirection: "column", gap: "16px", alignItems: "center", padding: "30px 0" }}>
              <div className="status-alert error" style={{ width: "100%", maxWidth: "600px" }}>
                <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <span>{tenantError}</span>
              </div>
              <button onClick={fetchTenantDetails} className="btn-secondary">
                ↻ Retry Fetching Tenant
              </button>
            </div>
          ) : tenantData ? (
            <>
              {/* Tenant Hero Header */}
              <div className="tenant-header">
                <div className="tenant-identity">
                  <div className="tenant-logo-box">
                    {tenantData.logo_url || tenantData.logoUrl ? (
                      <img
                        src={tenantData.logo_url || tenantData.logoUrl}
                        alt={`${tenantData.name || "Tenant"} Logo`}
                        onError={(e) => {
                          e.currentTarget.style.display = "none";
                        }}
                      />
                    ) : (
                      <span>{(tenantData.name || "T").charAt(0).toUpperCase()}</span>
                    )}
                  </div>
                  <div className="tenant-title-wrap">
                    <h2 className="tenant-title">{tenantData.name || "Unnamed Organization"}</h2>
                    <div className="tenant-subinfo">
                      {tenantData.email_domain || tenantData.emailDomain ? (
                        <span>@{tenantData.email_domain || tenantData.emailDomain}</span>
                      ) : null}
                      {tenantData.website && (
                        <>
                          <span>•</span>
                          <a
                            href={
                              tenantData.website.startsWith("http")
                                ? tenantData.website
                                : `https://${tenantData.website}`
                            }
                            target="_blank"
                            rel="noopener noreferrer"
                            style={{ color: "#818cf8", textDecoration: "none" }}
                          >
                            {tenantData.website.replace(/^https?:\/\//, "")}
                          </a>
                        </>
                      )}
                    </div>
                  </div>
                </div>

                <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
                  <span className={getStatusBadgeClass(tenantData.status)}>
                    <span
                      style={{
                        width: "6px",
                        height: "6px",
                        borderRadius: "50%",
                        backgroundColor: "currentColor",
                      }}
                    />
                    {tenantData.status || "UNKNOWN"}
                  </span>
                  <button
                    id="card-edit-tenant-btn"
                    onClick={handleOpenEditModal}
                    className="btn-primary-sm"
                    style={{ padding: "6px 14px", fontSize: "0.85rem", cursor: "pointer" }}
                    title="Edit Tenant Fields"
                  >
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" />
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z" />
                    </svg>
                    <span>Edit Tenant</span>
                  </button>
                  <button
                    onClick={fetchTenantDetails}
                    className="btn-secondary"
                    style={{ padding: "6px 12px", fontSize: "0.8rem" }}
                    title="Refresh tenant data"
                  >
                    ↻ Refresh
                  </button>
                </div>
              </div>

              {/* Tenant Fields Grid */}
              <div className="tenant-grid">
                {/* ID */}
                <div className="detail-card full-span">
                  <div className="detail-label">
                    Tenant UUID
                    <button
                      type="button"
                      className="copy-button"
                      onClick={() => handleCopyId(tenantData.id)}
                      title="Copy ID"
                    >
                      {copiedId ? "✓ Copied" : "Copy"}
                    </button>
                  </div>
                  <div className="detail-value mono" id="tenant-id-value">
                    {tenantData.id || "N/A"}
                  </div>
                </div>

                {/* Contact Email */}
                <div className="detail-card">
                  <div className="detail-label">Contact Email</div>
                  <div className="detail-value">
                    {tenantData.contact_email || tenantData.contactEmail ? (
                      <a href={`mailto:${tenantData.contact_email || tenantData.contactEmail}`}>
                        {tenantData.contact_email || tenantData.contactEmail}
                      </a>
                    ) : (
                      "N/A"
                    )}
                  </div>
                </div>

                {/* Contact Number */}
                <div className="detail-card">
                  <div className="detail-label">Contact Number</div>
                  <div className="detail-value">
                    {tenantData.contact_number || tenantData.contactNumber ? (
                      <a href={`tel:${tenantData.contact_number || tenantData.contactNumber}`}>
                        {tenantData.contact_number || tenantData.contactNumber}
                      </a>
                    ) : (
                      "N/A"
                    )}
                  </div>
                </div>

                {/* Country */}
                <div className="detail-card">
                  <div className="detail-label">Country</div>
                  <div className="detail-value">{tenantData.country || "N/A"}</div>
                </div>

                {/* Timezone */}
                <div className="detail-card">
                  <div className="detail-label">Timezone</div>
                  <div className="detail-value">{tenantData.timezone || "N/A"}</div>
                </div>

                {/* Currency */}
                <div className="detail-card">
                  <div className="detail-label">Currency</div>
                  <div className="detail-value" style={{ fontWeight: 700, color: "#a5b4fc" }}>
                    {tenantData.currency || "N/A"}
                  </div>
                </div>

                {/* Email Domain */}
                <div className="detail-card">
                  <div className="detail-label">Email Domain</div>
                  <div className="detail-value">
                    {tenantData.email_domain || tenantData.emailDomain || "N/A"}
                  </div>
                </div>

                {/* Website */}
                <div className="detail-card">
                  <div className="detail-label">Website</div>
                  <div className="detail-value">
                    {tenantData.website ? (
                      <a
                        href={
                          tenantData.website.startsWith("http")
                            ? tenantData.website
                            : `https://${tenantData.website}`
                        }
                        target="_blank"
                        rel="noopener noreferrer"
                      >
                        {tenantData.website}
                      </a>
                    ) : (
                      "N/A"
                    )}
                  </div>
                </div>

                {/* Onboarding Date */}
                <div className="detail-card">
                  <div className="detail-label">Onboarding Date</div>
                  <div className="detail-value">
                    {formatDate(tenantData.onboarding_date || tenantData.onboardingDate)}
                  </div>
                </div>

                {/* Logo URL */}
                <div className="detail-card full-span">
                  <div className="detail-label">Logo URL</div>
                  <div className="detail-value mono" style={{ fontSize: "0.8rem" }}>
                    {tenantData.logo_url || tenantData.logoUrl ? (
                      <a
                        href={tenantData.logo_url || tenantData.logoUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                      >
                        {tenantData.logo_url || tenantData.logoUrl}
                      </a>
                    ) : (
                      "None configured"
                    )}
                  </div>
                </div>

                {/* Billing Address */}
                <div className="detail-card full-span">
                  <div className="detail-label">Billing Address</div>
                  <div className="detail-value" style={{ whiteSpace: "pre-line" }}>
                    {tenantData.billing_address || tenantData.billingAddress || "N/A"}
                  </div>
                </div>
              </div>
            </>
          ) : (
            <div style={{ textAlign: "center", padding: "40px 0", color: "var(--text-muted)" }}>
              No tenant information available.
            </div>
          )}
        </div>
      </div>

      {/* ─── Hovering Form Modal to Edit Tenant Fields ───────────────────────── */}
      {isEditModalOpen && (
        <div
          id="edit-tenant-modal-overlay"
          style={{
            position: "fixed",
            top: 0,
            left: 0,
            right: 0,
            bottom: 0,
            backgroundColor: "rgba(0, 0, 0, 0.75)",
            backdropFilter: "blur(8px)",
            WebkitBackdropFilter: "blur(8px)",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            zIndex: 9999,
            padding: "20px",
            animation: "alertFadeIn 0.2s ease-out",
          }}
          onClick={(e) => {
            if (e.target === e.currentTarget) handleCloseEditModal();
          }}
        >
          <div
            className="onboarding-card"
            style={{
              maxWidth: "680px",
              width: "100%",
              maxHeight: "90vh",
              display: "flex",
              flexDirection: "column",
              padding: "28px 32px",
              overflow: "hidden",
              boxShadow: "0 25px 60px -15px rgba(0, 0, 0, 0.8), 0 0 0 1px rgba(99, 102, 241, 0.25)",
            }}
            onClick={(e) => e.stopPropagation()}
          >
            {/* Modal Header */}
            <div
              style={{
                display: "flex",
                alignItems: "flex-start",
                justifyContent: "space-between",
                marginBottom: "20px",
                flexShrink: 0,
              }}
            >
              <div>
                <div className="header-badge" style={{ marginBottom: "6px" }}>
                  <span className="header-badge-dot"></span>
                  PATCH /tenant/v1
                </div>
                <h2 style={{ fontSize: "1.35rem", fontWeight: "700", color: "var(--text-main)", margin: 0 }}>
                  Edit Tenant Fields
                </h2>
                <p style={{ fontSize: "0.85rem", color: "var(--text-muted)", marginTop: "4px", margin: 0 }}>
                  Modify your organization details and save changes.
                </p>
              </div>
              <button
                type="button"
                id="close-edit-tenant-modal-btn"
                onClick={handleCloseEditModal}
                disabled={editLoading}
                style={{
                  background: "rgba(255, 255, 255, 0.06)",
                  border: "1px solid rgba(255, 255, 255, 0.12)",
                  borderRadius: "8px",
                  color: "var(--text-muted)",
                  cursor: "pointer",
                  padding: "6px 12px",
                  fontSize: "1.1rem",
                  lineHeight: 1,
                  transition: "var(--transition)",
                }}
                onMouseEnter={(e) => (e.currentTarget.style.color = "#fff")}
                onMouseLeave={(e) => (e.currentTarget.style.color = "var(--text-muted)")}
                title="Close"
              >
                ✕
              </button>
            </div>

            {/* Modal Form */}
            <form
              onSubmit={handleSaveTenant}
              id="edit-tenant-form"
              style={{
                display: "flex",
                flexDirection: "column",
                overflow: "hidden",
                flex: 1,
              }}
            >
              <div
                style={{
                  overflowY: "auto",
                  paddingRight: "8px",
                  display: "grid",
                  gridTemplateColumns: "repeat(2, 1fr)",
                  gap: "16px",
                  marginBottom: "20px",
                }}
              >
                {/* Status Messages */}
                {editError && (
                  <div className="status-alert error" style={{ gridColumn: "span 2" }}>
                    <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                    </svg>
                    <span>{editError}</span>
                  </div>
                )}
                {editSuccess && (
                  <div className="status-alert success" style={{ gridColumn: "span 2" }}>
                    <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                    </svg>
                    <span>{editSuccess}</span>
                  </div>
                )}

                {/* 1. Name */}
                <div className="form-group">
                  <label className="form-label" htmlFor="edit-tenant-name">
                    Organization Name
                  </label>
                  <input
                    id="edit-tenant-name"
                    type="text"
                    className="form-input"
                    placeholder="e.g. Acme Corp"
                    value={editFormData.name}
                    onChange={(e) => handleInputChange("name", e.target.value)}
                    disabled={editLoading}
                  />
                </div>

                {/* 2. Country */}
                <div className="form-group">
                  <label className="form-label" htmlFor="edit-tenant-country">
                    Country
                  </label>
                  <input
                    id="edit-tenant-country"
                    type="text"
                    className="form-input"
                    placeholder="e.g. United States"
                    value={editFormData.country}
                    onChange={(e) => handleInputChange("country", e.target.value)}
                    disabled={editLoading}
                  />
                </div>

                {/* 3. Timezone */}
                <div className="form-group">
                  <label className="form-label" htmlFor="edit-tenant-timezone">
                    Timezone
                  </label>
                  <input
                    id="edit-tenant-timezone"
                    type="text"
                    className="form-input"
                    placeholder="e.g. UTC, Asia/Kolkata"
                    value={editFormData.timezone}
                    onChange={(e) => handleInputChange("timezone", e.target.value)}
                    disabled={editLoading}
                  />
                </div>

                {/* 4. Currency */}
                <div className="form-group">
                  <label className="form-label" htmlFor="edit-tenant-currency">
                    Currency
                  </label>
                  <input
                    id="edit-tenant-currency"
                    type="text"
                    className="form-input"
                    placeholder="e.g. USD, EUR, INR"
                    value={editFormData.currency}
                    onChange={(e) => handleInputChange("currency", e.target.value)}
                    disabled={editLoading}
                  />
                </div>

                {/* 5. Contact Number */}
                <div className="form-group">
                  <label className="form-label" htmlFor="edit-tenant-contact-number">
                    Contact Number
                  </label>
                  <input
                    id="edit-tenant-contact-number"
                    type="text"
                    className="form-input"
                    placeholder="e.g. +1-555-0199"
                    value={editFormData.contact_number}
                    onChange={(e) => handleInputChange("contact_number", e.target.value)}
                    disabled={editLoading}
                  />
                </div>

                {/* 6. Email Domain */}
                <div className="form-group">
                  <label className="form-label" htmlFor="edit-tenant-email-domain">
                    Email Domain
                  </label>
                  <input
                    id="edit-tenant-email-domain"
                    type="text"
                    className="form-input"
                    placeholder="e.g. acme.com"
                    value={editFormData.email_domain}
                    onChange={(e) => handleInputChange("email_domain", e.target.value)}
                    disabled={editLoading}
                  />
                </div>

                {/* 7. Website */}
                <div className="form-group">
                  <label className="form-label" htmlFor="edit-tenant-website">
                    Website
                  </label>
                  <input
                    id="edit-tenant-website"
                    type="text"
                    className="form-input"
                    placeholder="e.g. https://acme.com"
                    value={editFormData.website}
                    onChange={(e) => handleInputChange("website", e.target.value)}
                    disabled={editLoading}
                  />
                </div>

                {/* 8. Logo URL */}
                <div className="form-group">
                  <label className="form-label" htmlFor="edit-tenant-logo-url">
                    Logo URL
                  </label>
                  <input
                    id="edit-tenant-logo-url"
                    type="url"
                    className="form-input"
                    placeholder="e.g. https://example.com/logo.png"
                    value={editFormData.logo_url}
                    onChange={(e) => handleInputChange("logo_url", e.target.value)}
                    disabled={editLoading}
                  />
                </div>

                {/* 9. Billing Address */}
                <div className="form-group full-width" style={{ gridColumn: "span 2" }}>
                  <label className="form-label" htmlFor="edit-tenant-billing-address">
                    Billing Address
                  </label>
                  <textarea
                    id="edit-tenant-billing-address"
                    rows={3}
                    className="form-input"
                    placeholder="Enter full billing address..."
                    value={editFormData.billing_address}
                    onChange={(e) => handleInputChange("billing_address", e.target.value)}
                    disabled={editLoading}
                    style={{ resize: "vertical", minHeight: "72px" }}
                  />
                </div>
              </div>

              {/* Modal Footer */}
              <div
                style={{
                  display: "flex",
                  justifyContent: "flex-end",
                  gap: "12px",
                  paddingTop: "16px",
                  borderTop: "1px solid rgba(255, 255, 255, 0.08)",
                  flexShrink: 0,
                }}
              >
                <button
                  type="button"
                  id="cancel-edit-tenant-btn"
                  className="btn-secondary"
                  onClick={handleCloseEditModal}
                  disabled={editLoading}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  id="submit-edit-tenant-btn"
                  className="submit-button"
                  style={{ width: "auto", padding: "10px 24px" }}
                  disabled={editLoading}
                >
                  {editLoading ? (
                    <>
                      <span className="spinner" style={{ width: "14px", height: "14px" }} />
                      <span>Saving...</span>
                    </>
                  ) : (
                    <span>Save Changes</span>
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
