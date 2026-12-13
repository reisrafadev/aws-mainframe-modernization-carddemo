import { useMutation, useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { ApiError } from '../api/client';
import type { MenuOption } from '../api/types';
import { useAuth } from '../auth/AuthContext';
import { Field, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';

interface Props {
  tranId: string;
  program: string;
  title: string;
  load: () => Promise<MenuOption[]>;
  select: (option: string) => Promise<MenuOption>;
}

/** Shared COMEN01 / COADM01 behaviour: numbered options, option field, F3 back to sign-on. */
export default function MenuScreen({ tranId, program, title, load, select }: Props) {
  const navigate = useNavigate();
  const location = useLocation();
  const { signOut } = useAuth();
  const initial = (location.state as { message?: string } | null)?.message ?? null;
  const { msg, error, fromError } = useScreenMessage(initial);
  const [option, setOption] = useState('');
  const options = useQuery({ queryKey: ['menu', tranId], queryFn: load });

  const choose = useMutation({
    mutationFn: (o: string) => select(o),
    onSuccess: (o) => navigate(`/${o.transactionId}`, { state: { from: `/${tranId}` } }),
    onError: (e) => (e instanceof ApiError ? error(e.message, 'option') : fromError(e)),
  });

  const enter = () => {
    const o = option.trim();
    if (!/^\d{1,2}$/.test(o) || Number(o) === 0 || (options.data && Number(o) > options.data.length)) {
      return error('Please enter a valid option number...', 'option');
    }
    choose.mutate(o);
  };

  return (
    <Screen
      tranId={tranId}
      program={program}
      title={title}
      keys="ENTER=Continue  F3=Exit"
      message={msg.text ?? (options.error ? (options.error as Error).message : null)}
      messageType={msg.type}
      onEnter={enter}
      onKey={{
        F3: () => {
          signOut();
          navigate('/CC00', { state: { message: 'Thank you for using CCDA application... ' } });
        },
      }}
    >
      <div className="menu-options">
        {options.data?.map((o) => (
          <button
            type="button"
            key={o.number}
            className={o.installed ? '' : 'disabled'}
            onClick={() => choose.mutate(String(o.number))}
          >
            {String(o.number).padStart(2, ' ')}. {o.name}
          </button>
        ))}
      </div>
      <div className="center">
        <Field label="Please select an option :" name="option" value={option} onChange={setOption} length={2} autoFocus error={msg.field === 'option'} />
      </div>
    </Screen>
  );
}
