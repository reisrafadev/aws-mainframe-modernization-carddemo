import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { CardDemoApi } from '../api/endpoints';
import { Field, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { editUser } from '../lib/validation';
import { useXctl } from '../routes';

const EMPTY = { firstName: '', lastName: '', password: '', userType: '' };

/** COUSR02 / COUSR02C: ENTER fetches, F5 saves, F3 saves and returns, F4 clears, F12 exits. */
export default function UserUpdate() {
  const [params] = useSearchParams();
  const [userId, setUserId] = useState(params.get('id') ?? '');
  const [loaded, setLoaded] = useState('');
  const [f, setF] = useState(EMPTY);
  const { msg, error, info, success, fromError, clear } = useScreenMessage();
  const { back, menu } = useXctl();
  const queryClient = useQueryClient();

  const fetchUser = useMutation({
    mutationFn: (id: string) => CardDemoApi.user(id),
    onSuccess: (u) => {
      setLoaded(u.userId);
      setF({ firstName: u.firstName, lastName: u.lastName, password: '', userType: u.userType });
      info('Press PF5 key to save your updates ...');
    },
    onError: (e) => { setLoaded(''); setF(EMPTY); fromError(e); },
  });
  const save = useMutation({
    mutationFn: () => CardDemoApi.updateUser(loaded, f),
    onSuccess: (r) => { queryClient.invalidateQueries({ queryKey: ['users'] }); success(r.message ?? 'User updated'); },
    onError: fromError,
  });

  useEffect(() => {
    const id = params.get('id');
    if (id) fetchUser.mutate(id);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const enter = () => {
    if (!userId.trim()) return error('User ID can NOT be empty...', 'userId');
    fetchUser.mutate(userId.trim().toUpperCase());
  };
  const f5 = (exit = false) => {
    if (!loaded) return error('User ID can NOT be empty...', 'userId');
    if (userId.trim().toUpperCase() !== loaded) return error('Press ENTER to fetch the user before saving ...', 'userId');
    const err = editUser(f);
    if (err) return error(err.message, err.field);
    save.mutate(undefined, exit ? { onSuccess: () => back('/CA00') } : undefined);
  };
  const f3 = () => (loaded ? f5(true) : back('/CA00'));
  const set = (k: keyof typeof EMPTY) => (v: string) => setF((p) => ({ ...p, [k]: v }));
  const e = (k: string) => msg.field === k;
  return (
    <Screen tranId="CU02" program="COUSR02C" title="Update User" keys="ENTER=Fetch  F3=Save&Exit  F4=Clear  F5=Save  F12=Cancel"
      message={msg.text} messageType={msg.type} onEnter={enter}
      onKey={{ F3: f3, F4: () => { setUserId(''); setLoaded(''); setF(EMPTY); clear(); }, F5: () => f5(), F12: () => menu() }}>
      <Field label="Enter User ID:" name="userId" value={userId} onChange={setUserId} length={8} autoFocus upper error={e('userId')} />
      <hr style={{ borderColor: '#333', width: '100%' }} />
      <span className="inline">
        <Field label="First Name:" name="firstName" value={f.firstName} onChange={set('firstName')} length={20} error={e('firstName')} />
        <Field label="Last Name:" name="lastName" value={f.lastName} onChange={set('lastName')} length={20} error={e('lastName')} />
      </span>
      <Field label="Password:" name="password" type="password" value={f.password} onChange={set('password')} length={8} hint="(8 Char)" error={e('password')} />
      <Field label="User Type: " name="userType" value={f.userType} onChange={set('userType')} length={1} hint="(A=Admin, U=User)" upper error={e('userType')} />
    </Screen>
  );
}
