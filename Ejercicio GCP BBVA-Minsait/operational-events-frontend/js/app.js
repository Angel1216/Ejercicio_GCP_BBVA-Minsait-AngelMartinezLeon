"use strict";

const API_BASE_URL = window.APP_CONFIG.apiBaseUrl;
const REQUEST_TIMEOUT_MS = window.APP_CONFIG.requestTimeoutMs;

const elements = {
    apiStatus: document.querySelector("#api-status"),
    eventForm: document.querySelector("#event-form"),
    saveEventButton: document.querySelector("#save-event-button"),
    resetFormButton: document.querySelector("#reset-form-button"),
    eventsAccountFilter: document.querySelector("#events-account-filter"),
    filterEventsButton: document.querySelector("#filter-events-button"),
    clearFilterButton: document.querySelector("#clear-filter-button"),
    refreshEventsButton: document.querySelector("#refresh-events-button"),
    deleteAllButton: document.querySelector("#delete-all-button"),
    eventsLoading: document.querySelector("#events-loading"),
    eventsError: document.querySelector("#events-error"),
    eventsTableBody: document.querySelector("#events-table-body"),
    tableWrapper: document.querySelector(".table-wrapper"),
    emptyEvents: document.querySelector("#empty-events"),
    summaryForm: document.querySelector("#summary-form"),
    summaryAccountId: document.querySelector("#summary-account-id"),
    summaryButton: document.querySelector("#summary-button"),
    summaryError: document.querySelector("#summary-error"),
    summaryPlaceholder: document.querySelector("#summary-placeholder"),
    summaryResult: document.querySelector("#summary-result"),
    summaryAccountValue: document.querySelector("#summary-account-value"),
    summaryCredits: document.querySelector("#summary-credits"),
    summaryDebits: document.querySelector("#summary-debits"),
    summaryBalance: document.querySelector("#summary-balance"),
    summaryCount: document.querySelector("#summary-count"),
    toastContainer: document.querySelector("#toast-container")
};

const eventFields = ["eventId", "accountId", "type", "amount", "channel", "eventTime"];

async function apiRequest(path, options = {}) {
    const controller = new AbortController();
    const timeoutId = window.setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS);

    try {
        const response = await fetch(`${API_BASE_URL}${path}`, {
            ...options,
            headers: {
                Accept: "application/json",
                ...(options.body ? { "Content-Type": "application/json" } : {}),
                ...(options.headers || {})
            },
            signal: controller.signal
        });

        if (response.status === 204) {
            return null;
        }

        const contentType = response.headers.get("content-type") || "";
        const body = contentType.includes("application/json")
            ? await response.json()
            : await response.text();

        if (!response.ok) {
            const error = new Error(extractApiMessage(body, response.status));
            error.status = response.status;
            error.body = body;
            throw error;
        }

        return body;
    } catch (error) {
        if (error.name === "AbortError") {
            throw new Error("La API tardó demasiado en responder.");
        }
        if (error instanceof TypeError) {
            throw new Error("No fue posible conectar con la API. Verifica que el backend esté ejecutándose y que CORS permita este origen.");
        }
        throw error;
    } finally {
        window.clearTimeout(timeoutId);
    }
}

function extractApiMessage(body, status) {
    if (body && typeof body === "object") {
        if (body.fieldErrors && typeof body.fieldErrors === "object") {
            return Object.values(body.fieldErrors).join(" ");
        }
        return body.message || body.error || `La API respondió con estatus ${status}.`;
    }
    return body || `La API respondió con estatus ${status}.`;
}

function setButtonLoading(button, loading) {
    button.disabled = loading;
    button.querySelector(".button-label")?.toggleAttribute("hidden", loading);
    button.querySelector(".button-loader")?.toggleAttribute("hidden", !loading);
}

function setDefaultEventTime() {
    const input = document.querySelector("#eventTime");
    const now = new Date();
    const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000);
    input.value = local.toISOString().slice(0, 19);
}

function clearFieldError(fieldName) {
    const field = document.querySelector(`#${fieldName}`);
    const error = document.querySelector(`#${fieldName}-error`);
    field?.classList.remove("invalid");
    if (error) error.textContent = "";
}

function setFieldError(fieldName, message) {
    const field = document.querySelector(`#${fieldName}`);
    const error = document.querySelector(`#${fieldName}-error`);
    field?.classList.add("invalid");
    if (error) error.textContent = message;
}

