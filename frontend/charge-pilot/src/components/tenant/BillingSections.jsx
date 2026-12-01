import { useCallback, useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext.jsx";
import "./billing.css";

const API = "http://localhost:22468";
const CUSTOMERS_PATHS = ["/customer/v1/all"];
const SUBSCRIPTION_PATHS = ["/subscription/v1/get-all", "/plan/v1/platform", "/plan/v1", "/customer/v1/all", "/tenant/v1"];
const INVOICE_PATHS = ["/invoice/v1/all"];
let checkoutScript;

function loadCheckout() {
  if (window.Razorpay) return Promise.resolve(window.Razorpay);
  checkoutScript ??= new Promise((resolve, reject) => {
    const script = document.createElement("script");
    script.src = "https://checkout.razorpay.com/v1/checkout.js";
    const failed = () => {
      script.remove();
      reject(new Error("Could not load Razorpay Checkout. Try again."));
    };
    script.addEventListener("load", () => window.Razorpay ? resolve(window.Razorpay) : failed(), { once: true });
    script.addEventListener("error", failed, { once: true });
    document.head.appendChild(script);
  }).catch(error => {
    checkoutScript = undefined;
    throw error;
  });
  return checkoutScript;
}

function useBillingRequest() {
  const { authFetch } = useAuth();
  return useCallback(async (path, options) => {
    const res = await authFetch(API + path, options);
    if (!res.ok) {
      const error = await res.json().catch(() => null);
      throw new Error(error?.message || `Request failed (HTTP ${res.status}).`);
    }
    return res.status === 204 ? undefined : res.json();
  }, [authFetch]);
}

function useBillingData(request, paths) {
  const [result, setResult] = useState({});
  const [revision, setRevision] = useState(0);
  useEffect(() => {
    const controller = new AbortController();
    Promise.all(paths.map(path => request(path, { signal: controller.signal })))
      .then(data => { if (!controller.signal.aborted) setResult({ data }); })
      .catch(error => { if (!controller.signal.aborted) setResult({ error: error.message }); });
    return () => controller.abort();
  }, [request, paths, revision]);
  const reload = useCallback(() => setRevision(value => value + 1), []);
  return { ...result, reload };
}

function Section({ title, state, children }) {
  return (
    <section className="billing-section">
      <div className="billing-heading">
        <h1>{title}</h1>
        <button type="button" className="btn-primary-sm" onClick={state.reload}>Refresh</button>
      </div>
      {state.error && <p role="alert" className="billing-error">{state.error}</p>}
      {!state.data && !state.error && <p role="status">Loading…</p>}
      {state.data && children}
    </section>
  );
}

function Rows({ headings, children, empty }) {
  return children.length ? (
    <div className="billing-table">
      <table>
        <thead><tr>{headings.map(heading => <th key={heading} scope="col">{heading}</th>)}</tr></thead>
        <tbody>{children}</tbody>
      </table>
    </div>
  ) : <p>{empty}</p>;
}

function money(amount, currency) {
  if (amount == null) return "—";
  try {
    return new Intl.NumberFormat(undefined, { style: "currency", currency }).format(amount);
  } catch {
    return `${amount} ${currency ?? ""}`.trim();
  }
}

function date(value) {
  return value ? new Date(value).toLocaleDateString() : "—";
}

function json(body) {
  return { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) };
}

