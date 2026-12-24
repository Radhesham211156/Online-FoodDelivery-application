import { api } from '/js/api.js';
import { h, app, money, require } from '/js/app.js';

const user = await require('CUSTOMER');
const orders = await api('/api/orders');
const flow = ['PLACED', 'ACCEPTED', 'PREPARING', 'OUT_FOR_DELIVERY', 'DELIVERED'];
app().append(h('div', { class: 'page-head' }, h('h1', {}, `Hello, ${user.fullName} 👋`),
    h('p', {}, `${orders.length} order${orders.length === 1 ? '' : 's'} so far`)),
  orders.length ? h('div', { class: 'grid' }, ...orders.map((o, i) => {
    const pct = o.status === 'REJECTED' ? 0 : (flow.indexOf(o.status) + 1) / flow.length * 100;
    return h('a', { class: 'card stack', style: `--i:${i}`, href: `/pages/order.html?id=${o.id}` },
      h('div', { class: 'row' }, h('h3', {}, `Order #${o.id}`), h('span', { class: `chip s-${o.status}` }, o.status.replaceAll('_', ' '))),
      h('p', {}, o.deliveryAddress), h('div', { class: 'bar' }, h('i', { style: `width:${pct}%` })),
      h('div', { class: 'row' }, h('strong', {}, money(o.total)), h('span', { class: 'more' }, 'Track →')));
  })) : h('div', { class: 'empty card' }, h('div', { class: 'big' }, '📦'), h('h3', {}, 'No orders yet'),
    h('a', { class: 'cta', href: '/pages/restaurants.html' }, 'Order something tasty')));
