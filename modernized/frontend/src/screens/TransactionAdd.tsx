import { useMutation } from '@tanstack/react-query';
import { useState } from 'react';
import { CardDemoApi } from '../api/endpoints';
import type { TransactionAddRequest } from '../api/types';
import { Field, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { editIsoDate, editTranAmount, isBlank, isNumeric } from '../lib/validation';
import { useXctl } from '../routes';

const EMPTY: TransactionAddRequest = {
  accountId: '', cardNumber: '', typeCode: '', categoryCode: '', source: '', description: '', amount: '',
  origDate: '', procDate: '', merchantId: '', merchantName: '', merchantCity: '', merchantZip: '', confirm: '',
};

/** COTRN02C VALIDATE-INPUT-KEY-FIELDS + VALIDATE-INPUT-DATA-FIELDS, in program order. */
function edits(f: TransactionAddRequest): { field: string; message: string } | null {
  if (!isBlank(f.accountId)) {
    if (!isNumeric(f.accountId)) return { field: 'accountId', message: 'Account ID must be Numeric...' };
  } else if (!isBlank(f.cardNumber)) {
    if (!isNumeric(f.cardNumber)) return { field: 'cardNumber', message: 'Card Number must be Numeric...' };
  } else {
    return { field: 'accountId', message: 'Account or Card Number must be entered...' };
  }
  const required: [keyof TransactionAddRequest, string][] = [
    ['typeCode', 'Type CD can NOT be empty...'],
    ['categoryCode', 'Category CD can NOT be empty...'],
    ['source', 'Source can NOT be empty...'],
    ['description', 'Description can NOT be empty...'],
    ['amount', 'Amount can NOT be empty...'],
    ['origDate', 'Orig Date can NOT be empty...'],
    ['procDate', 'Proc Date can NOT be empty...'],
    ['merchantId', 'Merchant ID can NOT be empty...'],
    ['merchantName', 'Merchant Name can NOT be empty...'],
    ['merchantCity', 'Merchant City can NOT be empty...'],
    ['merchantZip', 'Merchant Zip can NOT be empty...'],
  ];
  for (const [k, m] of required) if (isBlank(f[k])) return { field: k, message: m };
  if (!isNumeric(f.typeCode)) return { field: 'typeCode', message: 'Type CD must be Numeric...' };
  if (!isNumeric(f.categoryCode)) return { field: 'categoryCode', message: 'Category CD must be Numeric...' };
  const amt = editTranAmount(f.amount);
  if (amt) return { field: 'amount', message: amt };
  const od = editIsoDate('Orig Date', f.origDate);
  if (od) return { field: 'origDate', message: od };
  const pd = editIsoDate('Proc Date', f.procDate);
  if (pd) return { field: 'procDate', message: pd };
  if (!isNumeric(f.merchantId)) return { field: 'merchantId', message: 'Merchant ID must be Numeric...' };
  return null;
}

/** COTRN02 / COTRN02C. */
export default function TransactionAdd() {
  const [f, setF] = useState<TransactionAddRequest>(EMPTY);
  const { msg, error, success, fromError, clear } = useScreenMessage();
  const { back } = useXctl();
  const set = (k: keyof TransactionAddRequest) => (v: string) => setF((p) => ({ ...p, [k]: v }));

  const add = useMutation({
    mutationFn: () => CardDemoApi.addTransaction(f),
    onSuccess: (r) => { setF(EMPTY); success(r.message ?? 'Transaction added'); },
    onError: fromError,
  });

  const enter = () => {
    const err = edits(f);
    if (err) return error(err.message, err.field);
    const c = f.confirm.trim().toUpperCase();
    if (c === '' || c === 'N') return error('Confirm to add this transaction...', 'confirm');
    if (c !== 'Y') return error('Invalid value. Valid values are (Y/N)...', 'confirm');
    add.mutate();
  };

  const e = (k: string) => msg.field === k;
  return (
    <Screen tranId="CT02" program="COTRN02C" title="Add Transaction" keys="ENTER=Continue  F3=Back  F4=Clear  F5=Copy Last Tran."
      message={msg.text} messageType={msg.type} onEnter={enter}
      onKey={{ F3: () => back(), F4: () => { setF(EMPTY); clear(); } }}>
      <span className="inline">
        <Field label="Enter Acct #:" name="accountId" value={f.accountId} onChange={set('accountId')} length={11} autoFocus error={e('accountId')} />
        <span>(or)</span>
        <Field label="Card #:" name="cardNumber" value={f.cardNumber} onChange={set('cardNumber')} length={16} error={e('cardNumber')} />
      </span>
      <hr style={{ borderColor: '#333', width: '100%' }} />
      <div className="grid">
        <Field label="Type CD:" name="typeCode" value={f.typeCode} onChange={set('typeCode')} length={2} error={e('typeCode')} />
        <Field label="Category CD:" name="categoryCode" value={f.categoryCode} onChange={set('categoryCode')} length={4} error={e('categoryCode')} />
        <Field label="Source:" name="source" value={f.source} onChange={set('source')} length={10} error={e('source')} />
        <Field label="Description:" name="description" value={f.description} onChange={set('description')} length={60} error={e('description')} />
        <Field label="Amount:" name="amount" value={f.amount} onChange={set('amount')} length={12} hint="(-99999999.99)" error={e('amount')} />
        <Field label="Orig Date:" name="origDate" value={f.origDate} onChange={set('origDate')} length={10} hint="(YYYY-MM-DD)" error={e('origDate')} />
        <Field label="Proc Date:" name="procDate" value={f.procDate} onChange={set('procDate')} length={10} hint="(YYYY-MM-DD)" error={e('procDate')} />
        <Field label="Merchant ID:" name="merchantId" value={f.merchantId} onChange={set('merchantId')} length={9} error={e('merchantId')} />
        <Field label="Merchant Name:" name="merchantName" value={f.merchantName} onChange={set('merchantName')} length={30} error={e('merchantName')} />
        <Field label="Merchant City:" name="merchantCity" value={f.merchantCity} onChange={set('merchantCity')} length={25} error={e('merchantCity')} />
        <Field label="Merchant Zip:" name="merchantZip" value={f.merchantZip} onChange={set('merchantZip')} length={10} error={e('merchantZip')} />
      </div>
      <Field label="You are about to add this transaction. Please confirm :" name="confirm" value={f.confirm} onChange={set('confirm')} length={1} hint="(Y/N)" upper error={e('confirm')} />
    </Screen>
  );
}
