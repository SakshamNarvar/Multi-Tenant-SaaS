import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext.jsx";
import "../tenant/billing.css";

export default function Payments() {
  const { authFetch } = useAuth();
  const [result, setResult] = useState({});
  const [revision, setRevision] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    authFetch("http://localhost:22468/payment/v1", { signal: controller.signal })
      .then(response => {
        if (!response.ok) throw new Error(`Could not load payments (HTTP ${response.status}).`);
        return response.json();
      })
      .then(rows => { if (!controller.signal.aborted) setResult({ rows }); })
      .catch(error => { if (!controller.signal.aborted) setResult({ error: error.message }); });
    return () => controller.abort();
  }, [authFetch, revision]);

  return (
    <section className="billing-section">
      <div className="billing-heading">
        <h1>Payments</h1>
        <button className="btn-primary-sm" onClick={() => setRevision(value => value + 1)}>Refresh</button>
      </div>
      {result.error && <p role="alert" className="billing-error">{result.error}</p>}
      {!result.rows && !result.error && <p role="status">Loading…</p>}
      {result.rows?.length === 0 && <p>No payments yet.</p>}
      {result.rows?.length > 0 && (
        <div className="billing-table">
          <table>
            <thead><tr><th>Invoice</th><th>Amount</th><th>Status</th><th>Razorpay payment</th></tr></thead>
            <tbody>{result.rows.map(payment => (
              <tr key={payment.id}>
                <td>{payment.invoice ?? "—"}</td>
                <td>{payment.amount} {payment.currency}</td>
                <td>{payment.status}</td>
                <td>{payment.external_transaction_id ?? "—"}</td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      )}
    </section>
  );
}
