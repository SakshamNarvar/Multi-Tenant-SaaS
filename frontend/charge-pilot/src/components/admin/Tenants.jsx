import { useState, useEffect } from "react";
import { useAuth } from "../../context/AuthContext.jsx";

export default function Tenants() {
  const { authFetch } = useAuth();
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    authFetch("http://localhost:22468/system-admin/tenant/all")
      .then(r => { if (!r.ok) throw new Error(`Status ${r.status}`); return r.json(); })
      .then(setRows).catch(e => setError(e.message)).finally(() => setLoading(false));
  }, [authFetch]);

  const cols = ["ID","Name","Contact Email","Country","Timezone","Currency","Billing Address","Contact No.","Website","Email Domain","Logo","Status","Onboarded"];

  return (
    <Page icon="🏗️" title="Tenants" subtitle="All tenant organizations on the platform." count={rows.length} loading={loading} error={error} empty={rows.length === 0}>
      <Table cols={cols}>
        {rows.map((r, i) => (
          <tr key={r.id ?? i} onMouseEnter={hoverOn} onMouseLeave={hoverOff}>
            <td style={cs}><Mono>{r.id}</Mono></td>
            <td style={cs}><Bold>{r.name}</Bold></td>
            <td style={cs}><span style={{ color:"#e2e8f0" }}>{r.contact_email ?? "—"}</span></td>
            <td style={cs}><Muted>{r.country ?? "—"}</Muted></td>
            <td style={cs}><Muted>{r.timezone ?? "—"}</Muted></td>
            <td style={cs}><Pill>{r.currency ?? "—"}</Pill></td>
            <td style={cs}><Muted>{r.billing_address ?? "—"}</Muted></td>
            <td style={cs}><Muted>{r.contact_number ?? "—"}</Muted></td>
            <td style={cs}>{r.website
              ? <a href={r.website} target="_blank" rel="noreferrer" style={{ color:"#818cf8", fontSize:"0.8rem", textDecoration:"underline" }}>{r.website}</a>
              : <Muted>—</Muted>}
            </td>
            <td style={cs}><Muted>{r.email_domain ?? "—"}</Muted></td>
            <td style={cs}>{r.logo_url
              ? <a href={r.logo_url} target="_blank" rel="noreferrer" style={{ color:"#818cf8", fontSize:"0.8rem", textDecoration:"underline" }}>View</a>
              : <Muted>—</Muted>}
            </td>
            <td style={cs}><StatusBadge status={r.status} /></td>
            <td style={cs}><Muted>{fmtDate(r.onboarding_date)}</Muted></td>
          </tr>
        ))}
      </Table>
    </Page>
  );
}

const cs = { padding:"13px 16px", borderBottom:"1px solid rgba(255,255,255,0.05)", verticalAlign:"middle" };
const hoverOn  = e => e.currentTarget.style.background = "rgba(255,255,255,0.03)";
const hoverOff = e => e.currentTarget.style.background = "transparent";
const fmtDate  = v => v ? new Date(v).toLocaleString() : "—";

const Mono = ({ children }) => <span style={{ fontFamily:"monospace", fontSize:"0.78rem", color:"rgba(255,255,255,0.4)" }}>{children ?? "—"}</span>;
const Bold = ({ children }) => <span style={{ color:"#e2e8f0", fontWeight:600 }}>{children ?? "—"}</span>;
const Muted = ({ children }) => <span style={{ color:"rgba(255,255,255,0.45)", fontSize:"0.82rem" }}>{children ?? "—"}</span>;
const Pill = ({ children }) => (
  <span style={{ display:"inline-block", padding:"3px 10px", borderRadius:"20px", fontSize:"0.75rem", fontWeight:600,
    background:"rgba(255,255,255,0.07)", border:"1px solid rgba(255,255,255,0.12)", color:"#94a3b8" }}>{children ?? "—"}</span>
);

