import { Outlet, NavLink } from 'react-router-dom';
import { LayoutDashboard, BookOpen, Apple, Settings, LogOut, TrendingUp } from 'lucide-react';
import { usePreferences } from '../context/PreferencesContext';

const Layout = () => {
  const { siteTitle, t } = usePreferences();

  return (
    <div className="app-container">
      <aside className="sidebar glass">
        <div className="sidebar-logo">
          <div style={{ background: 'rgba(148, 163, 184, 0.2)', border: '1px solid rgba(148, 163, 184, 0.25)', padding: '8px', borderRadius: '8px', color: 'var(--text-light)', display: 'flex' }}>
            <Apple size={24} />
          </div>
          {siteTitle}
        </div>
        
        <nav className="nav-links">
          <NavLink to="/" className={({isActive}) => `nav-item ${isActive ? 'active' : ''}`} end>
            <LayoutDashboard size={20} />
            {t('nav_dashboard')}
          </NavLink>
          <NavLink to="/recipes" className={({isActive}) => `nav-item ${isActive ? 'active' : ''}`}>
            <BookOpen size={20} />
            {t('nav_recipes')}
          </NavLink>
          <NavLink to="/search-ranks" className={({isActive}) => `nav-item ${isActive ? 'active' : ''}`}>
            <TrendingUp size={20} />
            {t('nav_search_ranks')}
          </NavLink>
        </nav>

        <div style={{ marginTop: 'auto' }}>
          <NavLink to="/settings" className={({isActive}) => `nav-item ${isActive ? 'active' : ''}`}>
            <Settings size={20} />
            {t('nav_settings')}
          </NavLink>
          <div className="nav-item" style={{ cursor: 'pointer', color: '#ef4444' }}>
            <LogOut size={20} />
            {t('nav_sign_out')}
          </div>
        </div>
      </aside>
      
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
};

export default Layout;
