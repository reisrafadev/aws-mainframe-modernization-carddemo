import { FormEvent, ReactNode, useEffect, useState } from 'react';
import { legacyDate, legacyTime } from '../lib/format';

export const TITLE01 = 'AWS Mainframe Modernization';
export const TITLE02 = 'CardDemo';

export type FKey = 'F3' | 'F4' | 'F5' | 'F7' | 'F8' | 'F12';

export interface ScreenProps {
  tranId: string;
  program: string;
  title: string;
  /** Text of the bottom function-key line, as in the BMS map. */
  keys: string;
  message?: string | null;
  messageType?: 'error' | 'info' | 'success';
  onEnter?: () => void;
  onKey?: Partial<Record<FKey, () => void>>;
  children: ReactNode;
}

/**
 * 3270-style screen frame shared by all maps: header lines (Tran/Prog/Date/Time + titles), body,
 * ERRMSG line and PF key line. ENTER submits; F3/F4/F5/F7/F8/F12 are bound as on the terminal.
 */
export function Screen({ tranId, program, title, keys, message, messageType = 'error', onEnter, onKey, children }: ScreenProps) {
  const [now, setNow] = useState(new Date());
  useEffect(() => {
    const t = setInterval(() => setNow(new Date()), 1000);
    return () => clearInterval(t);
  }, []);

  useEffect(() => {
    const handler = (e: KeyboardEvent) => {
      const key = e.key as FKey;
      const action = onKey?.[key];
      if (action) {
        e.preventDefault();
        action();
      }
    };
    window.addEventListener('keydown', handler);
    return () => window.removeEventListener('keydown', handler);
  }, [onKey]);

  const submit = (e: FormEvent) => {
    e.preventDefault();
    onEnter?.();
  };

  return (
    <form className="screen" onSubmit={submit} aria-label={title}>
      <header className="screen-header">
        <div className="row">
          <span>Tran: <b data-testid="tran-id">{tranId}</b></span>
          <span className="title">{TITLE01}</span>
          <span>Date: {legacyDate(now)}</span>
        </div>
        <div className="row">
          <span>Prog: <b data-testid="program">{program}</b></span>
          <span className="title">{TITLE02}</span>
          <span>Time: {legacyTime(now)}</span>
        </div>
      </header>
      <h1 className="screen-title">{title}</h1>
      <main className="screen-body">{children}</main>
      <div className={`errmsg ${messageType}`} role={messageType === 'error' ? 'alert' : 'status'} data-testid="errmsg">
        {message ?? '\u00a0'}
      </div>
      <footer className="pfkeys">
        <span>{keys}</span>
        <span className="pfbuttons">
          {onEnter && <button type="submit">ENTER</button>}
          {onKey &&
            (Object.keys(onKey) as FKey[]).map((k) => (
              <button key={k} type="button" onClick={() => onKey[k]?.()}>
                {k}
              </button>
            ))}
        </span>
      </footer>
      <button type="submit" hidden aria-hidden tabIndex={-1} />
    </form>
  );
}

export interface FieldProps {
  label: string;
  name: string;
  value: string | number | undefined | null;
  onChange?: (v: string) => void;
  length?: number;
  readOnly?: boolean;
  type?: string;
  hint?: string;
  error?: boolean;
  autoFocus?: boolean;
  upper?: boolean;
}

/** Labelled input sized like a BMS field (LENGTH=n). Protected fields render as read-only. */
export function Field({ label, name, value, onChange, length, readOnly, type = 'text', hint, error, autoFocus, upper }: FieldProps) {
  return (
    <label className={`field ${error ? 'field-error' : ''}`}>
      <span className="label">{label}</span>
      <input
        name={name}
        aria-label={label.replace(/[:.]+$/, '').trim()}
        value={value ?? ''}
        type={type}
        maxLength={length}
        size={length ? Math.max(length, 1) : undefined}
        readOnly={readOnly || !onChange}
        className={readOnly || !onChange ? 'protected' : 'unprotected'}
        autoFocus={autoFocus}
        onChange={(e) => onChange?.(upper ? e.target.value.toUpperCase() : e.target.value)}
      />
      {hint && <span className="hint">{hint}</span>}
    </label>
  );
}

export function Out({ label, value }: { label: string; value: ReactNode }) {
  return (
    <div className="field">
      <span className="label">{label}</span>
      <span className="value">{value === undefined || value === null || value === '' ? '\u00a0' : value}</span>
    </div>
  );
}
