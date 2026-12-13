/* Admin dashboard logic. Every function talks to /api/admin/... */

let items = [];
let shops = [];

// ------------------------------------------------------------ ITEMS
async function loadItems() {
    items = await api('/api/admin/items');
    document.getElementById('itemsBody').innerHTML = items.map(i =>
        '<tr><td>' + i.id + '</td><td>' + esc(i.name) + '</td><td>' + esc(i.unit) + '</td><td>' + i.pricePerUnit +
        '</td><td><button class="btn btn-sm btn-primary me-1" onclick="editItem(' + i.id + ')">Edit</button>' +
        '<button class="btn btn-sm btn-danger" onclick="deleteItem(' + i.id + ')">Delete</button></td></tr>').join('');
    // Fill the item dropdown used in the Distribution tab
    const sel = document.getElementById('distItem');
    sel.innerHTML = '<option value="">Select Item</option>' +
        items.map(i => '<option value="' + i.id + '">' + esc(i.name) + ' (' + esc(i.unit) + ')</option>').join('');
}

async function saveItem(event) {
    event.preventDefault();
    const id = document.getElementById('itemId').value;
    const body = {
        name: document.getElementById('itemName').value,
        unit: document.getElementById('itemUnit').value,
        pricePerUnit: parseFloat(document.getElementById('itemPrice').value)
    };
    try {
        if (id) await api('/api/admin/items/' + id, 'PUT', body);
        else await api('/api/admin/items', 'POST', body);
        event.target.reset();
        document.getElementById('itemId').value = '';
        showMessage('msg', 'Item saved', 'success');
        await loadItems();
        loadStock();
    } catch (e) { showMessage('msg', e.message); }
}

function editItem(id) {
    const i = items.find(x => x.id === id);
    document.getElementById('itemId').value = i.id;
    document.getElementById('itemName').value = i.name;
    document.getElementById('itemUnit').value = i.unit;
    document.getElementById('itemPrice').value = i.pricePerUnit;
    window.scrollTo(0, 0);
}

async function deleteItem(id) {
    if (!confirm('Delete this item?')) return;
    try {
        await api('/api/admin/items/' + id, 'DELETE');
        showMessage('msg', 'Item deleted', 'success');
        await loadItems();
        loadStock();
    } catch (e) { showMessage('msg', e.message); }
}

// ------------------------------------------------------------ SHOPS + STATUS
// Fills the "All districts" filter with every district name
async function loadDistrictFilter() {
    const filter = document.getElementById('shopFilter');
    const list = await api('/api/locations/districts');
    list.sort((a, b) => a.name.localeCompare(b.name));
    while (filter.options.length > 1) { filter.remove(1); }   // keep "All districts"
    list.forEach(d => filter.add(new Option(d.name, d.name)));
}

async function loadShops() {
    shops = await api('/api/admin/shops');
    renderShops();

    // Fill every shop dropdown in the other tabs
    const options = shops.map(s => '<option value="' + s.id + '">' + esc(s.name) + '</option>').join('');
    document.getElementById('stockShop').innerHTML = '<option value="">Select Shop</option>' + options;
    document.getElementById('cardShop').innerHTML = '<option value="">Select Shop</option>' + options;
    document.getElementById('distShop').innerHTML = '<option value="">Select Shop</option>' + options;
}

// Draws the shops table (only the chosen district if one is selected)
function renderShops() {
    const district = document.getElementById('shopFilter').value;
    const list = district ? shops.filter(s => s.area.taluk.district.name === district) : shops;
    document.getElementById('shopsBody').innerHTML = list.map(s => {
        const next = s.status === 'OPEN' ? 'CLOSED' : 'OPEN';
        return '<tr><td>' + esc(s.shopCode) + '</td><td>' + esc(s.name) + '</td><td>' + esc(s.area.name) +
            '</td><td>' + esc(s.area.taluk.name) + '</td><td>' + esc(s.area.taluk.district.name) +
            '</td><td>' + statusBadge(s.status) + '</td><td><button class="btn btn-sm btn-outline-dark" ' +
            'onclick="setStatus(' + s.id + ',\'' + next + '\')">Set ' + next + '</button></td></tr>';
    }).join('');
}

async function saveShop(event) {
    event.preventDefault();
    try {
        await api('/api/admin/shops', 'POST', {
            shopCode: document.getElementById('shopCode').value,
            name: document.getElementById('shopName').value,
            areaId: parseInt(document.getElementById('shopArea').value)
        });
        event.target.reset();
        showMessage('msg', 'Shop added', 'success');
        loadShops();
    } catch (e) { showMessage('msg', e.message); }
}

async function setStatus(id, status) {
    try {
        await api('/api/admin/shops/' + id + '/status', 'PUT', { status: status });
        loadShops();
    } catch (e) { showMessage('msg', e.message); }
}

// ------------------------------------------------------------ STOCK
async function loadStock() {
    const shopId = document.getElementById('stockShop').value;
    const body = document.getElementById('stockBody');
    if (!shopId) { body.innerHTML = ''; return; }
    try {
        const stock = await api('/api/admin/stock?shopId=' + shopId);
        body.innerHTML = items.map(i => {
            const row = stock.find(s => s.item.id === i.id);
            const current = row ? row.quantity : 0;
            return '<tr><td>' + esc(i.name) + '</td><td>' + current + ' ' + esc(i.unit) + '</td>' +
                '<td><input id="qty-' + i.id + '" type="number" min="0" step="0.01" value="' + current +
                '" class="form-control form-control-sm" style="max-width:150px"></td>' +
                '<td><button class="btn btn-sm btn-success" onclick="saveStock(' + shopId + ',' + i.id + ')">Update</button></td></tr>';
        }).join('');
    } catch (e) { showMessage('msg', e.message); }
}

