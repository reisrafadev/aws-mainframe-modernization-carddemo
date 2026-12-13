import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useEffect, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { CardDemoApi } from '../api/endpoints';
import type { AccountDetails, AccountUpdateRequest, DateParts, PhoneParts } from '../api/types';
import { Field, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import {
  editAccountId,
  editAlphaRequired,
  editDateParts,
  editNumRequired,
  editSignedAmount,
  editYesNo,
  isAlphaSpaces,
  isBlank,
} from '../lib/validation';
import { useXctl } from '../routes';

const emptyDate: DateParts = { year: '', month: '', day: '' };
const emptyPhone: PhoneParts = { areaCode: '', prefix: '', lineNumber: '' };
const str = (v: unknown) => (v === undefined || v === null ? '' : String(v));

function toRequest(a: AccountDetails): AccountUpdateRequest {
  const c = a.customer;
  return {
    activeStatus: a.activeStatus ?? '',
    openDate: a.openDateParts ?? emptyDate,
    expirationDate: a.expirationDateParts ?? emptyDate,
    reissueDate: a.reissueDateParts ?? emptyDate,
    creditLimit: str(a.creditLimit),
    cashCreditLimit: str(a.cashCreditLimit),
    currentBalance: str(a.currentBalance),
    currentCycleCredit: str(a.currentCycleCredit),
    currentCycleDebit: str(a.currentCycleDebit),
    groupId: str(a.groupId),
    ssn: c.ssn ?? { part1: '', part2: '', part3: '' },
    dateOfBirth: c.dateOfBirthParts ?? emptyDate,
    ficoScore: str(c.ficoScore),
    firstName: str(c.firstName),
    middleName: str(c.middleName),
    lastName: str(c.lastName),
    addressLine1: str(c.addressLine1),
    addressLine2: str(c.addressLine2),
    city: str(c.city),
    state: str(c.state),
    // ACSZIPC is 5 characters on the COACTUP map.
    zip: str(c.zip).slice(0, 5),
    country: str(c.country),
    phone1: c.phone1 ?? emptyPhone,
    phone2: c.phone2 ?? emptyPhone,
    governmentId: str(c.governmentId),
    eftAccountId: str(c.eftAccountId),
    primaryCardHolder: str(c.primaryCardHolder),
    accountVersion: a.version,
    customerVersion: c.version,
  };
}

/** Client-side subset of COACTUPC 1200-EDIT-MAP-INPUTS (the server performs the complete set). */
function localEdits(r: AccountUpdateRequest): { field: string; message: string } | null {
  const checks: [string, string | null][] = [
    ['activeStatus', editYesNo('Account Status', r.activeStatus)],
    ['openDate', editDateParts('Open Date', r.openDate.year, r.openDate.month, r.openDate.day)],
    ['creditLimit', editSignedAmount('Credit Limit', r.creditLimit)],
    ['expirationDate', editDateParts('Expiry Date', r.expirationDate.year, r.expirationDate.month, r.expirationDate.day)],
    ['cashCreditLimit', editSignedAmount('Cash Credit Limit', r.cashCreditLimit)],
    ['reissueDate', editDateParts('Reissue Date', r.reissueDate.year, r.reissueDate.month, r.reissueDate.day)],
    ['currentBalance', editSignedAmount('Current Balance', r.currentBalance)],
    ['currentCycleCredit', editSignedAmount('Current Cycle Credit Limit', r.currentCycleCredit)],
    ['currentCycleDebit', editSignedAmount('Current Cycle Debit Limit', r.currentCycleDebit)],
    ['dateOfBirth', editDateParts('Date of Birth', r.dateOfBirth.year, r.dateOfBirth.month, r.dateOfBirth.day)],
    ['ficoScore', editNumRequired('FICO Score', r.ficoScore, 3)],
    ['firstName', editAlphaRequired('First Name', r.firstName)],
    ['middleName', !isBlank(r.middleName) && !isAlphaSpaces(r.middleName) ? 'Middle Name can have alphabets only.' : null],
    ['lastName', editAlphaRequired('Last Name', r.lastName)],
    ['addressLine1', isBlank(r.addressLine1) ? 'Address Line 1 must be supplied.' : null],
    ['state', editAlphaRequired('State', r.state)],
    ['zip', editNumRequired('Zip', r.zip, 5)],
    ['city', editAlphaRequired('City', r.city)],
    ['country', editAlphaRequired('Country', r.country)],
    ['eftAccountId', editNumRequired('EFT Account Id', r.eftAccountId, 10)],
    ['primaryCardHolder', editYesNo('Primary Card Holder', r.primaryCardHolder)],
  ];
  for (const [field, message] of checks) if (message) return { field, message };
  return null;
}

/** COACTUP / COACTUPC: fetch, edit, validate (ENTER), confirm with F5, cancel with F12. */
export default function AccountUpdate() {
  const [params, setParams] = useSearchParams();
  const acct = params.get('acct') ?? '';
  const [input, setInput] = useState(acct);
  const [form, setForm] = useState<AccountUpdateRequest | null>(null);
  const [validated, setValidated] = useState(false);
  const { msg, error, info, success, fromError } = useScreenMessage();
  const { back } = useXctl();
  const queryClient = useQueryClient();
  const justSaved = useRef(false);

  const account = useQuery({ queryKey: ['account', acct], queryFn: () => CardDemoApi.account(acct), enabled: !!acct });

  useEffect(() => {
    if (account.data?.data) {
      setForm(toRequest(account.data.data));
      setValidated(false);
      if (justSaved.current) justSaved.current = false;
      else info('Update account details presented above.');
    }
  }, [account.data, info]);

  useEffect(() => {
    if (account.error) fromError(account.error);
  }, [account.error, fromError]);

  const validate = useMutation({
    mutationFn: (r: AccountUpdateRequest) => CardDemoApi.validateAccount(acct, r),
    onSuccess: (r) => {
      setValidated(true);
      info(r.message ?? 'Changes validated.Press F5 to save');
    },
    onError: (e) => {
      setValidated(false);
      fromError(e);
    },
  });

  const save = useMutation({
    mutationFn: (r: AccountUpdateRequest) => CardDemoApi.updateAccount(acct, r),
    onSuccess: (r) => {
      justSaved.current = true;
      queryClient.setQueryData(['account', acct], r);
      setForm(toRequest(r.data));
      setValidated(false);
      success(r.message ?? 'Changes committed to database');
    },
    onError: fromError,
  });

  const set = <K extends keyof AccountUpdateRequest>(k: K, v: AccountUpdateRequest[K]) => {
    setValidated(false);
    setForm((f) => (f ? { ...f, [k]: v } : f));
  };
  const setPart = <K extends 'openDate' | 'expirationDate' | 'reissueDate' | 'dateOfBirth' | 'ssn' | 'phone1' | 'phone2'>(
    k: K,
    part: string,
    v: string,
  ) => set(k, { ...(form![k] as object), [part]: v } as unknown as AccountUpdateRequest[K]);

  const enter = () => {
    if (!form || input.trim() !== acct) {
      const err = editAccountId(input);
      if (err) return error(err, 'accountId');
      setForm(null);
      setParams({ acct: input.trim() });
      return;
    }
    const local = localEdits(form);
    if (local) return error(local.message, local.field);
    validate.mutate(form);
  };

  const f5 = () => {
    if (!form) return;
    if (!validated) return error('Press ENTER to validate the changes before saving');
    save.mutate(form);
  };

  const e = (field: string) => msg.field === field;
  const date = (label: string, k: 'openDate' | 'expirationDate' | 'reissueDate' | 'dateOfBirth') => (
    <span className="inline">
      <Field label={label} name={`${k}.year`} value={form![k].year} onChange={(v) => setPart(k, 'year', v)} length={4} error={e(k)} />
      <Field label="" name={`${k}.month`} value={form![k].month} onChange={(v) => setPart(k, 'month', v)} length={2} error={e(k)} />
      <Field label="" name={`${k}.day`} value={form![k].day} onChange={(v) => setPart(k, 'day', v)} length={2} error={e(k)} />
    </span>
  );
  const phone = (label: string, k: 'phone1' | 'phone2') => (
    <span className="inline">
      <Field label={label} name={`${k}.areaCode`} value={form![k].areaCode} onChange={(v) => setPart(k, 'areaCode', v)} length={3} error={e(k)} />
      <Field label="" name={`${k}.prefix`} value={form![k].prefix} onChange={(v) => setPart(k, 'prefix', v)} length={3} error={e(k)} />
      <Field label="" name={`${k}.lineNumber`} value={form![k].lineNumber} onChange={(v) => setPart(k, 'lineNumber', v)} length={4} error={e(k)} />
    </span>
  );

  return (
    <Screen
      tranId="CAUP"
      program="COACTUPC"
      title="Update Account"
      keys={validated ? 'ENTER=Process F3=Exit F5=Save F12=Cancel' : 'ENTER=Process F3=Exit'}
      message={msg.text ?? (form ? null : 'Enter or update id of account to update')}
      messageType={msg.type}
      onEnter={enter}
      onKey={{
        F3: () => back(),
        ...(validated ? { F5: f5 } : {}),
        F12: () => {
          if (account.data?.data) setForm(toRequest(account.data.data));
          setValidated(false);
          info('Changes cancelled');
        },
      }}
    >
      <div className="center">
        <Field label="Account Number :" name="accountId" value={input} onChange={(v) => { setInput(v); setValidated(false); }} length={11} autoFocus error={e('accountId')} />
      </div>
      {form && (
        <>
          <div className="grid">
            <Field label="Active Y/N: " name="activeStatus" value={form.activeStatus} onChange={(v) => set('activeStatus', v)} length={1} upper error={e('activeStatus')} />
            {date('Opened :', 'openDate')}
            <Field label="Credit Limit        :" name="creditLimit" value={form.creditLimit} onChange={(v) => set('creditLimit', v)} length={15} error={e('creditLimit')} />
            {date('Expiry :', 'expirationDate')}
            <Field label="Cash credit Limit   :" name="cashCreditLimit" value={form.cashCreditLimit} onChange={(v) => set('cashCreditLimit', v)} length={15} error={e('cashCreditLimit')} />
            {date('Reissue:', 'reissueDate')}
            <Field label="Current Balance     :" name="currentBalance" value={form.currentBalance} onChange={(v) => set('currentBalance', v)} length={15} error={e('currentBalance')} />
            <Field label="Current Cycle Credit:" name="currentCycleCredit" value={form.currentCycleCredit} onChange={(v) => set('currentCycleCredit', v)} length={15} error={e('currentCycleCredit')} />
            <Field label="Account Group:" name="groupId" value={form.groupId} onChange={(v) => set('groupId', v)} length={10} error={e('groupId')} />
            <Field label="Current Cycle Debit :" name="currentCycleDebit" value={form.currentCycleDebit} onChange={(v) => set('currentCycleDebit', v)} length={15} error={e('currentCycleDebit')} />
          </div>
          <div className="section center">Customer Details</div>
          <div className="grid">
            <span className="inline">
              <Field label="SSN:" name="ssn.part1" value={form.ssn.part1} onChange={(v) => setPart('ssn', 'part1', v)} length={3} error={e('ssn')} />
              <Field label="-" name="ssn.part2" value={form.ssn.part2} onChange={(v) => setPart('ssn', 'part2', v)} length={2} error={e('ssn')} />
              <Field label="-" name="ssn.part3" value={form.ssn.part3} onChange={(v) => setPart('ssn', 'part3', v)} length={4} error={e('ssn')} />
            </span>
            {date('Date of birth:', 'dateOfBirth')}
            <Field label="FICO Score:" name="ficoScore" value={form.ficoScore} onChange={(v) => set('ficoScore', v)} length={3} error={e('ficoScore')} />
            <Field label="First Name:" name="firstName" value={form.firstName} onChange={(v) => set('firstName', v)} length={25} error={e('firstName')} />
            <Field label="Middle Name:" name="middleName" value={form.middleName} onChange={(v) => set('middleName', v)} length={25} error={e('middleName')} />
            <Field label="Last Name:" name="lastName" value={form.lastName} onChange={(v) => set('lastName', v)} length={25} error={e('lastName')} />
            <Field label="Address:" name="addressLine1" value={form.addressLine1} onChange={(v) => set('addressLine1', v)} length={50} error={e('addressLine1')} />
            <Field label="        " name="addressLine2" value={form.addressLine2} onChange={(v) => set('addressLine2', v)} length={50} error={e('addressLine2')} />
            <Field label="City " name="city" value={form.city} onChange={(v) => set('city', v)} length={50} error={e('city')} />
            <Field label="State " name="state" value={form.state} onChange={(v) => set('state', v)} length={2} upper error={e('state')} />
            <Field label="Zip" name="zip" value={form.zip} onChange={(v) => set('zip', v)} length={5} error={e('zip')} />
            <Field label="Country" name="country" value={form.country} onChange={(v) => set('country', v)} length={3} upper error={e('country')} />
            {phone('Phone 1:', 'phone1')}
            {phone('Phone 2:', 'phone2')}
            <Field label="Government Issued Id Ref    : " name="governmentId" value={form.governmentId} onChange={(v) => set('governmentId', v)} length={20} error={e('governmentId')} />
            <Field label="EFT Account Id: " name="eftAccountId" value={form.eftAccountId} onChange={(v) => set('eftAccountId', v)} length={10} error={e('eftAccountId')} />
            <Field label="Primary Card Holder Y/N:" name="primaryCardHolder" value={form.primaryCardHolder} onChange={(v) => set('primaryCardHolder', v)} length={1} upper error={e('primaryCardHolder')} />
          </div>
        </>
      )}
    </Screen>
  );
}
