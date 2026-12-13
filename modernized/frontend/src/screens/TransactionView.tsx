import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { CardDemoApi } from '../api/endpoints';
import { Field, Out, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { useXctl } from '../routes';

/** COTRN01 / COTRN01C. */
export default function TransactionView() {
  const [params, setParams] = useSearchParams();
  const id = params.get('id') ?? '';
  const [input, setInput] = useState(id);
  const { msg, error, clear } = useScreenMessage();
  const { back, go } = useXctl();
  const tran = useQuery({ queryKey: ['transaction', id], queryFn: () => CardDemoApi.transaction(id), enabled: !!id });

  const enter = () => {
    if (!input.trim()) return error('Tran ID can NOT be empty...', 'transactionId');
    clear();
    setParams({ id: input.trim() });
  };
  const t = tran.data;
  return (
    <Screen tranId="CT01" program="COTRN01C" title="View Transaction" keys="ENTER=Fetch  F3=Back  F4=Clear  F5=Browse Tran."
      message={msg.text ?? (tran.error as Error | null)?.message ?? null} messageType="error" onEnter={enter}
      onKey={{ F3: () => back(), F4: () => { setInput(''); setParams({}); clear(); }, F5: () => go('CT00') }}>
      <Field label="Enter Tran ID:" name="transactionId" value={input} onChange={setInput} length={16} autoFocus error={msg.field === 'transactionId' || !!tran.error} />
      {t && (
        <div className="grid" style={{ marginTop: 10 }}>
          <Out label="Transaction ID:" value={t.transactionId} />
          <Out label="Card Number:" value={t.cardNumber} />
          <Out label="Type CD:" value={t.typeCode} />
          <Out label="Category CD:" value={t.categoryCode} />
          <Out label="Source:" value={t.source} />
          <Out label="Description:" value={t.description} />
          <Out label="Amount:" value={t.amountFormatted} />
          <Out label="Orig Date:" value={t.origDate?.slice(0, 10)} />
          <Out label="Proc Date:" value={t.procDate?.slice(0, 10)} />
          <Out label="Merchant ID:" value={t.merchantId} />
          <Out label="Merchant Name:" value={t.merchantName} />
          <Out label="Merchant City:" value={t.merchantCity} />
          <Out label="Merchant Zip:" value={t.merchantZip} />
        </div>
      )}
    </Screen>
  );
}
