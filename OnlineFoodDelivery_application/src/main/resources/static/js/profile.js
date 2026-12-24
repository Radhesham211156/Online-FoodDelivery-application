import { api } from '/js/api.js';
import { h, app, require, act } from '/js/app.js';

const user = await require();
const initials = user.fullName.split(' ').map(w => w[0]).slice(0, 2).join('').toUpperCase();
const name = h('input', { value: user.fullName, required: '' });
const phone = h('input', { value: user.phone || '', maxlength: 10, pattern: '[0-9]{10}', placeholder: '10 digits' });
app().append(h('div', { class: 'page-head' }, h('div', { class: 'profile-top' }, h('div', { class: 'avatar' }, initials),
    h('div', {}, h('h1', {}, user.fullName), h('p', {}, user.email), h('span', { class: 'chip' }, user.role)))),
  h('div', { class: 'card stack' }, h('h3', {}, 'Edit your details'), h('label', {}, 'Full name', name), h('label', {}, 'Phone', phone),
    h('button', { onclick: () => act(() => api('/api/auth/profile', { method: 'PUT', body: { fullName: name.value, phone: phone.value || null } }), 'Profile updated') }, 'Save changes')));
if (user.role === 'CUSTOMER') {
  const list = await api('/api/addresses');
  app().append(h('h2', {}, 'Saved addresses'), h('div', { class: 'grid' }, ...list.map((a, i) =>
    h('div', { class: 'card', style: `--i:${i}` }, h('h3', {}, '📍 ' + a.city), h('p', {}, `${a.line1} - ${a.pincode}`)))),
    list.length ? null : h('p', {}, 'Addresses you save at checkout appear here.'));
}
