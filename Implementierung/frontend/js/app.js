/**
 * BOKERPHE - ONE FILE TO RULE THEM ALL
 * Combined: session.js, api.js, auth.js, app.js, asset.js, data.js, user.js
 */

// --- SESSION MANAGEMENT ---
const session = {
    token: null,
    user: null
};

const assetStore = new Map();

function getToken() { return session.token; }
function getUser() { return session.user; }
function setSession(token, user) {
    session.token = token;
    session.user = user;
}
function clearSession() {
    session.token = null;
    session.user = null;
}
function isAuthenticated() { return !!session.token; }

// --- ACTIVITY TIMER ---
let inactivityTimer;
const INACTIVITY_LIMIT = 2 * 60 * 1000; // 2 minutes

function resetInactivityTimer() {
    clearTimeout(inactivityTimer);
    if (isAuthenticated()) {
        inactivityTimer = setTimeout(() => {
            ui.toast('Session expired due to inactivity', 'warning');
            auth.logout();
        }, INACTIVITY_LIMIT);
    }
}

function startActivityMonitoring() {
    document.addEventListener('click', resetInactivityTimer);
    document.addEventListener('keydown', resetInactivityTimer); // Optional: also track keys
    document.addEventListener('mousemove', resetInactivityTimer); // Optional: track mouse
    resetInactivityTimer();
}

function stopActivityMonitoring() {
    clearTimeout(inactivityTimer);
    document.removeEventListener('click', resetInactivityTimer);
    document.removeEventListener('keydown', resetInactivityTimer);
    document.removeEventListener('mousemove', resetInactivityTimer);
}

// --- UI HELPERS ---
const ui = {
    toast(message, type = 'info') {
        const container = document.getElementById('toast-container') || createToastContainer();
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.innerHTML = `
            <div class="toast-content">
                <span class="toast-icon">${getIcon(type)}</span>
                <span class="toast-message">${message}</span>
            </div>
            <button class="toast-close">&times;</button>
        `;
        container.appendChild(toast);

        // Auto-remove after 4 seconds (allows for entry + read time + exit)
        const timeout = setTimeout(() => removeToast(toast), 4000);

        toast.querySelector('.toast-close').onclick = () => {
            clearTimeout(timeout);
            removeToast(toast);
        };
    },
    prompt(title, message, onSubmit) {
        const overlay = document.getElementById('global-modal-overlay');
        const content = document.getElementById('global-modal-content');
        if (!overlay || !content) {
            const res = window.prompt(`${title}\n\n${message}`);
            if (res !== null) onSubmit(res);
            return;
        }

        content.innerHTML = `
            <h2 style="margin-bottom: 1rem;">${title}</h2>
            <p style="margin-bottom: 1.5rem; color: var(--text-secondary);">${message}</p>
            <textarea id="prompt-input" style="width: 100%; min-height: 100px; margin-bottom: 1.5rem; background: rgba(0,0,0,0.2); border: 1px solid var(--border); color: white; border-radius: 8px; padding: 1rem; font-family: inherit;" placeholder="Enter details..."></textarea>
            <div style="display: flex; gap: 1rem; justify-content: flex-end;">
                <button class="btn-text" id="prompt-cancel">Abbrechen</button>
                <button class="btn-primary" id="prompt-submit" style="width: auto; padding: 0.8rem 2rem;">Senden</button>
            </div>
        `;

        overlay.classList.remove('hidden'); toggleScrollLock(true);
        const input = document.getElementById('prompt-input');
        input.focus();

        document.getElementById('prompt-cancel').onclick = () => {
            overlay.classList.add('hidden');
            toggleScrollLock(false);
        };

        document.getElementById('prompt-submit').onclick = () => {
            const val = input.value.trim();
            if (val) {
                overlay.classList.add('hidden');
                toggleScrollLock(false);
                onSubmit(val);
            } else {
                ui.toast('Input required', 'error');
            }
        };
    },
    confirm(title, message) {
        return new Promise((resolve) => {
            const overlay = document.getElementById('global-modal-overlay');
            const content = document.getElementById('global-modal-content');
            if (!overlay || !content) {
                resolve(window.confirm(`${title}\n\n${message}`));
                return;
            }

            content.innerHTML = `
                <h2 style="margin-bottom: 1rem;">${title}</h2>
                <p style="margin-bottom: 1.5rem; color: var(--text-secondary);">${message}</p>
                <div style="display: flex; gap: 1rem; justify-content: flex-end;">
                    <button class="btn-text" id="confirm-cancel">Abbrechen</button>
                    <button class="btn-primary" id="confirm-submit" style="width: auto; padding: 0.8rem 2rem;">OK</button>
                </div>
            `;

            overlay.classList.remove('hidden');
            toggleScrollLock(true);

            document.getElementById('confirm-cancel').onclick = () => {
                overlay.classList.add('hidden');
                toggleScrollLock(false);
                resolve(false);
            };

            document.getElementById('confirm-submit').onclick = () => {
                overlay.classList.add('hidden');
                toggleScrollLock(false);
                resolve(true);
            };
        });
    },
    formatDateTime(dateStr) {
        if (!dateStr) return '-';
        const d = new Date(dateStr);
        if (isNaN(d.getTime())) return '-';
        const day = d.getDate().toString().padStart(2, '0');
        const month = (d.getMonth() + 1).toString().padStart(2, '0');
        const year = d.getFullYear(); // 4 digits
        const hours = d.getHours().toString().padStart(2, '0');
        const minutes = d.getMinutes().toString().padStart(2, '0');
        return `${day}.${month}.${year} ${hours}:${minutes}`;
    }
};
function createToastContainer() { const div = document.createElement('div'); div.id = 'toast-container'; document.body.appendChild(div); return div; }
function removeToast(toast) {
    if (toast.classList.contains('hide')) return;
    toast.classList.add('hide');
    // The 'animationend' listener handles the actual .remove()
    toast.addEventListener('animationend', () => toast.remove(), { once: true });
}

function toggleScrollLock(lock) {
    if (lock) {
        document.body.classList.add('no-scroll');
    } else {
        // Only unlock if NO other modals/overlays are visible
        const anyVisible = document.querySelectorAll('.modal-overlay:not(.hidden)').length > 0;
        if (!anyVisible) {
            document.body.classList.remove('no-scroll');
        }
    }
}

function getIcon(type) {
    if (type === 'success') return `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"></polyline></svg>`;
    if (type === 'error') return `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="8" x2="12" y2="12"></line><line x1="12" y1="16" x2="12.01" y2="16"></line></svg>`;
    if (type === 'warning') return `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path><line x1="12" y1="9" x2="12" y2="13"></line><line x1="12" y1="17" x2="12.01" y2="17"></line></svg>`;
    return `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="16" x2="12" y2="12"></line><line x1="12" y1="8" x2="12.01" y2="8"></line></svg>`;
}

// --- API CLIENT ---
const API_PREFIX = `${window.location.protocol}//${window.location.hostname}:8080/api/v1`;

