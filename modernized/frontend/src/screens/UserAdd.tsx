import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { CardDemoApi } from '../api/endpoints';
import { Field, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { editUser } from '../lib/validation';
import { useXctl } from '../routes';

const EMPTY = { firstName: '', lastName: '', userId: '', password: '', userType: '' };

/** COUSR01 / COUSR01C. */
export default function UserAdd() {
  const [f, setF] = useState(EMPTY);
  const { msg, error, success, fromError, clear } = useScreenMessage();
  const { back, menu } = useXctl();
  const queryClient = useQueryClient();
  const add = useMutation({
    mutationFn: () => CardDemoApi.addUser(f),
    onSuccess: (r) => { queryClient.invalidateQueries({ queryKey: ['users'] }); setF(EMPTY); success(r.message ?? 'User added'); },
    onError: fromError,
  });
  const enter = () => {
    const err = editUser(f);
    if (err) return error(err.message, err.field);
    add.mutate();
  };
  const set = (k: keyof typeof EMPTY) => (v: string) => setF((p) => ({ ...p, [k]: v }));
  const e = (k: string) => msg.field === k;
  return (
    <Screen tranId="CU01" program="COUSR01C" title="Add User" keys="ENTER=Add User  F3=Back  F4=Clear  F12=Exit"
      message={msg.text} messageType={msg.type} onEnter={enter}
      onKey={{ F3: () => back('/CA00'), F4: () => { setF(EMPTY); clear(); }, F12: () => menu() }}>
      <span className="inline">
        <Field label="First Name:" name="firstName" value={f.firstName} onChange={set('firstName')} length={20} autoFocus error={e('firstName')} />
        <Field label="Last Name:" name="lastName" value={f.lastName} onChange={set('lastName')} length={20} error={e('lastName')} />
      </span>
      <span className="inline">
        <Field label="User ID:" name="userId" value={f.userId} onChange={set('userId')} length={8} hint="(8 Char)" upper error={e('userId')} />
        <Field label="Password:" name="password" type="password" value={f.password} onChange={set('password')} length={8} hint="(8 Char)" error={e('password')} />
      </span>
      <Field label="User Type: " name="userType" value={f.userType} onChange={set('userType')} length={1} hint="(A=Admin, U=User)" upper error={e('userType')} />
    </Screen>
  );
}
