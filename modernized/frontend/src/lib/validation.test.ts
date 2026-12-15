import { describe, expect, it } from 'vitest';
import {
  editAccountId,
  editCardNumber,
  editCardUpdate,
  editDateParts,
  editIsoDate,
  editTranAmount,
  editUser,
} from './validation';

describe('COBOL field edits', () => {
  it('validates account and card numbers', () => {
    expect(editAccountId('00000000001')).toBeNull();
    expect(editAccountId('00000000000')).toBe('Account number must be a non zero 11 digit number');
    expect(editAccountId('')).toBe('Account number not provided');
    expect(editCardNumber('123')).toBe('Card number if supplied must be a 16 digit number');
    expect(editCardNumber('', false)).toBeNull();
  });

  it('validates COTRN02C amount and dates', () => {
    expect(editTranAmount('+00000012.34')).toBeNull();
    expect(editTranAmount('12.34')).toBe('Amount should be in format -99999999.99');
    expect(editIsoDate('Orig Date', '2024-02-30')).toBe('Orig Date - Not a valid date...');
    expect(editIsoDate('Orig Date', '2024-02-29')).toBeNull();
  });

  it('validates CSUTLDPY date parts', () => {
    expect(editDateParts('Open Date', '1899', '01', '01')).toBe('Open Date : Century is not valid.');
    expect(editDateParts('Open Date', '2023', '13', '01')).toBe('Open Date : Month must be a number between 1 and 12.');
    expect(editDateParts('Open Date', '2023', '02', '29')).toBe('Open Date : Not a valid date.');
  });

  it('validates card and user screens', () => {
    expect(editCardUpdate({ embossedName: 'Ann 2', activeStatus: 'Y', expiryMonth: '01', expiryYear: '2030' })?.message).toBe(
      'Card name can only contain alphabets and spaces',
    );
    expect(editUser({ firstName: '', lastName: 'X', userId: 'A', password: 'P', userType: 'U' })?.message).toBe(
      'First Name can NOT be empty...',
    );
  });
});