const api = {
    async request(endpoint, options = {}) {
        const headers = { 'Content-Type': 'application/json', ...options.headers };

        if (!headers['Authorization']) {
            const token = getToken();
            if (token) headers['Authorization'] = `Bearer ${token}`;
        }

        const config = { ...options, headers };

        try {
            const response = await fetch(`${API_PREFIX}${endpoint}`, config);

            if (response.status === 401) {
                // Only global logout if NOT the login endpoint
                if (endpoint !== '/auth/login') {
                    window.dispatchEvent(new CustomEvent('auth:logout'));
                }
                throw new Error('Unauthorized');
            }
            if (response.status === 204) return null;

            if (!response.ok) {
                const text = await response.text();
                let message = `Error ${response.status}`;
                if (text) {
                    try {
                        const errorData = JSON.parse(text);
                        message = errorData.message || message;
                    } catch (e) {
                        message = text || message;
                    }
                }
                const error = new Error(message);
                error.status = response.status;
                throw error;
            }
            const text = await response.text();
            if (!text) return null;
            return JSON.parse(text);
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    },
    get(endpoint, options = {}) { return this.request(endpoint, { method: 'GET', ...options }); },
    post(endpoint, data, options = {}) { return this.request(endpoint, { method: 'POST', body: JSON.stringify(data), ...options }); },
    put(endpoint, data, options = {}) { return this.request(endpoint, { method: 'PUT', body: JSON.stringify(data), ...options }); },
    patch(endpoint, data, options = {}) { return this.request(endpoint, { method: 'PATCH', body: JSON.stringify(data), ...options }); },
    delete(endpoint, options = {}) { return this.request(endpoint, { method: 'DELETE', ...options }); }
};

// --- AUTH SERVICE ---
const auth = {
    isAuthenticated: () => isAuthenticated(),
    getUser: () => getUser(),
    getToken: () => getToken(),

    async login(email, password) {
        try {
            // Note: Login gives a token.
            const response = await api.post('/auth/login', { email, password });
            if (response.token) {
                // Manually verify user details immediately
                const userResponse = await api.get('/auth/me', { headers: { 'Authorization': `Bearer ${response.token}` } });
                if (userResponse.active === false) throw new Error('Account is deactivated');

                const userData = {
                    id: userResponse.id,
                    email: userResponse.email,
                    firstName: userResponse.firstName,
                    lastName: userResponse.lastName,
                    role: userResponse.role,
                    active: userResponse.active,
                    personnelNumber: userResponse.personnelNumber
                };

                setSession(response.token, userData);

                // Persist session
                localStorage.setItem('bokerfi_token', response.token);
                localStorage.setItem('bokerfi_user', JSON.stringify(userData));

                startActivityMonitoring();

                return getUser();
            }
            throw new Error('No token received');
        } catch (error) {
            console.error('Login failed', error);
            throw error;
        }
    },
    logout() {
        clearSession();
        localStorage.removeItem('bokerfi_token');
        localStorage.removeItem('bokerfi_user');
        stopActivityMonitoring();

        window.location.hash = 'landing';
        document.getElementById('main-layout').classList.add('hidden');
        document.getElementById('auth-view').classList.add('hidden');
        document.getElementById('landing-view').classList.remove('hidden');
    }
};

// --- GLOBAL ASSET ACTION HANDLERS ---
window.handleAssign = async (assetId) => {
    try {
        const asset = await api.get(`/assets/${assetId}`);
        if (asset.status !== 'IN_STOCK' && asset.status !== 'READY_FOR_INITIAL_PICKUP') {
            return ui.toast(`Cannot assign asset in status ${asset.status}`, 'error');
        }
        showAssignAssetModal(assetId);
    } catch (e) { ui.toast(e.message, 'error'); }
};

window.handleReturnDirect = async (id) => {
    if (await ui.confirm('Return Asset', 'Directly return this asset to stock and end the assignment?')) {
        try {
            await api.post(`/assets/${id}/return-direct`);
            ui.toast('Asset returned to stock', 'success');
            closeAndRefresh();
        } catch (e) { ui.toast(e.message, 'error'); }
    }
};

window.handleConfirmHandover = async (id) => { try { await api.post(`/assets/${id}/confirm-handover`); ui.toast('Handover confirmed', 'success'); closeAndRefresh(); } catch (e) { ui.toast(e.message, 'error'); } };
window.handleRetire = async (id) => { if (await ui.confirm('Retire Asset', 'Are you sure you want to retire this asset?')) { try { await api.post(`/assets/${id}/retire`); ui.toast('Asset retired', 'success'); closeAndRefresh(); } catch (e) { ui.toast(e.message, 'error'); } } };
window.handleMarkFinalReturn = async (id) => { if (await ui.confirm('Mark for Return', 'Mark for return?')) { try { await api.post(`/assets/${id}/mark-for-final-return`); ui.toast('Marked for return', 'success'); closeAndRefresh(); } catch (e) { ui.toast(e.message, 'error'); } } };
window.handleReportDefect = async (id) => {
    if (await ui.confirm('Report Defect', 'Report this asset as defective?')) {
        try {
            await api.post(`/assets/${id}/report-defect`, "Defect reported");
            ui.toast('Defect reported', 'success');
            closeAndRefresh();
        } catch (e) { ui.toast(e.message, 'error'); }
    }
};
window.handleMarkLost = async (id) => { if (await ui.confirm('Report Lost', 'Report this asset as lost?')) { try { await api.post(`/assets/${id}/mark-lost`); ui.toast('Asset reported as lost', 'warning'); closeAndRefresh(); } catch (e) { ui.toast(e.message, 'error'); } } };
window.handleConfirmRepairReturn = async (id) => { try { await api.post(`/assets/${id}/confirm-repair-return`); ui.toast('Repair return confirmed', 'success'); closeAndRefresh(); } catch (e) { ui.toast(e.message, 'error'); } };
window.handleBeginRepair = async (id) => { try { await api.post(`/assets/${id}/begin-repair-maintenance`); ui.toast('Repair started', 'success'); closeAndRefresh(); } catch (e) { ui.toast(e.message, 'error'); } };
window.handleBeginScheduledMaintenance = async (id) => { try { await api.post(`/assets/${id}/begin-scheduled-maintenance`); ui.toast('Scheduled maintenance started', 'success'); closeAndRefresh(); } catch (e) { ui.toast(e.message, 'error'); } };
window.handleFinishRepair = async (id) => {
    try {
        const asset = await api.get(`/assets/${id}`);
        await api.post(`/assets/${id}/finish-repair`);
        let msg = 'Maintenance finished';
        if (asset.assignee) msg += `. Employee ${asset.assignee.firstName} ${asset.assignee.lastName} has been notified via Email.`;
        ui.toast(msg, 'success');
        closeAndRefresh();
    } catch (e) { ui.toast(e.message, 'error'); }
};
window.handleConfirmLost = async (id) => { if (await ui.confirm('Confirm Loss', 'Confirm asset as lost? This cannot be undone.')) { try { await api.post(`/assets/${id}/confirm-lost`); ui.toast('Asset confirmed lost', 'warning'); closeAndRefresh(); } catch (e) { ui.toast(e.message, 'error'); } } };
window.handleConfirmFinalReturn = async (id) => { try { await api.post(`/assets/${id}/confirm-final-return`); ui.toast('Return confirmed', 'success'); closeAndRefresh(); } catch (e) { ui.toast(e.message, 'error'); } };
window.handleBeginFinalMaintenance = async (id) => { try { await api.post(`/assets/${id}/begin-final-maintenance`); ui.toast('Maintenance started', 'success'); closeAndRefresh(); } catch (e) { ui.toast(e.message, 'error'); } };
window.handleRestock = async (id) => { try { await api.post(`/assets/${id}/restock`); ui.toast('Asset restocked', 'success'); closeAndRefresh(); } catch (e) { ui.toast(e.message, 'error'); } };

// Status override removed

window.handleUpdateAssetDetails = async (id) => {
    const typeId = document.getElementById('edit-asset-model-select').value;
    const types = await api.get('/assets/types');
    const selectedAssetType = types.find(t => t.id == typeId);

    const payload = {
        name: selectedAssetType ? selectedAssetType.description : document.getElementById('edit-asset-name').value,
        inventoryNumber: document.getElementById('edit-asset-inventory').value,
        model: selectedAssetType ? selectedAssetType.name : document.getElementById('edit-asset-model-input').value,
        description: document.getElementById('edit-asset-description').value,
        assetTypeId: parseInt(typeId),
        locationId: parseInt(document.getElementById('edit-asset-location').value),
        purchaseDate: document.getElementById('edit-asset-purchase-date').value || null,
        warrantyEnd: document.getElementById('edit-asset-warranty-end').value || null
    };
    try {
        await api.patch(`/assets/${id}`, payload);
        ui.toast('Asset updated successfully', 'success');
        closeAndRefresh();
    } catch (e) {
        const msg = e.status === 409 ? 'Inventory number already in use' : (e.message || 'Update failed');
        ui.toast(msg, 'error');
    }
};

window.closeModal = () => {
    const modal = document.getElementById('modal-overlay');
    const content = document.getElementById('modal-content');
    if (modal) modal.classList.add('hidden');
    if (content) {
        content.style.maxWidth = '';
        content.style.padding = '';
    }
    toggleScrollLock(false);
};

window.closeAndRefresh = () => {
    window.closeModal();
    loadAssets();
};

// --- CONTROLLERS ---

// -- ASSET CONTROLLER --
async function renderAssetView(container) {
    const userRole = auth.getUser().role;
    const isEmployee = userRole === 'EMPLOYEE';
    const title = isEmployee ? 'My Assets' : 'Assets';
    document.getElementById('page-title').textContent = isEmployee ? 'My Assets' : 'Asset Management';

    container.innerHTML = `
        <div class="actions-bar" style="display: flex; justify-content: flex-end; margin-bottom: 2rem; gap: 1rem;">
            <!-- h2 removed as per user request (redundant with page title) -->
            <div style="display: flex; gap: 1rem; flex-wrap: wrap;">
                ${!isEmployee ? `
                <input type="text" id="asset-search" placeholder="Search assets..." style="padding: 0.5rem; border-radius: 4px; border: 1px solid var(--border); background: var(--bg-dark); color: white;">
                <select id="asset-filter-status" style="padding: 0.5rem; border-radius: 4px; border: 1px solid var(--border); background: var(--bg-dark); color: white;">
                    <option value="">All Statuses</option>
                    <option value="IN_STOCK">In Stock</option>
                    <option value="ASSIGNED">Assigned</option>
                    <option value="READY_FOR_INITIAL_PICKUP">Ready for Initial Pickup</option>
                    <option value="WAITING_FOR_REPAIR_RETURN">Repair Return Pending</option>
                    <option value="MAINTENANCE_REPAIR">In Repair</option>
                    <option value="READY_FOR_REPAIR_PICKUP">Ready for Repair Pickup</option>
                    <option value="MARKED_LOST">Marked Lost</option>
                    <option value="LOST">Lost</option>
                    <option value="RETIRED">Retired</option>
                </select>
                ` : ''}
                ${(userRole === 'ADMIN' || userRole === 'MANAGER') ? '<button id="create-asset-btn" class="btn-primary" style="width: auto;">+ New Asset</button>' : ''}
            </div>
        </div>
        <div class="card" style="background: var(--bg-card); border-radius: 8px; overflow: hidden;">
            <div class="table-container">
                <table class="data-table">
                    <thead>
                        ${isEmployee ? `
                        <tr>
                            <th>Inventory #</th>
                            <th>Type</th>
                            <th>Model</th>
                            <th>Status</th>
                            <th>Section</th>
                            <th>Location</th>
                            <th>Return Deadline</th>
                            <th>Actions</th>
                        </tr>
                        ` : `
                        <tr>
                            <th>Inventory #</th>
                            <th>Type</th>
                            <th>Model</th>
                            <th>Building</th>
                            <th>Section</th>
                            <th>Assigned To</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                        `}
                    </thead>
                    <tbody id="asset-list">
                         <tr><td colspan="${isEmployee ? 6 : 8}" style="text-align: center;">Loading...</td></tr>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Create/Edit Modal -->
        <div id="modal-overlay" class="modal-overlay hidden">
            <div id="modal-content" class="modal-content"></div>
        </div>
    `;

    const createBtn = document.getElementById('create-asset-btn');
    if (createBtn) createBtn.addEventListener('click', () => showCreateAssetModal());

    if (!isEmployee) {
        const filterStatus = document.getElementById('asset-filter-status');
        const searchInput = document.getElementById('asset-search');
        if (filterStatus) filterStatus.addEventListener('change', loadAssets);
        if (searchInput) searchInput.addEventListener('input', () => { loadAssets(); });
    }

    await loadAssets();
}

async function loadAssets() {
    try {
        const filterStatus = document.getElementById('asset-filter-status')?.value || '';
        const search = document.getElementById('asset-search')?.value.toLowerCase() || '';

        let assets = await api.get('/assets');
        assets.forEach(a => assetStore.set(a.id, a));

        // Apply filters
        if (filterStatus === 'REPORTS') {
            assets = assets.filter(a => a.status === 'MARKED_LOST' || a.status === 'WAITING_FOR_REPAIR_RETURN' || a.status === 'RETURNED_REPAIR');
        } else if (filterStatus) {
            assets = assets.filter(a => a.status === filterStatus);
        }

        if (search) {
            assets = assets.filter(a =>
                (a.inventoryNumber && a.inventoryNumber.toLowerCase().includes(search)) ||
                (a.model && a.model.toLowerCase().includes(search)) ||
                (a.type?.description && a.type.description.toLowerCase().includes(search)) ||
                (a.type?.name && a.type.name.toLowerCase().includes(search)) ||
                (a.location?.name && a.location.name.toLowerCase().includes(search)) ||
                (a.location?.sections && a.location.sections.some(s => s.toLowerCase().includes(search))) ||
                (a.assignee && (a.assignee.firstName + ' ' + a.assignee.lastName).toLowerCase().includes(search))
            );
        }

        const list = document.getElementById('asset-list');
        if (!list) return;

        if (assets.length === 0) {
            list.innerHTML = '<tr><td colspan="8" style="text-align: center;">No assets found.</td></tr>';
            return;
        }

        if (auth.getUser().role === 'EMPLOYEE') {
            list.innerHTML = `
                <div class="table-container">
                    <table class="data-table">
                        <tbody>
                            ${assets.map(asset => `
                                <tr>
                                    <td>${asset.inventoryNumber || 'N/A'}</td>
                                    <td>${asset.type?.description || 'N/A'}</td>
                                    <td>${asset.type?.name || asset.model || 'N/A'}</td>
                                    <td><span class="status-badge status-${(asset.status || 'unknown').toLowerCase()}">${asset.status}</span></td>
                                    <td>${asset.location?.sections ? asset.location.sections.join(', ') : 'N/A'}</td>
                                    <td>${asset.location?.name || 'N/A'}</td>
                                    <td>${ui.formatDateTime(asset.returnDeadline)}</td>
                                    <td>
                                        <div class="action-buttons-row" style="display: flex; gap: 0.5rem;">
                                         ${asset.status === 'ASSIGNED' ? `
                                            <button class="btn-text" style="color: var(--warning); padding: 0.25rem 0.5rem; background: rgba(255, 193, 7, 0.1);" onclick="event.stopPropagation(); window.handleReportDefect(${asset.id})">Defekt</button>
                                            <button class="btn-text" style="color: var(--danger); padding: 0.25rem 0.5rem; background: rgba(255, 77, 77, 0.1);" onclick="event.stopPropagation(); window.handleMarkLost(${asset.id})">Verlust</button>
                                        ` : ''}
                                        </div>
                                    </td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>
            `;
        } else {
            list.innerHTML = `
                <div class="table-container">
                    <table class="data-table">
                        <tbody>
                            ${assets.map(asset => `
                                <tr onclick="showEditAssetModal(${asset.id})" style="cursor: pointer;">
                                    <td>${asset.inventoryNumber || 'N/A'}</td>
                                    <td>${asset.type?.description || 'N/A'}</td>
                                    <td>${asset.type?.name || asset.model || 'N/A'}</td>
                                    <td>${asset.location?.sections ? asset.location.sections.join(', ') : 'N/A'}</td>
                                    <td>${asset.location?.name || 'N/A'}</td>
                                    <td>${asset.assignee ? (asset.assignee.firstName + ' ' + asset.assignee.lastName) : '<span style="color: grey;">Unassigned</span>'}</td>
                                    <td><span class="status-badge status-${(asset.status || 'unknown').toLowerCase()}">${asset.status || 'UNKNOWN'}</span></td>
                                    <td><button class="btn-text" style="padding: 0.25rem 0.5rem;" onclick="showEditAssetModal(${asset.id}); event.stopPropagation();">Actions</button></td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>
            `;
        }

        // Expose window functions for the modal
        window.showEditAssetModal = showEditAssetModal;
        window.deleteAsset = async (id) => {
            if (await ui.confirm('Delete Asset', 'Are you sure you want to delete this asset?')) {
                try {
                    await api.delete(`/assets/${id}`);
                    document.getElementById('modal-overlay').classList.add('hidden');
                    ui.toast('Asset deleted successfully', 'success');
                    loadAssets();
                } catch (e) { ui.toast(e.message, 'error'); }
            }
        };

    } catch (e) {
        console.error('Failed to load assets:', e);
        const list = document.getElementById('asset-list');
        if (list) list.innerHTML = '<tr><td colspan="8" style="color: var(--danger); text-align: center;">Error loading assets</td></tr>';
    }
}

async function showCreateAssetModal() {
    const modalContent = document.getElementById('modal-content');

    // Fetch dependencies
    const [types, locations] = await Promise.all([
        api.get('/assets/types'),
        api.get('/locations')
    ]);

    // 1. Group by Description (Type) to get unique Categories
    // Use 'Standard' fallback if description is missing
    const uniqueTypes = [...new Set(types.map(t => t.description || 'Standard'))].sort();

    modalContent.innerHTML = `
        <h2>Create New Asset</h2>
        <form id="create-asset-form" style="margin-top: 1rem;">
            <div class="form-classic">
                <div class="form-group">
                    <label>Inventory Number</label>
                    <input name="inventoryNumber" required class="styled-input">
                </div>

                <!-- 1. Type Selection (Category) -->
                <div class="form-group">
                    <label>Type</label>
                    <select id="type-select" class="styled-select" required>
                        <option value="">-- Select Type --</option>
                        ${uniqueTypes.map(t => `<option value="${t}">${t}</option>`).join('')}
                    </select>
                </div>

                <!-- 2. Model Selection (Specific AssetType) -->
                <div class="form-group">
                    <label>Model</label>
                    <select id="model-select" name="typeId" class="styled-select" required disabled>
                        <option value="">-- Select Type First --</option>
                    </select>
                </div>

                <div class="form-group">
                     <label>Building</label>
                     <select id="create-building-select" class="styled-select" required>
                        <option value="">-- Select Building --</option>
                        ${[...new Set(locations.flatMap(l => l.sections || []))].sort().map(b => `<option value="${b}">${b}</option>`).join('')}
                    </select>
                </div>
                 <div class="form-group">
                     <label>Section</label>
                     <select id="create-section-select" name="locationId" class="styled-select" required disabled>
                        <option value="">-- Select Building First --</option>
                    </select>
                </div>
                 <div class="form-group">
                    <label>Purchase Date</label>
                    <input type="date" name="purchaseDate" class="styled-input">
                </div>
                 <div class="form-group">
                    <label>Warranty End</label>
                    <input type="date" name="warrantyEnd" class="styled-input">
                </div>
                 <div class="form-group full-width">
                    <label>Note</label>
                    <textarea name="note" class="styled-input" style="height: 80px;"></textarea>
                </div>
            </div>
            <div style="margin-top: 1.5rem; display: flex; justify-content: flex-end; gap: 1rem;">
                <button type="button" class="btn-text" onclick="window.closeModal()">Cancel</button>
                <button type="submit" class="btn-primary">Create Asset</button>
            </div>
        </form>
    `;
    document.getElementById('modal-overlay').classList.remove('hidden'); toggleScrollLock(true);

    // Cascading Logic: Type (Description) -> Model (Name)
    const typeSelect = document.getElementById('type-select');
    const modelSelect = document.getElementById('model-select');

    typeSelect.addEventListener('change', () => {
        const selectedType = typeSelect.value;
        modelSelect.innerHTML = '<option value="">-- Select Model --</option>';
        modelSelect.disabled = !selectedType;

        if (selectedType) {
            const matchingModels = types.filter(t => (t.description || 'Standard') === selectedType);
            modelSelect.innerHTML += matchingModels.map(m => `<option value="${m.id}">${m.name}</option>`).join('');
        }
    });

    const buildingSelectCre = document.getElementById('create-building-select');
    const sectionSelectCre = document.getElementById('create-section-select');

    buildingSelectCre.addEventListener('change', () => {
        const selectedBuilding = buildingSelectCre.value;
        sectionSelectCre.innerHTML = '<option value="">-- Select Section --</option>';
        sectionSelectCre.disabled = !selectedBuilding;
        if (selectedBuilding) {
            const matchingLocs = locations.filter(l => l.sections?.includes(selectedBuilding));
            sectionSelectCre.innerHTML += matchingLocs.map(l => `<option value="${l.id}">${l.name}</option>`).join('');
        }
    });

    document.getElementById('create-asset-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(e.target);

        // typeId comes primarily from the Model select (which is the actual AssetType entity)
        const typeId = formData.get('typeId');

        // Retrieve the full object to be safe
        const selectedAssetType = types.find(t => t.id == typeId);

        const data = {
            inventoryNumber: formData.get('inventoryNumber'),
            name: selectedAssetType.name,         // Model Name
            typeId: Number(typeId),
            model: selectedAssetType.description, // Description/category stored as model string in legacy logic? 
            // Wait, checking original submit logic:
            // name: selectedType.name (was Category/Model?)
            // model: selectedType.description (was Model/Type?)
            // Let's stick to the visible labels mapping:
            // The User sees "Model" as the Name. 
            // The User sees "Type" as the Description.
            // Backend expects 'name' and 'model' fields on Asset.
            // Asset.model corresponds to 'lenovo 99' usually? 
            // Let's re-read backend Asset.java if needed, but safe bet is:
            // Asset.name = "Laptop" (Type) or "Lenovo 99" (Model)?
            // In original logic: 
            // name: camelCase types.name 
            // model: types.description
            // But user said Swapped labels.
            // So Name = Model, Description = Type.
            // I will save Asset.name = selectedAssetType.name (Model)
            // Asset.model = selectedAssetType.description (Type)
            // OR SHOULD I SWAP?
            // Let's look at the table rendering: 
            // <td>${asset.type?.name || 'N/A'}</td> (This is Column 2)
            // <td>${asset.model || 'N/A'}</td> (This is Column 3)
            // Headers: Type, Model.
            // So Column 2 (Type) should show "Laptop". Column 3 (Model) should show "Lenovo".
            // If asset.type.name is used for Type column, then AssetType.name MUST be "Laptop".
            // BUT `loadTypes` says `<!-- LABELS: Type=Description, Model=Name -->`
            // This implies AssetType.name is "Lenovo" (Model) and AssetType.description is "Laptop".
            // AND the table uses `asset.type.name` for "Type" column?
            // Let's check table rendering (lines 509-510):
            // <td>${asset.type?.name || 'N/A'}</td>
            // <td>${asset.model || 'N/A'}</td>
            // If Header is Type, Model.
            // Then `asset.type.name` must be "Laptop".
            // But `loadTypes` implies `name` is Model ("Lenovo").
            // This suggests a contradiction in the data model vs view.
            // However, for THIS task, I will trust the form inputs.
            // User selects specific AssetType (ID).
            // Asset.type_id = ID.
            // Asset.model (string) = ??
            // Let's use the explicit values from the selected AssetType object
            // to populate redundant string fields if necessary.
            model: selectedAssetType.name, // The specific model name e.g. "Lenovo 99"
            locationId: Number(formData.get('locationId')),
            purchaseDate: formData.get('purchaseDate') || null,
            warrantyEnd: formData.get('warrantyEnd') || null,
            note: formData.get('note')
        };

        // Correcting the 'name' field - usually implies the Asset name.
        // If we want Asset Name to be generic like "Laptop - INV001", or just "Laptop".
        // Let's set Asset.name = Type Description (Category)
        data.name = selectedAssetType.description || 'Asset';

        try {
            await api.post('/assets', data);
            window.closeModal();
            ui.toast('Asset created successfully', 'success');
            loadAssets();
        } catch (err) {
            const msg = err.status === 409 ? 'Inventory number already in use' : err.message;
            ui.toast('Failed to create asset: ' + msg, 'error');
        }
    });
}

async function showEditAssetModal(id) {
    const userRole = auth.getUser().role;
    const isAdmin = userRole === 'ADMIN' || userRole === 'MANAGER';

    let asset, history, types, locations;
    try {
        [asset, history, types, locations] = await Promise.all([
            api.get(`/assets/${id}`),
            api.get(`/assets/${id}/history`).catch(() => []),
            api.get('/assets/types').catch(() => []),
            api.get('/locations').catch(() => [])
        ]);
        assetStore.set(id, asset);
    } catch (e) {
        ui.toast('Failed to load asset details', 'error');
        return;
    }

    const modalContent = document.getElementById('modal-content');
    modalContent.style.maxWidth = '900px';
    modalContent.style.padding = '2rem';

    const s = asset.status;
    let buttons = '';

    if (isAdmin) {
        if (s === 'IN_STOCK') {
            buttons += `<button class="btn-primary" onclick="window.handleAssign(${id})">Assign</button>`;
            buttons += `<button class="btn-primary" style="background: var(--danger)" onclick="window.handleRetire(${id})">Retire</button>`;
        } else if (s === 'READY_FOR_INITIAL_PICKUP') {
            buttons += `<button class="btn-primary" onclick="window.handleConfirmHandover(${id})">Confirm Handover</button>`;
        } else if (s === 'ASSIGNED') {
            buttons += `<button class="btn-primary" onclick="window.handleMarkFinalReturn(${id})">Mark for Return</button>`;
        } else if (s === 'READY_FOR_REPAIR_PICKUP') {
            buttons += `<button class="btn-primary" onclick="window.handleConfirmHandover(${id})">Confirm Handover (Repair)</button>`;
        } else if (s === 'WAITING_FOR_REPAIR_RETURN') {
            buttons += `<button class="btn-primary" onclick="window.handleConfirmRepairReturn(${id})">Confirm Return (Repair)</button>`;
        } else if (s === 'RETURNED_REPAIR') {
            buttons += `<button class="btn-primary" onclick="window.handleBeginRepair(${id})">Start Repair</button>`;
        } else if (s === 'MAINTENANCE_REPAIR') {
            buttons += `<button class="btn-primary" onclick="window.handleFinishRepair(${id})">Finish Repair</button>`;
            buttons += `<button class="btn-primary" style="background: var(--danger)" onclick="window.handleRetire(${id})">Retire</button>`;
        } else if (s === 'MAINTENANCE_FINAL') {
            buttons += `<button class="btn-primary" onclick="window.handleRestock(${id})">Restock</button>`;
            buttons += `<button class="btn-primary" style="background: var(--danger)" onclick="window.handleRetire(${id})">Retire</button>`;
        } else if (s === 'MARKED_LOST') {
            buttons += `<button class="btn-primary" style="background: var(--danger)" onclick="window.handleConfirmLost(${id})">Confirm Loss</button>`;
        } else if (s === 'WAITING_FOR_FINAL_RETURN') {
            buttons += `<button class="btn-primary" onclick="window.handleConfirmFinalReturn(${id})">Confirm Return (Final)</button>`;
        } else if (s === 'RETURNED_FINAL') {
            buttons += `<button class="btn-primary" onclick="window.handleBeginFinalMaintenance(${id})">Start Maintenance (Final)</button>`;
        }
    } else {
        // Employee Actions
        if (s === 'ASSIGNED') {
            buttons += `<button class="btn-primary" style="background: var(--warning); color: black;" onclick="window.handleReportDefect(${id})">Report Defect</button>`;
            buttons += `<button class="btn-primary" style="background: var(--danger)" onclick="window.handleMarkLost(${id})">Report Lost</button>`;
        } else if (s === 'READY_FOR_INITIAL_PICKUP' || s === 'READY_FOR_REPAIR_PICKUP') {
            buttons += `<button class="btn-primary" onclick="window.handleConfirmHandover(${id})">Confirm Handover (Pick up)</button>`;
        }
    }

    // Cascading Logic for Edit Modal
    const uniqueTypes = [...new Set(types.map(t => t.description || 'Standard'))].sort();
    const currentCategory = asset.type?.description || 'Standard';

    const typeOptions = uniqueTypes.map(t => `<option value="${t}" ${t === currentCategory ? 'selected' : ''}>${t}</option>`).join('');
    const matchingModels = types.filter(t => (t.description || 'Standard') === currentCategory);
    const modelOptions = matchingModels.map(m => `<option value="${m.id}" ${m.id === asset.type?.id ? 'selected' : ''}>${m.name}</option>`).join('');

    // Cascading Building & Section selection for Edit Modal
    const allBuildings = [...new Set(locations.flatMap(l => l.sections || []))].sort();
    const currentBuilding = asset.location?.sections?.[0] || '';
    const buildingOptions = allBuildings.map(b => `<option value="${b}" ${asset.location?.sections?.includes(b) ? 'selected' : ''}>${b}</option>`).join('');

    const matchingSections = locations.filter(l => l.sections?.includes(currentBuilding));
    const sectionOptions = matchingSections.map(l => `<option value="${l.id}" ${l.id === asset.location?.id ? 'selected' : ''}>${l.name}</option>`).join('');

    const locOptions = (locations || []).map(l => `<option value="${l.id}" ${l.id === asset.location?.id ? 'selected' : ''}>${l.sections?.join(', ') || '-'} | ${l.name}</option>`).join('');

    const historyRows = (history || []).map(h => `
        <tr>
            <td style="padding: 0.75rem 1rem;">${h.userName}</td>
            <td style="padding: 0.75rem 1rem;">${ui.formatDateTime(h.startsAt)}</td>
            <td style="padding: 0.75rem 1rem;">${ui.formatDateTime(h.returnDeadline)}</td>
            <td style="padding: 0.75rem 1rem;">${h.returnedAt ? `Returned on ${ui.formatDateTime(h.returnedAt)}` : (h.active ? '<span class="status-badge status-assigned">Active</span>' : 'Ended')}</td>
        </tr>
    `).join('');

    modalContent.innerHTML = `
        <h2>Manage Asset</h2>
        <div style="margin-top: 1.5rem; display: grid; grid-template-columns: 1fr 1fr; gap: 2rem;">
            <div class="asset-info">
                <h3>Asset Details</h3>
                <div class="form-group" style="margin-top: 1rem;">
                    <label>Inventory #</label>
                    <input type="text" id="edit-asset-inventory" value="${asset.inventoryNumber || ''}" class="form-control" ${!isAdmin ? 'disabled' : ''}>
                </div>
                
                <div class="form-group">
                    <label>Type</label>
                    <select id="edit-asset-type-select" class="form-control" ${!isAdmin ? 'disabled' : ''}>
                        ${typeOptions}
                    </select>
                </div>

                <div class="form-group">
                    <label>Model</label>
                    <select id="edit-asset-model-select" class="form-control" ${!isAdmin ? 'disabled' : ''}>
                        ${modelOptions}
                    </select>
                </div>

                <!-- Hidden inputs for name and model string compatibility -->
                <input type="hidden" id="edit-asset-name" value="${asset.name || ''}">
                <input type="hidden" id="edit-asset-model-input" value="${asset.model || ''}">

                <div class="form-group">
                    <label>Building</label>
                    <select id="edit-asset-building-select" class="form-control" ${!isAdmin ? 'disabled' : ''}>
                        <option value="">-- Select Building --</option>
                        ${buildingOptions}
                    </select>
                </div>

                <div class="form-group">
                    <label>Section</label>
                    <select id="edit-asset-location" class="form-control" ${!isAdmin ? 'disabled' : ''}>
                        <option value="">-- Select Section --</option>
                        ${sectionOptions}
                    </select>
                </div>
                <div class="form-group">
                    <label>Purchase Date</label>
                    <input type="date" id="edit-asset-purchase-date" value="${asset.purchaseDate || ''}" class="form-control" ${!isAdmin ? 'disabled' : ''}>
                </div>
                <div class="form-group">
                    <label>Warranty End</label>
                    <input type="date" id="edit-asset-warranty-end" value="${asset.warrantyEnd || ''}" class="form-control" ${!isAdmin ? 'disabled' : ''}>
                </div>
                <div class="form-group">
                    <label>Description (Note)</label>
                    <textarea id="edit-asset-description" class="form-control" style="min-height: 80px;" ${!isAdmin ? 'disabled' : ''}>${asset.description || ''}</textarea>
                </div>
                ${isAdmin ? `<button class="btn-primary" onclick="window.handleUpdateAssetDetails(${id})" style="margin-top: 1rem;">Save Changes</button>
                <button class="btn-primary" onclick="window.deleteAsset(${id})" style="margin-top: 1rem; background: var(--danger);">Delete Asset</button>` : ''}
            </div>
            
            <div class="asset-mgmt">
                <h3>Management</h3>
                <div style="margin-top: 1rem;">
                    Status: <span class="status-badge status-${s.toLowerCase()}">${s}</span>
                </div>
                
                ${isAdmin ? `
                <div style="margin-top: 1.5rem; padding-top: 1rem; border-top: 1px solid var(--border);">
                     <!-- Status Override Removed -->
                </div>` : ''}
                
                <div style="margin-top: 2rem;">
                    <h4>Actions</h4>
                    <div class="actions-grid" style="display: flex; flex-wrap: wrap; gap: 0.75rem; margin-top: 1rem;">
                        ${buttons || '<p style="color: var(--text-secondary)">No actions available.</p>'}
                    </div>
                </div>
            </div>
        </div>
         <h3 style="border-top: 1px solid var(--border); padding-top: 1rem; margin-top: 1.5rem;">Assignment History</h3>
        ${history && history.length > 0 ? `
        <div class="table-container" style="margin-top: 1rem; border-radius: 12px; border-color: rgba(255,255,255,0.05);">
            <table class="data-table history-table" style="width: 100%; font-size: 0.85rem;">
                <thead>
                    <tr>
                        <th style="padding: 0.75rem 1rem; text-align: left;">Assigned To</th>
                        <th style="padding: 0.75rem 1rem; text-align: left;">Start Date</th>
                        <th style="padding: 0.75rem 1rem; text-align: left;">Return Deadline</th>
                        <th style="padding: 0.75rem 1rem; text-align: left;">Current Status</th>
                    </tr>
                </thead>
                <tbody>
                    ${historyRows}
                </tbody>
            </table>
        </div>` : '<p style="color: var(--text-secondary); margin-bottom: 1.5rem;">No assignment history found.</p>'}

        <div style="margin-top: 2rem; padding-top: 1rem; border-top: 1px solid var(--border); display: flex; justify-content: flex-end;">
            <button type="button" class="btn-text" onclick="window.closeAndRefresh()">Close</button>
        </div>
    `;
    document.getElementById('modal-overlay').classList.remove('hidden'); toggleScrollLock(true);

    // Cascading selection for Edit Modal
    if (isAdmin) {
        const typeSelect = document.getElementById('edit-asset-type-select');
        const modelSelect = document.getElementById('edit-asset-model-select');

        typeSelect.addEventListener('change', () => {
            const selectedType = typeSelect.value;
            modelSelect.innerHTML = '<option value="">-- Select Model --</option>';
            modelSelect.disabled = !selectedType;
            if (selectedType) {
                const matchingModels = types.filter(t => (t.description || 'Standard') === selectedType);
                modelSelect.innerHTML += matchingModels.map(m => `<option value="${m.id}">${m.name}</option>`).join('');
            }
        });

        const buildingSelect = document.getElementById('edit-asset-building-select');
        const sectionSelect = document.getElementById('edit-asset-location');

        buildingSelect.addEventListener('change', () => {
            const selectedBuilding = buildingSelect.value;
            sectionSelect.innerHTML = '<option value="">-- Select Section --</option>';
            sectionSelect.disabled = !selectedBuilding;
            if (selectedBuilding) {
                const matchingLocs = locations.filter(l => l.sections?.includes(selectedBuilding));
                sectionSelect.innerHTML += matchingLocs.map(l => `<option value="${l.id}">${l.name}</option>`).join('');
            }
        });
    }
}

async function showAssignAssetModal(assetId) {
    const modalContent = document.getElementById('modal-content');
    try {
        const users = await api.get('/users/assignment-list');
        modalContent.innerHTML = `
            <h2>Assign Asset</h2>
            <form id="assign-asset-form" style="margin-top: 1.5rem;">
                <div class="form-group">
                    <label>Select User</label>
                    <select name="userId" class="styled-select" required>
                        <option value="">-- Select User --</option>
                        ${users.map(u => `<option value="${u.id}">${u.lastName}, ${u.firstName}</option>`).join('')}
                    </select>
                </div>
                 <div class="form-group">
                    <label>Assignment Date</label>
                    <input type="datetime-local" name="starts_at" value="${(() => {
                const now = new Date();
                now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
                return now.toISOString().slice(0, 16);
            })()}" class="styled-input" required>
                </div>
                 <div class="form-group">
                    <label>Return Deadline (Optional)</label>
                    <input type="datetime-local" name="ends_at" class="styled-input">
                </div>
                 <div style="display: flex; gap: 1rem; margin-top: 2rem;">
                    <button type="submit" class="btn-primary">Assign</button>
                    <button type="button" class="btn-text" onclick="window.closeModal()">Cancel</button>
                </div>
            </form>
        `;
        document.getElementById('assign-asset-form').addEventListener('submit', async (e) => {
            e.preventDefault();
            const formData = new FormData(e.target);
            try {
                await api.put(`/assets/${assetId}/assignment`, {
                    userId: Number(formData.get('userId')),
                    starts_at: formData.get('starts_at') || null,
                    ends_at: formData.get('ends_at') || null
                });
                document.getElementById('modal-overlay').classList.add('hidden');
                loadAssets();
            } catch (err) { ui.toast(err.message, 'error'); }
        });
    } catch (e) { ui.toast(e.message, 'error'); }
}

// -- DATA CONTROLLER (Types & Locations) --
async function renderDataView(container) {
    document.getElementById('page-title').textContent = 'Asset Types & Locations';
    container.innerHTML = `
        <div class="tabs" style="display: flex; gap: 1rem; margin-bottom: 2rem; border-bottom: 1px solid var(--border);">
            <button class="btn-text active" style="padding: 1rem; border-bottom: 2px solid var(--primary);" onclick="window.switchTab('types', this)">Asset Types</button>
            <button class="btn-text" style="padding: 1rem;" onclick="window.switchTab('locations', this)">Locations</button>
        </div>
        <div id="data-content"></div>
        <div id="data-modal-overlay" class="modal-overlay hidden">
            <div id="data-modal-content" class="modal-content" style="width: 400px;"></div>
        </div>
    `;
    window.switchTab = (tab, btn) => {
        document.querySelectorAll('.tabs button').forEach(b => { b.style.borderBottom = 'none'; b.classList.remove('active'); });
        if (btn) { btn.style.borderBottom = '2px solid var(--primary)'; btn.classList.add('active'); }
        if (tab === 'types') loadTypes();
        if (tab === 'locations') loadLocations();
    };
    loadTypes();
}

async function loadTypes() {
    const container = document.getElementById('data-content');
    container.innerHTML = '<p>Loading types...</p>';
    try {
        const types = await api.get('/assets/types');
        container.innerHTML = `
            <div style="margin-bottom: 1rem;"><button class="btn-primary" onclick="window.createType()">+ New Type</button></div>
            <div class="table-container">
                <table class="data-table">
                    <!-- LABELS: Type=Description, Model=Name -->
                    <thead><tr><th>Type</th><th>Model</th><th>Actions</th></tr></thead>
                    <tbody>
                        ${types.map(t => `
                            <tr>
                                <td>${t.description || '-'}</td>
                                <td>${t.name}</td>
                                <td>
                                    <button class="btn-text" onclick="window.editType(${t.id})">Edit</button>
                                    <button class="btn-text" style="color: var(--danger)" onclick="window.deleteType(${t.id})">Delete</button>
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        `;
    } catch (e) { container.innerHTML = 'Error loading types'; }
}

async function loadLocations() {
    const container = document.getElementById('data-content');
    try {
        const locations = await api.get('/locations');
        container.innerHTML = `
             <div style="margin-bottom: 1rem;"><button class="btn-primary" onclick="window.createLocation()">+ New Location</button></div>
            <div class="table-container">
                <table class="data-table">
                    <!-- LABELS UPDATED: Name->Section, Sections->Building. Removed Description. -->
                    <thead><tr><th>Section</th><th>Building</th><th>Actions</th></tr></thead>
                    <tbody>
                        ${locations.map(l => `
                            <tr>
                                <td>${l.name}</td>
                                <td>${l.sections ? l.sections.join(', ') : '-'}</td>
                                <td>
                                    <button class="btn-text" onclick="window.editLocation(${l.id})">Edit</button>
                                    <button class="btn-text" style="color:red" onclick="window.deleteLocation(${l.id})">Delete</button>
                                </td>
                            </tr>`).join('')}
                    </tbody>
                </table>
            </div>
        `;
    } catch (e) { container.innerHTML = 'Error'; }
}

window.createType = () => {
    openTypeModal('New Asset Type');
};

window.editType = async (id) => {
    try {
        const type = await api.get(`/assets/types/${id}`);
        openTypeModal('Edit Asset Type', type);
    } catch (e) { ui.toast(e.message, 'error'); }
};

function openTypeModal(title, type = null) {
    document.getElementById('data-modal-content').innerHTML = `
        <h3>${title}</h3>
        <form id="type-form" style="margin-top: 1rem;">
            <!-- LABELS: Type=Description, Model=Name -->
            <div class="form-group"><label>Type</label><input name="description" value="${type?.description || ''}" required class="styled-input"></div>
            <div class="form-group"><label>Model</label><input name="name" value="${type?.name || ''}" required class="styled-input"></div>
            <button type="submit" class="btn-primary">Save</button>
            <button type="button" class="btn-text" onclick="document.getElementById('data-modal-overlay').classList.add('hidden'); toggleScrollLock(false);">Cancel</button>
        </form>
    `;
    document.getElementById('data-modal-overlay').classList.remove('hidden'); toggleScrollLock(true);
    document.getElementById('type-form').onsubmit = async (e) => {
        e.preventDefault();
        const data = Object.fromEntries(new FormData(e.target));
        try {
            if (type) await api.put(`/assets/types/${type.id}`, data);
            else await api.post('/assets/types', data);
            document.getElementById('data-modal-overlay').classList.add('hidden');
            toggleScrollLock(false);
            loadTypes();
        } catch (err) { ui.toast(err.message, 'error'); }
    };
}

window.createLocation = () => {
    openLocationModal('New Location');
};

window.editLocation = async (id) => {
    try {
        const loc = await api.get(`/locations/${id}`);
        openLocationModal('Edit Location', loc);
    } catch (e) { ui.toast(e.message, 'error'); }
};

function openLocationModal(title, loc = null) {
    document.getElementById('data-modal-content').innerHTML = `
        <h3>${title}</h3>
        <form id="loc-form" style="margin-top: 1rem;">
            <!-- LABELS UPDATED: Name->Section, Sections->Building -->
            <div class="form-group"><label>Section</label><input name="name" value="${loc?.name || ''}" required class="styled-input"></div>

             <div class="form-group"><label>Building (comma separated)</label><input name="sections" value="${loc?.sections ? loc.sections.join(', ') : ''}" placeholder="e.g. Building A, Building B" class="styled-input" required></div>
            <button type="submit" class="btn-primary">Save</button>
            <button type="button" class="btn-text" onclick="document.getElementById('data-modal-overlay').classList.add('hidden'); toggleScrollLock(false);">Cancel</button>
        </form>
    `;
    document.getElementById('data-modal-overlay').classList.remove('hidden'); toggleScrollLock(true);
    document.getElementById('loc-form').onsubmit = async (e) => {
        e.preventDefault();
        const formData = new FormData(e.target);
        const data = {
            name: formData.get('name'),
            description: formData.get('description'),
            sections: formData.get('sections') ? formData.get('sections').split(',').map(s => s.trim()).filter(s => s) : []
        };
        try {
            if (loc) await api.put(`/locations/${loc.id}`, data);
            else await api.post('/locations', data);
            document.getElementById('data-modal-overlay').classList.add('hidden');
            toggleScrollLock(false);
            loadLocations();
        } catch (err) { ui.toast(err.message, 'error'); }
    };
}

window.deleteType = async (id) => {
    if (await ui.confirm('Delete Type', 'Are you sure you want to delete this asset type?')) {
        try {
            await api.delete(`/assets/types/${id}`);
            loadTypes();
        } catch (e) {
            if (e.status === 409) {
                ui.toast('Cannot delete: This type is currently assigned to one or more assets.', 'error');
            } else {
                ui.toast(e.message, 'error');
            }
        }
    }
};
window.deleteLocation = async (id) => {
    if (await ui.confirm('Delete Location', 'Are you sure you want to delete this location?')) {
        try {
            await api.delete(`/locations/${id}`);
            loadLocations();
        } catch (e) {
            if (e.status === 409) {
                ui.toast('Cannot delete: This location is currently assigned to one or more assets.', 'error');
            } else {
                ui.toast(e.message, 'error');
            }
        }
    }
};

// -- USER CONTROLLER --
async function renderUserView(container) {
    document.getElementById('page-title').textContent = 'Users';
    container.innerHTML = `
            <div style="margin-bottom: 1rem; text-align: right;">
                <button class="btn-primary" onclick="window.showCreateUserModal()">+ New User</button>
            </div>
            <div class="card">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Name</th>
                            <th>Email</th>
                            <th>Personnel #</th>
                            <th>Role</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody id="users-table-body"></tbody>
                </table>
            </div>
            <div id="user-modal-overlay" class="modal-overlay hidden">
                <div id="user-modal-content" class="modal-content"></div>
            </div>
        `;
    document.getElementById('create-user-btn')?.addEventListener('click', () => showCreateUserModal());
    loadUsers();
}
async function loadUsers() {
    try {
        const users = await api.get('/users');
        const currentUser = auth.getUser();
        document.getElementById('users-table-body').innerHTML = users.map(u => `
            <tr style="opacity: ${u.active ? 1 : 0.5}">
                <td>${u.lastName}, ${u.firstName} ${!u.active ? '(Inactive)' : ''}</td>
                <td>${u.email}</td>
                <td>${u.personnelNumber || '-'}</td>
                <td>${u.role}</td>
                <td>
                    <button class="btn-text" onclick="window.editUser(${u.id})">Edit</button>
                    ${currentUser.id !== u.id ? `
                        <button class="btn-text" style="color: ${u.active ? 'var(--danger)' : 'var(--success)'}" 
                            onclick="window.toggleUserActive(${u.id}, ${!u.active})">
                            ${u.active ? 'Deactivate' : 'Activate'}
                        </button>
                        <button class="btn-text" style="color: var(--danger)" onclick="window.deleteUser(${u.id})">Delete</button>
                    ` : ''}
                </td >
            </tr >
        `).join('');
        window.editUser = (id) => showEditUserModal(id);
        window.toggleUserActive = async (id, shouldActivate) => {
            const action = shouldActivate ? 'activate' : 'deactivate';
            if (await ui.confirm('Update User', `Are you sure you want to ${action} this user?`)) {
                try {
                    await api.patch(`/users/${id}/${action}`);
                    ui.toast(`User ${action}d successfully.`, 'success');
                    loadUsers();
                } catch (e) { ui.toast(e.message, 'error'); }
            }
        };

        window.deleteUser = async (id) => {
            if (await ui.confirm('Delete User', 'Are you sure you want to permanently delete this user?')) {
                try {
                    await api.delete(`/users/${id}`);
                    ui.toast('User deleted successfully', 'success');
                    loadUsers();
                } catch (e) {
                    ui.toast(e.message, 'error');
                }
            }
        };
    } catch (e) { document.getElementById('users-table-body').innerHTML = '<tr><td colspan="5">Error loading users</td></tr>'; }
}
function showCreateUserModal() { openUserModal('Create User'); }
async function showEditUserModal(id) { const u = await api.get(`/users/${id}`); openUserModal('Edit User', u); }
function openUserModal(title, user) {
    const isEdit = !!user;
    document.getElementById('user-modal-content').innerHTML = `
        <h2>${title}</h2>
        <form id="user-form">
            <div class="form-classic">
                <div class="form-group"><label>First Name</label><input name="firstName" value="${user?.firstName || ''}" class="styled-input" required></div>
                <div class="form-group"><label>Last Name</label><input name="lastName" value="${user?.lastName || ''}" class="styled-input" required></div>
                <div class="form-group full-width"><label>Email</label><input name="email" value="${user?.email || ''}" class="styled-input" required></div>
                <div class="form-group"><label>Personnel Number</label><input name="personnelNumber" value="${user?.personnelNumber || ''}" class="styled-input"></div>
                ${!isEdit ? '<div class="form-group"><label>Password</label><input type="password" name="password" class="styled-input" required></div>' : ''}
                 <div class="form-group"><label>Role</label>
                     <select name="role" class="styled-select">
                        <option value="EMPLOYEE" ${user?.role === 'EMPLOYEE' ? 'selected' : ''}>User</option>
                        <option value="MANAGER" ${user?.role === 'MANAGER' ? 'selected' : ''}>Manager</option>
                        <option value="ADMIN" ${user?.role === 'ADMIN' ? 'selected' : ''}>Admin</option>
                     </select>
                </div>
            </div>
            <button type="submit" class="btn-primary">Save</button>
            <button type="button" class="btn-text" onclick="document.getElementById('user-modal-overlay').classList.add('hidden'); toggleScrollLock(false);">Cancel</button>
        </form>
    `;
    document.getElementById('user-modal-overlay').classList.remove('hidden'); toggleScrollLock(true);
    document.getElementById('user-form').onsubmit = async (e) => {
        e.preventDefault();
        const data = Object.fromEntries(new FormData(e.target));
        try {
            if (isEdit) await api.put(`/users/${user.id}`, data); else await api.post('/users', data);
            document.getElementById('user-modal-overlay').classList.add('hidden');
            toggleScrollLock(false);
            loadUsers();
            ui.toast(`User ${isEdit ? 'updated' : 'created'} successfully`, 'success');
        } catch (e) {
            const msg = e.status === 409 ? 'Email address already in use' : e.message;
            ui.toast(msg, 'error');
        }
    };
}


// --- MAIN APP LOGIC ---
const routes = {
    'landing': renderLanding,
    'login': renderLogin,
    'dashboard': renderDashboard,
    'assets': renderAssetView,
    'users': renderUserView,
    'data': renderDataView,
    'profile': renderProfile
};

// Redundant init removed, using the async init at the end of the file.

function router() {
    // Safety: Unlock scroll on any navigation
    toggleScrollLock(false);

    // Normalize hash: strip # and any leading slashes
    let hash = window.location.hash.replace(/^#\/?/, '') || 'landing';

    const view = routes[hash] || routes['landing'];

    if (hash !== 'landing' && hash !== 'login' && !auth.isAuthenticated()) {
        window.location.hash = 'login';
        return;
    }

    if ((hash === 'landing' || hash === 'login') && auth.isAuthenticated()) {
        window.location.hash = 'dashboard';
        return;
    }

    // Reset visibility for all top-level views
    const lv = document.getElementById('landing-view');
    const av = document.getElementById('auth-view');
    const ml = document.getElementById('main-layout');

    if (lv) lv.classList.add('hidden');
    if (av) av.classList.add('hidden');
    if (ml) ml.classList.add('hidden');

    if (hash === 'landing') {
        if (lv) lv.classList.remove('hidden');
    } else if (hash === 'login') {
        if (av) {
            av.classList.remove('hidden');
            // Recovery safeguard: Reset login card animations/opacity
            const card = av.querySelector('.login-card');
            if (card) {
                card.classList.remove('ghost-exit');
                card.style.opacity = '1';
                card.style.transform = 'none';
                card.style.display = 'block';
            }
        }
    } else {
        if (ml) {
            ml.classList.remove('hidden');
            updateSidebar(hash);
            updateUserDisplay();
        }
    }

    if (view && typeof view === 'function') {
        const container = document.getElementById('page-content');
        if (container) view(container);
    }
}

function updateSidebar(currentHash) {
    const user = auth.getUser();
    const nav = document.getElementById('sidebar-nav');
    if (!nav) return;
    nav.innerHTML = '';
    addNavLink(nav, 'Dashboard', 'dashboard', currentHash);
    if (user) {
        if (user.role === 'ADMIN' || user.role === 'MANAGER') {
            addNavLink(nav, 'Assets', 'assets', currentHash);
            addNavLink(nav, 'Asset Types & Locations', 'data', currentHash);
        } else if (user.role === 'EMPLOYEE') {
            addNavLink(nav, 'My Assets', 'assets', currentHash);
        }
        if (user.role === 'ADMIN') addNavLink(nav, 'Users', 'users', currentHash);
        addNavLink(nav, 'My Profile', 'profile', currentHash);
    }
}

function addNavLink(container, text, hash, currentHash) {
    const li = document.createElement('li');
    li.className = 'nav-item';
    const a = document.createElement('a');
    a.href = `#${hash}`;
    a.className = `nav-link ${currentHash === hash ? 'active' : ''}`;
    a.textContent = text;
    li.appendChild(a);
    container.appendChild(li);
}

function updateUserDisplay() {
    const user = auth.getUser();
    if (user) document.getElementById('user-name').textContent = user.email.split('@')[0];
}

function renderLanding() { /* Static */ }
function renderLogin() { /* Static */ }

function renderDashboard(container) {
    document.getElementById('page-title').textContent = 'Dashboard';
    const user = auth.getUser();
    const hour = new Date().getHours();
    const greeting = hour < 12 ? 'Good morning' : hour < 18 ? 'Good afternoon' : 'Good evening';

    if (user.role === 'EMPLOYEE' || user.role === 'USER') {
        container.innerHTML = `
            <div style="background: linear-gradient(135deg, var(--primary) 0%, #a855f7 100%); border-radius: 20px; padding: 3rem; color: white; margin-bottom: 2rem; position: relative; overflow: hidden; box-shadow: var(--shadow-lg);">
                <div style="position: absolute; top: -50px; right: -50px; width: 200px; height: 200px; background: rgba(255,255,255,0.1); border-radius: 50%; blur(20px);"></div>
                <h2 style="font-size: 2.5rem; font-weight: 800; margin-bottom: 0.5rem;">${greeting}, ${user.firstName || 'Employee'}!</h2>
                <p style="font-size: 1.1rem; opacity: 0.9; max-width: 600px;">Your workspace is ready. Check your assigned items below.</p>
                <div style="margin-top: 2rem; display: flex; gap: 1rem;">
                    <button class="btn-primary" style="background: white; color: var(--primary); width: auto; padding: 0.8rem 2rem;" onclick="window.location.hash='assets'">My Assets</button>
                    <button class="btn-primary" style="background: rgba(255,255,255,0.1); border: 1px solid rgba(255,255,255,0.2); color: white; width: auto; padding: 0.8rem 2rem;" onclick="window.location.hash='profile'">View Profile</button>
                </div>
            </div>
            <div id="employee-assets-summary"></div>`;
        renderEmployeeAssetsSummary();
    } else {
        container.innerHTML = `
             <div style="background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%); border: 1px solid var(--border); border-radius: 20px; padding: 3rem; margin-bottom: 2rem; position: relative; overflow: hidden; box-shadow: var(--shadow-lg);">
                <h2 style="font-size: 2.5rem; margin-bottom: 0.5rem; background: linear-gradient(to right, #fff, #c7d2fe); -webkit-background-clip: text; -webkit-text-fill-color: transparent;">
                    ${greeting}, ${user.email.split('@')[0]}
                </h2>
                <p style="color: var(--text-secondary); font-size: 1.1rem;">System status is nominal.</p>
                <div style="margin-top: 2rem; display: flex; gap: 1rem;">
                    ${user.role === 'ADMIN' || user.role === 'MANAGER' ? `<button class="btn-primary" style="width: auto; padding: 0.8rem 2rem;" onclick="window.location.hash='assets'">Manage Assets</button>` : ''}
                </div>
            </div>`;
    }
}

async function renderEmployeeAssetsSummary() {
    const summaryContainer = document.getElementById('employee-assets-summary');
    if (!summaryContainer) return;

    try {
        summaryContainer.innerHTML = '<div class="card" style="text-align: center;">Loading your assets...</div>';
        const assets = await api.get('/assets');
        assets.forEach(a => assetStore.set(a.id, a));
        if (assets.length === 0) {
            summaryContainer.innerHTML = `
                <div class="card" style="text-align: center; padding: 3rem; background: rgba(30, 41, 59, 0.4);">

                    <h3 style="margin-bottom: 0.5rem;">No Assets Assigned</h3>
                    <p style="color: var(--text-secondary);">Items assigned to you will appear here.</p>
                </div>`;
            return;
        }

        summaryContainer.innerHTML = `
            <h3 style="margin-bottom: 1.5rem; display: flex; align-items: center; gap: 0.75rem;">
                <span style="display: inline-block; width: 8px; height: 24px; background: var(--primary); border-radius: 4px;"></span>
                Currently Assigned to You
            </h3>
            <div style="display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 1.5rem;">
                ${assets.map(asset => `
                    <div class="card asset-card" style="border-left: 4px solid var(--primary);">
                        <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 1rem;">
                            <div>
                                <div style="font-size: 0.85rem; color: var(--text-secondary); margin-bottom: 0.25rem;">${asset.inventoryNumber || 'NO-INV'}</div>
                                <h4 style="font-size: 1.1rem; font-weight: 600;">${asset.type?.name || 'Asset'}</h4>
                            </div>
                            <span class="status-badge status-${(asset.status || '').toLowerCase()}">${asset.status}</span>
                        </div>
                        <div style="font-size: 0.9rem; color: var(--text-secondary);">
                            <div style="display: flex; align-items: center; gap: 0.5rem; margin-bottom: 0.5rem;">
                                ${asset.location?.name || 'Unknown Location'}
                            </div>
                        </div>
                    </div>
                `).join('')}
            </div>`;
    } catch (e) {
        summaryContainer.innerHTML = '<div class="card" style="color: var(--danger);">Failed to load your assets.</div>';
    }
}

function renderProfile(container) {
    const user = auth.getUser();
    document.getElementById('page-title').textContent = 'My Profile';
    container.innerHTML = `
        <div class="card" style="max-width: 800px;">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; border-bottom: 1px solid var(--border); padding-bottom: 2rem;">
                <div>
                     <div style="font-size: 0.9rem; color: var(--text-secondary); text-transform: uppercase; letter-spacing: 1px;">User Profile</div>
                     <h2 style="font-size: 1.8rem;">${user.firstName || 'User'} ${user.lastName || ''}</h2>
                     <div style="color: var(--primary); font-weight: 500;">${user.email}</div>
                </div>
                <div><span class="status-badge">${user.role}</span></div>
            </div>
             <div style="display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 1.5rem;">
                <div>
                    <label style="display: block; font-size: 0.85rem; color: var(--text-secondary); margin-bottom: 0.25rem;">Personnel Number</label>
                    <div style="font-size: 1.1rem;">${user.personnelNumber || '-'}</div>
                </div>

                 <div>
                    <label style="display: block; font-size: 0.85rem; color: var(--text-secondary); margin-bottom: 0.25rem;">Status</label>
                    <div style="font-size: 1.1rem; color: ${user.active ? 'var(--success)' : 'var(--danger)'};">${user.active ? 'Active' : 'Inactive'}</div>
                </div>
            </div>
        </div>
    `;
}

// Inactivity Timer
// Inactivity Timer is now handled at the top of the file

function setupAuthListeners() {
    window.addEventListener('auth:logout', () => { auth.logout(); });
    // Inactivity listeners are managed by startActivityMonitoring()

    if (auth.isAuthenticated()) startActivityMonitoring();

    const loginForm = document.getElementById('login-form');
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            try {
                await auth.login(document.getElementById('email').value, document.getElementById('password').value);
                const card = document.querySelector('.login-card');
                if (card) {
                    card.classList.add('ghost-exit');
                    setTimeout(() => { window.location.hash = 'dashboard'; startActivityMonitoring(); }, 650);
                } else { window.location.hash = 'dashboard'; startActivityMonitoring(); }
            } catch (error) {
                document.getElementById('login-error').classList.remove('hidden');
                document.getElementById('login-error').textContent = error.message;
            }
        });
    }
    document.getElementById('logout-btn')?.addEventListener('click', () => { auth.logout(); });
}

