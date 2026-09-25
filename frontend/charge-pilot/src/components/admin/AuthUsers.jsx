import { useState, useEffect } from "react";
import { useAuth } from "../../context/AuthContext.jsx";

export default function AuthUsers() {
  const { authFetch } = useAuth();
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchUsers = async () => {
      try {
        setLoading(true);
        setError(null);
        const res = await authFetch("http://localhost:22468/system-admin/auth-users/all");
        if (!res.ok) throw new Error(`Server returned ${res.status}`);
        const data = await res.json();
        setUsers(data);
      } catch (err) {
        setError(err.message || "Failed to load auth users.");
      } finally {
        setLoading(false);
      }
    };
    fetchUsers();
  }, [authFetch]);

  return (
    <div style={{ padding: "36px 40px", minHeight: "100vh" }}>
      {/* Header */}
      <div style={{ marginBottom: "28px" }}>
        <div style={{ display: "flex", alignItems: "center", gap: "12px", marginBottom: "6px" }}>
          <span style={{ fontSize: "1.8rem" }}>👤</span>
          <h1 style={{
            fontSize: "1.75rem",
            fontWeight: "800",
            letterSpacing: "-0.03em",
            background: "linear-gradient(135deg, #6366f1 0%, #a855f7 60%, #ec4899 100%)",
            WebkitBackgroundClip: "text",
            WebkitTextFillColor: "transparent",
            margin: 0,
          }}>
            Auth Users
          </h1>
        </div>
        <p style={{ color: "rgba(255,255,255,0.4)", margin: 0, fontSize: "0.9rem" }}>
          All authenticated users registered in the system.
        </p>
      </div>

      {/* States */}
      {loading && <LoadingState />}
      {error && <ErrorState message={error} />}

      {!loading && !error && (
        <>
          {/* Count badge */}
          <div style={{ marginBottom: "16px" }}>
            <span style={{
              display: "inline-block",
              padding: "4px 12px",
              borderRadius: "20px",
              background: "rgba(99,102,241,0.15)",
              border: "1px solid rgba(99,102,241,0.3)",
              color: "#a5b4fc",
              fontSize: "0.8rem",
              fontWeight: "600",
            }}>
              {users.length} {users.length === 1 ? "user" : "users"} found
            </span>
          </div>

          {users.length === 0 ? (
            <EmptyState />
          ) : (
            <div style={{ overflowX: "auto" }}>
              <table style={{
                width: "100%",
                borderCollapse: "separate",
                borderSpacing: 0,
                fontSize: "0.875rem",
              }}>
                <thead>
                  <tr>
                    {["ID", "Email", "Plain Password", "Role"].map((h) => (
                      <th key={h} style={{
                        padding: "12px 16px",
                        textAlign: "left",
                        fontWeight: "600",
                        fontSize: "0.75rem",
                        letterSpacing: "0.07em",
                        textTransform: "uppercase",
                        color: "rgba(255,255,255,0.35)",
                        borderBottom: "1px solid rgba(255,255,255,0.08)",
                        background: "rgba(255,255,255,0.02)",
                        whiteSpace: "nowrap",
                      }}>
                        {h}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody>
                  {users.map((user, idx) => (
                    <tr key={user.id ?? idx}
                      style={{ transition: "background 0.15s" }}
                      onMouseEnter={(e) => e.currentTarget.style.background = "rgba(255,255,255,0.03)"}
                      onMouseLeave={(e) => e.currentTarget.style.background = "transparent"}
                    >
                      <td style={cellStyle}>
                        <span style={{ fontFamily: "monospace", color: "rgba(255,255,255,0.45)", fontSize: "0.78rem" }}>
                          {user.id}
                        </span>
                      </td>
                      <td style={cellStyle}>
                        <span style={{ color: "#e2e8f0", fontWeight: "500" }}>{user.email}</span>
                      </td>
                      <td style={cellStyle}>
                        <code style={{
                          background: "rgba(255,255,255,0.06)",
                          padding: "3px 8px",
                          borderRadius: "6px",
                          fontSize: "0.82rem",
                          color: "#94a3b8",
                          letterSpacing: "0.02em",
                        }}>
                          {user.plain_password ?? "—"}
                        </code>
                      </td>
                      <td style={cellStyle}>
                        <RoleBadge role={user.role} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}
    </div>
  );
}

// ─── Role badge ───────────────────────────────────────────────────────────────
function RoleBadge({ role }) {
  const colors = {
    SYSTEM_ADMIN: { bg: "rgba(99,102,241,0.18)", border: "rgba(99,102,241,0.4)", text: "#a5b4fc" },
    TENANT_ADMIN: { bg: "rgba(168,85,247,0.18)", border: "rgba(168,85,247,0.4)", text: "#d8b4fe" },
    MEMBER:       { bg: "rgba(16,185,129,0.15)", border: "rgba(16,185,129,0.35)", text: "#6ee7b7" },
  };
  const style = colors[role] ?? { bg: "rgba(255,255,255,0.08)", border: "rgba(255,255,255,0.15)", text: "#94a3b8" };
  return (
    <span style={{
      display: "inline-block",
      padding: "3px 10px",
      borderRadius: "20px",
      fontSize: "0.75rem",
      fontWeight: "600",
      letterSpacing: "0.04em",
      background: style.bg,
      border: `1px solid ${style.border}`,
      color: style.text,
    }}>
      {role ?? "—"}
    </span>
  );
}

// ─── Shared helpers ───────────────────────────────────────────────────────────
const cellStyle = {
  padding: "14px 16px",
  borderBottom: "1px solid rgba(255,255,255,0.05)",
  verticalAlign: "middle",
};

function LoadingState() {
  return (
    <div style={{ display: "flex", alignItems: "center", gap: "12px", color: "rgba(255,255,255,0.4)", padding: "40px 0" }}>
      <span style={{
        width: "20px", height: "20px", borderRadius: "50%",
        border: "2px solid rgba(99,102,241,0.3)", borderTopColor: "#6366f1",
        animation: "spin 0.8s linear infinite", display: "inline-block",
      }} />
      Loading...
      <style>{`@keyframes spin { to { transform: rotate(360deg); } }`}</style>
    </div>
  );
}

function ErrorState({ message }) {
  return (
    <div style={{
      display: "flex", alignItems: "flex-start", gap: "12px",
      padding: "16px 20px", borderRadius: "12px",
      background: "rgba(239,68,68,0.1)", border: "1px solid rgba(239,68,68,0.25)",
      color: "#f87171", maxWidth: "500px",
    }}>
      <span style={{ flexShrink: 0 }}>⚠️</span>
      <div>
        <div style={{ fontWeight: "600", marginBottom: "2px" }}>Failed to load data</div>
        <div style={{ fontSize: "0.85rem", opacity: 0.8 }}>{message}</div>
      </div>
    </div>
  );
}

function EmptyState() {
  return (
    <div style={{
      textAlign: "center", padding: "60px 40px",
      color: "rgba(255,255,255,0.25)", fontSize: "0.9rem",
    }}>
      <div style={{ fontSize: "2.5rem", marginBottom: "12px" }}>🔍</div>
      No auth users found.
    </div>
  );
}
