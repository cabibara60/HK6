import { useEffect, useState } from 'react';

export class ApiError extends Error {
  constructor(public status: number, public code: string, message: string, public fieldErrors: Record<string, string> = {}) { super(message); }
}
let csrf: Promise<string> | null = null;
export function clearCsrf() { csrf = null; }
async function token() {
  if (!csrf) csrf = fetch('/api/v1/auth/csrf', { credentials: 'same-origin' }).then(async response => {
    if (!response.ok) throw new Error('Không lấy được phiên biểu mẫu. Vui lòng thử lại.');
    return (await response.json()).token as string;
  }).catch(error => { csrf = null; throw error; });
  return csrf;
}
export async function api<T>(path: string, method = 'GET', data?: unknown, extra: Record<string, string> = {}): Promise<T> {
  const headers: Record<string, string> = { ...extra };
  if (data !== undefined) headers['Content-Type'] = 'application/json';
  if (!['GET', 'HEAD'].includes(method)) headers['X-CSRF-TOKEN'] = await token();
  const response = await fetch(`/api/v1${path}`, { method, headers, credentials: 'same-origin', body: data === undefined ? undefined : JSON.stringify(data) });
  if (!response.ok) {
    const body = await response.json().catch(() => ({ code: 'NETWORK_ERROR', message: 'Máy chủ chưa sẵn sàng. Vui lòng thử lại.' }));
    if (response.status === 401 && path !== '/auth/login') window.dispatchEvent(new Event('session-expired'));
    if (response.status === 403) clearCsrf();
    throw new ApiError(response.status, body.code, body.message, body.fieldErrors);
  }
  return response.status === 204 || response.headers.get('content-length') === '0' ? undefined as T : await response.text().then(text => text ? JSON.parse(text) : undefined);
}
export function useResource<T>(path: string | null, refresh = 0) {
  const [data, setData] = useState<T | null>(null), [error, setError] = useState(''), [loading, setLoading] = useState(true);
  useEffect(() => {
    let active = true;
    setData(null); setError(''); setLoading(Boolean(path));
    if (path) api<T>(path).then(value => { if (active) setData(value); }).catch(e => { if (active) setError(e.message); }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [path, refresh]);
  return { data, error, loading };
}
