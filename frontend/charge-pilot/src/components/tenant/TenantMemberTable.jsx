import { useState, useEffect, useCallback } from "react";
import { useAuth } from "../../context/AuthContext.jsx";

export default function TenantMemberTable() {
  const { authFetch } = useAuth();
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchQuery, setSearchQuery] = useState("");
  const [copiedId, setCopiedId] = useState(null);

  const fetchMembers = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const res = await authFetch("http://localhost:22468/tenant-member/v1/all");

      if (!res.ok) {
        const errText = await res.text().catch(() => "");
        throw new Error(errText || `Server returned ${res.status}`);
      }

      const data = await res.json();
      const list = Array.isArray(data)
        ? data
        : data?.members || data?.content || data?.data || [];
      setMembers(list);
    } catch (err) {
      console.error("Error fetching tenant members:", err);
      setError(err.message || "Failed to load tenant members.");
    } finally {
      setLoading(false);
    }
  }, [authFetch]);

  useEffect(() => {
    fetchMembers();
  }, [fetchMembers]);

  const handleCopy = (text, key) => {
    if (!text) return;
    navigator.clipboard.writeText(text);
    setCopiedId(key);
    setTimeout(() => setCopiedId(null), 1800);
  };

  // Filter members based on search query
  const filteredMembers = members.filter((m) => {
    if (!searchQuery.trim()) return true;
    const query = searchQuery.toLowerCase();
    const name = String(m.name || "").toLowerCase();
    const email = String(m.email || "").toLowerCase();
    const role = String(m.role || "").toLowerCase();
    const id = String(m.id || "").toLowerCase();
    const authUser = String(m.auth_user || "").toLowerCase();
    const tenant = String(m.tenant || "").toLowerCase();

    return (
      name.includes(query) ||
      email.includes(query) ||
      role.includes(query) ||
      id.includes(query) ||
      authUser.includes(query) ||
      tenant.includes(query)
    );
  });

  return (
    <div style={{ padding: "36px 40px", minHeight: "100%", display: "flex", flexDirection: "column" }}>
      {/* Header & Controls */}
      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "flex-start",
          flexWrap: "wrap",
          gap: "16px",
          marginBottom: "24px",
        }}
      >
        <div>
          <div style={{ display: "flex", alignItems: "center", gap: "12px", marginBottom: "6px" }}>
            <span style={{ fontSize: "1.8rem" }}>🏢</span>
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
              Tenant Members
            </h1>
          </div>
          <p style={{ color: "rgba(255,255,255,0.45)", margin: 0, fontSize: "0.9rem" }}>
            Organization team members, credentials, and access roles.
          </p>
        </div>

        {/* Action Controls */}
        <div style={{ display: "flex", alignItems: "center", gap: "10px", flexWrap: "wrap" }}>
          <div style={{ position: "relative" }}>
            <input
              type="text"
              placeholder="Search members..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="form-input"
              style={{
                width: "220px",
                padding: "8px 12px 8px 32px",
                fontSize: "0.85rem",
                borderRadius: "8px",
              }}
            />
            <span
              style={{
                position: "absolute",
                left: "10px",
                top: "50%",
                transform: "translateY(-50%)",
                color: "var(--text-muted)",
                fontSize: "0.85rem",
                pointerEvents: "none",
              }}
            >
              🔍
            </span>
            {searchQuery && (
              <button
                type="button"
                onClick={() => setSearchQuery("")}
                style={{
                  position: "absolute",
                  right: "8px",
                  top: "50%",
                  transform: "translateY(-50%)",
                  background: "transparent",
                  border: "none",
                  color: "var(--text-muted)",
                  cursor: "pointer",
                  fontSize: "0.85rem",
                  padding: "2px 4px",
                }}
              >
                ✕
              </button>
            )}
          </div>

          <button
            id="refresh-tenant-members-btn"
            onClick={fetchMembers}
            disabled={loading}
            className="btn-secondary"
            style={{ padding: "8px 14px", fontSize: "0.85rem" }}
            title="Reload members from server"
          >
            {loading ? (
              <>
                <span className="spinner" style={{ width: "12px", height: "12px" }} />
                <span>Refreshing...</span>
              </>
            ) : (
              <span>↻ Refresh</span>
            )}
          </button>
        </div>
      </div>

      {/* Content Area */}
      {loading ? (
        <LoadingState />
      ) : error ? (
        <ErrorState message={error} onRetry={fetchMembers} />
      ) : (
        <>
          {/* Summary / Count Bar */}
          <div
            style={{
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
              marginBottom: "16px",
            }}
          >
            <span
              style={{
                display: "inline-block",
                padding: "4px 12px",
                borderRadius: "20px",
                background: "rgba(99,102,241,0.12)",
                border: "1px solid rgba(99,102,241,0.3)",
                color: "#a5b4fc",
                fontSize: "0.8rem",
                fontWeight: "600",
              }}
            >
              {filteredMembers.length} {filteredMembers.length === 1 ? "member" : "members"}
              {searchQuery ? ` matching "${searchQuery}"` : " total"}
            </span>
          </div>

          {filteredMembers.length === 0 ? (
            <EmptyState searchQuery={searchQuery} />
          ) : (
            <div
              style={{
                background: "var(--bg-card, rgba(19, 26, 42, 0.75))",
                border: "1px solid var(--bg-card-border, rgba(255, 255, 255, 0.08))",
                borderRadius: "var(--radius-md, 12px)",
                overflow: "hidden",
                boxShadow: "0 10px 30px -10px rgba(0, 0, 0, 0.5)",
              }}
            >
              <div style={{ overflowX: "auto" }}>
                <table
                  style={{
                    width: "100%",
                    borderCollapse: "separate",
                    borderSpacing: 0,
                    fontSize: "0.875rem",
                  }}
                >
                  <thead>
                    <tr>
                      {["ID", "Name", "Email", "Role", "Active", "Auth User", "Tenant"].map((header) => (
                        <th
                          key={header}
                          style={{
                            padding: "12px 16px",
                            textAlign: "left",
                            fontWeight: "600",
                            fontSize: "0.75rem",
                            letterSpacing: "0.07em",
                            textTransform: "uppercase",
                            color: "rgba(255,255,255,0.4)",
                            borderBottom: "1px solid rgba(255,255,255,0.08)",
                            background: "rgba(255,255,255,0.02)",
                            whiteSpace: "nowrap",
                          }}
                        >
                          {header}
                        </th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {filteredMembers.map((m, idx) => (
                      <tr
                        key={m.id || idx}
                        style={{
                          transition: "background 0.15s ease",
                        }}
                        onMouseEnter={(e) =>
                          (e.currentTarget.style.background = "rgba(255,255,255,0.03)")
                        }
                        onMouseLeave={(e) =>
                          (e.currentTarget.style.background = "transparent")
                        }
                      >
                        {/* ID (UUID) */}
                        <td style={cellStyle}>
                          <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
                            <span
                              style={{
                                fontFamily: "monospace",
                                color: "rgba(255,255,255,0.45)",
                                fontSize: "0.78rem",
                              }}
                              title={m.id || "N/A"}
                            >
                              {m.id ? `${m.id.substring(0, 8)}...` : "—"}
                            </span>
                            {m.id && (
                              <button
                                type="button"
                                onClick={() => handleCopy(m.id, `id-${m.id}`)}
                                style={copyBtnStyle}
                                title="Copy full ID"
                              >
                                {copiedId === `id-${m.id}` ? "✓" : "📋"}
                              </button>
                            )}
                          </div>
                        </td>

                        {/* Name */}
                        <td style={cellStyle}>
                          <span style={{ color: "var(--text-main)", fontWeight: "600" }}>
                            {m.name || "—"}
                          </span>
                        </td>

                        {/* Email */}
                        <td style={cellStyle}>
                          {m.email ? (
                            <a
                              href={`mailto:${m.email}`}
                              style={{ color: "#818cf8", textDecoration: "none" }}
                            >
                              {m.email}
                            </a>
                          ) : (
                            <span style={{ color: "var(--text-muted)" }}>—</span>
                          )}
                        </td>

                        {/* Role */}
                        <td style={cellStyle}>
                          <RoleBadge role={m.role} />
                        </td>

                        {/* Active */}
                        <td style={cellStyle}>
                          <ActiveBadge active={m.is_active} />
                        </td>

                        {/* Auth User (UUID) */}
                        <td style={cellStyle}>
                          <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
                            <span
                              style={{
                                fontFamily: "monospace",
                                color: "rgba(255,255,255,0.4)",
                                fontSize: "0.78rem",
                              }}
                              title={m.auth_user || "N/A"}
                            >
                              {m.auth_user ? `${String(m.auth_user).substring(0, 8)}...` : "—"}
                            </span>
                            {m.auth_user && (
                              <button
                                type="button"
                                onClick={() => handleCopy(m.auth_user, `auth-${m.auth_user}`)}
                                style={copyBtnStyle}
                                title="Copy Auth User UUID"
                              >
                                {copiedId === `auth-${m.auth_user}` ? "✓" : "📋"}
                              </button>
                            )}
                          </div>
                        </td>

                        {/* Tenant (UUID) */}
                        <td style={cellStyle}>
                          <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
                            <span
                              style={{
                                fontFamily: "monospace",
                                color: "rgba(255,255,255,0.4)",
                                fontSize: "0.78rem",
                              }}
                              title={m.tenant || "N/A"}
                            >
                              {m.tenant ? `${String(m.tenant).substring(0, 8)}...` : "—"}
                            </span>
                            {m.tenant && (
                              <button
                                type="button"
                                onClick={() => handleCopy(m.tenant, `tenant-${m.tenant}`)}
                                style={copyBtnStyle}
                                title="Copy Tenant UUID"
                              >
                                {copiedId === `tenant-${m.tenant}` ? "✓" : "📋"}
                              </button>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
}

// ─── Component Helpers ─────────────────────────────────────────────────────────

function RoleBadge({ role }) {
  const r = String(role || "").toUpperCase();
  const configs = {
    ADMIN: {
      bg: "rgba(99, 102, 241, 0.18)",
      border: "rgba(99, 102, 241, 0.4)",
      color: "#a5b4fc",
    },
    DEVELOPER: {
      bg: "rgba(14, 165, 233, 0.18)",
      border: "rgba(14, 165, 233, 0.4)",
      color: "#7dd3fc",
    },
    VIEWER: {
      bg: "rgba(245, 158, 11, 0.18)",
      border: "rgba(245, 158, 11, 0.4)",
      color: "#fcd34d",
    },
  };

  const style = configs[r] || {
    bg: "rgba(255, 255, 255, 0.08)",
    border: "rgba(255, 255, 255, 0.15)",
    color: "#94a3b8",
  };

  return (
    <span
      style={{
        display: "inline-block",
        padding: "3px 10px",
        borderRadius: "20px",
        fontSize: "0.75rem",
        fontWeight: "600",
        letterSpacing: "0.04em",
        background: style.bg,
        border: `1px solid ${style.border}`,
        color: style.color,
      }}
    >
      {role || "—"}
    </span>
  );
}

function ActiveBadge({ active }) {
  const on = active === true || active === "true" || active === 1;
  return (
    <span
      style={{
        display: "inline-flex",
        alignItems: "center",
        gap: "6px",
        padding: "3px 10px",
        borderRadius: "20px",
        fontSize: "0.75rem",
        fontWeight: "600",
        background: on ? "rgba(16, 185, 129, 0.12)" : "rgba(239, 68, 68, 0.1)",
        border: `1px solid ${on ? "rgba(16, 185, 129, 0.3)" : "rgba(239, 68, 68, 0.25)"}`,
        color: on ? "#6ee7b7" : "#f87171",
      }}
    >
      <span
        style={{
          width: "6px",
          height: "6px",
          borderRadius: "50%",
          background: on ? "#10b981" : "#ef4444",
          boxShadow: on ? "0 0 6px #10b981" : "0 0 6px #ef4444",
        }}
      />
      {on ? "Active" : "Inactive"}
    </span>
  );
}

const cellStyle = {
  padding: "14px 16px",
  borderBottom: "1px solid rgba(255, 255, 255, 0.05)",
  verticalAlign: "middle",
};

const copyBtnStyle = {
  background: "transparent",
  border: "none",
  color: "rgba(255, 255, 255, 0.4)",
  cursor: "pointer",
  fontSize: "0.75rem",
  padding: "2px 4px",
  borderRadius: "4px",
  transition: "color 0.15s ease",
};

function LoadingState() {
  return (
    <div
      style={{
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        gap: "12px",
        color: "rgba(255, 255, 255, 0.5)",
        padding: "80px 0",
      }}
    >
      <span
        style={{
          width: "24px",
          height: "24px",
          borderRadius: "50%",
          border: "2px solid rgba(99, 102, 241, 0.3)",
          borderTopColor: "#6366f1",
          animation: "spin 0.8s linear infinite",
          display: "inline-block",
        }}
      />
      <span>Loading tenant members...</span>
      <style>{`@keyframes spin { to { transform: rotate(360deg); } }`}</style>
    </div>
  );
}

function ErrorState({ message, onRetry }) {
  return (
    <div
      style={{
        display: "flex",
        flexDirection: "column",
        alignItems: "flex-start",
        gap: "12px",
        padding: "20px 24px",
        borderRadius: "12px",
        background: "rgba(239, 68, 68, 0.1)",
        border: "1px solid rgba(239, 68, 68, 0.25)",
        color: "#f87171",
        maxWidth: "600px",
        margin: "30px 0",
      }}
    >
      <div style={{ display: "flex", alignItems: "center", gap: "8px", fontWeight: "600" }}>
        <span>⚠️</span>
        <span>Failed to load tenant members</span>
      </div>
      <div style={{ fontSize: "0.85rem", opacity: 0.9 }}>{message}</div>
      {onRetry && (
        <button
          onClick={onRetry}
          className="btn-secondary"
          style={{ fontSize: "0.8rem", padding: "6px 12px", marginTop: "4px" }}
        >
          ↻ Try Again
        </button>
      )}
    </div>
  );
}

function EmptyState({ searchQuery }) {
  return (
    <div
      className="onboarding-card"
      style={{
        textAlign: "center",
        padding: "60px 40px",
        color: "rgba(255, 255, 255, 0.4)",
        fontSize: "0.9rem",
        maxWidth: "520px",
        margin: "40px auto 0",
      }}
    >
      <div style={{ fontSize: "2.5rem", marginBottom: "12px" }}>🏢</div>
      <h3 style={{ fontSize: "1.1rem", fontWeight: "600", color: "var(--text-main)", marginBottom: "6px" }}>
        {searchQuery ? "No matching members found" : "No tenant members found"}
      </h3>
      <p style={{ margin: 0, fontSize: "0.85rem", color: "var(--text-muted)" }}>
        {searchQuery
          ? `No team members matched the search "${searchQuery}". Try a different keyword.`
          : "No member records were returned by the tenant-member service."}
      </p>
    </div>
  );
}
