const SESSION_KEY = "restaurant.session";
const API_BASE = (import.meta.env.VITE_API_URL || "").replace(/\/$/, "");

function apiUrl(path) {
  return `${API_BASE}${path}`;
}

export function getSession() {
  const raw = sessionStorage.getItem(SESSION_KEY);
  if (!raw) {
    return null;
  }
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export function saveSession(session) {
  sessionStorage.setItem(SESSION_KEY, JSON.stringify(session));
}

export function clearSession() {
  sessionStorage.removeItem(SESSION_KEY);
}

async function request(path, options = {}) {
  const session = getSession();
  const headers = new Headers(options.headers);
  if (session?.token) {
    headers.set("Authorization", `Bearer ${session.token}`);
  }
  if (options.body && !(options.body instanceof FormData) && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }
  const response = await fetch(apiUrl(path), { ...options, headers });
  if (response.status === 401 && !path.startsWith("/api/auth/login")) {
    clearSession();
  }
  if (!response.ok) {
    const payload = await response.json().catch(() => ({}));
    throw new Error(payload.message || "Request failed");
  }
  if (response.status === 204) {
    return null;
  }
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

export function getHealth() {
  return request("/api/health");
}

export function login(email, password) {
  return request("/api/auth/login", {
    method: "POST",
    body: JSON.stringify({ email, password }),
  });
}

export function getDay(date) {
  return request(`/api/days/${date}`);
}

export function getVendors() {
  return request("/api/vendors");
}

export function createVendor(vendor) {
  return request("/api/vendors", { method: "POST", body: JSON.stringify(vendor) });
}

export function updateVendor(id, vendor) {
  return request(`/api/vendors/${id}`, { method: "PATCH", body: JSON.stringify(vendor) });
}

export function getSections() {
  return request("/api/sections");
}

export function createSection(name) {
  return request("/api/sections", { method: "POST", body: JSON.stringify({ name }) });
}

export function updateSection(id, name) {
  return request(`/api/sections/${id}`, { method: "PATCH", body: JSON.stringify({ name }) });
}

export function assignSection(sectionId, vendorId) {
  return request(`/api/sections/${sectionId}/vendor`, {
    method: "PUT",
    body: JSON.stringify({ vendorId }),
  });
}

export function getItems() {
  return request("/api/items");
}

export function getRates(vendorId, date) {
  return request(`/api/vendors/${vendorId}/rates?date=${date}`);
}

export function setRate(rate) {
  return request("/api/rates", { method: "POST", body: JSON.stringify(rate) });
}

export function getSettings() {
  return request("/api/settings");
}

export function saveCutoffs(cutoffs) {
  return request("/api/settings/cutoffs", { method: "PUT", body: JSON.stringify(cutoffs) });
}

export function reopenDay(date, scope, until) {
  return request(`/api/days/${date}/reopen`, {
    method: "POST",
    body: JSON.stringify({ scope, until }),
  });
}

export function getPurchaseOrders(date) {
  return request(`/api/purchase-orders?date=${date}`);
}

export function confirmPurchaseOrder(id, text) {
  return request(`/api/purchase-orders/${id}`, { method: "PUT", body: JSON.stringify({ text }) });
}

export function deletePurchaseOrder(id) {
  return request(`/api/purchase-orders/${id}`, { method: "DELETE" });
}

export function getBills(date) {
  return request(`/api/bills?date=${date}`);
}

export function getExpenseSheet(date) {
  return request(`/api/expense-sheets?date=${date}`);
}

export async function loadImage(id) {
  const session = getSession();
  const headers = new Headers();
  if (session?.token) {
    headers.set("Authorization", `Bearer ${session.token}`);
  }
  const response = await fetch(apiUrl(`/api/images/${id}`), { headers });
  if (!response.ok) {
    throw new Error("Could not load the photo");
  }
  return response.blob();
}

export function uploadPurchaseOrder(businessDate, vendorId, file) {
  const body = new FormData();
  body.set("businessDate", businessDate);
  body.set("vendorId", vendorId);
  body.set("file", file);
  return request("/api/purchase-orders", { method: "POST", body });
}

export function uploadExpenseSheet(businessDate, file) {
  const body = new FormData();
  body.set("businessDate", businessDate);
  body.set("file", file);
  return request("/api/expense-sheets", { method: "POST", body });
}

export function getStaff(filter) {
  return request(`/api/staff?filter=${filter}`);
}

export function saveStaff(staff, id) {
  return request(id ? `/api/staff/${id}` : "/api/staff", {
    method: id ? "PATCH" : "POST",
    body: JSON.stringify(staff),
  });
}

export function removeStaff(id) {
  return request(`/api/staff/${id}`, { method: "DELETE" });
}

export function getDutyTypes() {
  return request("/api/duty-types");
}

export function createDutyType(duty) {
  return request("/api/duty-types", { method: "POST", body: JSON.stringify(duty) });
}

export function getAttendanceDay(date) {
  return request(`/api/attendance?date=${date}`);
}

export function getAttendanceRange(from, to) {
  return request(`/api/attendance/range?from=${from}&to=${to}`);
}

export function saveAttendance(mark) {
  return request("/api/attendance", { method: "PUT", body: JSON.stringify(mark) });
}

export function submitAttendance(businessDate, entries) {
  return request("/api/attendance/submit", { method: "POST", body: JSON.stringify({ businessDate, entries }) });
}

export function getSalary(month) {
  return request(`/api/salary?month=${month}`);
}

export function addAdvance(advance) {
  return request("/api/salary/advances", { method: "POST", body: JSON.stringify(advance) });
}

export function removeAdvance(id) {
  return request(`/api/salary/advances/${id}`, { method: "DELETE" });
}

export function getAnomalies(month) {
  return request(`/api/attendance/anomalies?month=${month}`);
}

export function uploadBill(uploadedOn, vendorId, file) {
  const body = new FormData();
  body.set("uploadedOn", uploadedOn);
  body.set("vendorId", String(vendorId));
  body.set("file", file);
  return request("/api/bills", { method: "POST", body });
}
