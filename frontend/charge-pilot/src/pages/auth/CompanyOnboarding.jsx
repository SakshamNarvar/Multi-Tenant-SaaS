import { useState, useEffect } from "react";

const INITIAL_FORM_STATE = {
  name: "",
  contact_email: "",
  country: "",
  timezone: "",
  currency: "",
  billing_address: "",
  contact_number: "",
  website: "",
  email_domain: "",
};

export default function CompanyOnboarding({ onNavigate }) {
  const [formData, setFormData] = useState(INITIAL_FORM_STATE);
  const [status, setStatus] = useState("idle"); // 'idle' | 'loading' | 'success' | 'failure'
  const [countdown, setCountdown] = useState(null);

  useEffect(() => {
    if (countdown === null) return;

    if (countdown <= 0) {
      if (onNavigate) {
        onNavigate("/login");
      } else {
        window.history.pushState({}, "", "/login");
        window.dispatchEvent(new PopStateEvent("popstate"));
      }
      return;
    }

    const timer = setTimeout(() => {
      setCountdown((prev) => prev - 1);
    }, 1000);

    return () => clearTimeout(timer);
  }, [countdown, onNavigate]);

  function handleChange(e) {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setStatus("loading");

    try {
      const response = await fetch("http://localhost:22468/tenant/v1/tenant-signup", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(formData),
      });

      if (response.ok) {
        setStatus("success");
        setCountdown(4);
      } else {
        setStatus("failure");
      }
    } catch (err) {
      console.error("Signup error:", err);
      setStatus("failure");
    }
  }

  return (
    <div className="page-container">
      <div className="onboarding-card">
        <div className="header-badge">
          <span className="header-badge-dot"></span>
          Tenant Setup
        </div>
        <h1 className="onboarding-title">Company Onboarding</h1>
        <p className="onboarding-subtitle">
          Register your organization to set up your dedicated workspace and tenant account.
        </p>

        <form onSubmit={handleSubmit} id="onboarding-form">
          <div className="form-grid">
            <div className="form-group full-width">
              <label className="form-label" htmlFor="name">
                Company Name *
              </label>
              <input
                id="name"
                name="name"
                className="form-input"
                type="text"
                placeholder="Acme Corporation"
                value={formData.name}
                onChange={handleChange}
                required
                disabled={status === "loading" || status === "success"}
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="contact_email">
                Contact Email *
              </label>
              <input
                id="contact_email"
                name="contact_email"
                className="form-input"
                type="email"
                placeholder="admin@acme.com"
                value={formData.contact_email}
                onChange={handleChange}
                required
                disabled={status === "loading" || status === "success"}
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="contact_number">
                Contact Number
              </label>
              <input
                id="contact_number"
                name="contact_number"
                className="form-input"
                type="tel"
                placeholder="+1 (555) 000-0000"
                value={formData.contact_number}
                onChange={handleChange}
                disabled={status === "loading" || status === "success"}
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="website">
                Website
              </label>
              <input
                id="website"
                name="website"
                className="form-input"
                type="url"
                placeholder="https://acme.com"
                value={formData.website}
                onChange={handleChange}
                disabled={status === "loading" || status === "success"}
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="email_domain">
                Email Domain
              </label>
              <input
                id="email_domain"
                name="email_domain"
                className="form-input"
                type="text"
                placeholder="acme.com"
                value={formData.email_domain}
                onChange={handleChange}
                disabled={status === "loading" || status === "success"}
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="country">
                Country
              </label>
              <input
                id="country"
                name="country"
                className="form-input"
                type="text"
                placeholder="United States"
                value={formData.country}
                onChange={handleChange}
                disabled={status === "loading" || status === "success"}
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="timezone">
                Timezone
              </label>
              <input
                id="timezone"
                name="timezone"
                className="form-input"
                type="text"
                placeholder="America/New_York (UTC-5)"
                value={formData.timezone}
                onChange={handleChange}
                disabled={status === "loading" || status === "success"}
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="currency">
                Currency
              </label>
              <input
                id="currency"
                name="currency"
                className="form-input"
                type="text"
                placeholder="USD"
                value={formData.currency}
                onChange={handleChange}
                disabled={status === "loading" || status === "success"}
              />
            </div>

            <div className="form-group full-width">
              <label className="form-label" htmlFor="billing_address">
                Billing Address
              </label>
              <input
                id="billing_address"
                name="billing_address"
                className="form-input"
                type="text"
                placeholder="123 Market St, Suite 400, San Francisco, CA"
                value={formData.billing_address}
                onChange={handleChange}
                disabled={status === "loading" || status === "success"}
              />
            </div>
          </div>

          <div className="action-row">
            <button
              id="submit-tenant-btn"
              type="submit"
              className="submit-button"
              disabled={status === "loading" || status === "success"}
            >
              {status === "loading" ? (
                <>
                  <span className="spinner" />
                  <span>Submitting...</span>
                </>
              ) : status === "success" ? (
                <span>Setup Completed</span>
              ) : (
                <span>Complete Onboarding</span>
              )}
            </button>

            {status === "success" && (
              <div className="status-alert success" id="status-success-msg" style={{ flexDirection: "column", alignItems: "flex-start", gap: "6px" }}>
                <div style={{ display: "flex", alignItems: "center", gap: "8px", width: "100%" }}>
                  <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                  </svg>
                  <span style={{ fontWeight: 600 }}>Onboarding successful! Your tenant setup has completed.</span>
                </div>
                <div style={{ paddingLeft: "24px", color: "var(--text-main)", fontSize: "0.85rem" }}>
                  A temporary password has been sent to your registered contact email.
                </div>
                {countdown !== null && (
                  <div style={{ paddingLeft: "24px", color: "#a5b4fc", fontSize: "0.85rem", fontWeight: 600 }}>
                    Redirecting to login page in {countdown}...
                  </div>
                )}
              </div>
            )}

            {status === "failure" && (
              <div className="status-alert error" id="status-failure-msg">
                <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                </svg>
                <span>Onboarding failed. Please verify your details and try again.</span>
              </div>
            )}
          </div>
        </form>
      </div>
    </div>
  );
}
