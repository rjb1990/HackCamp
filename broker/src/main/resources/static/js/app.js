const $ = (selector) => document.querySelector(selector);
const api = async (path, options = {}) => 
    {
    const response = await fetch(path, {headers: {'Content-Type': 'application/json'}, ...options});
    const text = await response.text();
    let data = null;
    try { data = text ? JSON.parse(text) : null; } catch { data = text; }
    if (!response.ok) throw new Error(data?.message || data?.error || `Request failed (${response.status})`);
    return data;
};

const escapeText = (value) => String(value ?? '').replace(/[&<>"']/g, (char) => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[char]));
let currentExceptionId = null;

function showNotice(message, isError = false) 
{
    const notice = $('#notice');
    notice.textContent = message;
    notice.classList.toggle('error', isError);
    notice.hidden = false;
    window.clearTimeout(showNotice.timer);
    showNotice.timer = window.setTimeout(() => { notice.hidden = true; }, 5000);
}

function formatTime(value) {
    if (!value) return '—';
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? value : date.toLocaleString();
}
function badge(status) {
    return `<span class="badge badge-${escapeText(String(status).toLowerCase())}">${escapeText(status)}</span>`;
}
function emptyRow(columns, text) {
    return `<tr><td colspan="${columns}" class="empty-state">${escapeText(text)}</td></tr>`;
}
function renderRecent(items) {
    $('#recent-table').innerHTML = items.length ? items.slice(0, 7).map((message) =>
        `<tr><td>${escapeText(new Date(message.receivedAt).toLocaleTimeString([], {hour: '2-digit', minute: '2-digit', second: '2-digit'}))}</td><td class="message-id">${escapeText(message.id.slice(0, 12))}</td><td>${escapeText(message.messageType)}</td><td>${escapeText(message.destination || '—')}</td><td>${badge(message.status)}</td><td>${message.processedDuration ?? '—'} ms</td></tr>`
    ).join('') : emptyRow(6, 'No messages yet. Generate sample messages from Data feeder.');
}
async function loadStats() {
    const stats = await api('/api/stats');
    $('#metric-total').textContent = stats.total;
    $('#metric-delivered').textContent = stats.delivered;
    $('#metric-exceptions').textContent = stats.exceptions;
    $('#nav-exceptions').textContent = stats.exceptions;
    $('#metric-rate').textContent = `${Number(stats.successRate).toFixed(1)}%`;
    $('#metric-time').innerHTML = `${Number(stats.averageProcessingTimeMS).toFixed(1)} <small>ms</small>`;
    renderRecent(stats.recentMessages || []);
    await loadFeederStatus();
}
async function loadGrafanaPanels() {
    const baseUrl = document.body.dataset.grafanaUrl;
    const controller = new AbortController();
    const timeout = window.setTimeout(() => controller.abort(), 3000);
    try {
        await fetch(`${baseUrl}/api/health`, {mode: 'no-cors', cache: 'no-store', signal: controller.signal});
        $('#grafana-status').textContent = 'Grafana reachable. Panels refresh every 10 seconds.';
        document.querySelectorAll('.grafana-placeholder').forEach(placeholder => { placeholder.hidden = true; });
        document.querySelectorAll('[data-grafana-panel]').forEach(frame => {
            if (!frame.hasAttribute('src')) {
                frame.src = `${baseUrl}/d-solo/broker-overview/broker-overview?orgId=1&panelId=${frame.dataset.grafanaPanel}&theme=light&from=now-12h&to=now&refresh=10s`;
            }
            frame.hidden = false;
        });
    } catch (error) {
        $('#grafana-status').textContent = 'Grafana is unavailable. Start local monitoring as described in the README.';
        document.querySelectorAll('.grafana-placeholder').forEach(placeholder => { placeholder.hidden = false; });
        document.querySelectorAll('[data-grafana-panel]').forEach(frame => {
            frame.hidden = true;
            frame.removeAttribute('src');
        });
    } finally {
        window.clearTimeout(timeout);
    }
}
async function loadMessages() {
    const params = new URLSearchParams({page: '0', size: '100'});
    if ($('#filter-type').value) params.set('type', $('#filter-type').value);
    if ($('#filter-status').value) params.set('status', $('#filter-status').value);
    const data = await api(`/api/messages?${params}`);
    $('#messages-table').innerHTML = data.items.length ? data.items.map(message =>
        `<tr><td><button class="text-link inspect-message" data-id="${escapeText(message.id)}">${escapeText(message.id.slice(0, 18))}…</button></td><td>${escapeText(message.messageType)}</td><td>${escapeText(message.source)}</td><td>${escapeText(message.destination || '—')}</td><td>${badge(message.status)}</td><td>${escapeText(formatTime(message.receivedAt))}</td><td>${message.processedDuration ?? '—'} ms</td></tr>`
    ).join('') : emptyRow(7, 'No messages match these filters.');
}
async function loadExceptions() {
    const status = $('#exception-filter').value;
    const data = await api(`/api/exceptions${status ? `?status=${encodeURIComponent(status)}` : ''}`);
    $('#exceptions-table').innerHTML = data.items.length ? data.items.map(exception =>
        `<tr><td>${exception.id}</td><td class="message-id">${escapeText(exception.messageID.slice(0, 16))}…</td><td>${escapeText(exception.reason)}</td><td>${badge(exception.status)}</td><td>${escapeText(formatTime(exception.createdAt))}</td><td><button class="button secondary inspect-exception" data-id="${exception.id}">Inspect</button></td></tr>`
    ).join('') : emptyRow(6, 'The exception queue is empty.');
}
async function loadRules() {
    const rules = await api('/api/rules');
    $('#rules-table').innerHTML = rules.map(rule =>
        `<tr data-rule="${rule.id}"><td>${escapeText(rule.name)}</td><td><code>${escapeText(rule.messageType)}</code></td><td><select class="rule-destination"><option ${rule.destination === 'Inventory' ? 'selected' : ''}>Inventory</option><option ${rule.destination === 'Supplier' ? 'selected' : ''}>Supplier</option><option ${rule.destination === 'Orders' ? 'selected' : ''}>Orders</option><option ${rule.destination === 'Warehouse' ? 'selected' : ''}>Warehouse</option></select></td><td><input class="rule-priority" type="number" min="0" max="1000" value="${rule.priority}"></td><td><input class="rule-enabled" type="checkbox" ${rule.enabled ? 'checked' : ''} aria-label="Enable ${escapeText(rule.name)}"></td><td><button class="button secondary save-rule">Save</button></td></tr>`
    ).join('') || emptyRow(6, 'No routing rules configured.');
}
async function loadFeederStatus() {
    const status = await api('/api/feeder/status');
    $('#feeder-badge').textContent = status.running ? 'RUNNING' : 'STOPPED';
    $('#feeder-badge').classList.toggle('running', status.running);
    $('#overview-feeder').textContent = status.running ? 'Running' : 'Stopped';
    $('.feeder-running').classList.toggle('is-running', status.running);
    $('#overview-interval').textContent = `1 message / ${status.intervalSeconds}s`;
    $('#overview-error-rate').textContent = `Error rate: ${status.errorPercent}%`;
    $('#telemetry-feeder').textContent = status.running ? 'Running' : 'Stopped';
    $('#telemetry-interval').textContent = `${status.intervalSeconds} seconds`;
    $('#telemetry-error-rate').textContent = `${status.errorPercent}%`;
    $('#interval').value = status.intervalSeconds;
    $('#error-percent').value = status.errorPercent;
    $('#feeder-generated').textContent = status.generated;
    $('#feeder-delivered').textContent = status.delivered;
    $('#feeder-errors').textContent = status.exceptions;
}
async function inspectMessage(id) {
    const data = await api(`/api/messages/${encodeURIComponent(id)}`);
    try { $('#message-json').textContent = JSON.stringify(JSON.parse(data.message.payload), null, 2); }
    catch { $('#message-json').textContent = data.message.payload; }
    $('#message-audit').innerHTML = data.audit.map(entry => `<li>${escapeText(entry.action)} — ${escapeText(entry.details)}<span>${escapeText(formatTime(entry.createdAt))}</span></li>`).join('') || '<li>No audit events recorded.</li>';
    $('#message-detail').hidden = false;
}
async function inspectException(id) {
    const data = await api(`/api/exceptions/${id}`);
    currentExceptionId = id;
    const message = data.message;
    let originalObject;
    try { originalObject = JSON.parse(message.payload); } catch { originalObject = message.payload; }
    $('#exception-title').textContent = `Exception #${data.exception.id} · ${data.exception.status}`;
    $('#exception-reason').textContent = data.exception.reason;
    $('#exception-original').textContent = typeof originalObject === 'string' ? originalObject : JSON.stringify(originalObject, null, 2);
    let corrected;
    try {
        const innerPayload = JSON.parse(message.payload);
        corrected = {messageId: message.id, type: message.messageType, source: message.source, timestamp: message.receivedAt, payload: innerPayload};
    } catch {
        corrected = {messageId: message.id, type: 'INVENTORY_UPDATE', source: 'WAREHOUSE_01', timestamp: new Date().toISOString(), payload: {sku: 'SKU-1001', quantity: 1, location: 'ZONE-A'}};
    }
    if (data.exception.correctedPayload) {
        try { corrected = JSON.parse(data.exception.correctedPayload); } catch { /* use safe editable defaults */ }
    }
    $('#corrected-json').value = JSON.stringify(corrected, null, 2);
    $('#exception-audit').innerHTML = data.audit.map(entry => `<li>${escapeText(entry.action)} — ${escapeText(entry.details)}<span>${escapeText(formatTime(entry.createdAt))}</span></li>`).join('') || '<li>No audit events recorded.</li>';
    $('#exception-detail').hidden = false;
}
function activateView() {
    const requested = (location.hash || '#overview').slice(1);
    const valid = ['overview', 'messages', 'exceptions', 'rules', 'feeder'];
    const target = requested === 'telemetry' ? 'overview'
        : requested === 'settings' ? 'feeder'
            : valid.includes(requested) ? requested : 'overview';
    document.querySelectorAll('.view').forEach(section => section.classList.toggle('active', section.id === target));
    document.querySelectorAll('.nav-link').forEach(link => link.classList.toggle('active', link.hash === `#${requested}`));
    $('#page-title').textContent = ({overview: 'Overview', messages: 'Messages', exceptions: 'Exceptions', rules: 'Routing rules', feeder: 'Data feeder'})[target];
    if (target === 'messages') loadMessages().catch(error => showNotice(error.message, true));
    if (target === 'exceptions') loadExceptions().catch(error => showNotice(error.message, true));
    if (target === 'rules') loadRules().catch(error => showNotice(error.message, true));
    if (target === 'feeder') loadFeederStatus().catch(error => showNotice(error.message, true));
}
async function runAction(action, message) {
    try { const result = await action(); showNotice(message); await loadStats(); activateView(); return result; }
    catch (error) { showNotice(error.message, true); return null; }
}

document.addEventListener('click', async (event) => {
    const target = event.target;
    if (target.matches('.inspect-message')) inspectMessage(target.dataset.id).catch(error => showNotice(error.message, true));
    if (target.matches('.inspect-exception')) inspectException(target.dataset.id).catch(error => showNotice(error.message, true));
    if (target.matches('.save-rule')) {
        const row = target.closest('tr');
        await runAction(() => api(`/api/rules/${row.dataset.rule}`, {method: 'PUT', body: JSON.stringify({
            priority: Number(row.querySelector('.rule-priority').value),
            enabled: row.querySelector('.rule-enabled').checked,
            destination: row.querySelector('.rule-destination').value
        })}), 'Routing rule updated.');
    }
    if (target.matches('[data-close]')) $(`#${target.dataset.close}`).hidden = true;
});
const refreshButton = $('#refresh-button');
if (refreshButton) refreshButton.addEventListener('click', () => runAction(loadStats, 'Dashboard data refreshed.'));
$('#filter-button').addEventListener('click', () => loadMessages().catch(error => showNotice(error.message, true)));
$('#exception-filter').addEventListener('change', () => loadExceptions().catch(error => showNotice(error.message, true)));
$('#start-feeder').addEventListener('click', () => runAction(() => api('/api/feeder/start', {method: 'POST'}), 'Feeder started.'));
$('#stop-feeder').addEventListener('click', () => runAction(() => api('/api/feeder/stop', {method: 'POST'}), 'Feeder stopped.'));
$('#generate-one').addEventListener('click', async () => {
    const result = await runAction(() => api('/api/feeder/generate', {method: 'POST'}), 'One synthetic message generated.');
    if (result) showResult(result);
});
$('#generate-batch').addEventListener('click', async () => {
    const count = Number($('#batch-size').value);
    const result = await runAction(() => api('/api/feeder/batch', {method: 'POST', body: JSON.stringify({count})}), `${count} synthetic messages generated.`);
    if (result) showResult(result);
});
$('#inject-error').addEventListener('click', async () => {
    const kind = $('#error-kind').value;
    const result = await runAction(() => api('/api/feeder/inject-error', {method: 'POST', body: JSON.stringify({kind})}), `Injected ${kind} scenario.`);
    if (result) showResult(result);
});
$('#feeder-config').addEventListener('submit', event => {
    event.preventDefault();
    runAction(() => api('/api/feeder/config', {method: 'PUT', body: JSON.stringify({
        intervalSeconds: Number($('#interval').value), errorPercent: Number($('#error-percent').value)
    })}), 'Feeder settings saved.');
});
$('#retry-exception').addEventListener('click', async () => {
    try {
        const message = JSON.parse($('#corrected-json').value);
        const result = await api(`/api/exceptions/${currentExceptionId}/retry`, {method: 'POST', body: JSON.stringify({message})});
        showResult(result);
        showNotice(result.status === 'DELIVERED' ? 'Correction validated and message delivered.' : `Retry created an exception: ${result.reason}`, result.status !== 'DELIVERED');
        await loadStats(); await loadExceptions();
    } catch (error) { showNotice(error.message, true); }
});
$('#reject-exception').addEventListener('click', () => runAction(() => api(`/api/exceptions/${currentExceptionId}/reject`, {method: 'POST'}), 'Exception rejected.'));
$('#analyse-exception').addEventListener('click', async () => {
    try {
        const result = await api(`/api/exceptions/${currentExceptionId}/analyse`, {method: 'POST'});
        showResult({advisoryOnly: result.advisoryOnly, suggestion: result.suggestion});
    } catch (error) { showNotice(error.message, true); }
});
function showResult(result) {
    $('#dialog-content').textContent = JSON.stringify(result, null, 2);
    $('#result-dialog').showModal();
}
$('#clock').textContent = new Date().toLocaleString();
window.addEventListener('hashchange', activateView);
loadStats().catch(error => showNotice(error.message, true));
loadGrafanaPanels();
activateView();
window.setInterval(() => loadStats().catch(error => showNotice(error.message, true)), 3000);
window.setInterval(loadGrafanaPanels, 15000);
