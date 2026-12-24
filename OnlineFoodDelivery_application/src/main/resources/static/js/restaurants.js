import { api } from '/js/api.js';
import { h, app, photo } from '/js/app.js';

const q = h('input', { placeholder: '🔍  Search restaurants by name' });
const cat = h('select', {}, h('option', { value: '' }, 'All categories'));
const list = h('div', { class: 'grid' });
app().append(h('div', { class: 'page-head' }, h('h1', {}, 'Restaurants'), h('p', {}, 'Discover kitchens near you and order in a few taps.')),
  h('form', { class: 'filters', onsubmit: e => e.preventDefault() }, h('label', {}, 'Search', q), h('label', {}, 'Category', cat)), list);

let first = true;
async function load() {
  if (first) list.replaceChildren(...[0, 1, 2].map(i => h('div', { class: 'card skeleton', style: `--i:${i}` })));
  first = false;
  const found = await api(`/api/restaurants?q=${encodeURIComponent(q.value)}&category=${cat.value}`);
  list.replaceChildren(...found.map((r, i) => h('a', { class: 'card', style: `--i:${i}`, href: `/pages/restaurant.html?id=${r.id}` },
    photo(r.imagePath, r.name) || h('div', { class: 'badge' }, r.name[0].toUpperCase()),
    h('h3', {}, r.name), h('p', {}, r.address),
    h('div', { class: 'row' }, h('span', { class: 'chip' }, '📍 ' + r.city), h('span', { class: 'more' }, 'View menu →')))));
  if (!found.length) list.replaceChildren(h('div', { class: 'empty card' }, h('div', { class: 'big' }, '🔎'), h('h3', {}, 'No restaurants match yet'), h('p', {}, 'Try a different search or category.')));
}
for (const c of await api('/api/categories')) cat.add(new Option(c.name, c.id));
cat.value = new URLSearchParams(location.search).get('category') || '';
q.oninput = cat.onchange = load;
load();
