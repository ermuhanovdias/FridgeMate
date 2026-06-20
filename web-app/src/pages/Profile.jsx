import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  User, Globe, Bell, Shield, MessageCircle, Info, LogOut, ChevronRight,
} from 'lucide-react';
import { buildWhatsAppSupportUrl } from '../config/support';
import { useAuth } from '../context/AuthContext';
import { useLocale } from '../context/LocaleContext';
import { subscribeProfile, updateProfile } from '../services/profileService';
import { updateDisplayName, logOut, resetPassword } from '../services/authService';
import {
  disableNotifications,
  enableNotifications,
  isNotificationSupported,
} from '../services/notificationService';
import { resetNotificationSchedule } from '../services/notificationScheduler';
import './Profile.css';

export default function Profile() {
  const navigate = useNavigate();
  const { user, userId } = useAuth();
  const { strings: s, languageCode, setLanguage } = useLocale();
  const [profile, setProfile] = useState(null);
  const [displayName, setDisplayName] = useState('');
  const [status, setStatus] = useState('');
  const [showLang, setShowLang] = useState(false);
  const [showPrivacy, setShowPrivacy] = useState(false);
  const [showAbout, setShowAbout] = useState(false);
  const [toast, setToast] = useState('');

  useEffect(() => {
    if (!userId) return;
    return subscribeProfile(userId, (p) => {
      setProfile(p);
      setDisplayName(p?.displayName || user?.displayName || '');
      setStatus(p?.status || s.defaultStatus);
    });
  }, [userId, user, s.defaultStatus]);

  function showToast(msg) {
    setToast(msg);
    setTimeout(() => setToast(''), 3000);
  }

  async function handleSave() {
    await updateDisplayName(displayName);
    await updateProfile(userId, { displayName, status });
    showToast(s.profileSaved);
  }

  async function handleResetPassword() {
    const email = user?.email || profile?.email;
    if (!email) return;
    try {
      await resetPassword(email);
      showToast(s.passwordResetSent);
    } catch {
      showToast(s.passwordResetFailed);
    }
  }

  async function handleLanguage(code) {
    await setLanguage(code);
    setShowLang(false);
    showToast(s.languageSaved);
  }

  async function handlePrivacy(level) {
    await updateProfile(userId, { privacyLevel: level });
    setShowPrivacy(false);
    showToast(s.privacyUpdated);
  }

  async function handleNotifications(enabled) {
    if (!userId) return;

    if (enabled) {
      if (!isNotificationSupported()) {
        showToast(s.notificationsNotSupported);
        return;
      }
      const granted = await enableNotifications(userId);
      if (!granted) {
        showToast(s.notificationsPermissionDenied);
      }
      return;
    }

    await disableNotifications(userId);
    resetNotificationSchedule();
  }

  async function handleSignOut() {
    await logOut();
    navigate('/login', { replace: true });
  }

  const languages = [
    { code: 'ru', label: s.languageRussian },
    { code: 'kk', label: s.languageKazakh },
    { code: 'en', label: s.languageEnglish },
  ];

  return (
    <div className="page-content profile-page">
      <div className="site-container">
        <div className="profile-layout">
          <aside className="profile-sidebar">
            <div className="profile-avatar">
              <div className="profile-avatar__circle">
                <User size={40} />
              </div>
              <h2>{displayName || s.defaultUser}</h2>
              <p>{user?.email || s.noEmail}</p>
              <span className="profile-badge">{status || s.defaultStatus}</span>
            </div>
            <button className="btn btn--danger btn--full profile-signout" onClick={handleSignOut}>
              <LogOut size={18} />
              {s.signOut}
            </button>
          </aside>

          <div className="profile-main">
            <section className="profile-card">
              <h3>{s.accountSection}</h3>
              <div className="profile-field">
                <label>{s.name}</label>
                <input value={displayName} onChange={(e) => setDisplayName(e.target.value)} />
              </div>
              <div className="profile-field">
                <label>{s.status}</label>
                <input
                  value={status}
                  onChange={(e) => setStatus(e.target.value)}
                  placeholder={s.statusPlaceholder}
                />
              </div>
              <div className="profile-card__actions">
                <button className="btn btn--primary" onClick={handleSave}>
                  {s.saveProfile}
                </button>
                <button className="btn btn--outline" onClick={handleResetPassword}>
                  {s.changePassword}
                </button>
              </div>
            </section>

            <section className="profile-card">
              <h3>{s.preferencesSection}</h3>
              <ProfileRow
                icon={<Globe size={20} />}
                label={s.appLanguage}
                value={languages.find((l) => l.code === languageCode)?.label}
                onClick={() => setShowLang(true)}
              />
              <ProfileRow
                icon={<Bell size={20} />}
                label={s.notifications}
                value={profile?.notificationsEnabled ? s.notificationsOn : s.notificationsOff}
                onClick={() => handleNotifications(!profile?.notificationsEnabled)}
              />
              <ProfileRow
                icon={<Shield size={20} />}
                label={s.privacy}
                value={profile?.privacyLevel === 'strict' ? s.privacyStrict : s.privacyStandard}
                onClick={() => setShowPrivacy(true)}
              />
            </section>

            <section className="profile-card">
              <h3>{s.helpSection}</h3>
              <a
                className="profile-row"
                href={buildWhatsAppSupportUrl(s.supportWhatsAppMessage)}
                target="_blank"
                rel="noopener noreferrer"
              >
                <MessageCircle size={20} />
                <span className="profile-row__label">{s.supportWhatsApp}</span>
                <ChevronRight size={18} />
              </a>
              <ProfileRow
                icon={<Info size={20} />}
                label={s.aboutApp}
                onClick={() => setShowAbout(true)}
              />
            </section>
          </div>
        </div>
      </div>

      {toast && <div className="toast">{toast}</div>}

      {showLang && (
        <Modal title={s.languageDialogTitle} onClose={() => setShowLang(false)}>
          <p className="modal-hint">{s.languageDialogHint}</p>
          {languages.map((l) => (
            <button
              key={l.code}
              className={`lang-option${languageCode === l.code ? ' lang-option--active' : ''}`}
              onClick={() => handleLanguage(l.code)}
            >
              {l.label}
            </button>
          ))}
        </Modal>
      )}

      {showPrivacy && (
        <Modal title={s.privacy} onClose={() => setShowPrivacy(false)}>
          <button className="privacy-option" onClick={() => handlePrivacy('standard')}>
            <strong>{s.privacyStandard}</strong>
            <span>{s.privacyStandardDesc}</span>
          </button>
          <button className="privacy-option" onClick={() => handlePrivacy('strict')}>
            <strong>{s.privacyStrict}</strong>
            <span>{s.privacyStrictDesc}</span>
          </button>
        </Modal>
      )}

      {showAbout && (
        <Modal title={s.aboutApp} onClose={() => setShowAbout(false)}>
          <p>{s.aboutDescriptionLong}</p>
          <button className="btn btn--primary btn--full" style={{ marginTop: 16 }} onClick={() => setShowAbout(false)}>
            {s.understood}
          </button>
        </Modal>
      )}
    </div>
  );
}

function ProfileRow({ icon, label, value, onClick }) {
  return (
    <button className="profile-row" onClick={onClick}>
      {icon}
      <span className="profile-row__label">{label}</span>
      {value && <span className="profile-row__value">{value}</span>}
      <ChevronRight size={18} />
    </button>
  );
}

function Modal({ title, children, onClose }) {
  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <h3>{title}</h3>
        {children}
      </div>
    </div>
  );
}
