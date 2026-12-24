import { api } from '/js/api.js';

const form = document.querySelector('form');
const message = document.getElementById('message');

form.addEventListener('submit', async e => {
  e.preventDefault();
  try {
    const body = Object.fromEntries(new FormData(form));
    if (body.phone === '') delete body.phone;
    const result = await api(form.dataset.api, { method: 'POST', body });
    const home = { CUSTOMER: '/pages/restaurants.html', OWNER: '/pages/owner.html', ADMIN: '/pages/admin.html' };
    location.href = form.dataset.api.endsWith('/login') ? home[result.role] : form.dataset.next;
  } catch (err) {
    message.textContent = err.message;
  }
});