function StatusBadge({ status }) {
  const map = {
    ACTIVE:    { bg:"rgba(16,185,129,0.12)", border:"rgba(16,185,129,0.3)",  text:"#6ee7b7" },
    INACTIVE:  { bg:"rgba(239,68,68,0.1)",   border:"rgba(239,68,68,0.25)",  text:"#f87171" },
    SUSPENDED: { bg:"rgba(245,158,11,0.12)", border:"rgba(245,158,11,0.3)",  text:"#fcd34d" },
  };
  const s = map[status] ?? { bg:"rgba(255,255,255,0.06)", border:"rgba(255,255,255,0.12)", text:"#94a3b8" };
  return (
    <span style={{ display:"inline-block", padding:"3px 10px", borderRadius:20, fontSize:"0.75rem", fontWeight:600,
      background:s.bg, border:`1px solid ${s.border}`, color:s.text }}>{status ?? "—"}</span>
  );
}

function Table({ cols, children }) {
  return (
    <div style={{ overflowX:"auto" }}>
      <table style={{ width:"100%", borderCollapse:"separate", borderSpacing:0, fontSize:"0.875rem" }}>
        <thead><tr>{cols.map(h => <th key={h} style={{ padding:"12px 16px", textAlign:"left", fontWeight:600, fontSize:"0.72rem",
          letterSpacing:"0.07em", textTransform:"uppercase", color:"rgba(255,255,255,0.35)",
          borderBottom:"1px solid rgba(255,255,255,0.08)", background:"rgba(255,255,255,0.02)", whiteSpace:"nowrap" }}>{h}</th>)}</tr></thead>
        <tbody>{children}</tbody>
      </table>
    </div>
  );
}
function Page({ icon, title, subtitle, count, loading, error, empty, children }) {
  return (
    <div style={{ padding:"36px 40px", minHeight:"100vh" }}>
      <div style={{ marginBottom:28 }}>
        <div style={{ display:"flex", alignItems:"center", gap:12, marginBottom:6 }}>
          <span style={{ fontSize:"1.8rem" }}>{icon}</span>
          <h1 style={{ fontSize:"1.75rem", fontWeight:800, letterSpacing:"-0.03em",
            background:"linear-gradient(135deg, #6366f1 0%, #a855f7 60%, #ec4899 100%)",
            WebkitBackgroundClip:"text", WebkitTextFillColor:"transparent", margin:0 }}>{title}</h1>
        </div>
        <p style={{ color:"rgba(255,255,255,0.4)", margin:0, fontSize:"0.9rem" }}>{subtitle}</p>
      </div>
      {loading && <Spinner />}
      {error && <ErrBox msg={error} />}
      {!loading && !error && <>
        <div style={{ marginBottom:16 }}>
          <span style={{ display:"inline-block", padding:"4px 12px", borderRadius:20,
            background:"rgba(99,102,241,0.15)", border:"1px solid rgba(99,102,241,0.3)", color:"#a5b4fc", fontSize:"0.8rem", fontWeight:600 }}>
            {count} {count === 1 ? "record" : "records"} found
          </span>
        </div>
        {empty ? <EmptyBox /> : children}
      </>}
    </div>
  );
}
const Spinner = () => (
  <div style={{ display:"flex", alignItems:"center", gap:12, color:"rgba(255,255,255,0.4)", padding:"40px 0" }}>
    <span style={{ width:20, height:20, borderRadius:"50%", border:"2px solid rgba(99,102,241,0.3)", borderTopColor:"#6366f1",
      animation:"spin 0.8s linear infinite", display:"inline-block" }} />
    Loading...<style>{`@keyframes spin{to{transform:rotate(360deg)}}`}</style>
  </div>
);
const ErrBox = ({ msg }) => (
  <div style={{ display:"flex", gap:12, padding:"16px 20px", borderRadius:12,
    background:"rgba(239,68,68,0.1)", border:"1px solid rgba(239,68,68,0.25)", color:"#f87171", maxWidth:500 }}>
    ⚠️ <div><div style={{ fontWeight:600 }}>Failed to load data</div><div style={{ fontSize:"0.85rem", opacity:0.8 }}>{msg}</div></div>
  </div>
);
const EmptyBox = () => (
  <div style={{ textAlign:"center", padding:"60px 40px", color:"rgba(255,255,255,0.25)", fontSize:"0.9rem" }}>
    <div style={{ fontSize:"2.5rem", marginBottom:12 }}>🔍</div>No records found.
  </div>
);
