import { NavLink, useNavigate } from 'react-router-dom';
import { Home, Search, Heart, ShoppingCart, User, LogOut } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLocale } from '../context/LocaleContext';
import { logOut } from '../services/authService';
import './SiteHeader.css';

export default function SiteHeader() {
  const navigate = useNavigate();
  const { user } = useAuth();
  const { strings: s } = useLocale();

  const navItems = [
    { to: '/app', icon: Home, label: s.navHome, end: true },
    { to: '/app/search', icon: Search, label: s.navSearch },
    { to: '/app/favorites', icon: Heart, label: s.navFavorites },
    { to: '/app/shopping', icon: ShoppingCart, label: s.navShopping },
    { to: '/app/profile', icon: User, label: s.navProfile },
  ];

  async function handleSignOut() {
    await logOut();
    navigate('/login', { replace: true });
  }

  return (
    <header className="site-header">
      <div className="site-container site-header__inner">
        <NavLink to="/app" className="site-header__logo">
          <span className="site-header__logo-icon">🍳</span>
          <span className="site-header__logo-text">FridgeMate</span>
        </NavLink>

        <nav className="site-header__nav">
          {navItems.map(({ to, icon: Icon, label, end }) => (
            <NavLink
              key={to}
              to={to}
              end={end}
              className={({ isActive }) =>
                `site-header__link${isActive ? ' site-header__link--active' : ''}`
              }
            >
              <Icon size={18} strokeWidth={2} />
              <span>{label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="site-header__user">
          <span className="site-header__email">{user?.email}</span>
          <button className="site-header__logout" onClick={handleSignOut} title={s.signOut}>
            <LogOut size={18} />
          </button>
        </div>
      </div>
    </header>
  );
}
