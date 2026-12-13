import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { CardDemoApi } from '../api/endpoints';
import { Field, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { money } from '../lib/format';
import { isNumeric } from '../lib/validation';
import { useXctl } from '../routes';

/** COTRN00 / COTRN00C: 10 rows per page, start key, S=select, F7/F8 paging. */
export default function TransactionList() {
  const [startIn, setStartIn] = useState('');
  const [start, setStart] = useState('');
  const [page, setPage] = useState(1);
  const [sel, setSel] = useState<Record<string, string>>({});
  const { msg, error, info } = useScreenMessage();
  const { go, back } = useXctl();

  const list = useQuery({ queryKey: ['transactions', start, page], queryFn: () => CardDemoApi.transactions(start, page) });

  const enter = () => {
    const selected = Object.entries(sel).find(([, v]) => v.trim() !== '');
    if (selected) {
      if (selected[1].toUpperCase() !== 'S') return error('Invalid selection. Valid value is S');
      return go('CT01', { id: selected[0] });
    }
    if (startIn.trim() && !isNumeric(startIn)) return error('Tran ID must be Numeric ...', 'transactionId');
    setStart(startIn.trim());
    setPage(1);
    info(null);
  };
  const data = list.data;
  return (
    <Screen tranId="CT00" program="COTRN00C" title="List Transactions" keys="ENTER=Continue  F3=Back  F7=Backward  F8=Forward"
      message={msg.text ?? (list.error as Error | null)?.message ?? null} messageType={msg.text ? msg.type : 'error'} onEnter={enter}
      onKey={{
        F3: () => back(),
        F7: () => (data?.hasPreviousPage ? setPage((p) => p - 1) : info('You are already at the top of the page...')),
        F8: () => (data?.hasNextPage ? setPage((p) => p + 1) : info('You are already at the bottom of the page...')),
      }}>
      <div className="inline" style={{ justifyContent: 'space-between' }}>
        <Field label="Search Tran ID:" name="transactionId" value={startIn} onChange={setStartIn} length={16} error={msg.field === 'transactionId'} />
        <span>Page: {data?.page ?? page}</span>
      </div>
      <table className="list">
        <thead><tr><th>Sel</th><th>Transaction ID</th><th>Date</th><th>Description</th><th style={{ textAlign: 'right' }}>Amount</th></tr></thead>
        <tbody>
          {data?.transactions.map((t) => (
            <tr key={t.transactionId}>
              <td><input aria-label={`Select ${t.transactionId}`} maxLength={1} value={sel[t.transactionId] ?? ''}
                onChange={(e) => setSel({ [t.transactionId]: e.target.value.toUpperCase() })} /></td>
              <td>{t.transactionId}</td>
              <td>{t.date}</td>
              <td>{(t.description ?? '').slice(0, 26)}</td>
              <td style={{ textAlign: 'right' }}>{money(t.amount)}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <div className="muted">Type 'S' to View Transaction details from the list</div>
    </Screen>
  );
}
