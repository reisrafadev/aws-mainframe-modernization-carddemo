import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { CardDemoApi } from '../api/endpoints';
import { Field, Out, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { money } from '../lib/format';
import { useXctl } from '../routes';

/** COBIL00 / COBIL00C: show balance, confirm Y/N, pay the full balance. */
export default function BillPayment() {
  const [input, setInput] = useState('');
  const [acct, setAcct] = useState('');
  const [confirm, setConfirm] = useState('');
  const { msg, error, success, fromError, clear } = useScreenMessage();
  const { back } = useXctl();
  const queryClient = useQueryClient();

  const balance = useQuery({ queryKey: ['balance', acct], queryFn: () => CardDemoApi.balance(acct), enabled: !!acct });
  useEffect(() => {
    if (balance.error) fromError(balance.error);
  }, [balance.error, fromError]);

  const pay = useMutation({
    mutationFn: () => CardDemoApi.pay(acct, confirm),
    onSuccess: (r) => {
      success(r.message ?? 'Payment successful.');
      setConfirm('');
      queryClient.invalidateQueries({ queryKey: ['balance', acct] });
      queryClient.invalidateQueries({ queryKey: ['account'] });
    },
    onError: fromError,
  });

  const enter = () => {
    const id = input.trim();
    if (!id) return error('Acct ID can NOT be empty...', 'accountId');
    if (id !== acct) {
      clear();
      setConfirm('');
      setAcct(id);
      return;
    }
    if (balance.data && Number(balance.data.currentBalance) <= 0) return error('You have nothing to pay...', 'accountId');
    const c = confirm.trim().toUpperCase();
    if (c === 'N') {
      setInput('');
      setAcct('');
      setConfirm('');
      return clear();
    }
    if (c !== '' && c !== 'Y') return error('Invalid value. Valid values are (Y/N)...', 'confirm');
    if (c === '') return error('Confirm to make a bill payment...', 'confirm');
    pay.mutate();
  };

  return (
    <Screen tranId="CB00" program="COBIL00C" title="Bill Payment" keys="ENTER=Continue  F3=Back  F4=Clear"
      message={msg.text} messageType={msg.type} onEnter={enter}
      onKey={{ F3: () => back(), F4: () => { setInput(''); setAcct(''); setConfirm(''); clear(); } }}>
      <Field label="Enter Acct ID:" name="accountId" value={input} onChange={setInput} length={11} autoFocus error={msg.field === 'accountId'} />
      <Out label="Your current balance is: " value={balance.data ? money(balance.data.currentBalance) : ''} />
      {balance.data && (
        <Field label="Do you want to pay your balance now. Please confirm: " name="confirm" value={confirm} onChange={setConfirm} length={1} hint="(Y/N)" upper error={msg.field === 'confirm'} />
      )}
    </Screen>
  );
}
