export default function Payments() {
  return <WelcomeScreen title="Payments" icon="💳" description="Monitor and reconcile all payments processed on the platform." />;
}

function WelcomeScreen({ title, icon, description }) {
  return (
    <div style={{
      display: "flex",
      flexDirection: "column",
      alignItems: "center",
      justifyContent: "center",
      height: "100%",
      minHeight: "100vh",
      gap: "16px",
      padding: "40px",
      textAlign: "center",
    }}>
      <div style={{ fontSize: "3.5rem", marginBottom: "8px" }}>{icon}</div>
      <h1 style={{
        fontSize: "2rem",
        fontWeight: "800",
        letterSpacing: "-0.03em",
        background: "linear-gradient(135deg, #6366f1 0%, #a855f7 60%, #ec4899 100%)",
        WebkitBackgroundClip: "text",
        WebkitTextFillColor: "transparent",
        margin: 0,
      }}>
        {title}
      </h1>
      <p style={{ color: "rgba(255,255,255,0.4)", fontSize: "1rem", maxWidth: "380px", margin: 0 }}>
        {description}
      </p>
    </div>
  );
}
