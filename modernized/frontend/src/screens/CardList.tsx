import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { CardDemoApi } from '../api/endpoints';
import { Field, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { acct11 } from '../lib/format';
import { editAccountId, editCardNumber } from '../lib/validation';
import { useXctl } from '../routes';

/** COCRDLI / COCRDLIC: 7 rows per page, filters, S=view U=update, F7/F8 paging. */
export default function CardList() {
  const [acctIn, setAcctIn] = useState('');
  const [cardIn, setCardIn] = useState('');
  const [filter, setFilter] = useState({ acct: '', card: '' });
  const [page, setPage] = useState(1);
  const [sel, setSel] = useState<Record<string, string>>({});
  const { msg, error, info } = useScreenMessage();
  const { go, back } = useXctl();

  const list = useQuery({
    queryKey: ['cards', filter, page],
    queryFn: () => CardDemoApi.cards(filter.acct, filter.card, page),
  });

  const enter = () => {
    const a = editAccountId(acctIn, false);
    if (a) return error('ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER', 'accountId');
    const c = editCardNumber(cardIn, false);
    if (c) return error('CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER', 'cardNumber');
    const selected = Object.entries(sel).filter(([, v]) => v.trim() !== '');
    if (selected.length > 1) return error('PLEASE SELECT ONLY ONE RECORD TO VIEW OR UPDATE');
    if (selected.length === 1) {
      const [cardNumber, action] = selected[0];
      const row = list.data?.cards.find((r) => r.cardNumber === cardNumber);
      const params = { acct: acct11(row?.accountId), card: cardNumber };
      if (action.toUpperCase() === 'S') return go('CCDL', params);
      if (action.toUpperCase() === 'U') return go('CCUP', params);
      return error('INVALID ACTION CODE');
    }
    if (acctIn.trim() !== filter.acct || cardIn.trim() !== filter.card) {
      setPage(1);
      setFilter({ acct: acctIn.trim(), card: cardIn.trim() });
    }
    info(null);
  };

  const data = list.data;
  const message = msg.text ?? (list.error as Error | null)?.message ?? data?.message ?? null;

  return (
    <Screen tranId="CCLI" program="COCRDLIC" title="List Credit Cards" keys="  F3=Exit F7=Backward  F8=Forward"
      message={message} messageType={msg.text || list.error ? msg.type === 'info' && !list.error ? 'info' : 'error' : 'info'}
      onEnter={enter}
      onKey={{
        F3: () => back(),
        F7: () => (data?.hasPreviousPage ? setPage((p) => p - 1) : info('NO PREVIOUS PAGES TO DISPLAY')),
        F8: () => (data?.hasNextPage ? setPage((p) => p + 1) : info('NO MORE PAGES TO DISPLAY')),
      }}>
      <div className="inline" style={{ justifyContent: 'space-between' }}>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
          <Field label="Account Number    :" name="accountId" value={acctIn} onChange={setAcctIn} length={11} error={msg.field === 'accountId'} />
          <Field label="Credit Card Number:" name="cardNumber" value={cardIn} onChange={setCardIn} length={16} error={msg.field === 'cardNumber'} />
        </div>
        <span>Page {data?.page ?? page}</span>
      </div>
      <table className="list">
        <thead>
          <tr><th>Select</th><th>Account Number</th><th>Card Number</th><th>Active</th></tr>
        </thead>
        <tbody>
          {data?.cards.map((r) => (
            <tr key={r.cardNumber}>
              <td>
                <input aria-label={`Select ${r.cardNumber}`} maxLength={1} value={sel[r.cardNumber] ?? ''}
                  onChange={(e) => setSel({ ...sel, [r.cardNumber]: e.target.value.toUpperCase() })} />
              </td>
              <td>{acct11(r.accountId)}</td>
              <td>{r.cardNumber}</td>
              <td>{r.activeStatus}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <div className="muted">Type S to view or U to update a card, then press ENTER.</div>
    </Screen>
  );
}
