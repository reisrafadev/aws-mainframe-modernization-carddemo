import { useCallback, useState } from 'react';
import { ApiError } from '../api/client';

export interface ScreenMessage {
  text: string | null;
  type: 'error' | 'info' | 'success';
  field?: string;
}

/** ERRMSG line state; API errors are mapped centrally to the message and the field to highlight. */
export function useScreenMessage(initial: string | null = null) {
  const [msg, setMsg] = useState<ScreenMessage>({ text: initial, type: 'info' });
  const error = useCallback((text: string, field?: string) => setMsg({ text, type: 'error', field }), []);
  const info = useCallback((text: string | null) => setMsg({ text, type: 'info' }), []);
  const success = useCallback((text: string) => setMsg({ text, type: 'success' }), []);
  const fromError = useCallback((e: unknown) => {
    if (e instanceof ApiError) setMsg({ text: e.message, type: 'error', field: e.field });
    else setMsg({ text: 'Unexpected error ...', type: 'error' });
  }, []);
  return { msg, error, info, success, fromError, clear: () => info(null) };
}
