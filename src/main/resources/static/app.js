/* Sysops Squad M - single-page UI. React via UMD + htm (no build step). */
const html = htm.bind(React.createElement);
const { useState, useEffect, useCallback } = React;

async function api(method, path, body) {
    const opts = { method, headers: { 'Content-Type': 'application/json' } };
    if (body !== undefined) opts.body = JSON.stringify(body);
    const res = await fetch(path, opts);
    const text = await res.text();
    if (!res.ok) throw new Error(text || (method + ' ' + path + ' -> ' + res.status));
    return text ? JSON.parse(text) : null;
}

function Badge({ value }) {
    return html`<span class=${'badge ' + value}>${value}</span>`;
}

function Customers() {
    const [list, setList] = useState([]);
    const [form, setForm] = useState({ name: '', city: '', state: '', email: '' });
    const [editId, setEditId] = useState(null);
    const [msg, setMsg] = useState('');

    const load = useCallback(async () => setList(await api('GET', '/api/customers')), []);
    useEffect(() => { load(); }, [load]);

    const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
    const reset = () => { setForm({ name: '', city: '', state: '', email: '' }); setEditId(null); };

    const submit = async () => {
        try {
            if (editId) await api('PUT', '/api/customers/' + editId, form);
            else await api('POST', '/api/customers', form);
            setMsg(editId ? 'Profile updated.' : 'Customer registered.');
            reset(); await load();
        } catch (e) { setMsg('Error: ' + e.message); }
    };

    const edit = (c) => { setForm({ name: c.name, city: c.city, state: c.state, email: c.email }); setEditId(c.id); };

    return html`
        <div>
            <div class="card">
                <h2>${editId ? 'Update Profile (' + editId + ')' : 'Register Customer'}</h2>
                <div class="row">
                    <div><label>Name</label><input value=${form.name} onInput=${set('name')}/></div>
                    <div><label>Email</label><input value=${form.email} onInput=${set('email')}/></div>
                </div>
                <div class="row">
                    <div><label>City</label><input value=${form.city} onInput=${set('city')}/></div>
                    <div><label>State</label><input value=${form.state} onInput=${set('state')}/></div>
                </div>
                <button class="primary" onClick=${submit}>${editId ? 'Save Changes' : 'Register'}</button>
                ${editId && html`<button class="small" style=${{ marginLeft: '8px', marginTop: '14px' }} onClick=${reset}>Cancel</button>`}
                ${msg && html`<div class="hint">${msg}</div>`}
            </div>
            <div class="card">
                <h2>Customers</h2>
                ${list.length === 0
                    ? html`<div class="empty">No customers yet.</div>`
                    : html`<table><thead><tr><th>ID</th><th>Name</th><th>Location</th><th>Email</th><th></th></tr></thead>
                        <tbody>${list.map((c) => html`<tr key=${c.id}>
                            <td>${c.id}</td><td>${c.name}</td><td>${c.city}, ${c.state}</td><td>${c.email}</td>
                            <td><button class="small" onClick=${() => edit(c)}>Edit</button></td>
                        </tr>`)}</tbody></table>`}
            </div>
        </div>`;
}

