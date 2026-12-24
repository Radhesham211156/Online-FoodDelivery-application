import { api } from '/js/api.js';
import { h, app, money, require, param } from '/js/app.js';

await require('CUSTOMER');
const flow = ['PLACED', 'ACCEPTED', 'PREPARING', 'OUT_FOR_DELIVERY', 'DELIVERED'];
const box = h('div'); app().append(box);

async function load() {
  const { order, items, payment } = await api(`/api/orders/${param('id')}`);
  const now = flow.indexOf(order.status);
  box.replaceChildren(
    param('placed') ? h('h1', {}, '🎉 Order placed!') : h('h1', {}, `Order #${order.id}`),
    order.status === 'REJECTED' ? h('p', { class: 'chip' }, 'The restaurant could not accept this order.')
      : h('div', { class: 'steps' }, ...flow.map((s, i) => h('div', { class: 'step' + (i <= now ? ' done' : '') + (i === now ? ' now' : '') }, s.replaceAll('_', ' ')))),
    h('div', { class: 'card stack' }, ...items.map(i => h('div', { class: 'row' }, h('span', {}, `${i.itemName} × ${i.quantity}`), h('span', {}, money(i.unitPrice * i.quantity)))),
      h('p', {}, `Deliver to: ${order.deliveryAddress}`), h('p', {}, `Payment: ${payment?.method} (${payment?.status})`),
      h('h2', {}, `Total ${money(order.total)}`)));
}
load();
setInterval(load, 10000); // live status refresh
