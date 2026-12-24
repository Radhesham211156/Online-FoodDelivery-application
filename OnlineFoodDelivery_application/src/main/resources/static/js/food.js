import { api } from '/js/api.js';
import { h, app, param, money, act, photo } from '/js/app.js';

const f = await api(`/api/foods/${param('id')}`).catch(() => null);
if (!f) app().append(h('h1', {}, 'Dish not found'));
else {
  const [r, cats] = await Promise.all([api(`/api/restaurants/${f.restaurantId}`), api('/api/categories')]);
  const qty = h('input', { type: 'number', min: 1, max: 20, value: 1, style: 'width:4.5rem' });
  app().append(h('div', { class: 'card stack' }, photo(f.imagePath, f.name), h('h1', {}, f.name),
    h('p', {}, f.description || 'No description yet.'), h('h2', {}, money(f.price)),
    h('span', { class: 'chip' }, cats.find(c => c.id === f.categoryId)?.name || 'Food'),
    h('p', {}, 'From ', h('a', { href: `/pages/restaurant.html?id=${r.id}` }, r.name)),
    f.available ? h('div', { class: 'row' }, qty, h('button', { onclick: () => act(() => api('/api/cart/items', { method: 'POST', body: { foodItemId: f.id, quantity: +qty.value } }), 'Added to cart') }, 'Add to cart'))
      : h('span', { class: 'chip' }, 'Unavailable')));
}
