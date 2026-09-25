import { useState, useEffect, useCallback } from "react";
import { useAuth } from "../../context/AuthContext.jsx";

export default function PlanTable() {
  const { authFetch } = useAuth();
  const [plans, setPlans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchQuery, setSearchQuery] = useState("");
  const [copiedId, setCopiedId] = useState(null);
  const [hoveredRowId, setHoveredRowId] = useState(null);

  // Create Plan Modal state
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [formData, setFormData] = useState({
    name: "",
    price: "",
    billing_cycle: "MONTHLY",
  });
  const [createLoading, setCreateLoading] = useState(false);
  const [createError, setCreateError] = useState(null);
  const [createSuccess, setCreateSuccess] = useState(null);

  // Edit Plan Modal state
  const [editingPlan, setEditingPlan] = useState(null);
  const [editFormData, setEditFormData] = useState({
    name: "",
    price: "",
    billing_cycle: "MONTHLY",
  });
  const [editLoading, setEditLoading] = useState(false);
  const [editError, setEditError] = useState(null);
  const [editSuccess, setEditSuccess] = useState(null);

  // Delete Plan Modal state
  const [planToDelete, setPlanToDelete] = useState(null);
  const [deleteLoading, setDeleteLoading] = useState(false);
  const [deleteError, setDeleteError] = useState(null);

  const fetchPlans = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const res = await authFetch("http://localhost:22468/plan/v1");

      if (!res.ok) {
        const errText = await res.text().catch(() => "");
        throw new Error(errText || `Server returned status ${res.status}`);
      }

      const data = await res.json();
      const list = Array.isArray(data)
        ? data
        : data?.plans || data?.content || data?.data || [];
      setPlans(list);
    } catch (err) {
      console.error("Error fetching plans:", err);
      setError(err.message || "Failed to load plans.");
    } finally {
      setLoading(false);
    }
  }, [authFetch]);

  useEffect(() => {
    fetchPlans();
  }, [fetchPlans]);

  const handleOpenModal = () => {
    setFormData({ name: "", price: "", billing_cycle: "MONTHLY" });
    setCreateError(null);
    setCreateSuccess(null);
    setIsCreateModalOpen(true);
  };

  const handleCloseModal = () => {
    if (createLoading) return;
    setIsCreateModalOpen(false);
    setCreateError(null);
    setCreateSuccess(null);
  };

  // Close modal on Escape key
  useEffect(() => {
    if (!isCreateModalOpen && !editingPlan && !planToDelete) return;
    const handleKeyDown = (e) => {
      if (e.key === "Escape") {
        if (isCreateModalOpen && !createLoading) setIsCreateModalOpen(false);
        if (editingPlan && !editLoading) setEditingPlan(null);
        if (planToDelete && !deleteLoading) setPlanToDelete(null);
      }
    };
    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [isCreateModalOpen, createLoading, editingPlan, editLoading, planToDelete, deleteLoading]);

  // Open edit modal
  const handleOpenEditModal = (plan) => {
    setEditingPlan(plan);
    setEditFormData({
      name: plan.name || "",
      price: plan.price != null ? plan.price : "",
      billing_cycle: plan.billing_cycle || "MONTHLY",
    });
    setEditError(null);
    setEditSuccess(null);
  };

  const handleCloseEditModal = () => {
    if (editLoading) return;
    setEditingPlan(null);
    setEditError(null);
    setEditSuccess(null);
  };

  // Submit edit plan
  const handleSaveEditPlan = async (e) => {
    e.preventDefault();
    if (!editingPlan) return;

    setEditLoading(true);
    setEditError(null);
    setEditSuccess(null);

    const priceNum = parseFloat(editFormData.price);
    if (isNaN(priceNum) || priceNum < 0) {
      setEditError("Please enter a valid non-negative price.");
      setEditLoading(false);
      return;
    }

    const payload = {
      name: editFormData.name.trim(),
      price: priceNum,
      billing_cycle: editFormData.billing_cycle,
    };

    try {
      const res = await authFetch(`http://localhost:22468/plan/v1/${editingPlan.id}`, {
        method: "PATCH",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(payload),
      });

      if (res.ok) {
        setEditSuccess("Plan updated successfully!");
        fetchPlans();
        setTimeout(() => {
          setEditingPlan(null);
          setEditSuccess(null);
        }, 900);
      } else {
        const errText = await res.text().catch(() => "");
        setEditError(errText || `Failed to update plan (Status ${res.status})`);
      }
    } catch (err) {
      console.error("Error updating plan:", err);
      setEditError(err.message || "Failed to reach server to update plan.");
    } finally {
      setEditLoading(false);
    }
  };

  // Open delete modal
  const handleOpenDeleteModal = (plan) => {
    setPlanToDelete(plan);
    setDeleteError(null);
  };

  const handleCloseDeleteModal = () => {
    if (deleteLoading) return;
    setPlanToDelete(null);
    setDeleteError(null);
  };

  // Confirm delete plan
  const handleConfirmDelete = async () => {
    if (!planToDelete) return;

    setDeleteLoading(true);
    setDeleteError(null);

    try {
      const res = await authFetch(
        `http://localhost:22468/plan/v1/admin/${planToDelete.id}/archive`,
        {
          method: "DELETE",
        }
      );

      if (res.ok) {
        fetchPlans();
        setPlanToDelete(null);
      } else {
        const errText = await res.text().catch(() => "");
        setDeleteError(errText || `Failed to delete plan (Status ${res.status})`);
      }
    } catch (err) {
      console.error("Error deleting plan:", err);
      setDeleteError(err.message || "Failed to reach server to delete plan.");
    } finally {
      setDeleteLoading(false);
    }
  };

  // Submit new plan
  const handleCreatePlan = async (e) => {
    e.preventDefault();
    setCreateLoading(true);
    setCreateError(null);
    setCreateSuccess(null);

    const priceNum = parseFloat(formData.price);
    if (isNaN(priceNum) || priceNum < 0) {
      setCreateError("Please enter a valid non-negative price.");
      setCreateLoading(false);
      return;
    }

    const payload = {
      name: formData.name.trim(),
      price: priceNum,
      billing_cycle: formData.billing_cycle,
    };

    try {
      const res = await authFetch("http://localhost:22468/plan/v1", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(payload),
      });

      if (res.ok) {
        setCreateSuccess("Plan created successfully!");
        setFormData({ name: "", price: "", billing_cycle: "MONTHLY" });
        fetchPlans();
        setTimeout(() => {
          setIsCreateModalOpen(false);
          setCreateSuccess(null);
        }, 900);
      } else {
        const errText = await res.text().catch(() => "");
        setCreateError(errText || `Failed to create plan (Status ${res.status})`);
      }
    } catch (err) {
      console.error("Error creating plan:", err);
      setCreateError(err.message || "Failed to reach server to create plan.");
    } finally {
      setCreateLoading(false);
    }
  };

  const handleCopy = (text, key) => {
    if (!text) return;
    navigator.clipboard.writeText(text);
    setCopiedId(key);
    setTimeout(() => setCopiedId(null), 1800);
  };

  const formatDate = (dateStr) => {
    if (!dateStr) return "—";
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

  const formatPrice = (price) => {
    if (price === null || price === undefined) return "—";
    const num = Number(price);
    if (!isNaN(num)) {
      return `$${num.toFixed(2)}`;
    }
    return `$${price}`;
  };

  // Filter plans based on search query
  const filteredPlans = plans.filter((p) => {
    if (!searchQuery.trim()) return true;
    const query = searchQuery.toLowerCase();
    const name = String(p.name || "").toLowerCase();
    const cycle = String(p.billing_cycle || "").toLowerCase();
    const id = String(p.id || "").toLowerCase();
    const tenant = String(p.tenant || "").toLowerCase();
    const price = String(p.price || "").toLowerCase();

    return (
      name.includes(query) ||
      cycle.includes(query) ||
      id.includes(query) ||
      tenant.includes(query) ||
      price.includes(query)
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
            <span style={{ fontSize: "1.8rem" }}>📋</span>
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
              Plans
            </h1>
          </div>
          <p style={{ color: "rgba(255,255,255,0.45)", margin: 0, fontSize: "0.9rem" }}>
            Available subscription tiers, pricing plans, and billing configurations.
          </p>
        </div>

        {/* Action Controls */}
        <div style={{ display: "flex", alignItems: "center", gap: "10px", flexWrap: "wrap" }}>
          <div style={{ position: "relative" }}>
            <input
              type="text"
              placeholder="Search plans..."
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
            id="refresh-plans-btn"
            onClick={fetchPlans}
            disabled={loading}
            className="btn-secondary"
            style={{ padding: "8px 14px", fontSize: "0.85rem" }}
            title="Reload plans from server"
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

          <button
            id="create-plan-btn"
            onClick={handleOpenModal}
            className="btn-primary-sm"
            style={{
              padding: "8px 16px",
              fontSize: "0.85rem",
              display: "flex",
              alignItems: "center",
              gap: "6px",
              cursor: "pointer",
              fontWeight: "600",
            }}
            title="Create New Plan"
          >
            <span style={{ fontSize: "1.2rem", lineHeight: 1, fontWeight: "bold" }}>+</span>
            <span>New Plan</span>
          </button>
        </div>
      </div>

      {/* Content Area */}
      {loading ? (
        <LoadingState />
      ) : error ? (
        <ErrorState message={error} onRetry={fetchPlans} />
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
              {filteredPlans.length} {filteredPlans.length === 1 ? "plan" : "plans"}
              {searchQuery ? ` matching "${searchQuery}"` : " total"}
            </span>
          </div>

          {filteredPlans.length === 0 ? (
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
                      {["ID", "Name", "Price", "Billing Cycle", "Status", "Created At", "Tenant", ""].map((header, hIdx) => (
                        <th
                          key={header || `col-${hIdx}`}
                          style={{
                            padding: "12px 16px",
                            textAlign: hIdx === 7 ? "right" : "left",
                            fontWeight: "600",
                            fontSize: "0.75rem",
                            letterSpacing: "0.07em",
                            textTransform: "uppercase",
                            color: "rgba(255,255,255,0.4)",
                            borderBottom: "1px solid rgba(255,255,255,0.08)",
                            background: "rgba(255,255,255,0.02)",
                            whiteSpace: "nowrap",
                            width: hIdx === 7 ? "130px" : "auto",
                          }}
                        >
                          {header}
                        </th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {filteredPlans.map((p, idx) => {
                      const rowKey = p.id || idx;
                      const isHovered = hoveredRowId === rowKey;
                      return (
                        <tr
                          key={rowKey}
                          style={{
                            transition: "background 0.15s ease",
                          }}
                          onMouseEnter={(e) => {
                            e.currentTarget.style.background = "rgba(255,255,255,0.03)";
                            setHoveredRowId(rowKey);
                          }}
                          onMouseLeave={(e) => {
                            e.currentTarget.style.background = "transparent";
                            setHoveredRowId((curr) => (curr === rowKey ? null : curr));
                          }}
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
                                title={p.id || "N/A"}
                              >
                                {p.id ? `${p.id.substring(0, 8)}...` : "—"}
                              </span>
                              {p.id && (
                                <button
                                  type="button"
                                  onClick={() => handleCopy(p.id, `id-${p.id}`)}
                                  style={copyBtnStyle}
                                  title="Copy full Plan ID"
                                >
                                  {copiedId === `id-${p.id}` ? "✓" : "📋"}
                                </button>
                              )}
                            </div>
                          </td>

                          {/* Name */}
                          <td style={cellStyle}>
                            <span style={{ color: "var(--text-main)", fontWeight: "600" }}>
                              {p.name || "—"}
                            </span>
                          </td>

                          {/* Price */}
                          <td style={cellStyle}>
                            <span
                              style={{
                                color: "#34d399",
                                fontWeight: "700",
                                fontSize: "0.92rem",
                                fontFamily: "monospace",
                              }}
                            >
                              {formatPrice(p.price)}
                            </span>
                          </td>

                          {/* Billing Cycle */}
                          <td style={cellStyle}>
                            <CycleBadge cycle={p.billing_cycle} />
                          </td>

                          {/* Status (is_archived) */}
                          <td style={cellStyle}>
                            <ArchivedBadge isArchived={p.is_archived} />
                          </td>

                          {/* Created At */}
                          <td style={cellStyle}>
                            <span style={{ color: "rgba(255, 255, 255, 0.5)", fontSize: "0.82rem" }}>
                              {formatDate(p.created_at)}
                            </span>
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
                                title={p.tenant || "N/A"}
                              >
                                {p.tenant ? `${String(p.tenant).substring(0, 8)}...` : "—"}
                              </span>
                              {p.tenant && (
                                <button
                                  type="button"
                                  onClick={() => handleCopy(p.tenant, `tenant-${p.tenant}`)}
                                  style={copyBtnStyle}
                                  title="Copy Tenant UUID"
                                >
                                  {copiedId === `tenant-${p.tenant}` ? "✓" : "📋"}
                                </button>
                              )}
                            </div>
                          </td>

                          {/* Hover Action Buttons: Edit & Delete */}
                          <td style={{ ...cellStyle, textAlign: "right", paddingRight: "16px", width: "130px" }}>
                            <div
                              style={{
                                display: "flex",
                                alignItems: "center",
                                justifyContent: "flex-end",
                                gap: "8px",
                                opacity: isHovered ? 1 : 0,
                                pointerEvents: isHovered ? "auto" : "none",
                                transition: "opacity 0.15s ease",
                              }}
                            >
                              <button
                                id={`edit-plan-btn-${p.id || idx}`}
                                onClick={() => handleOpenEditModal(p)}
                                className="btn-secondary"
                                style={{
                                  padding: "4px 8px",
                                  fontSize: "0.78rem",
                                  borderRadius: "6px",
                                  background: "rgba(99, 102, 241, 0.15)",
                                  border: "1px solid rgba(99, 102, 241, 0.35)",
                                  color: "#a5b4fc",
                                  cursor: "pointer",
                                  display: "inline-flex",
                                  alignItems: "center",
                                  gap: "4px",
                                }}
                                title="Edit Plan"
                              >
                                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                  <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" />
                                  <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z" />
                                </svg>
                                <span>Edit</span>
                              </button>

                              <button
                                id={`delete-plan-btn-${p.id || idx}`}
                                onClick={() => handleOpenDeleteModal(p)}
                                className="btn-secondary"
                                style={{
                                  padding: "4px 8px",
                                  fontSize: "0.78rem",
                                  borderRadius: "6px",
                                  background: "rgba(239, 68, 68, 0.12)",
                                  border: "1px solid rgba(239, 68, 68, 0.3)",
                                  color: "#f87171",
                                  cursor: "pointer",
                                  display: "inline-flex",
                                  alignItems: "center",
                                  gap: "4px",
                                }}
                                title="Delete Plan"
                              >
                                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                  <polyline points="3 6 5 6 21 6" />
                                  <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" />
                                </svg>
                                <span>Delete</span>
                              </button>
                            </div>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </>
      )}

      {/* ─── Hovering Form Modal to Create Plan ───────────────────────── */}
      {isCreateModalOpen && (
        <div
          id="create-plan-modal-overlay"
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
            if (e.target === e.currentTarget && !createLoading) handleCloseModal();
          }}
        >
          <div
            className="onboarding-card"
            style={{
              maxWidth: "520px",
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
                  POST /plan/v1
                </div>
                <h2 style={{ fontSize: "1.35rem", fontWeight: "700", color: "var(--text-main)", margin: 0 }}>
                  Create New Plan
                </h2>
                <p style={{ fontSize: "0.85rem", color: "var(--text-muted)", marginTop: "4px", margin: 0 }}>
                  Define a new pricing plan and billing interval.
                </p>
              </div>
              <button
                type="button"
                id="close-create-plan-modal-btn"
                onClick={handleCloseModal}
                disabled={createLoading}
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
              onSubmit={handleCreatePlan}
              id="create-plan-form"
              style={{
                display: "flex",
                flexDirection: "column",
                gap: "18px",
              }}
            >
              {createError && (
                <div className="status-alert error">
                  <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                  </svg>
                  <span>{createError}</span>
                </div>
              )}
              {createSuccess && (
                <div className="status-alert success">
                  <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                  </svg>
                  <span>{createSuccess}</span>
                </div>
              )}

              {/* 1. Name */}
              <div className="form-group">
                <label className="form-label" htmlFor="plan-name-input">
                  Plan Name *
                </label>
                <input
                  id="plan-name-input"
                  type="text"
                  className="form-input"
                  placeholder="e.g. Starter, Pro, Enterprise"
                  value={formData.name}
                  onChange={(e) => setFormData((prev) => ({ ...prev, name: e.target.value }))}
                  required
                  disabled={createLoading}
                />
              </div>

              {/* 2. Price */}
              <div className="form-group">
                <label className="form-label" htmlFor="plan-price-input">
                  Price ($) *
                </label>
                <input
                  id="plan-price-input"
                  type="number"
                  step="0.01"
                  min="0"
                  className="form-input"
                  placeholder="e.g. 29.99"
                  value={formData.price}
                  onChange={(e) => setFormData((prev) => ({ ...prev, price: e.target.value }))}
                  required
                  disabled={createLoading}
                />
              </div>

              {/* 3. Billing Cycle */}
              <div className="form-group">
                <label className="form-label" htmlFor="plan-cycle-select">
                  Billing Cycle *
                </label>
                <select
                  id="plan-cycle-select"
                  className="form-input"
                  value={formData.billing_cycle}
                  onChange={(e) => setFormData((prev) => ({ ...prev, billing_cycle: e.target.value }))}
                  required
                  disabled={createLoading}
                  style={{
                    cursor: "pointer",
                    background: "var(--bg-input, rgba(15, 23, 42, 0.6))",
                  }}
                >
                  <option value="MONTHLY" style={{ background: "#1e293b", color: "#fff" }}>
                    MONTHLY
                  </option>
                  <option value="YEARLY" style={{ background: "#1e293b", color: "#fff" }}>
                    YEARLY
                  </option>
                </select>
              </div>

              {/* Modal Footer */}
              <div
                style={{
                  display: "flex",
                  justifyContent: "flex-end",
                  gap: "12px",
                  paddingTop: "16px",
                  borderTop: "1px solid rgba(255, 255, 255, 0.08)",
                  marginTop: "8px",
                }}
              >
                <button
                  type="button"
                  id="cancel-create-plan-btn"
                  className="btn-secondary"
                  onClick={handleCloseModal}
                  disabled={createLoading}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  id="submit-create-plan-btn"
                  className="submit-button"
                  style={{ width: "auto", padding: "10px 24px" }}
                  disabled={createLoading}
                >
                  {createLoading ? (
                    <>
                      <span className="spinner" style={{ width: "14px", height: "14px" }} />
                      <span>Creating...</span>
                    </>
                  ) : (
                    <span>Create Plan</span>
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* ─── Hovering Form Modal to Edit Plan ─────────────────────────── */}
      {editingPlan && (
        <div
          id="edit-plan-modal-overlay"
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
            if (e.target === e.currentTarget && !editLoading) handleCloseEditModal();
          }}
        >
          <div
            className="onboarding-card"
            style={{
              maxWidth: "520px",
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
                  PATCH /plan/v1/{editingPlan.id ? `${editingPlan.id.substring(0, 8)}...` : ""}
                </div>
                <h2 style={{ fontSize: "1.35rem", fontWeight: "700", color: "var(--text-main)", margin: 0 }}>
                  Edit Plan
                </h2>
                <p style={{ fontSize: "0.85rem", color: "var(--text-muted)", marginTop: "4px", margin: 0 }}>
                  Update plan name, pricing, or billing cycle.
                </p>
              </div>
              <button
                type="button"
                id="close-edit-plan-modal-btn"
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
              onSubmit={handleSaveEditPlan}
              id="edit-plan-form"
              style={{
                display: "flex",
                flexDirection: "column",
                gap: "18px",
              }}
            >
              {editError && (
                <div className="status-alert error">
                  <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                  </svg>
                  <span>{editError}</span>
                </div>
              )}
              {editSuccess && (
                <div className="status-alert success">
                  <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                  </svg>
                  <span>{editSuccess}</span>
                </div>
              )}

              {/* 1. Name */}
              <div className="form-group">
                <label className="form-label" htmlFor="edit-plan-name-input">
                  Plan Name *
                </label>
                <input
                  id="edit-plan-name-input"
                  type="text"
                  className="form-input"
                  placeholder="e.g. Starter, Pro, Enterprise"
                  value={editFormData.name}
                  onChange={(e) => setEditFormData((prev) => ({ ...prev, name: e.target.value }))}
                  required
                  disabled={editLoading}
                />
              </div>

              {/* 2. Price */}
              <div className="form-group">
                <label className="form-label" htmlFor="edit-plan-price-input">
                  Price ($) *
                </label>
                <input
                  id="edit-plan-price-input"
                  type="number"
                  step="0.01"
                  min="0"
                  className="form-input"
                  placeholder="e.g. 29.99"
                  value={editFormData.price}
                  onChange={(e) => setEditFormData((prev) => ({ ...prev, price: e.target.value }))}
                  required
                  disabled={editLoading}
                />
              </div>

              {/* 3. Billing Cycle */}
              <div className="form-group">
                <label className="form-label" htmlFor="edit-plan-cycle-select">
                  Billing Cycle *
                </label>
                <select
                  id="edit-plan-cycle-select"
                  className="form-input"
                  value={editFormData.billing_cycle}
                  onChange={(e) => setEditFormData((prev) => ({ ...prev, billing_cycle: e.target.value }))}
                  required
                  disabled={editLoading}
                  style={{
                    cursor: "pointer",
                    background: "var(--bg-input, rgba(15, 23, 42, 0.6))",
                  }}
                >
                  <option value="MONTHLY" style={{ background: "#1e293b", color: "#fff" }}>
                    MONTHLY
                  </option>
                  <option value="YEARLY" style={{ background: "#1e293b", color: "#fff" }}>
                    YEARLY
                  </option>
                </select>
              </div>

              {/* Modal Footer */}
              <div
                style={{
                  display: "flex",
                  justifyContent: "flex-end",
                  gap: "12px",
                  paddingTop: "16px",
                  borderTop: "1px solid rgba(255, 255, 255, 0.08)",
                  marginTop: "8px",
                }}
              >
                <button
                  type="button"
                  id="cancel-edit-plan-btn"
                  className="btn-secondary"
                  onClick={handleCloseEditModal}
                  disabled={editLoading}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  id="submit-edit-plan-btn"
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

      {/* ─── Delete Confirmation Modal ────────────────────────────────────── */}
      {planToDelete && (
        <div
          id="delete-plan-modal-overlay"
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
            if (e.target === e.currentTarget && !deleteLoading) handleCloseDeleteModal();
          }}
        >
          <div
            className="onboarding-card"
            style={{
              maxWidth: "460px",
              width: "100%",
              display: "flex",
              flexDirection: "column",
              padding: "28px 32px",
              boxShadow: "0 25px 60px -15px rgba(0, 0, 0, 0.8), 0 0 0 1px rgba(239, 68, 68, 0.3)",
            }}
            onClick={(e) => e.stopPropagation()}
          >
            <div style={{ display: "flex", alignItems: "center", gap: "12px", marginBottom: "16px" }}>
              <div
                style={{
                  width: "44px",
                  height: "44px",
                  borderRadius: "12px",
                  background: "rgba(239, 68, 68, 0.15)",
                  border: "1px solid rgba(239, 68, 68, 0.3)",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  fontSize: "1.3rem",
                  color: "#f87171",
                  flexShrink: 0,
                }}
              >
                🗑️
              </div>
              <div>
                <h3 style={{ fontSize: "1.2rem", fontWeight: "700", color: "var(--text-main)", margin: 0 }}>
                  Archive Plan
                </h3>
                <p style={{ fontSize: "0.85rem", color: "var(--text-muted)", margin: "4px 0 0" }}>
                  DELETE /plan/v1/admin/{planToDelete.id ? `${planToDelete.id.substring(0, 8)}...` : ""}/archive
                </p>
              </div>
            </div>

            <p style={{ fontSize: "0.9rem", color: "rgba(255, 255, 255, 0.8)", margin: "0 0 20px", lineHeight: 1.5 }}>
              Are you sure you want to delete / archive plan{" "}
              <strong style={{ color: "#fff" }}>"{planToDelete.name || planToDelete.id}"</strong>?
            </p>

            {deleteError && (
              <div className="status-alert error" style={{ marginBottom: "16px" }}>
                <svg className="status-icon" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                </svg>
                <span>{deleteError}</span>
              </div>
            )}

            <div style={{ display: "flex", justifyContent: "flex-end", gap: "12px" }}>
              <button
                type="button"
                className="btn-secondary"
                onClick={handleCloseDeleteModal}
                disabled={deleteLoading}
              >
                Cancel
              </button>
              <button
                type="button"
                id="confirm-delete-plan-btn"
                onClick={handleConfirmDelete}
                disabled={deleteLoading}
                className="submit-button"
                style={{
                  width: "auto",
                  padding: "10px 20px",
                  background: "linear-gradient(135deg, #ef4444 0%, #dc2626 100%)",
                  boxShadow: "0 4px 14px rgba(239, 68, 68, 0.35)",
                }}
              >
                {deleteLoading ? (
                  <>
                    <span className="spinner" style={{ width: "14px", height: "14px" }} />
                    <span>Deleting...</span>
                  </>
                ) : (
                  <span>Confirm Delete</span>
                )}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

// ─── Component Helpers ─────────────────────────────────────────────────────────

function CycleBadge({ cycle }) {
  if (!cycle) return <span style={{ color: "var(--text-muted)" }}>—</span>;
  const c = String(cycle).toUpperCase();
  const configs = {
    MONTHLY: {
      bg: "rgba(14, 165, 233, 0.15)",
      border: "rgba(14, 165, 233, 0.35)",
      color: "#7dd3fc",
    },
    YEARLY: {
      bg: "rgba(168, 85, 247, 0.15)",
      border: "rgba(168, 85, 247, 0.35)",
      color: "#d8b4fe",
    },
    QUARTERLY: {
      bg: "rgba(245, 158, 11, 0.15)",
      border: "rgba(245, 158, 11, 0.35)",
      color: "#fcd34d",
    },
    WEEKLY: {
      bg: "rgba(99, 102, 241, 0.15)",
      border: "rgba(99, 102, 241, 0.35)",
      color: "#a5b4fc",
    },
  };

  const style = configs[c] || {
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
      {cycle}
    </span>
  );
}

function ArchivedBadge({ isArchived }) {
  const archived = isArchived === true || isArchived === "true" || isArchived === 1;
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
        background: archived ? "rgba(245, 158, 11, 0.12)" : "rgba(16, 185, 129, 0.12)",
        border: `1px solid ${archived ? "rgba(245, 158, 11, 0.3)" : "rgba(16, 185, 129, 0.3)"}`,
        color: archived ? "#fbbf24" : "#6ee7b7",
      }}
    >
      <span
        style={{
          width: "6px",
          height: "6px",
          borderRadius: "50%",
          background: archived ? "#f59e0b" : "#10b981",
          boxShadow: archived ? "0 0 6px #f59e0b" : "0 0 6px #10b981",
        }}
      />
      {archived ? "Archived" : "Active"}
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
      <span>Loading plans...</span>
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
        <span>Failed to load plans</span>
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
      <div style={{ fontSize: "2.5rem", marginBottom: "12px" }}>📋</div>
      <h3 style={{ fontSize: "1.1rem", fontWeight: "600", color: "var(--text-main)", marginBottom: "6px" }}>
        {searchQuery ? "No matching plans found" : "No plans found"}
      </h3>
      <p style={{ margin: 0, fontSize: "0.85rem", color: "var(--text-muted)" }}>
        {searchQuery
          ? `No subscription plans matched the search "${searchQuery}". Try a different keyword.`
          : "No subscription plans were returned by the plan service."}
      </p>
    </div>
  );
}