async function saveStock(shopId, itemId) {
    try {
        const qty = parseFloat(document.getElementById('qty-' + itemId).value);
        await api('/api/admin/stock/' + shopId + '/' + itemId, 'PUT', { quantity: qty });
        showMessage('msg', 'Stock updated', 'success');
        loadStock();
    } catch (e) { showMessage('msg', e.message); }
}

// ------------------------------------------------------------ RATION CARDS
async function loadCards() {
    const cards = await api('/api/admin/ration-cards');
    document.getElementById('cardsBody').innerHTML = cards.map(c =>
        '<tr><td>' + esc(c.cardNumber) + '</td><td>' + esc(c.cardType) + '</td><td>' + c.familyMembers +
        '</td><td>' + esc(c.shop.name) + '</td><td>' + esc(c.address) + '</td></tr>').join('');
}

async function saveCard(event) {
    event.preventDefault();
    try {
        await api('/api/admin/ration-cards', 'POST', {
            cardNumber: document.getElementById('cardNumber').value,
            cardType: document.getElementById('cardType').value,
            familyMembers: parseInt(document.getElementById('cardMembers').value),
            address: document.getElementById('cardAddress').value,
            shopId: parseInt(document.getElementById('cardShop').value)
        });
        event.target.reset();
        showMessage('msg', 'Ration card added', 'success');
        loadCards();
    } catch (e) { showMessage('msg', e.message); }
}

// ------------------------------------------------------------ CUSTOMERS
async function loadCustomers() {
    const list = await api('/api/admin/customers');
    document.getElementById('customersBody').innerHTML = list.map(c =>
        '<tr><td>' + c.id + '</td><td>' + esc(c.name) + '</td><td>' + esc(c.phone) + '</td><td>' + esc(c.email) +
        '</td><td>' + esc(c.rationCard.cardNumber) + '</td><td>' +
        '<button class="btn btn-sm btn-primary me-1" onclick="editCustomer(' + c.id + ')">Edit</button>' +
        '<button class="btn btn-sm btn-danger" onclick="deleteCustomer(' + c.id + ')">Delete</button></td></tr>').join('');
}

async function editCustomer(id) {
    const c = await api('/api/admin/customers/' + id);
    const name = prompt('Name:', c.name);
    if (name === null) return;
    const phone = prompt('Phone (10 digits):', c.phone);
    if (phone === null) return;
    try {
        await api('/api/admin/customers/' + id, 'PUT', { name: name, phone: phone });
        showMessage('msg', 'Customer updated', 'success');
        loadCustomers();
    } catch (e) { showMessage('msg', e.message); }
}

async function deleteCustomer(id) {
    if (!confirm('Delete this customer account?')) return;
    try {
        await api('/api/admin/customers/' + id, 'DELETE');
        loadCustomers();
    } catch (e) { showMessage('msg', e.message); }
}

// ------------------------------------------------------------ DISTRIBUTION
async function checkEntitlement() {
    const card = document.getElementById('distCard').value.trim();
    const box = document.getElementById('entBox');
    if (!card) { box.innerHTML = ''; return; }
    try {
        const list = await api('/api/admin/ration-cards/' + encodeURIComponent(card) + '/entitlement');
        box.innerHTML = '<table class="table table-sm w-auto"><thead><tr><th>Item</th><th>Entitled</th><th>Received</th><th>Remaining</th></tr></thead><tbody>' +
            list.map(e => '<tr><td>' + esc(e.itemName) + '</td><td>' + e.entitled + ' ' + esc(e.unit) + '</td><td>' +
                e.received + '</td><td><b>' + e.remaining + '</b></td></tr>').join('') + '</tbody></table>';
    } catch (e) { box.innerHTML = ''; showMessage('msg', e.message); }
}

async function distribute(event) {
    event.preventDefault();
    try {
        await api('/api/admin/distributions', 'POST', {
            cardNumber: document.getElementById('distCard').value,
            shopId: parseInt(document.getElementById('distShop').value),
            itemId: parseInt(document.getElementById('distItem').value),
            quantity: parseFloat(document.getElementById('distQty').value)
        });
        showMessage('msg', 'Ration distributed successfully', 'success');
        document.getElementById('distQty').value = '';
        checkEntitlement();
        loadHistory();
    } catch (e) { showMessage('msg', e.message); }
}

async function loadHistory() {
    const params = new URLSearchParams();
    const card = document.getElementById('histCard').value.trim();
    const month = document.getElementById('histMonth').value;
    const year = document.getElementById('histYear').value;
    if (card) params.append('cardNo', card);
    if (month) params.append('month', month);
    if (year) params.append('year', year);
    try {
        const list = await api('/api/admin/distributions?' + params.toString());
        document.getElementById('histBody').innerHTML = list.map(d =>
            '<tr><td>' + formatDate(d.distributedOn) + '</td><td>' + esc(d.rationCard.cardNumber) +
            '</td><td>' + esc(d.shop.name) + '</td><td>' + esc(d.item.name) +
            '</td><td>' + d.quantity + ' ' + esc(d.item.unit) + '</td></tr>').join('');
    } catch (e) { showMessage('msg', e.message); }
}

// ------------------------------------------------------------ START
async function init() {
    try {
        await loadItems();
        await loadDistrictFilter();
        await loadShops();
        loadCards();
        loadCustomers();
        loadHistory();
        setupLocationDropdowns('shopDistrict', 'shopTaluk', 'shopArea');
    } catch (e) { showMessage('msg', e.message); }
}
init();