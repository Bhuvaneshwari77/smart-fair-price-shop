/* Shared helper functions used by every page */

// Calls the REST API and returns the JSON. Throws an Error with a readable message on failure.
async function api(url, method, body) {
    const options = { method: method || 'GET', headers: {} };
    if (body) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }
    const res = await fetch(url, options);
    const text = await res.text();
    let data = null;
    if (text) {
        try { data = JSON.parse(text); } catch (e) { data = null; }
    }
    if (!res.ok) {
        // Not logged in: pages set window.LOGIN_PAGE to say where to go
        if (res.status === 401 && window.LOGIN_PAGE) {
            window.location.href = window.LOGIN_PAGE;
        }
        throw new Error(data && data.error ? data.error : 'Request failed (' + res.status + ')');
    }
    return data;
}

// Escape text before putting it in HTML (prevents XSS)
function esc(value) {
    const map = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' };
    return String(value == null ? '' : value).replace(/[&<>"']/g, c => map[c]);
}

// Shows a Bootstrap alert inside the element with id=boxId
function showMessage(boxId, text, type) {
    const box = document.getElementById(boxId);
    if (!box) return;
    box.innerHTML = '<div class="alert alert-' + (type || 'danger') + ' py-2">' + esc(text) + '</div>';
    setTimeout(() => { box.innerHTML = ''; }, 6000);
}

function statusBadge(status) {
    const color = status === 'OPEN' ? 'success' : 'danger';
    return '<span class="badge bg-' + color + '">' + esc(status) + '</span>';
}

function formatDate(iso) {
    return iso ? new Date(iso).toLocaleString() : '';
}

// Fills a <select> with options. list items need {id, name}.
function fillSelect(select, list, placeholder) {
    let html = '<option value="">' + esc(placeholder) + '</option>';
    list.forEach(item => { html += '<option value="' + item.id + '">' + esc(item.name) + '</option>'; });
    select.innerHTML = html;
}

// District -> Taluk -> Area cascading dropdowns
async function setupLocationDropdowns(districtId, talukId, areaId) {
    const d = document.getElementById(districtId);
    const t = document.getElementById(talukId);
    const a = document.getElementById(areaId);

    fillSelect(d, await api('/api/locations/districts'), 'Select District');
    fillSelect(t, [], 'Select Taluk'); t.disabled = true;
    fillSelect(a, [], 'Select Area'); a.disabled = true;

    d.addEventListener('change', async () => {
        fillSelect(a, [], 'Select Area'); a.disabled = true;
        if (!d.value) { fillSelect(t, [], 'Select Taluk'); t.disabled = true; return; }
        fillSelect(t, await api('/api/locations/taluks?districtId=' + d.value), 'Select Taluk');
        t.disabled = false;
    });

    t.addEventListener('change', async () => {
        if (!t.value) { fillSelect(a, [], 'Select Area'); a.disabled = true; return; }
        fillSelect(a, await api('/api/locations/areas?talukId=' + t.value), 'Select Area');
        a.disabled = false;
    });
}

// Searches shops using the three dropdowns and shows a table in resultBoxId
async function searchShops(districtId, talukId, areaId, resultBoxId, messageBoxId) {
    const d = document.getElementById(districtId).value;
    const t = document.getElementById(talukId).value;
    const a = document.getElementById(areaId).value;
    if (!d) { showMessage(messageBoxId, 'Please select a district', 'warning'); return; }

    let url = '/api/customer/shops/search?districtId=' + d;
    if (t) url += '&talukId=' + t;
    if (a) url += '&areaId=' + a;

    try {
        const shops = await api(url);
        if (shops.length === 0) {
            document.getElementById(resultBoxId).innerHTML = '<p class="text-muted">No shops found.</p>';
            return;
        }
        let html = '<div class="table-responsive"><table class="table table-sm table-striped"><thead><tr>' +
            '<th>Code</th><th>Shop</th><th>Area</th><th>Taluk</th><th>District</th><th>Status</th></tr></thead><tbody>';
        shops.forEach(s => {
            html += '<tr><td>' + esc(s.shopCode) + '</td><td>' + esc(s.name) + '</td><td>' + esc(s.area.name) +
                '</td><td>' + esc(s.area.taluk.name) + '</td><td>' + esc(s.area.taluk.district.name) +
                '</td><td>' + statusBadge(s.status) + '</td></tr>';
        });
        document.getElementById(resultBoxId).innerHTML = html + '</tbody></table></div>';
    } catch (e) {
        showMessage(messageBoxId, e.message);
    }
}

async function logout(nextPage) {
    try { await api('/api/auth/logout', 'POST'); } catch (e) { /* ignore */ }
    window.location.href = nextPage;
}
