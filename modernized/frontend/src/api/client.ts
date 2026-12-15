import { clearSession, getToken } from '../auth/session';

/** Error body produced by the backend GlobalExceptionHandler. */
export interface ApiErrorBody {
  status: number;
  error: string;
  message: string;
  field?: string;
  path?: string;
}

export class ApiError extends Error {
  readonly status: number;
  readonly field?: string;

  constructor(body: ApiErrorBody) {
    super(body.message);
    this.status = body.status;
    this.field = body.field;
  }
}

/** BMS-like envelope: data plus the message shown on the screen's ERRMSG line. */
export interface ScreenResponse<T> {
  data: T;
  message?: string;
  messageType?: 'INFO' | 'SUCCESS' | 'ERROR';
}

type Listener = () => void;
const unauthorizedListeners = new Set<Listener>();

export function onUnauthorized(listener: Listener): () => void {
  unauthorizedListeners.add(listener);
  return () => unauthorizedListeners.delete(listener);
}

const BASE = import.meta.env.VITE_API_BASE ?? '/api';

/** Central HTTP client: attaches the JWT, parses JSON and turns error bodies into ApiError. */
export async function api<T>(path: string, init: RequestInit & { json?: unknown } = {}): Promise<T> {
  const headers = new Headers(init.headers);
  headers.set('Accept', 'application/json');
  const token = getToken();
  if (token) headers.set('Authorization', `Bearer ${token}`);
  let body = init.body;
  if (init.json !== undefined) {
    headers.set('Content-Type', 'application/json');
    body = JSON.stringify(init.json);
  }
  let response: Response;
  try {
    response = await fetch(`${BASE}${path}`, { ...init, headers, body });
  } catch {
    throw new ApiError({ status: 0, error: 'Network', message: 'Unable to reach the CardDemo server ...' });
  }
  const text = await response.text();
  const payload = text ? safeJson(text) : undefined;
  if (!response.ok) {
    if (response.status === 401 && !path.startsWith('/auth/signon')) {
      clearSession();
      unauthorizedListeners.forEach((l) => l());
    }
    const err = (payload as ApiErrorBody | undefined) ?? {
      status: response.status,
      error: response.statusText,
      message: `Unexpected error (${response.status})`,
    };
    throw new ApiError({ ...err, status: err.status ?? response.status });
  }
  return payload as T;
}

function safeJson(text: string): unknown {
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

export const http = {
  get: <T>(path: string) => api<T>(path),
  post: <T>(path: string, json?: unknown) => api<T>(path, { method: 'POST', json: json ?? {} }),
  put: <T>(path: string, json: unknown) => api<T>(path, { method: 'PUT', json }),
  del: <T>(path: string) => api<T>(path, { method: 'DELETE' }),
};
