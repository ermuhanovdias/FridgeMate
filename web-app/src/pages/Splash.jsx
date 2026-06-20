import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useLocale } from '../context/LocaleContext';
import './Splash.css';

export default function Splash() {
  const navigate = useNavigate();
  const { isAuthenticated, loading } = useAuth();
  const { strings: s } = useLocale();

  useEffect(() => {
    if (loading) return;
    const timer = setTimeout(() => {
      navigate(isAuthenticated ? '/app' : '/login', { replace: true });
    }, 1800);
    return () => clearTimeout(timer);
  }, [loading, isAuthenticated, navigate]);

  return (
    <div className="splash">
      <div className="splash__content">
        <div className="splash__icon">🍳</div>
        <h1 className="splash__title">FridgeMate</h1>
        <p className="splash__tagline">{s.tagline}</p>
        <div className="spinner splash__spinner" />
      </div>
    </div>
  );
}
