import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { CardDemoApi } from '../api/endpoints';
import type { UserView } from '../api/types';
import { Field, Out, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { useXctl } from '../routes';

/** COUSR03 / COUSR03C: ENTER fetches, F5 deletes. */
export default function UserDelete() {
  const [params] = useSearchParams();
  const [userId, setUserId] = useState(params.get('id') ?? '');
  const [user, setUser] = useState<UserView | null>(null);
  const { msg, error, info, success, fromError, clear } = useScreenMessage();
  const { back, menu } = useXctl();
  const queryClient = useQueryClient();

  const fetchUser = useMutation({
    mutationFn: (id: string) => CardDemoApi.user(id),
    onSuccess: (u) => { setUser(u); info('Press PF5 key to delete this user ...'); },
    onError: (e) => { setUser(null); fromError(e); },
  });
  const del = useMutation({
    mutationFn: () => CardDemoApi.deleteUser(user!.userId),
    onSuccess: (r) => { queryClient.invalidateQueries({ queryKey: ['users'] }); setUser(null); setUserId(''); success(r.message ?? 'User deleted'); },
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
  return (
    <Screen tranId="CU03" program="COUSR03C" title="Delete User" keys="ENTER=Fetch  F3=Back  F4=Clear  F5=Delete"
      message={msg.text} messageType={msg.type} onEnter={enter}
      onKey={{
        F3: () => back('/CA00'),
        F4: () => { setUserId(''); setUser(null); clear(); },
        F5: () => {
          if (!user) return error('User ID can NOT be empty...', 'userId');
          if (userId.trim().toUpperCase() !== user.userId) return error('Press ENTER to fetch the user before deleting ...', 'userId');
          del.mutate();
        },
        F12: () => menu(),
      }}>
      <Field label="Enter User ID:" name="userId" value={userId} onChange={setUserId} length={8} autoFocus upper error={msg.field === 'userId'} />
      <hr style={{ borderColor: '#333', width: '100%' }} />
      <Out label="First Name:" value={user?.firstName} />
      <Out label="Last Name:" value={user?.lastName} />
      <Out label="User Type: " value={user?.userType} />
    </Screen>
  );
}
