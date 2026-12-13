import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { CardDemoApi } from '../api/endpoints';
import { Field, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { useXctl } from '../routes';

/** COUSR00 / COUSR00C: 10 users per page, U=update, D=delete. */
export default function UserList() {
  const [startIn, setStartIn] = useState('');
  const [start, setStart] = useState('');
  const [page, setPage] = useState(1);
  const [sel, setSel] = useState<Record<string, string>>({});
  const { msg, error, info } = useScreenMessage();
  const { go, back } = useXctl();
  const list = useQuery({ queryKey: ['users', start, page], queryFn: () => CardDemoApi.users(start, page) });

  const enter = () => {
    const selected = Object.entries(sel).find(([, v]) => v.trim() !== '');
    if (selected) {
      const action = selected[1].toUpperCase();
      if (action === 'U') return go('CU02', { id: selected[0] });
      if (action === 'D') return go('CU03', { id: selected[0] });
      return error('Invalid selection. Valid values are U and D');
    }
    setStart(startIn.trim().toUpperCase());
    setPage(1);
    info(null);
  };
  const data = list.data;
  return (
    <Screen tranId="CU00" program="COUSR00C" title="List Users" keys="ENTER=Continue  F3=Back  F7=Backward  F8=Forward"
      message={msg.text ?? (list.error as Error | null)?.message ?? null} messageType={msg.text ? msg.type : 'error'} onEnter={enter}
      onKey={{
        F3: () => back('/CA00'),
        F7: () => (data?.hasPreviousPage ? setPage((p) => p - 1) : info('You are already at the top of the page...')),
        F8: () => (data?.hasNextPage ? setPage((p) => p + 1) : info('You are already at the bottom of the page...')),
      }}>
      <div className="inline" style={{ justifyContent: 'space-between' }}>
        <Field label="Search User ID:" name="userId" value={startIn} onChange={setStartIn} length={8} upper />
        <span>Page: {data?.page ?? page}</span>
      </div>
      <table className="list">
        <thead><tr><th>Sel</th><th>User ID</th><th>First Name</th><th>Last Name</th><th>Type</th></tr></thead>
        <tbody>
          {data?.users.map((u) => (
            <tr key={u.userId}>
              <td><input aria-label={`Select ${u.userId}`} maxLength={1} value={sel[u.userId] ?? ''}
                onChange={(e) => setSel({ [u.userId]: e.target.value.toUpperCase() })} /></td>
              <td>{u.userId}</td><td>{u.firstName}</td><td>{u.lastName}</td><td>{u.userType}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <div className="muted">Type 'U' to Update or 'D' to Delete a User from the list</div>
    </Screen>
  );
}
