import { Outlet } from 'react-router-dom';
import SiteHeader from './SiteHeader';
import SiteFooter from './SiteFooter';
import BottomNav from './BottomNav';
import { useNotificationScheduler } from '../hooks/useNotificationScheduler';
import './AppLayout.css';

export default function AppLayout() {
  useNotificationScheduler();

  return (
    <div className="site-shell">
      <SiteHeader />
      <main className="site-main">
        <Outlet />
      </main>
      <SiteFooter />
      <BottomNav />
    </div>
  );
}
