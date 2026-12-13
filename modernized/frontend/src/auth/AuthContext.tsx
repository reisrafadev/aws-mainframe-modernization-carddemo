import { createContext, ReactNode, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { onUnauthorized } from '../api/client';
import type { SignonResponse } from '../api/types';
import { clearSession, loadSession, saveSession, Session } from './session';

interface AuthState {
  session: Session | null;
  signIn: (r: SignonResponse) => void;
  signOut: () => void;
}

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(() => loadSession());

  const signIn = useCallback((r: SignonResponse) => {
    const s: Session = {
      token: r.token,
      userId: r.userId,
      userType: r.userType,
      firstName: r.firstName,
      lastName: r.lastName,
      expiresAt: Date.now() + r.expiresIn * 1000,
    };
    saveSession(s);
    setSession(s);
  }, []);

  const signOut = useCallback(() => {
    clearSession();
    setSession(null);
  }, []);

  useEffect(() => onUnauthorized(() => setSession(null)), []);

  const value = useMemo(() => ({ session, signIn, signOut }), [session, signIn, signOut]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthState {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth outside AuthProvider');
  return ctx;
}
