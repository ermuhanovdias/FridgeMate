import { NavLink } from 'react-router-dom';
import { Home, Search, Heart, ShoppingCart, User } from 'lucide-react';
import { useLocale } from '../context/LocaleContext';
import './BottomNav.css';

export default function BottomNav() {
  const { strings: s } = useLocale();

  const items = [
    { to: '/app', icon: Home, label: s.navHome, end: true },
    { to: '/app/search', icon: Search, label: s.navSearch },
    { to: '/app/favorites', icon: Heart, label: s.navFavorites },
    { to: '/app/shopping', icon: ShoppingCart, label: s.navShopping },
    { to: '/app/profile', icon: User, label: s.navProfile },
  ];

  return (
    <nav className="bottom-nav">
      {items.map(({ to, icon: Icon, label, end }) => (
        <NavLink
          key={to}
          to={to}
          end={end}
          className={({ isActive }) => `bottom-nav__item${isActive ? ' bottom-nav__item--active' : ''}`}
        >
          <Icon size={22} strokeWidth={2} />
          <span>{label}</span>
        </NavLink>
      ))}
    </nav>
  );
}
