import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Mail, Lock, Eye, EyeOff } from 'lucide-react';
import { signIn, resetPassword } from '../services/authService';
import { useLocale } from '../context/LocaleContext';
import './Auth.css';

export default function Login() {
  const navigate = useNavigate();
  const { strings: s } = useLocale();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showReset, setShowReset] = useState(false);
  const [resetSent, setResetSent] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await signIn(email.trim(), password);
      navigate('/app', { replace: true });
    } catch (err) {
      setError(err.message || s.signInError);
    } finally {
      setLoading(false);
    }
  }

  async function handleReset(e) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await resetPassword(email.trim());
      setResetSent(true);
    } catch {
      setError(s.passwordResetFailed);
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
          <p>{s.tagline}</p>
          <ul className="auth-branding__features">
            <li>{s.allRecipes}</li>
            <li>{s.searchByIngredients}</li>
            <li>{s.shoppingTitle}</li>
            <li>{s.favoritesTitle}</li>
          </ul>
        </div>
      </div>

      <div className="auth-panel">
        <div className="auth-panel__card">
          <div className="auth-panel__mobile-logo">
            <span>🍳</span>
            <h2>FridgeMate</h2>
            <p>{s.loginWelcome}</p>
          </div>

          <form className="auth-form" onSubmit={showReset ? handleReset : handleSubmit}>
            <h2>{showReset ? s.resetPasswordTitle : s.loginWelcome}</h2>

            {error && <div className="auth-error">{error}</div>}
            {resetSent && <div className="auth-success">{s.passwordResetSent}</div>}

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

            {!showReset && (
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
            )}

            <button type="submit" className="btn btn--primary btn--full btn--lg" disabled={loading}>
              {loading ? '...' : showReset ? s.sendResetLink : s.signInBtn}
            </button>

            <div className="auth-links">
              {!showReset ? (
                <>
                  <button type="button" className="auth-link" onClick={() => setShowReset(true)}>
                    {s.forgotPassword}
                  </button>
                  <p style={{ marginTop: 16 }}>
                    {s.noAccount}
                    <Link to="/register">{s.registerBtn}</Link>
                  </p>
                </>
              ) : (
                <button type="button" className="auth-link" onClick={() => { setShowReset(false); setResetSent(false); }}>
                  {s.back}
                </button>
              )}
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}
