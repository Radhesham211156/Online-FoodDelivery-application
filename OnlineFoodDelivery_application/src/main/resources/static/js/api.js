const token = () => document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1];

export async function upload(path, file) {
  if (!token()) await fetch('/api/health');
  const form = new FormData();
  form.append('file', file);
  const res = await fetch(path, { method: 'POST', headers: { 'X-XSRF-TOKEN': decodeURIComponent(token()) }, body: form });
  if (!res.ok) throw new Error((await res.json().catch(() => ({}))).detail || `Upload failed (${res.status})`);
  return res.json();
}

export async function api(path, { method = 'GET', body } = {}) {
  if (method !== 'GET' && !token()) await fetch('/api/health');
  const headers = { 'Content-Type': 'application/json' };
  if (token()) headers['X-XSRF-TOKEN'] = decodeURIComponent(token());
  const res = await fetch(path, { method, headers, body: body && JSON.stringify(body) });
  if (res.status === 204) return null;
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.detail || `Request failed (${res.status})`);
  return data;
}