function validateEventForm() {
    eventFields.forEach(clearFieldError);
    let valid = true;

    const eventId = document.querySelector("#eventId").value.trim();
    const accountId = document.querySelector("#accountId").value.trim();
    const type = document.querySelector("#type").value;
    const amountRaw = document.querySelector("#amount").value;
    const amount = Number(amountRaw);
    const channel = document.querySelector("#channel").value;
    const eventTime = document.querySelector("#eventTime").value;

    if (!eventId) { setFieldError("eventId", "Event ID es obligatorio."); valid = false; }
    if (!accountId) { setFieldError("accountId", "Account ID es obligatorio."); valid = false; }
    if (!["DEBIT", "CREDIT"].includes(type)) { setFieldError("type", "Selecciona DEBIT o CREDIT."); valid = false; }
    if (!amountRaw || !Number.isFinite(amount) || amount <= 0) { setFieldError("amount", "Amount debe ser mayor que 0."); valid = false; }
    if (!["WEB", "APP", "BRANCH"].includes(channel)) { setFieldError("channel", "Selecciona WEB, APP o BRANCH."); valid = false; }
    if (!eventTime || Number.isNaN(new Date(eventTime).getTime())) { setFieldError("eventTime", "Event Time es obligatorio."); valid = false; }

    return valid;
}

function buildEventPayload() {
    const localDate = new Date(document.querySelector("#eventTime").value);
    return {
        eventId: document.querySelector("#eventId").value.trim(),
        accountId: document.querySelector("#accountId").value.trim(),
        type: document.querySelector("#type").value,
        amount: Number(document.querySelector("#amount").value),
        channel: document.querySelector("#channel").value,
        eventTime: localDate.toISOString()
    };
}

async function handleCreateEvent(event) {
    event.preventDefault();
    if (!validateEventForm()) return;

    setButtonLoading(elements.saveEventButton, true);
    try {
        const created = await apiRequest("/events", {
            method: "POST",
            body: JSON.stringify(buildEventPayload())
        });
        showToast(`Evento ${created.eventId} registrado correctamente.`, "success");
        resetEventForm();
        await loadEvents();
    } catch (error) {
        if (error.status === 400 && error.body?.fieldErrors) {
            Object.entries(error.body.fieldErrors).forEach(([field, message]) => {
                if (eventFields.includes(field)) setFieldError(field, message);
            });
        }
        showToast(error.message, "error");
    } finally {
        setButtonLoading(elements.saveEventButton, false);
    }
}

function resetEventForm() {
    elements.eventForm.reset();
    eventFields.forEach(clearFieldError);
    setDefaultEventTime();
}

async function loadEvents(accountId = "") {
    elements.eventsLoading.hidden = false;
    elements.eventsError.hidden = true;
    elements.tableWrapper.hidden = true;
    elements.emptyEvents.hidden = true;

    try {
        const query = accountId ? `?accountId=${encodeURIComponent(accountId)}` : "";
        const events = await apiRequest(`/events${query}`);
        renderEvents(Array.isArray(events) ? events : []);
    } catch (error) {
        elements.eventsError.textContent = error.message;
        elements.eventsError.hidden = false;
    } finally {
        elements.eventsLoading.hidden = true;
    }
}

function renderEvents(events) {
    elements.eventsTableBody.replaceChildren();

    if (events.length === 0) {
        elements.emptyEvents.hidden = false;
        elements.tableWrapper.hidden = true;
        return;
    }

    const fragment = document.createDocumentFragment();
    events.forEach((event) => fragment.appendChild(buildEventRow(event)));
    elements.eventsTableBody.appendChild(fragment);
    elements.tableWrapper.hidden = false;
    elements.emptyEvents.hidden = true;
}

function buildEventRow(event) {
    const row = document.createElement("tr");
    row.append(
        createCell(event.eventId),
        createCell(event.accountId),
        createBadgeCell(event.type),
        createCell(formatAmount(event.amount)),
        createCell(event.channel),
        createCell(formatDate(event.eventTime)),
        createDeleteCell(event.eventId)
    );
    return row;
}

function createCell(value) {
    const cell = document.createElement("td");
    cell.textContent = value ?? "-";
    return cell;
}

function createBadgeCell(type) {
    const cell = document.createElement("td");
    const badge = document.createElement("span");
    badge.className = `badge ${String(type).toLowerCase()}`;
    badge.textContent = type;
    cell.appendChild(badge);
    return cell;
}

function createDeleteCell(eventId) {
    const cell = document.createElement("td");
    const button = document.createElement("button");
    button.type = "button";
    button.className = "icon-button";
    button.textContent = "Eliminar";
    button.addEventListener("click", () => deleteEvent(eventId));
    cell.appendChild(button);
    return cell;
}

