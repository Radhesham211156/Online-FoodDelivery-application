import { api } from '/js/api.js';
import { h, app, money, require } from '/js/app.js';

await require('OWNER');
const r = await api('/api/owner/report');
const max = Math.max(1, ...r.topDishes.map(d => d.quantity));
app().append(h('h1', {}, 'Sales report'),
  h('div', { class: 'grid' }, h('div', { class: 'card' }, h('p', {}, 'Revenue (delivered orders)'), h('div', { class: 'stat' }, money(r.revenue))),
    h('div', { class: 'card', style: '--i:1' }, h('p', {}, 'Delivered orders'), h('div', { class: 'stat' }, r.orders))),
  h('h2', {}, 'By restaurant'), ...r.restaurants.map(x => h('div', { class: 'card row' }, h('strong', {}, x.name), h('span', {}, `${x.orders} orders · ${money(x.revenue)}`))),
  h('h2', {}, 'Best-selling dishes'),
  ...r.topDishes.map(d => h('div', { class: 'card stack' }, h('div', { class: 'row' }, h('strong', {}, d.name), h('span', {}, `${d.quantity} sold · ${money(d.revenue)}`)),
    h('div', { class: 'bar' }, h('i', { style: `width:${d.quantity / max * 100}%` })))),
  r.topDishes.length ? null : h('p', {}, 'No delivered orders yet.'));