function Tickets() {
    const [tickets, setTickets] = useState([]);
    const [customers, setCustomers] = useState([]);
    const [customerId, setCustomerId] = useState('');
    const [description, setDescription] = useState('');
    const [msg, setMsg] = useState('');

    const load = useCallback(async () => {
        setTickets(await api('GET', '/api/tickets'));
        setCustomers(await api('GET', '/api/customers'));
    }, []);
    useEffect(() => { load(); }, [load]);

    const create = async () => {
        const c = customers.find((x) => x.id === customerId);
        if (!c) { setMsg('Pick a customer first.'); return; }
        try {
            await api('POST', '/api/tickets', {
                customerId: c.id, description,
                customerName: c.name, customerEmail: c.email, city: c.city, state: c.state
            });
            setMsg('Ticket created and queued.'); setDescription(''); await load();
        } catch (e) { setMsg('Error: ' + e.message); }
    };

    const assign = async (id) => {
        try { await api('POST', '/api/tickets/' + id + '/assign'); setMsg('Assignment attempted.'); await load(); }
        catch (e) { setMsg('Assign: ' + e.message); await load(); }
    };
    const complete = async (id) => {
        try { await api('PUT', '/api/tickets/' + id + '/complete'); setMsg('Ticket completed.'); await load(); }
        catch (e) { setMsg('Complete: ' + e.message); }
    };

    return html`
        <div>
            <div class="card">
                <h2>Create Ticket</h2>
                <label>Customer</label>
                <select value=${customerId} onChange=${(e) => setCustomerId(e.target.value)}>
                    <option value="">-- select customer --</option>
                    ${customers.map((c) => html`<option key=${c.id} value=${c.id}>${c.name} (${c.city}, ${c.state})</option>`)}
                </select>
                <label>Problem description</label>
                <textarea value=${description} onInput=${(e) => setDescription(e.target.value)}></textarea>
                <button class="primary" onClick=${create}>Create Ticket</button>
                ${msg && html`<div class="hint">${msg}</div>`}
            </div>
            <div class="card">
                <h2>Tickets</h2>
                ${tickets.length === 0
                    ? html`<div class="empty">No tickets yet.</div>`
                    : html`<table><thead><tr><th>ID</th><th>Customer</th><th>Location</th><th>Description</th><th>Status</th><th>Expert</th><th></th></tr></thead>
                        <tbody>${tickets.map((t) => html`<tr key=${t.id}>
                            <td>${t.id}</td><td>${t.customerId}</td><td>${t.city}, ${t.state}</td>
                            <td>${t.description}</td><td><${Badge} value=${t.status}/></td><td>${t.expertId || '-'}</td>
                            <td>
                                <button class="small" onClick=${() => assign(t.id)}>Assign</button>
                                <button class="small" onClick=${() => complete(t.id)}>Complete</button>
                            </td>
                        </tr>`)}</tbody></table>`}
            </div>
        </div>`;
}

function Experts() {
    const [list, setList] = useState([]);
    const [msg, setMsg] = useState('');
    const load = useCallback(async () => setList(await api('GET', '/api/experts')), []);
    useEffect(() => { load(); }, [load]);

    const setStatus = async (id, status) => {
        try { await api('PUT', '/api/experts/' + id + '/status', { status }); setMsg('Status updated.'); await load(); }
        catch (e) { setMsg('Error: ' + e.message); }
    };

    return html`
        <div class="card">
            <h2>Experts</h2>
            ${msg && html`<div class="hint">${msg}</div>`}
            ${list.length === 0
                ? html`<div class="empty">No experts.</div>`
                : html`<table><thead><tr><th>ID</th><th>Name</th><th>Location</th><th>Email</th><th>Status</th><th>Set Status</th></tr></thead>
                    <tbody>${list.map((x) => html`<tr key=${x.id}>
                        <td>${x.id}</td><td>${x.name}</td><td>${x.city}, ${x.state}</td><td>${x.email}</td>
                        <td><${Badge} value=${x.status}/></td>
                        <td><select value=${x.status} onChange=${(e) => setStatus(x.id, e.target.value)}>
                            <option value="available">available</option>
                            <option value="assigned">assigned</option>
                        </select></td>
                    </tr>`)}</tbody></table>`}
        </div>`;
}

function App() {
    const [tab, setTab] = useState('customers');
    const tabs = [['customers', 'Customers'], ['tickets', 'Tickets'], ['experts', 'Experts']];
    return html`
        <div>
            <header>
                <h1>Sysops Squad M</h1>
                <p>Penultimate Electronics trouble-ticket system</p>
            </header>
            <div class="container">
                <div class="tabs">
                    ${tabs.map(([id, label]) => html`
                        <button key=${id} class=${tab === id ? 'active' : ''} onClick=${() => setTab(id)}>${label}</button>`)}
                </div>
                ${tab === 'customers' && html`<${Customers}/>`}
                ${tab === 'tickets' && html`<${Tickets}/>`}
                ${tab === 'experts' && html`<${Experts}/>`}
            </div>
        </div>`;
}

ReactDOM.createRoot(document.getElementById('root')).render(html`<${App}/>`);
