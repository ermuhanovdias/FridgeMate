import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Mail, Lock, Eye, EyeOff } from 'lucide-react';
import { register } from '../services/authService';
import { useLocale } from '../context/LocaleContext';
import './Auth.css';

export default function Register() {
  const navigate = useNavigate();
  const { strings: s } = useLocale();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');

    if (password.length < 6) {
      setError(s.passwordMinLength);
      return;
    }
    if (password !== confirm) {
      setError(s.passwordsMismatch);
      return;
    }

    setLoading(true);
    try {
      await register(email.trim(), password);
      navigate('/app', { replace: true });
    } catch (err) {
      setError(err.message || s.registerError);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-branding">
        <div className="auth-branding__content">
          <div className="auth-branding__icon">🍳</div>
          <h1>FridgeMate</h1>
          <p>{s.joinApp}</p>
          <ul className="auth-branding__features">
            <li>{s.aboutDescriptionLong}</li>
          </ul>
        </div>
      </div>

      <div className="auth-panel">
        <div className="auth-panel__card">
          <div className="auth-panel__mobile-logo">
            <span>🍳</span>
            <h2>FridgeMate</h2>
            <p>{s.joinApp}</p>
          </div>

          <form className="auth-form" onSubmit={handleSubmit}>
            <h2>{s.createAccountTitle}</h2>

            {error && <div className="auth-error">{error}</div>}

            <label className="auth-field">
              <Mail size={18} />
              <input
                type="email"
                placeholder={s.email}
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </label>

            <label className="auth-field">
              <Lock size={18} />
              <input
                type={showPassword ? 'text' : 'password'}
                placeholder={s.password}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
              <button
                type="button"
                className="auth-field__toggle"
                onClick={() => setShowPassword(!showPassword)}
              >
                {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
              </button>
            </label>

            <label className="auth-field">
              <Lock size={18} />
              <input
                type={showPassword ? 'text' : 'password'}
                placeholder={s.confirmPassword}
                value={confirm}
                onChange={(e) => setConfirm(e.target.value)}
                required
              />
            </label>

            <button type="submit" className="btn btn--primary btn--full btn--lg" disabled={loading}>
              {loading ? '...' : s.registerBtn}
            </button>

            <p className="auth-links">
              {s.haveAccount}
              <Link to="/login">{s.signInLink}</Link>
            </p>
          </form>
        </div>
      </div>
    </div>
  );
}
