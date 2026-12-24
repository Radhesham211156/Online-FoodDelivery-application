import { api } from '/js/api.js';
import { h, app, money, require, act } from '/js/app.js';

await require('ADMIN');
const root = h('div', { class: 'stack' }); app().append(h('h1', {}, 'Reports and users'), root);
const stat = (label, value, i) => h('div', { class: 'card', style: `--i:${i}` }, h('p', {}, label), h('div', { class: 'stat' }, value));

async function load() {
  const [s, users, orders] = await Promise.all([api('/api/admin/stats'), api('/api/admin/users'), api('/api/admin/orders')]);
  root.replaceChildren(
    h('div', { class: 'grid' }, stat('Customers', s.customers, 0), stat('Owners', s.owners, 1), stat('Restaurants', s.restaurants, 2),
      stat('Orders', s.orders, 3), stat('Revenue (delivered)', money(s.revenue), 4)),
    h('div', {}, ...Object.entries(s.byStatus).map(([k, v]) => h('span', { class: 'chip', style: 'margin:.2rem' }, `${k.replaceAll('_', ' ')}: ${v}`))),
    h('h2', {}, 'Revenue by restaurant'),
    ...s.topRestaurants.map(x => h('div', { class: 'card row' }, h('strong', {}, x.name), h('span', {}, `${x.orders} orders · ${money(x.revenue)}`))),
    h('h2', {}, 'Customers and owners'),
    ...users.map(u => h('div', { class: 'card row' }, h('span', {}, `${u.fullName} (${u.email})`), h('span', { class: 'chip' }, u.role),
      u.role === 'ADMIN' ? null : h('button', { class: 'small', onclick: () => act(() => api(`/api/admin/users/${u.id}/enabled?value=${!u.enabled}`, { method: 'PUT' }), 'Updated').then(load) }, u.enabled ? 'Block' : 'Unblock'))),
    h('h2', {}, 'All orders'),
    ...orders.map(o => h('div', { class: 'card row' }, h('span', {}, `#${o.id} · ${o.deliveryAddress}`), h('span', { class: 'chip' }, o.status.replaceAll('_', ' ')), h('strong', {}, money(o.total)))),
    orders.length ? null : h('p', {}, 'No orders yet.'));
}
load();
