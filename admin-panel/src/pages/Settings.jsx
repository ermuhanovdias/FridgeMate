import { useCallback, useEffect, useState } from 'react';
import { collection, getDocs, writeBatch } from 'firebase/firestore';
import { db, firebaseConfig } from '../config/firebase';
import { usePreferences } from '../context/PreferencesContext';

const Settings = () => {
  const { language, setLanguage, siteTitle, setSiteTitle, theme, setTheme, t } = usePreferences();
  const [draftTitle, setDraftTitle] = useState(siteTitle);
  const [brandMsg, setBrandMsg] = useState('');
  const [metricsBusy, setMetricsBusy] = useState(false);
  const [users, setUsers] = useState([]);
  const [usersLoading, setUsersLoading] = useState(true);
  const [dataCounts, setDataCounts] = useState({
    recipes: 0,
    users: 0,
    metrics: 0,
    loading: true,
  });

  useEffect(() => {
    setDraftTitle(siteTitle);
  }, [siteTitle]);

  const loadUsers = useCallback(async () => {
    setUsersLoading(true);
    try {
      const snap = await getDocs(collection(db, 'users'));
      const rows = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
      setUsers(rows);
    } catch (e) {
      console.error('Error loading users:', e);
      setUsers([]);
    } finally {
      setUsersLoading(false);
    }
  }, []);

  const loadDataCounts = useCallback(async () => {
    setDataCounts((p) => ({ ...p, loading: true }));
    try {
      const [r, u, m] = await Promise.all([
        getDocs(collection(db, 'recipes')),
        getDocs(collection(db, 'users')),
        getDocs(collection(db, 'recipe_search_metrics')),
      ]);
      setDataCounts({
        recipes: r.size,
        users: u.size,
        metrics: m.size,
        loading: false,
      });
    } catch (e) {
      console.error('Error loading counts:', e);
      setDataCounts((p) => ({ ...p, loading: false }));
    }
  }, []);

  useEffect(() => {
    loadUsers();
    loadDataCounts();
  }, [loadUsers, loadDataCounts]);

  const formatCreated = (v) => {
    if (v == null || v === '') return '—';
    const n = typeof v === 'number' ? v : Number(v);
    if (!Number.isFinite(n)) return String(v);
    try {
      return new Date(n).toLocaleString();
    } catch {
      return String(v);
    }
  };

  const handleSaveBrand = () => {
    const next = draftTitle.trim() || 'FridgeMate';
    setSiteTitle(next);
    setBrandMsg(t('settings_brand_saved'));
    setTimeout(() => setBrandMsg(''), 2500);
  };

  const handleResetMetrics = async () => {
    if (!window.confirm(t('settings_metrics_confirm'))) return;
    setMetricsBusy(true);
    try {
      const snap = await getDocs(collection(db, 'recipe_search_metrics'));
      const refs = snap.docs.map((d) => d.ref);
      for (let i = 0; i < refs.length; i += 450) {
        const batch = writeBatch(db);
        refs.slice(i, i + 450).forEach((ref) => batch.delete(ref));
        await batch.commit();
      }
      alert(t('settings_metrics_done'));
      loadDataCounts();
    } catch (e) {
      console.error('Error clearing metrics:', e);
      alert(t('settings_metrics_error'));
    } finally {
      setMetricsBusy(false);
    }
  };

  const sectionStyle = { marginBottom: '28px' };
  const h2Style = { fontSize: '18px', marginBottom: '12px', fontWeight: 600 };

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">{t('settings_page_title')}</h1>
      </div>

      <div className="glass" style={{ padding: '24px', marginBottom: '20px' }}>
        <div style={sectionStyle}>
          <h2 style={h2Style}>{t('settings_lang_title')}</h2>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '10px' }}>
            {[
              { code: 'kk', label: t('settings_lang_kk') },
              { code: 'ru', label: t('settings_lang_ru') },
              { code: 'en', label: t('settings_lang_en') },
            ].map(({ code, label }) => (
              <button
                key={code}
                type="button"
                className={language === code ? 'btn' : 'btn btn-secondary'}
                onClick={() => setLanguage(code)}
              >
                {label}
              </button>
            ))}
          </div>
        </div>

        <div style={sectionStyle}>
          <h2 style={h2Style}>{t('settings_brand_title')}</h2>
          <label className="form-group" style={{ display: 'block', marginBottom: '8px' }}>
            <span style={{ color: 'var(--text-muted)', fontSize: '14px', display: 'block', marginBottom: '6px' }}>
              {t('settings_brand_label')}
            </span>
            <input
              type="text"
              className="form-control"
              value={draftTitle}
              onChange={(e) => setDraftTitle(e.target.value)}
              placeholder={t('settings_brand_placeholder')}
              maxLength={48}
            />
          </label>
          <p style={{ color: 'var(--text-muted)', fontSize: '13px', marginBottom: '10px' }}>{t('settings_brand_hint')}</p>
          <button type="button" className="btn" onClick={handleSaveBrand}>
            {t('settings_brand_save')}
          </button>
          {brandMsg && (
            <span style={{ marginLeft: '12px', color: 'var(--accent)', fontSize: '14px' }}>{brandMsg}</span>
          )}
        </div>

        <div style={sectionStyle}>
          <h2 style={h2Style}>{t('settings_theme_title')}</h2>
          <div style={{ display: 'flex', gap: '10px' }}>
            <button
              type="button"
              className={theme === 'dark' ? 'btn' : 'btn btn-secondary'}
              onClick={() => setTheme('dark')}
            >
              {t('settings_theme_dark')}
            </button>
            <button
              type="button"
              className={theme === 'light' ? 'btn' : 'btn btn-secondary'}
              onClick={() => setTheme('light')}
            >
              {t('settings_theme_light')}
            </button>
          </div>
        </div>

        <div style={sectionStyle}>
          <h2 style={h2Style}>{t('settings_metrics_title')}</h2>
          <p style={{ color: 'var(--text-muted)', lineHeight: 1.5, marginBottom: '12px', maxWidth: '640px' }}>
            {t('settings_metrics_desc')}
          </p>
          <button
            type="button"
            className="btn btn-danger"
            disabled={metricsBusy}
            onClick={handleResetMetrics}
          >
            {metricsBusy ? t('common_loading') : t('settings_metrics_reset')}
          </button>
        </div>
      </div>

      <div className="glass" style={{ padding: '24px', marginBottom: '20px' }}>
        <div className="page-header" style={{ marginBottom: '16px' }}>
          <h2 className="page-title" style={{ fontSize: '20px' }}>
            {t('settings_data_title')}
          </h2>
          <button type="button" className="btn btn-secondary" onClick={loadDataCounts}>
            {t('settings_data_refresh')}
          </button>
        </div>
        {dataCounts.loading ? (
          <p style={{ color: 'var(--text-muted)' }}>{t('settings_data_loading')}</p>
        ) : (
          <ul style={{ listStyle: 'none', color: 'var(--text-muted)', lineHeight: 1.8 }}>
            <li>
              <strong style={{ color: 'var(--text-light)' }}>{t('settings_data_project')}:</strong>{' '}
              {firebaseConfig.projectId}
            </li>
            <li>
              <strong style={{ color: 'var(--text-light)' }}>{t('settings_data_recipes')}:</strong> {dataCounts.recipes}
            </li>
            <li>
              <strong style={{ color: 'var(--text-light)' }}>{t('settings_data_users')}:</strong> {dataCounts.users}
            </li>
            <li>
              <strong style={{ color: 'var(--text-light)' }}>{t('settings_data_metrics')}:</strong>{' '}
              {dataCounts.metrics}
            </li>
          </ul>
        )}
      </div>

      <div className="glass" style={{ padding: '24px' }}>
        <div className="page-header" style={{ marginBottom: '16px' }}>
          <h2 className="page-title" style={{ fontSize: '20px' }}>
            {t('settings_users_title')}
          </h2>
          <button type="button" className="btn btn-secondary" onClick={loadUsers}>
            {t('settings_users_refresh')}
          </button>
        </div>
        {usersLoading ? (
          <p style={{ color: 'var(--text-muted)' }}>{t('settings_users_loading')}</p>
        ) : users.length === 0 ? (
          <p style={{ color: 'var(--text-muted)' }}>{t('settings_users_empty')}</p>
        ) : (
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>{t('settings_users_th_id')}</th>
                  <th>{t('settings_users_th_email')}</th>
                  <th>{t('settings_users_th_display')}</th>
                  <th>{t('settings_users_th_created')}</th>
                </tr>
              </thead>
              <tbody>
                {users.map((u) => (
                  <tr key={u.id}>
                    <td style={{ fontFamily: 'monospace', fontSize: '12px' }}>{u.id}</td>
                    <td>{u.email ?? '—'}</td>
                    <td>{u.displayName ?? u.name ?? '—'}</td>
                    <td style={{ fontSize: '13px' }}>{formatCreated(u.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default Settings;
