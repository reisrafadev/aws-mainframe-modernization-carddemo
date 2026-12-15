export const pad2 = (n: number) => String(n).padStart(2, '0');

export function legacyDate(d = new Date()): string {
  return `${pad2(d.getMonth() + 1)}/${pad2(d.getDate())}/${String(d.getFullYear()).slice(2)}`;
}

export function legacyTime(d = new Date()): string {
  return `${pad2(d.getHours())}:${pad2(d.getMinutes())}:${pad2(d.getSeconds())}`;
}

export const acct11 = (v: number | string | undefined | null) =>
  v === undefined || v === null || v === '' ? '' : String(v).padStart(11, '0');

/** PIC +ZZZ,ZZZ,ZZZ.99 style edited amount. */
export function money(v: number | string | undefined | null): string {
  if (v === undefined || v === null || v === '') return '';
  const n = Number(v);
  const sign = n < 0 ? '-' : '+';
  return sign + Math.abs(n).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}
