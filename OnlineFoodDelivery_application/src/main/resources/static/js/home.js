import { api } from '/js/api.js';
import { h, photo } from '/js/app.js';

const cats = await api('/api/categories').catch(() => []);
document.getElementById('cats').replaceChildren(...cats.map(c =>
  h('a', { class: 'pill', href: `/pages/restaurants.html?category=${c.id}` }, c.name)));
if (!cats.length) document.getElementById('cats').append(h('p', {}, 'Categories appear once the admin adds them.'));

const rs = (await api('/api/restaurants').catch(() => [])).slice(0, 6);
document.getElementById('featured').replaceChildren(...rs.map((r, i) =>
  h('a', { class: 'card', style: `--i:${i}`, href: `/pages/restaurant.html?id=${r.id}` },
    photo(r.imagePath, r.name) || h('div', { class: 'badge' }, r.name[0].toUpperCase()),
    h('h3', {}, r.name), h('p', {}, `${r.address}, ${r.city}`))));
if (!rs.length) document.getElementById('featured').append(h('p', {}, 'Restaurants will appear here once they are approved.'));