export function Customers() {
  const { authData } = useAuth();
  const request = useBillingRequest();
  const state = useBillingData(request, CUSTOMERS_PATHS);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const customers = state.data?.[0] ?? [];

  async function createCustomer(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const fields = new FormData(form);
    setBusy(true);
    setError("");
    try {
      await request("/customer/v1", json({ name: fields.get("name").trim(), email: fields.get("email").trim() }));
      form.reset();
      state.reload();
    } catch (error) {
      setError(error.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <Section title="Customers" state={state}>
      {canManageCustomers(authData.role) && (
        <form className="billing-form" onSubmit={createCustomer}>
          <label>Name<input className="form-input" name="name" required /></label>
          <label>Email<input className="form-input" name="email" type="email" required /></label>
          <button className="btn-primary-sm" disabled={busy}>Create customer</button>
        </form>
      )}
      {error && <p role="alert" className="billing-error">{error}</p>}
      <Rows headings={["Customer", "Email", "Status"]} empty="No customers yet.">
        {customers.map(customer => (
          <tr key={customer.id}><td>{customer.name}</td><td>{customer.email}</td><td>{customer.is_active ? "Active" : "Inactive"}</td></tr>
        ))}
      </Rows>
    </Section>
  );
}

export function Subscriptions({ onInvoices }) {
  const { authData } = useAuth();
  const request = useBillingRequest();
  const state = useBillingData(request, SUBSCRIPTION_PATHS);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [created, setCreated] = useState(false);
  const [subscriptions, platformPlans, tenantPlans, customers, tenant] = state.data ?? [[], [], [], [], {}];
  const livePlans = tenantPlans.filter(plan => !plan.is_archived);
  const activeCustomers = customers.filter(customer => customer.is_active);

  async function subscribe(event, platform) {
    event.preventDefault();
    const form = event.currentTarget;
    const fields = new FormData(form);
    const planId = fields.get("plan");
    const customerId = fields.get("customer");
    setError("");
    setCreated(false);
    setBusy(true);
    try {
      if (platform) {
        await request("/subscription/v1/subscribe-platform", { method: "POST", headers: { "X-Plan-ID": planId } });
      } else {
        await request(`/subscription/v1/subscribe-end-customer/${customerId}?${new URLSearchParams({ planId })}`, { method: "POST" });
      }
      form.reset();
      setCreated(true);
      state.reload();
    } catch (error) {
      setError(error.message);
    } finally {
      setBusy(false);
    }
  }

  const planOptions = plans => plans.map(plan => (
    <option key={plan.id} value={plan.id}>{plan.name} · {money(plan.price, tenant.currency)} · {plan.billing_cycle.toLowerCase()}</option>
  ));

  return (
    <Section title="Subscriptions" state={state}>
      {isTenantAdmin(authData.role) && (
        <form className="billing-form" onSubmit={event => subscribe(event, true)}>
          <label>Platform plan<select className="form-input" name="plan" defaultValue="" required>
            <option value="" disabled>{platformPlans.length ? "Select a plan" : "No platform plans available"}</option>
            {planOptions(platformPlans)}
          </select></label>
          <button className="btn-primary-sm" disabled={busy || !platformPlans.length}>Subscribe company</button>
        </form>
      )}
      {canManageCustomers(authData.role) && (
        <form className="billing-form" onSubmit={event => subscribe(event, false)}>
          <label>Customer<select className="form-input" name="customer" defaultValue="" required>
            <option value="" disabled>{activeCustomers.length ? "Select a customer" : "Create a customer first"}</option>
            {activeCustomers.map(customer => <option key={customer.id} value={customer.id}>{customer.name}</option>)}
          </select></label>
          <label>Tenant plan<select className="form-input" name="plan" defaultValue="" required>
            <option value="" disabled>{livePlans.length ? "Select a plan" : "Create a tenant plan first"}</option>
            {planOptions(livePlans)}
          </select></label>
          <button className="btn-primary-sm" disabled={busy || !livePlans.length || !activeCustomers.length}>Subscribe customer</button>
        </form>
      )}
      {error && <p role="alert" className="billing-error">{error}</p>}
      {created && <p role="status">Subscription created.{" "}<button className="btn-primary-sm" onClick={onInvoices}>View invoices</button></p>}
      <Rows headings={["Plan", "Customer", "Status", "Cycle ends"]} empty="No subscriptions yet.">
        {subscriptions.map(subscription => (
          <tr key={subscription.id}>
            <td>{subscription.plan_name ?? subscription.plan}</td><td>{subscription.customer_name ?? subscription.customer}</td>
            <td>{subscription.status}</td><td>{date(subscription.current_cycle_end)}</td>
          </tr>
        ))}
      </Rows>
    </Section>
  );
}

export function Invoices() {
  const { authData } = useAuth();
  const request = useBillingRequest();
  const state = useBillingData(request, INVOICE_PATHS);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [confirmation, setConfirmation] = useState(null);
  const invoices = state.data?.[0] ?? [];
  const { reload } = state;

  useEffect(() => {
    if (!confirmation) return;
    const controller = new AbortController();
    async function checkStatus() {
      for (let attempt = 0; attempt < 15; attempt += 1) {
        await new Promise(resolve => setTimeout(resolve, 2000));
        if (controller.signal.aborted) return;
        try {
          const payment = await request(`/payment/v1/${confirmation.id}`, { signal: controller.signal });
          if (controller.signal.aborted) return;
          if (payment.status === "SUCCEEDED") {
            setConfirmation(null);
            setBusy(false);
            reload();
            return;
          }
        } catch {
          if (controller.signal.aborted) return;
        }
      }
      setConfirmation(null);
      setBusy(false);
      setError("Payment is awaiting confirmation. Refresh the invoice before trying again.");
      reload();
    }
    checkStatus();
    return () => controller.abort();
  }, [confirmation, request, reload]);

  async function pay(invoice) {
    setBusy(true);
    setError("");
    try {
      const Razorpay = await loadCheckout();
      const order = await request("/payment/v1", json({ invoice: invoice.id }));
      let submitted = false;
      const checkout = new Razorpay({
        key: order.key_id,
        order_id: order.order_id,
        amount: order.amount,
        currency: order.currency,
        name: "ChargePilot",
        description: `Invoice ${invoice.id.slice(0, 8)}`,
        handler: async response => {
          submitted = true;
          setError("");
          try {
            await request(`/payment/v1/${order.id}/verify`, json({
              razorpay_payment_id: response.razorpay_payment_id,
              razorpay_signature: response.razorpay_signature,
            }));
            setConfirmation({ id: order.id });
          } catch (error) {
            setError(error.message);
            setBusy(false);
            reload();
          }
        },
        modal: { ondismiss: () => {
          if (!submitted) {
            setBusy(false);
            reload();
          }
        } },
      });
      checkout.on("payment.failed", response => {
        setError(response.error?.description || "Payment failed. You can retry this invoice.");
      });
      checkout.open();
    } catch (error) {
      setError(error.message);
      setBusy(false);
      reload();
    }
  }

  return (
    <Section title="Invoices" state={state}>
      {error && <p role="alert" className="billing-error">{error}</p>}
      {confirmation && <p role="status">Waiting for Razorpay to confirm the payment…</p>}
      <Rows headings={["Invoice", "Amount", "Due date", "Status", "Payment"]} empty="No invoices yet.">
        {invoices.map(invoice => (
          <tr key={invoice.id}>
            <td title={invoice.id}>{invoice.id.slice(0, 8)}</td><td>{money(invoice.amount_due, invoice.currency)}</td>
            <td>{date(invoice.due_date)}</td><td>{invoice.status}</td>
            <td>{invoice.status === "PAID" ? date(invoice.paid_at) :
              isTenantAdmin(authData.role) && ["DRAFT", "OPEN"].includes(invoice.status) && Number(invoice.amount_due) > 0 &&
              <button className="btn-primary-sm" disabled={busy} onClick={() => pay(invoice)}>Pay invoice</button>}</td>
          </tr>
        ))}
      </Rows>
    </Section>
  );
}

function isTenantAdmin(role) {
  return role === "TENANT_ADMIN";
}

function canManageCustomers(role) {
  return isTenantAdmin(role) || role === "TENANT_DEVELOPER";
}
