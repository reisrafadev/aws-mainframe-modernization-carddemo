/** JWT session kept in sessionStorage (per browser tab, like a CICS terminal session). */
export interface Session {
  token: string;
  userId: string;
  userType: 'A' | 'U';
  firstName: string;
  lastName: string;
  expiresAt: number;
}

const KEY = 'carddemo.session';

export function loadSession(): Session | null {
  const raw = sessionStorage.getItem(KEY);
  if (!raw) return null;
  try {
    const s = JSON.parse(raw) as Session;
    if (s.expiresAt && s.expiresAt < Date.now()) {
      sessionStorage.removeItem(KEY);
      return null;
    }
    return s;
  } catch {
    return null;
  }
}

export function saveSession(session: Session): void {
  sessionStorage.setItem(KEY, JSON.stringify(session));
}

export function clearSession(): void {
  sessionStorage.removeItem(KEY);
}

export function getToken(): string | null {
  return loadSession()?.token ?? null;
}
