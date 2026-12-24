import { api } from '/js/api.js';
import { h, app, money, require, act, param } from '/js/app.js';

await require('CUSTOMER');
const code = param('coupon') || '';
const cart = await api(`/api/cart?coupon=${encodeURIComponent(code)}`).catch(() => null);
const addr = h('select'), pay = h('select', {}, h('option', { value: 'COD' }, 'Cash on delivery'), h('option', { value: 'MOCK_ONLINE' }, 'Online (demo payment)'));
const f = { line1: h('input', { placeholder: 'Street address' }), city: h('input', { placeholder: 'City' }), pincode: h('input', { placeholder: '6-digit pincode', maxlength: 6 }) };

async function addresses() {
  addr.replaceChildren(...(await api('/api/addresses')).map(a => new Option(`${a.line1}, ${a.city} - ${a.pincode}`, a.id)));
}
app().append(h('h1', {}, 'Checkout'),
  h('div', { class: 'card stack' }, h('h3', {}, 'Delivery address'), addr, h('h4', {}, 'Add a new address'), ...Object.values(f),
    h('button', { onclick: async () => { if (await act(() => api('/api/addresses', { method: 'POST', body: Object.fromEntries(Object.entries(f).map(([k, v]) => [k, v.value])) }), 'Address saved')) addresses(); } }, 'Save address')),
  h('div', { class: 'card stack' }, h('h3', {}, 'Payment'), pay,
    h('h2', {}, cart ? `Pay ${money(cart.total)}` : 'Cart unavailable'),
    h('button', { onclick: async () => {
      let order;
      if (await act(async () => { order = await api('/api/orders', { method: 'POST', body: { addressId: +addr.value, couponCode: code, paymentMethod: pay.value } }); }))
        location.href = `/pages/order.html?id=${order.id}&placed=1`;
    } }, 'Place order')));
addresses();
