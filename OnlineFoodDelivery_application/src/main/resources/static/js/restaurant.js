import { api } from '/js/api.js';
import { h, app, param, money, act, toast, photo } from '/js/app.js';

const id = param('id');
const r = await api(`/api/restaurants/${id}`).catch(() => null);
if (!r) app().append(h('h1', {}, 'Restaurant not found'));
else {
  const foods = await api(`/api/restaurants/${id}/menu`);
  app().append(photo(r.imagePath, r.name), h('h1', {}, r.name), h('p', {}, `${r.address}, ${r.city}`),
    h('div', { class: 'grid' }, ...foods.map((f, i) => {
      const qty = h('input', { type: 'number', min: 1, max: 20, value: 1, style: 'width:4.5rem' });
      return h('div', { class: 'card', style: `--i:${i}` }, photo(f.imagePath, f.name), h('h3', {}, h('a', { href: `/pages/food.html?id=${f.id}` }, f.name)), h('p', {}, money(f.price)),
        f.available ? h('div', { class: 'row' }, qty, h('button', { onclick: async () => {
          if (await act(() => api('/api/cart/items', { method: 'POST', body: { foodItemId: f.id, quantity: +qty.value } }), 'Added to cart')) return;
          toast('Log in as a customer to order, or clear your cart first', true);
        } }, 'Add')) : h('span', { class: 'chip' }, 'Unavailable'));
    })));
  if (!foods.length) app().append(h('p', {}, 'No dishes yet.'));
}

if (r) {
  const reviews = await api(`/api/restaurants/${id}/reviews`);
  const avg = reviews.length ? (reviews.reduce((s, x) => s + x.rating, 0) / reviews.length).toFixed(1) : null;
  app().append(h('h2', {}, avg ? `Reviews (★ ${avg} from ${reviews.length})` : 'Reviews'),
    h('div', { class: 'grid' }, ...reviews.map((v, i) => h('div', { class: 'card', style: `--i:${i}` }, '★'.repeat(v.rating), h('p', {}, v.comment || '')))),
    reviews.length ? null : h('p', {}, 'No reviews yet.'));
}
