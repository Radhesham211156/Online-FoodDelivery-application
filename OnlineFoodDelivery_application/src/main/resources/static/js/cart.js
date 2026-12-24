import { api } from '/js/api.js';
import { h, app, money, require, act } from '/js/app.js';

await require('CUSTOMER');
const coupon = h('input', { placeholder: 'Coupon code' });
const box = h('div');
app().append(h('div', { class: 'page-head' }, h('h1', {}, '🛒 Your cart'), h('p', {}, 'Review your items before checkout.')), box);

async function load() {
  let c;
  try { c = await api(`/api/cart?coupon=${encodeURIComponent(coupon.value)}`); }
  catch (e) { await act(() => { throw e; }); coupon.value = ''; return load(); }
  if (!c.lines.length) return box.replaceChildren(h('div', { class: 'empty card' }, h('div', { class: 'big' }, '🍽️'),
    h('h3', {}, 'Your cart is empty'), h('p', {}, 'Add something tasty to get started.'),
    h('a', { class: 'cta', href: '/pages/restaurants.html' }, 'Browse restaurants')));
  const change = (l, by) => act(() => (by < 0 && l.quantity === 1) || by === 0
    ? api(`/api/cart/items/${l.foodItemId}`, { method: 'DELETE' })
    : api(`/api/cart/items/${l.foodItemId}?quantity=${l.quantity + by}`, { method: 'PUT' })).then(load);
  box.replaceChildren(h('div', { class: 'cart-layout' },
    h('div', { class: 'stack' }, ...c.lines.map((l, i) => h('div', { class: 'card cart-row', style: `--i:${i}` },
      h('div', {}, h('strong', {}, l.name), h('p', {}, `${money(l.price)} each`)),
      h('div', { class: 'stepper' }, h('button', { class: 'small', 'aria-label': 'Less', onclick: () => change(l, -1) }, '−'),
        h('span', {}, l.quantity), h('button', { class: 'small', 'aria-label': 'More', onclick: () => change(l, 1) }, '+')),
      h('strong', {}, money(l.lineTotal)),
      h('button', { class: 'icon', 'aria-label': 'Remove', onclick: () => change(l, 0) }, '✕')))),
    h('aside', { class: 'card summary' }, h('h3', {}, 'Order summary'),
      h('div', { class: 'row' }, coupon, h('button', { class: 'small', onclick: load }, 'Apply')),
      h('div', { class: 'row' }, h('span', {}, 'Subtotal'), h('span', {}, money(c.subtotal))),
      h('div', { class: 'row' }, h('span', {}, 'Discount'), h('span', {}, `− ${money(c.discount)}`)),
      h('div', { class: 'row total' }, h('span', {}, 'Total'), h('span', {}, money(c.total))),
      h('a', { class: 'cta', href: `/pages/checkout.html?coupon=${encodeURIComponent(coupon.value)}` }, 'Go to checkout'))));
}
load();
