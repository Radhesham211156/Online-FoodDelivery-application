import { api } from '/js/api.js';

export function h(tag, props = {}, ...kids) {
  const el = document.createElement(tag);
  for (const [k, v] of Object.entries(props)) {
    if (k.startsWith('on')) el.addEventListener(k.slice(2), v); else el.setAttribute(k, v);
  }
  el.append(...kids.flat().filter(k => k != null && k !== false));
  return el;
}
export const photo = (src, alt) => src ? h('img', { src, alt, class: 'photo' }) : null;
export const money = n => '₹' + Number(n).toFixed(2);
export const app = () => document.getElementById('app');
export const param = name => new URLSearchParams(location.search).get(name);

export function toast(message, bad = false) {
  const t = h('div', { class: 'toast' + (bad ? ' bad' : ''), role: 'status' }, message);
  document.body.append(t);
  setTimeout(() => t.remove(), 3000);
}
export async function me() { try { return await api('/api/auth/me'); } catch { return null; } }
export async function require(role) {
  document.body.append(h('footer', {}, 'Bringing Great Taste Closer to You | Quality Food. Reliable Delivery.'));
const user = await me();
  if (!user || (role && user.role !== role)) { location.href = '/pages/login.html'; throw new Error('login required'); }
  return user;
}
export async function act(fn, ok) {
  try { await fn(); if (ok) toast(ok); return true; } catch (e) { toast(e.message, true); return false; }
}

const user = await me();
const link = (href, text) => h('a', { href }, text);
const home = { CUSTOMER: [['/pages/dashboard.html', 'My orders']], OWNER: [['/pages/owner.html', 'Dashboard'], ['/pages/owner-reports.html', 'Sales']], ADMIN: [['/pages/admin.html', 'Admin'], ['/pages/admin-manage.html', 'Reports & users']] };
document.getElementById('nav')?.replaceChildren(
  link('/', 'Online Food Delivery'),
  h('div', { class: 'links' }, link('/pages/restaurants.html', 'Restaurants'),
    ...(user ? [user.role === 'CUSTOMER' && link('/pages/cart.html', 'Cart'), ...home[user.role].map(x => link(...x)),
      link('/pages/profile.html', 'Profile'),
      h('button', { class: 'small', onclick: async () => { await api('/api/auth/logout', { method: 'POST' }); sessionStorage.setItem('bye', '1'); location.href = '/'; } }, 'Log out')]
      : [link('/pages/login.html', 'Log in'), link('/pages/register.html', 'Register')])));
if (sessionStorage.getItem('bye')) { sessionStorage.removeItem('bye'); toast('You have been logged out. See you soon! 👋'); }