async function deleteEvent(eventId) {
    if (!window.confirm(`¿Eliminar el evento ${eventId}?`)) return;
    try {
        await apiRequest(`/events/${encodeURIComponent(eventId)}`, { method: "DELETE" });
        showToast(`Evento ${eventId} eliminado.`, "success");
        await loadEvents(elements.eventsAccountFilter.value.trim());
        clearSummary();
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function deleteAllEvents() {
    if (!window.confirm("¿Eliminar todos los eventos registrados? Esta acción no se puede deshacer.")) return;
    elements.deleteAllButton.disabled = true;
    try {
        await apiRequest("/events", { method: "DELETE" });
        showToast("Todos los eventos fueron eliminados.", "success");
        elements.eventsAccountFilter.value = "";
        clearSummary();
        await loadEvents();
    } catch (error) {
        showToast(error.message, "error");
    } finally {
        elements.deleteAllButton.disabled = false;
    }
}

function validateSummaryAccount() {
    const value = elements.summaryAccountId.value.trim();
    clearFieldError("summary-account-id");
    if (!value) {
        setFieldError("summary-account-id", "Account ID es obligatorio.");
        return false;
    }
    return true;
}

async function handleSummary(event) {
    event.preventDefault();
    if (!validateSummaryAccount()) return;

    const accountId = elements.summaryAccountId.value.trim();
    setButtonLoading(elements.summaryButton, true);
    elements.summaryError.hidden = true;

    try {
        const summary = await apiRequest(`/accounts/${encodeURIComponent(accountId)}/summary`);
        renderSummary(summary);
    } catch (error) {
        clearSummary();
        elements.summaryError.textContent = error.message;
        elements.summaryError.hidden = false;
    } finally {
        setButtonLoading(elements.summaryButton, false);
    }
}

function renderSummary(summary) {
    elements.summaryAccountValue.textContent = summary.accountId;
    elements.summaryCredits.textContent = formatAmount(summary.totalCredits);
    elements.summaryDebits.textContent = formatAmount(summary.totalDebits);
    elements.summaryBalance.textContent = formatAmount(summary.balance);
    elements.summaryCount.textContent = String(summary.eventsCount);
    elements.summaryPlaceholder.hidden = true;
    elements.summaryResult.hidden = false;
}

function clearSummary() {
    elements.summaryAccountValue.textContent = "—";
    elements.summaryCredits.textContent = "0.00";
    elements.summaryDebits.textContent = "0.00";
    elements.summaryBalance.textContent = "0.00";
    elements.summaryCount.textContent = "0";

    elements.summaryResult.hidden = false;
    elements.summaryPlaceholder.hidden = true;
    elements.summaryError.hidden = true;

    //elements.summaryResult.hidden = true;
    //elements.summaryPlaceholder.hidden = false;
    //elements.summaryError.hidden = true;
}

function formatAmount(value) {
    const number = Number(value);
    return Number.isFinite(number)
        ? new Intl.NumberFormat("es-MX", { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(number)
        : "0.00";
}

function formatDate(value) {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value || "-";
    return new Intl.DateTimeFormat("es-MX", {
        year: "numeric", month: "2-digit", day: "2-digit",
        hour: "2-digit", minute: "2-digit", second: "2-digit"
    }).format(date);
}

function showToast(message, type) {
    const toast = document.createElement("div");
    toast.className = `toast ${type}`;
    toast.textContent = message;
    elements.toastContainer.appendChild(toast);
    window.setTimeout(() => toast.remove(), 4500);
}

async function checkApiHealth() {
    elements.apiStatus.classList.remove("up", "down");
    try {
        const health = await apiRequest("/health");
        elements.apiStatus.classList.add("up");
        elements.apiStatus.querySelector("span:last-child").textContent = `API ${health.status || "UP"}`;
    } catch (_error) {
        elements.apiStatus.classList.add("down");
        elements.apiStatus.querySelector("span:last-child").textContent = "API no disponible";
    }
}

function registerListeners() {
    elements.eventForm.addEventListener("submit", handleCreateEvent);
    elements.resetFormButton.addEventListener("click", resetEventForm);
    elements.filterEventsButton.addEventListener("click", () => loadEvents(elements.eventsAccountFilter.value.trim()));
    elements.clearFilterButton.addEventListener("click", () => {
        elements.eventsAccountFilter.value = "";
        loadEvents();
    });
    elements.refreshEventsButton.addEventListener("click", () => loadEvents(elements.eventsAccountFilter.value.trim()));
    elements.deleteAllButton.addEventListener("click", deleteAllEvents);
    elements.summaryForm.addEventListener("submit", handleSummary);
    elements.eventsAccountFilter.addEventListener("keydown", (event) => {
        if (event.key === "Enter") loadEvents(elements.eventsAccountFilter.value.trim());
    });
    eventFields.forEach((fieldName) => {
        document.querySelector(`#${fieldName}`)?.addEventListener("input", () => clearFieldError(fieldName));
    });
    elements.summaryAccountId.addEventListener("input", () => clearFieldError("summary-account-id"));
}

async function initialize() {
    registerListeners();
    setDefaultEventTime();
    await Promise.allSettled([checkApiHealth(), loadEvents()]);
}

document.addEventListener("DOMContentLoaded", initialize);
