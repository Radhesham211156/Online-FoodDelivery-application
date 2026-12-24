import { api, upload } from '/js/api.js';
import { h, app, money, require, act } from '/js/app.js';

await require('OWNER');
const cats = await api('/api/categories');
const next = { PLACED: ['ACCEPTED', 'REJECTED'], ACCEPTED: ['PREPARING'], PREPARING: ['OUT_FOR_DELIVERY'], OUT_FOR_DELIVERY: ['DELIVERED'] };
const root = h('div', { class: 'stack' }); app().append(h('h1', {}, 'Restaurant dashboard'), root);
const pic = url => h('input', { type: 'file', accept: 'image/jpeg,image/png,image/webp', onchange: e => act(() => upload(url, e.target.files[0]), 'Photo uploaded').then(load) });
const field = (ph, type = 'text') => h('input', { placeholder: ph, type, ...(type === 'number' ? { step: '0.01', min: '0.01' } : {}) });

async function load() {
  const rs = await api('/api/owner/restaurants'), orders = await api('/api/owner/orders');
  const n = field('Name'), a = field('Address'), c = field('City');
  const cards = await Promise.all(rs.map(async (r, i) => {
    const menu = r.status === 'APPROVED' ? await api(`/api/restaurants/${r.id}/menu`) : [];
    const desc = field('Description (optional)'), name = field('Dish name'), price = field('Price', 'number'), cat = h('select', {}, ...cats.map(x => h('option', { value: x.id }, x.name)));
    const body = f => ({ categoryId: f.categoryId, name: f.name, description: f.description, price: f.price, available: f.available });
    return h('div', { class: 'card stack', style: `--i:${i}` }, h('div', { class: 'row' }, h('h3', {}, r.name), h('span', { class: 'chip' }, r.status)),
      ...menu.map(f => h('div', { class: 'row' }, h('span', {}, `${f.name} ${money(f.price)}`),
        h('span', {}, h('button', { class: 'small', onclick: () => act(() => api(`/api/owner/foods/${f.id}`, { method: 'PUT', body: { ...body(f), available: !f.available } })).then(load) }, f.available ? 'Mark unavailable' : 'Mark available'), ' ',
          h('button', { class: 'small', onclick: () => act(() => api(`/api/owner/foods/${f.id}`, { method: 'DELETE' })).then(load) }, 'Delete'), ' ', pic(`/api/owner/foods/${f.id}/image`)))),
      h('label', {}, 'Restaurant photo', pic(`/api/owner/restaurants/${r.id}/image`)), h('h4', {}, 'Add dish'), cat, name, desc, price,
      h('button', { onclick: () => act(() => api(`/api/owner/restaurants/${r.id}/foods`, { method: 'POST', body: { categoryId: +cat.value, name: name.value, description: desc.value, price: price.value, available: true } }), 'Dish added').then(load) }, 'Add dish'));
  }));
  root.replaceChildren(h('div', { class: 'card stack' }, h('h3', {}, 'Register a restaurant (admin approval needed)'), n, a, c,
    h('button', { onclick: () => act(() => api('/api/owner/restaurants', { method: 'POST', body: { name: n.value, address: a.value, city: c.value } }), 'Submitted for approval').then(load) }, 'Submit')),
    ...cards, h('h2', {}, 'Incoming orders'),
    ...orders.map(o => h('div', { class: 'card row' }, h('span', {}, `#${o.id} · ${o.deliveryAddress} · ${money(o.total)}`), h('span', { class: 'chip' }, o.status),
      h('span', {}, ...(next[o.status] || []).map(s => h('button', { class: 'small', onclick: () => act(() => api(`/api/owner/orders/${o.id}/status?value=${s}`, { method: 'PUT' })).then(load) }, s.replaceAll('_', ' ')))))));
}
load();
