/* Customer dashboard: loads every section from the REST API */

async function loadDashboard() {
    try {
        const me = await api('/api/customer/me');
        document.getElementById('welcome').textContent = 'Welcome, ' + me.name;

        const card = await api('/api/customer/ration-card');
        document.getElementById('cardBox').innerHTML =
            '<p class="mb-1"><b>Card No:</b> ' + esc(card.cardNumber) + '</p>' +
            '<p class="mb-1"><b>Type:</b> ' + esc(card.cardType) + '</p>' +
            '<p class="mb-1"><b>Family Members:</b> ' + esc(card.familyMembers) + '</p>' +
            '<p class="mb-1"><b>Address:</b> ' + esc(card.address) + '</p>' +
            '<p class="mb-0"><b>Shop:</b> ' + esc(card.shop.name) + '</p>';

        const st = await api('/api/customer/shop-status');
        document.getElementById('statusBox').innerHTML =
            '<p class="mb-1"><b>' + esc(st.shopName) + '</b> (' + esc(st.shopCode) + ')</p>' +
            '<p class="fs-4">' + statusBadge(st.status) + '</p>';

        const ent = await api('/api/customer/entitlement');
        document.getElementById('entBody').innerHTML = ent.map(e =>
            '<tr><td>' + esc(e.itemName) + '</td><td>' + e.entitled + ' ' + esc(e.unit) +
            '</td><td>' + e.received + ' ' + esc(e.unit) +
            '</td><td><b>' + e.remaining + ' ' + esc(e.unit) + '</b></td></tr>').join('')
            || '<tr><td colspan="4" class="text-muted">No entitlement for your card type</td></tr>';

        const stock = await api('/api/customer/stock');
        document.getElementById('stockBody').innerHTML = stock.map(s =>
            '<tr><td>' + esc(s.item.name) + '</td><td>' + s.quantity + ' ' + esc(s.item.unit) + '</td></tr>').join('');

        const hist = await api('/api/customer/distributions');
        document.getElementById('histBody').innerHTML = hist.map(h =>
            '<tr><td>' + formatDate(h.distributedOn) + '</td><td>' + esc(h.item.name) +
            '</td><td>' + h.quantity + ' ' + esc(h.item.unit) + '</td></tr>').join('')
            || '<tr><td colspan="3" class="text-muted">No distributions yet</td></tr>';
    } catch (e) {
        showMessage('msg', e.message);
    }
}

loadDashboard();
setupLocationDropdowns('district', 'taluk', 'area');
