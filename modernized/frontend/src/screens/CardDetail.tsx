import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { CardDemoApi } from '../api/endpoints';
import { Field, Out, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { editAccountId, editCardNumber } from '../lib/validation';
import { useXctl } from '../routes';

/** COCRDSL / COCRDSLC. */
export default function CardDetail() {
  const [params, setParams] = useSearchParams();
  const acct = params.get('acct') ?? '';
  const card = params.get('card') ?? '';
  const [acctIn, setAcctIn] = useState(acct);
  const [cardIn, setCardIn] = useState(card);
  const { msg, error, clear } = useScreenMessage();
  const { back } = useXctl();

  const detail = useQuery({ queryKey: ['card', card, acct], queryFn: () => CardDemoApi.card(card, acct), enabled: !!card && !!acct });

  const enter = () => {
    const a = editAccountId(acctIn);
    if (a) return error(a, 'accountId');
    const c = editCardNumber(cardIn);
    if (c) return error(c, 'cardNumber');
    clear();
    setParams({ acct: acctIn.trim(), card: cardIn.trim() });
  };

  const d = detail.data?.data;
  const message = msg.text ?? (detail.error as Error | null)?.message ?? detail.data?.message ?? 'Please enter Account and Card Number';
  return (
    <Screen tranId="CCDL" program="COCRDSLC" title="View Credit Card Detail" keys="  ENTER=Search Cards  F3=Exit"
      message={message} messageType={msg.text || detail.error ? 'error' : 'info'} onEnter={enter} onKey={{ F3: () => back() }}>
      <Field label="Account Number    :" name="accountId" value={acctIn} onChange={setAcctIn} length={11} autoFocus error={msg.field === 'accountId'} />
      <Field label="Card Number       :" name="cardNumber" value={cardIn} onChange={setCardIn} length={16} error={msg.field === 'cardNumber'} />
      {d && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 4, marginTop: 12 }}>
          <Out label="Name on card      :" value={d.embossedName} />
          <Out label="Card Active Y/N   :" value={d.activeStatus} />
          <Out label="Expiry Date       :" value={`${d.expiryMonth}/${d.expiryYear}`} />
        </div>
      )}
    </Screen>
  );
}
