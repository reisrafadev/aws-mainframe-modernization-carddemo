import { describe, expect, it, vi } from 'vitest';

vi.mock('./auth/AuthContext', () => ({ useAuth: () => ({ session: null }) }));

describe('transaction-code routes', async () => {
  const { TRANSACTIONS } = await import('./routes');

  it('maps every CICS transaction of the BMS maps to its program', () => {
    const map = Object.fromEntries(TRANSACTIONS.map((t) => [t.tranId, t.program]));
    expect(map).toMatchObject({
      CC00: 'COSGN00C', CM00: 'COMEN01C', CA00: 'COADM01C', CAVW: 'COACTVWC', CAUP: 'COACTUPC',
      CCLI: 'COCRDLIC', CCDL: 'COCRDSLC', CCUP: 'COCRDUPC', CT00: 'COTRN00C', CT01: 'COTRN01C',
      CT02: 'COTRN02C', CB00: 'COBIL00C', CR00: 'CORPT00C', CU00: 'COUSR00C', CU01: 'COUSR01C',
      CU02: 'COUSR02C', CU03: 'COUSR03C',
    });
  });

  it('marks the security programs as admin only and sign-on as public', () => {
    const admin = TRANSACTIONS.filter((t) => t.admin).map((t) => t.tranId);
    expect(admin).toEqual(expect.arrayContaining(['CA00', 'CU00', 'CU01', 'CU02', 'CU03']));
    expect(TRANSACTIONS.filter((t) => t.public).map((t) => t.tranId)).toEqual(['CC00']);
  });
});
