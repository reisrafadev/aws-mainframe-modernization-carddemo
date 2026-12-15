import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useEffect, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { CardDemoApi } from '../api/endpoints';
import type { CardDetails } from '../api/types';
import { Field, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { editAccountId, editCardNumber, editCardUpdate } from '../lib/validation';
import { useXctl } from '../routes';

interface Form { embossedName: string; activeStatus: string; expiryMonth: string; expiryYear: string }
const toForm = (d: CardDetails): Form => ({
  embossedName: d.embossedName ?? '',
  activeStatus: d.activeStatus ?? '',
  expiryMonth: d.expiryMonth ?? '',
  expiryYear: d.expiryYear ?? '',
});

/** COCRDUP / COCRDUPC: fetch, edit, ENTER validates, F5 saves, F12 cancels. */
export default function CardUpdate() {
  const [params, setParams] = useSearchParams();
  const acct = params.get('acct') ?? '';
  const card = params.get('card') ?? '';
  const [acctIn, setAcctIn] = useState(acct);
  const [cardIn, setCardIn] = useState(card);
  const [form, setForm] = useState<Form | null>(null);
  const [validated, setValidated] = useState(false);
  const { msg, error, info, success, fromError } = useScreenMessage();
  const { back } = useXctl();
  const queryClient = useQueryClient();
  const justSaved = useRef(false);

  const detail = useQuery({ queryKey: ['card', card, acct], queryFn: () => CardDemoApi.card(card, acct), enabled: !!card && !!acct });
  useEffect(() => {
    if (detail.data?.data) {
      setForm(toForm(detail.data.data));
      setValidated(false);
      if (justSaved.current) justSaved.current = false;
      else info('Details of selected card shown above');
    }
  }, [detail.data, info]);
  useEffect(() => {
    if (detail.error) fromError(detail.error);
  }, [detail.error, fromError]);

  const body = () => ({ accountId: acct, ...form, version: detail.data?.data.version });
  const validate = useMutation({
    mutationFn: () => CardDemoApi.validateCard(card, body()),
    onSuccess: (r) => { setValidated(true); info(r.message ?? 'Changes validated.Press F5 to save'); },
    onError: (e) => { setValidated(false); fromError(e); },
  });
  const save = useMutation({
    mutationFn: () => CardDemoApi.updateCard(card, body()),
    onSuccess: (r) => {
      justSaved.current = true;
      queryClient.setQueryData(['card', card, acct], r);
      setValidated(false);
      success(r.message ?? 'Changes committed to database');
    },
    onError: fromError,
  });

  const set = (k: keyof Form, v: string) => { setValidated(false); setForm((f) => (f ? { ...f, [k]: v } : f)); };

  const enter = () => {
    if (!form || acctIn.trim() !== acct || cardIn.trim() !== card) {
      const a = editAccountId(acctIn);
      if (a) return error(a, 'accountId');
      const c = editCardNumber(cardIn);
      if (c) return error(c, 'cardNumber');
      setForm(null);
      setParams({ acct: acctIn.trim(), card: cardIn.trim() });
      return;
    }
    const err = editCardUpdate(form);
    if (err) return error(err.message, err.field);
    validate.mutate();
  };

  const e = (f: string) => msg.field === f;
  return (
    <Screen tranId="CCUP" program="COCRDUPC" title="Update Credit Card Details"
      keys={validated ? 'ENTER=Process F3=Exit F5=Save F12=Cancel' : 'ENTER=Process F3=Exit'}
      message={msg.text ?? 'Please enter Account and Card Number'} messageType={msg.type} onEnter={enter}
      onKey={{
        F3: () => back(),
        ...(validated ? { F5: () => save.mutate() } : {}),
        F12: () => { if (detail.data?.data) setForm(toForm(detail.data.data)); setValidated(false); info('Changes cancelled'); },
      }}>
      <Field label="Account Number    :" name="accountId" value={acctIn} onChange={(v) => { setAcctIn(v); setValidated(false); }} length={11} autoFocus error={e('accountId')} />
      <Field label="Card Number       :" name="cardNumber" value={cardIn} onChange={(v) => { setCardIn(v); setValidated(false); }} length={16} error={e('cardNumber')} />
      {form && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 4, marginTop: 12 }}>
          <Field label="Name on card      :" name="embossedName" value={form.embossedName} onChange={(v) => set('embossedName', v)} length={50} error={e('embossedName')} />
          <Field label="Card Active Y/N   :" name="activeStatus" value={form.activeStatus} onChange={(v) => set('activeStatus', v)} length={1} upper error={e('activeStatus')} />
          <span className="inline">
            <Field label="Expiry Date       :" name="expiryMonth" value={form.expiryMonth} onChange={(v) => set('expiryMonth', v)} length={2} error={e('expiryMonth')} />
            <Field label="/" name="expiryYear" value={form.expiryYear} onChange={(v) => set('expiryYear', v)} length={4} error={e('expiryYear')} />
          </span>
        </div>
      )}
    </Screen>
  );
}
