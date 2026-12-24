import { api } from '/js/api.js';
import { h, app, require, act } from '/js/app.js';

await require('ADMIN');
const root = h('div', { class: 'stack' }); app().append(h('h1', {}, 'Admin dashboard'), root);
const inp = (ph, type = 'text') => h('input', { placeholder: ph, type });

async function load() {
  const rs = await api('/api/admin/restaurants'), cats = await api('/api/categories');
  const cat = inp('New category'), code = inp('Coupon code'), pct = inp('Percent (1-100)', 'number'), max = inp('Max discount', 'number'),
    min = inp('Minimum order', 'number'), exp = inp('Expires', 'datetime-local');
  const set = (r, v) => act(() => api(`/api/admin/restaurants/${r.id}/status?value=${v}`, { method: 'PUT' }), 'Updated').then(load);
  root.replaceChildren(h('h2', {}, 'Restaurants'),
    ...rs.map((r, i) => h('div', { class: 'card row', style: `--i:${i}` }, h('span', {}, `${r.name}, ${r.city}`), h('span', { class: 'chip' }, r.status),
      h('span', {}, h('button', { class: 'small', onclick: () => set(r, 'APPROVED') }, 'Approve'), ' ', h('button', { class: 'small', onclick: () => set(r, 'REJECTED') }, 'Reject')))),
    h('div', { class: 'card stack' }, h('h3', {}, `Categories: ${cats.map(c => c.name).join(', ') || 'none'}`), cat,
      h('button', { onclick: () => act(() => api('/api/admin/categories', { method: 'POST', body: { name: cat.value } }), 'Category added').then(load) }, 'Add category')),
    h('div', { class: 'card stack' }, h('h3', {}, 'New coupon'), code, pct, max, min, exp,
      h('button', { onclick: () => act(() => api('/api/admin/coupons', { method: 'POST', body: { code: code.value, percent: pct.value, maxDiscount: max.value, minOrder: min.value, expiresAt: exp.value } }), 'Coupon created') }, 'Create coupon')));
}
load();
