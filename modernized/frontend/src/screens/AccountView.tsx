import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { CardDemoApi } from '../api/endpoints';
import { Field, Out, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { acct11, money } from '../lib/format';
import { editAccountId } from '../lib/validation';
import { useXctl } from '../routes';

/** COACTVW / COACTVWC. */
export default function AccountView() {
  const [params, setParams] = useSearchParams();
  const [input, setInput] = useState(params.get('acct') ?? '');
  const acct = params.get('acct') ?? '';
  const { msg, error, clear } = useScreenMessage();
  const { back } = useXctl();

  const account = useQuery({
    queryKey: ['account', acct],
    queryFn: () => CardDemoApi.account(acct),
    enabled: !!acct,
  });

  const enter = () => {
    const err = editAccountId(input);
    if (err) return error(err, 'accountId');
    clear();
    setParams({ acct: input.trim() });
  };

  const a = account.data?.data;
  const c = a?.customer;
  const message = msg.text ?? (account.error as Error | null)?.message ?? (a ? null : 'Enter or update id of account to display');

  return (
    <Screen tranId="CAVW" program="COACTVWC" title="View Account" keys="  F3=Exit " message={message}
      messageType={msg.text || account.error ? 'error' : 'info'} onEnter={enter} onKey={{ F3: () => back() }}>
      <div className="center">
        <Field label="Account Number :" name="accountId" value={input} onChange={setInput} length={11} autoFocus error={msg.field === 'accountId' || !!account.error} />
      </div>
      {a && c && (
        <>
          <div className="grid">
            <Out label="Active Y/N: " value={a.activeStatus} />
            <Out label="Opened:" value={a.openDate} />
            <Out label="Credit Limit        :" value={money(a.creditLimit)} />
            <Out label="Expiry:" value={a.expirationDate} />
            <Out label="Cash credit Limit   :" value={money(a.cashCreditLimit)} />
            <Out label="Reissue:" value={a.reissueDate} />
            <Out label="Current Balance     :" value={money(a.currentBalance)} />
            <Out label="Current Cycle Credit:" value={money(a.currentCycleCredit)} />
            <Out label="Account Group:" value={a.groupId} />
            <Out label="Current Cycle Debit :" value={money(a.currentCycleDebit)} />
          </div>
          <div className="section center">Customer Details</div>
          <div className="grid">
            <Out label="Customer id  :" value={String(c.customerId).padStart(9, '0')} />
            <Out label="SSN:" value={c.ssnFormatted} />
            <Out label="Date of birth:" value={c.dateOfBirth} />
            <Out label="FICO Score:" value={c.ficoScore} />
            <Out label="First Name:" value={c.firstName} />
            <Out label="Middle Name:" value={c.middleName} />
            <Out label="Last Name:" value={c.lastName} />
            <Out label="Address:" value={c.addressLine1} />
            <Out label="        " value={c.addressLine2} />
            <Out label="City " value={c.city} />
            <Out label="State " value={c.state} />
            <Out label="Zip" value={c.zip} />
            <Out label="Country" value={c.country} />
            <Out label="Phone 1:" value={c.phone1Formatted} />
            <Out label="Phone 2:" value={c.phone2Formatted} />
            <Out label="Government Issued Id Ref    : " value={c.governmentId} />
            <Out label="EFT Account Id: " value={c.eftAccountId} />
            <Out label="Primary Card Holder Y/N:" value={c.primaryCardHolder} />
          </div>
          <div className="muted">Account {acct11(a.accountId)} - card {a.cardNumber}</div>
        </>
      )}
    </Screen>
  );
}
