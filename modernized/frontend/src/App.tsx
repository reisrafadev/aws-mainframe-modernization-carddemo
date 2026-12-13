import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth/AuthContext';
import { Guard, TRANSACTIONS } from './routes';

export default function App() {
  const { session } = useAuth();
  const home = !session ? '/CC00' : session.userType === 'A' ? '/CA00' : '/CM00';
  return (
    <div className="terminal">
      <Routes>
        {TRANSACTIONS.map((t) => (
          <Route key={t.tranId} path={`/${t.tranId}`} element={<Guard route={t} />} />
        ))}
        <Route path="/" element={<Navigate to={home} replace />} />
        <Route path="*" element={<Navigate to={home} replace />} />
      </Routes>
    </div>
  );
}
