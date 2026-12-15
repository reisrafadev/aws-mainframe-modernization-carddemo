import { ComponentType } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from './auth/AuthContext';
import AccountUpdate from './screens/AccountUpdate';
import AccountView from './screens/AccountView';
import AdminMenu from './screens/AdminMenu';
import BatchJobs from './screens/BatchJobs';
import BillPayment from './screens/BillPayment';
import CardDetail from './screens/CardDetail';
import CardList from './screens/CardList';
import CardUpdate from './screens/CardUpdate';
import MainMenu from './screens/MainMenu';
import Reports from './screens/Reports';
import Signon from './screens/Signon';
import TransactionAdd from './screens/TransactionAdd';
import TransactionList from './screens/TransactionList';
import TransactionView from './screens/TransactionView';
import UserAdd from './screens/UserAdd';
import UserDelete from './screens/UserDelete';
import UserList from './screens/UserList';
import UserUpdate from './screens/UserUpdate';

export interface TransactionRoute {
  tranId: string;
  program: string;
  map: string;
  title: string;
  component: ComponentType;
  admin?: boolean;
  public?: boolean;
}

/** CICS transaction id -> program -> BMS map, used as the route table (path = /<TRANID>). */
export const TRANSACTIONS: TransactionRoute[] = [
  { tranId: 'CC00', program: 'COSGN00C', map: 'COSGN00', title: 'Signon', component: Signon, public: true },
  { tranId: 'CM00', program: 'COMEN01C', map: 'COMEN01', title: 'Main Menu', component: MainMenu },
  { tranId: 'CA00', program: 'COADM01C', map: 'COADM01', title: 'Admin Menu', component: AdminMenu, admin: true },
  { tranId: 'CAVW', program: 'COACTVWC', map: 'COACTVW', title: 'View Account', component: AccountView },
  { tranId: 'CAUP', program: 'COACTUPC', map: 'COACTUP', title: 'Update Account', component: AccountUpdate },
  { tranId: 'CCLI', program: 'COCRDLIC', map: 'COCRDLI', title: 'List Credit Cards', component: CardList },
  { tranId: 'CCDL', program: 'COCRDSLC', map: 'COCRDSL', title: 'View Credit Card Detail', component: CardDetail },
  { tranId: 'CCUP', program: 'COCRDUPC', map: 'COCRDUP', title: 'Update Credit Card Details', component: CardUpdate },
  { tranId: 'CT00', program: 'COTRN00C', map: 'COTRN00', title: 'List Transactions', component: TransactionList },
  { tranId: 'CT01', program: 'COTRN01C', map: 'COTRN01', title: 'View Transaction', component: TransactionView },
  { tranId: 'CT02', program: 'COTRN02C', map: 'COTRN02', title: 'Add Transaction', component: TransactionAdd },
  { tranId: 'CB00', program: 'COBIL00C', map: 'COBIL00', title: 'Bill Payment', component: BillPayment },
  { tranId: 'CR00', program: 'CORPT00C', map: 'CORPT00', title: 'Transaction Reports', component: Reports },
  { tranId: 'CU00', program: 'COUSR00C', map: 'COUSR00', title: 'List Users', component: UserList, admin: true },
  { tranId: 'CU01', program: 'COUSR01C', map: 'COUSR01', title: 'Add User', component: UserAdd, admin: true },
  { tranId: 'CU02', program: 'COUSR02C', map: 'COUSR02', title: 'Update User', component: UserUpdate, admin: true },
  { tranId: 'CU03', program: 'COUSR03C', map: 'COUSR03', title: 'Delete User', component: UserDelete, admin: true },
  { tranId: 'CBAT', program: 'CB*', map: '-', title: 'Batch Jobs', component: BatchJobs, admin: true },
];

/** Route guard reproducing the COMMAREA checks: no session -> sign-on; admin-only programs for type 'A'. */
export function Guard({ route }: { route: TransactionRoute }) {
  const { session } = useAuth();
  const location = useLocation();
  const Component = route.component;
  if (route.public) return <Component />;
  if (!session) return <Navigate to="/CC00" replace state={{ from: location.pathname }} />;
  if (route.admin && session.userType !== 'A') {
    return <Navigate to="/CM00" replace state={{ message: 'No access - Admin Only option... ' }} />;
  }
  return <Component />;
}

/** XCTL helpers: go to a transaction passing COMMAREA-like state, and PF3 back to the caller/menu. */
export function useXctl() {
  const navigate = useNavigate();
  const location = useLocation();
  const { session } = useAuth();
  const menu = session?.userType === 'A' ? '/CA00' : '/CM00';
  const state = (location.state ?? {}) as { from?: string };
  return {
    go: (tranId: string, params?: Record<string, string>, extra?: Record<string, unknown>) => {
      const qs = params ? `?${new URLSearchParams(params).toString()}` : '';
      navigate(`/${tranId}${qs}`, { state: { from: location.pathname + location.search, ...extra } });
    },
    back: (fallback?: string) => navigate(state.from ?? fallback ?? menu, { state: {} }),
    menu: () => navigate(menu),
  };
}
