import { Link } from 'react-router-dom';
import { CardDemoApi } from '../api/endpoints';
import MenuScreen from './MenuScreen';

/** COADM01 / COADM01C. */
export default function AdminMenu() {
  return (
    <>
      <MenuScreen tranId="CA00" program="COADM01C" title="Admin Menu" load={CardDemoApi.adminMenu} select={CardDemoApi.selectAdmin} />
      <nav className="admin-extra">
        <Link to="/CBAT" state={{ from: '/CA00' }}>Batch jobs (CB* programs)</Link>
        {' | '}
        <Link to="/CM00" state={{ from: '/CA00' }}>Main Menu (CM00)</Link>
      </nav>
    </>
  );
}