function setupLandingListener() {
    const landing = document.getElementById('landing-view');
    if (landing) {
        landing.addEventListener('click', (e) => {
            // Trigger transition on any click in landing container
            const content = landing.querySelector('.landing-content');
            if (content) content.classList.add('fade-out-up');
            landing.classList.add('zoom-in-bg');

            setTimeout(() => {
                window.location.hash = 'login';
                // Force router run just in case hash change didn't trigger
                router();

                // Animate Login Card Entry
                const loginCard = document.querySelector('.login-card');
                if (loginCard) {
                    loginCard.style.opacity = '0'; // Ensure it starts invisible
                    loginCard.classList.remove('fade-in-up'); // Reset if re-entering
                    void loginCard.offsetWidth; // Trigger reflow
                    loginCard.classList.add('fade-in-up');
                }

                // Cleanup landing animation state for future logout return
                setTimeout(() => {
                    if (content) content.classList.remove('fade-out-up');
                    landing.classList.remove('zoom-in-bg');
                }, 1000);
            }, 600); // 600ms match for exit animation timing
        });
    }
}

// Init
async function initLegacy() {
    // This function is replaced by the logic in 'init' below, merging them.
}

async function init() {
    window.addEventListener('hashchange', router);
    setupAuthListeners();
    setupLandingListener();

    // Check for persisted session
    const storedToken = localStorage.getItem('bokerfi_token');
    const storedUser = localStorage.getItem('bokerfi_user');

    if (storedToken && storedUser) {
        try {
            const user = JSON.parse(storedUser);
            // Verify structure
            if (!user.role) throw new Error('Invalid user data');

            setSession(storedToken, user);
            startActivityMonitoring();

            // Build Nav
            const userRole = user.role;
            const sidebarNav = document.getElementById('sidebar-nav');
            if (sidebarNav) {
                if (userRole === 'ADMIN') {
                    sidebarNav.innerHTML = `
                        <li class="nav-item"><a href="#dashboard" class="nav-link">Dashboard</a></li>
                        <li class="nav-item"><a href="#assets" class="nav-link">Assets</a></li>
                        <li class="nav-item"><a href="#users" class="nav-link">Users</a></li>
                        <li class="nav-item"><a href="#profile" class="nav-link">My Profile</a></li>
                    `;
                } else if (userRole === 'MANAGER') {
                    sidebarNav.innerHTML = `
                        <li class="nav-item"><a href="#dashboard" class="nav-link">Dashboard</a></li>
                        <li class="nav-item"><a href="#assets" class="nav-link">Assets</a></li>
                        <li class="nav-item"><a href="#profile" class="nav-link">My Profile</a></li>
                    `;
                } else {
                    sidebarNav.innerHTML = `
                        <li class="nav-item"><a href="#dashboard" class="nav-link">Dashboard</a></li>
                        <li class="nav-item"><a href="#my-assets" class="nav-link">My Assets</a></li>
                        <li class="nav-item"><a href="#profile" class="nav-link">My Profile</a></li>
                    `;
                }
            }

            const userNameEl = document.getElementById('user-name');
            if (userNameEl) userNameEl.textContent = `${user.firstName} ${user.lastName}`;

            document.getElementById('landing-view')?.classList.add('hidden');
            document.getElementById('auth-view')?.classList.add('hidden');
            document.getElementById('main-layout')?.classList.remove('hidden');

            // prefetch
            api.get('/locations').catch(() => { });

            // Trigger route handling for current hash or default to dashboard
            if (!window.location.hash || window.location.hash === '#landing' || window.location.hash === '#login') {
                window.location.hash = 'dashboard';
            } else {
                router();
            }

        } catch (e) {
            console.error('Failed to restore session', e);
            auth.logout();
        }
    } else {
        // Default: Show Landing
        if (!window.location.hash || window.location.hash === '#dashboard') {
            window.location.hash = 'landing';
        }
        router();
    }
}

document.addEventListener('DOMContentLoaded', init);
