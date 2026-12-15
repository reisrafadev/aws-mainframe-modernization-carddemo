/**
 * Field edits mirroring the COBOL programs, so the screen rejects input before calling the API.
 * The backend repeats every edit; messages are the ones moved to WS-MESSAGE / WS-RETURN-MSG.
 */

export const isBlank = (v: string | undefined | null): boolean => !v || v.trim() === '';

export const isNumeric = (v: string): boolean => /^[0-9]+$/.test(v.trim());

export const isAlphaSpaces = (v: string): boolean => /^[A-Za-z ]*$/.test(v);

/** COACTVWC / COCRDLIC / COCRDSLC: 11 digit non-zero account. */
export function editAccountId(v: string, required = true): string | null {
  if (isBlank(v)) return required ? 'Account number not provided' : null;
  if (!/^\d{11}$/.test(v.trim()) || Number(v) === 0) return 'Account number must be a non zero 11 digit number';
  return null;
}

/** COCRDLIC / COCRDSLC: 16 digit card number. */
export function editCardNumber(v: string, required = true): string | null {
  if (isBlank(v)) return required ? 'Card number not provided' : null;
  if (!/^\d{16}$/.test(v.trim())) return 'Card number if supplied must be a 16 digit number';
  return null;
}

/** COTRN02C amount: sign, 8 integer digits, decimal point, 2 decimals. */
export function editTranAmount(v: string): string | null {
  if (isBlank(v)) return 'Amount can NOT be empty...';
  if (!/^[+-]\d{8}\.\d{2}$/.test(v.trim())) return 'Amount should be in format -99999999.99';
  return null;
}

/** CSUTLDTC-backed date check used by COTRN02C / CORPT00C. */
export function isValidDate(year: number, month: number, day: number): boolean {
  if (month < 1 || month > 12 || day < 1) return false;
  const d = new Date(Date.UTC(year, month - 1, day));
  return d.getUTCFullYear() === year && d.getUTCMonth() === month - 1 && d.getUTCDate() === day;
}

export function editIsoDate(label: string, v: string): string | null {
  if (isBlank(v)) return `${label} can NOT be empty...`;
  const m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(v.trim());
  if (!m) return `${label} should be in format YYYY-MM-DD`;
  if (!isValidDate(+m[1], +m[2], +m[3])) return `${label} - Not a valid date...`;
  return null;
}

/** COACTUPC 1240-EDIT-ALPHA-REQD / 1245-EDIT-NUM-REQD style messages. */
export function editAlphaRequired(label: string, v: string): string | null {
  if (isBlank(v)) return `${label} must be supplied.`;
  if (!isAlphaSpaces(v)) return `${label} can have alphabets only.`;
  return null;
}

export function editNumRequired(label: string, v: string, length: number): string | null {
  if (isBlank(v)) return `${label} must be supplied.`;
  if (!isNumeric(v)) return `${label} must be all numeric.`;
  if (v.trim().length !== length) return `${label} must be ${length} digits.`;
  if (Number(v) === 0) return `${label} must not be zero.`;
  return null;
}

export function editYesNo(label: string, v: string): string | null {
  if (isBlank(v)) return `${label} must be supplied.`;
  if (!/^[YN]$/i.test(v.trim())) return `${label} must be Y or N.`;
  return null;
}

/** COACTUPC 1250-EDIT-SIGNED-9V2 (FUNCTION TEST-NUMVAL-C). */
export function editSignedAmount(label: string, v: string): string | null {
  if (isBlank(v)) return `${label} must be supplied.`;
  if (!/^\s*[+-]?\$?\s*[\d,]*(\.\d{0,2})?\s*[+-]?\s*$/.test(v) || !/\d/.test(v)) {
    return `${label} is not valid`;
  }
  return null;
}

/** CSUTLDPY EDIT-DATE-CCYYMMDD. */
export function editDateParts(label: string, year: string, month: string, day: string): string | null {
  if (isBlank(year)) return `${label} : Year must be supplied.`;
  if (!isNumeric(year) || year.trim().length !== 4) return `${label} : Year must be 4 digit number.`;
  if (!['19', '20'].includes(year.trim().slice(0, 2))) return `${label} : Century is not valid.`;
  if (isBlank(month)) return `${label} : Month must be supplied.`;
  if (!isNumeric(month) || +month < 1 || +month > 12) return `${label} : Month must be a number between 1 and 12.`;
  if (isBlank(day)) return `${label} : Day must be supplied.`;
  if (!isNumeric(day) || +day < 1 || +day > 31) return `${label} : Day must be a number between 1 and 31.`;
  if (!isValidDate(+year, +month, +day)) return `${label} : Not a valid date.`;
  return null;
}

/** COCRDUPC 1230-EDIT-NAME / 1240-EDIT-CARDSTATUS / 1250-EDIT-EXPIRY-MON / 1260-EDIT-EXPIRY-YEAR. */
export function editCardUpdate(f: { embossedName: string; activeStatus: string; expiryMonth: string; expiryYear: string }): {
  field: string;
  message: string;
} | null {
  if (isBlank(f.embossedName)) return { field: 'embossedName', message: 'Card name not provided' };
  if (!isAlphaSpaces(f.embossedName)) return { field: 'embossedName', message: 'Card name can only contain alphabets and spaces' };
  if (!/^[YN]$/.test(f.activeStatus)) return { field: 'activeStatus', message: 'Card Active Status must be Y or N' };
  if (!isNumeric(f.expiryMonth) || +f.expiryMonth < 1 || +f.expiryMonth > 12) {
    return { field: 'expiryMonth', message: 'Card expiry month must be between 1 and 12' };
  }
  if (!isNumeric(f.expiryYear) || +f.expiryYear < 1950 || +f.expiryYear > 2099) {
    return { field: 'expiryYear', message: 'Invalid card expiry year' };
  }
  return null;
}

/** COUSR01C / COUSR02C mandatory field edits (in screen order). */
export function editUser(u: { firstName: string; lastName: string; userId?: string; password: string; userType: string }): {
  field: string;
  message: string;
} | null {
  if (isBlank(u.firstName)) return { field: 'firstName', message: 'First Name can NOT be empty...' };
  if (isBlank(u.lastName)) return { field: 'lastName', message: 'Last Name can NOT be empty...' };
  if (u.userId !== undefined && isBlank(u.userId)) return { field: 'userId', message: 'User ID can NOT be empty...' };
  if (isBlank(u.password)) return { field: 'password', message: 'Password can NOT be empty...' };
  if (isBlank(u.userType)) return { field: 'userType', message: 'User Type can NOT be empty...' };
  if (!/^[AU]$/i.test(u.userType.trim())) return { field: 'userType', message: 'User Type must be A (Admin) or U (User)...' };
  return null;
}
