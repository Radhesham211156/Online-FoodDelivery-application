import { api } from '/js/api.js';
import { h, app, param, act } from '/js/app.js';

const { order } = await api(`/api/orders/${param('id')}`);
if (order.status === 'DELIVERED') {
  const rating = h('select', {}, ...[5, 4, 3, 2, 1].map(n => h('option', { value: n }, '★'.repeat(n))));
  const comment = h('input', { placeholder: 'How was it? (optional)', maxlength: 500 });
  const card = h('div', { class: 'card stack' }, h('h3', {}, 'Rate this order'), rating, comment,
    h('button', { onclick: async () => { if (await act(() => api(`/api/orders/${order.id}/review`, { method: 'POST', body: { rating: +rating.value, comment: comment.value } }), 'Thanks for your review')) card.replaceChildren(h('p', {}, 'Review submitted. Thank you!')); } }, 'Submit review'));
  app().append(card);
}
