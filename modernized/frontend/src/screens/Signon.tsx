import { useMutation } from '@tanstack/react-query';
import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { CardDemoApi } from '../api/endpoints';
import { useAuth } from '../auth/AuthContext';
import { Field, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';

const BANNER = [
  '+========================================+',
  '|%%%%%%%  NATIONAL RESERVE NOTE  %%%%%%%%|',
  '|%(1)  THE UNITED STATES OF KICSLAND (1)%|',
  '|%$$              ___       ********  $$%|',
  '|%$    {x}       (o o)                 $%|',
  '|%$     ******  (  V  )      O N E     $%|',
  '|%(1)          ---m-m---             (1)%|',
  '|%%~~~~~~~~~~~ ONE DOLLAR ~~~~~~~~~~~~~%%|',
  '+========================================+',
].join('\n');

/** COSGN00 / COSGN00C. */
export default function Signon() {
  const [userId, setUserId] = useState('');
  const [password, setPassword] = useState('');
  const { signIn, signOut } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const thankYou = (location.state as { message?: string } | null)?.message;
  const { msg, error, fromError, info } = useScreenMessage(thankYou ?? null);

  const signon = useMutation({
    mutationFn: () => CardDemoApi.signon(userId, password),
    onSuccess: (r) => {
      signIn(r);
      navigate(`/${r.nextTransaction}`);
    },
    onError: fromError,
  });

  const enter = () => {
    if (!userId.trim()) return error('Please enter User ID ...', 'userId');
    if (!password.trim()) return error('Please enter Password ...', 'password');
    signon.mutate();
  };

  return (
    <Screen
      tranId="CC00"
      program="COSGN00C"
      title="This is a Credit Card Demo Application for Mainframe Modernization"
      keys="ENTER=Sign-on  F3=Exit"
      message={msg.text}
      messageType={msg.type}
      onEnter={enter}
      onKey={{
        F3: () => {
          signOut();
          setUserId('');
          setPassword('');
          info('Thank you for using CCDA application... ');
        },
      }}
    >
      <pre className="banner">{BANNER}</pre>
      <p className="center">Type your User ID and Password, then press ENTER:</p>
      <div className="center" style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
        <Field label="User ID     :" name="userId" value={userId} onChange={setUserId} length={8} hint="(8 Char)" autoFocus error={msg.field === 'userId'} />
        <Field label="Password    :" name="password" type="password" value={password} onChange={setPassword} length={8} hint="(8 Char)" error={msg.field === 'password'} />
      </div>
    </Screen>
  );
}
