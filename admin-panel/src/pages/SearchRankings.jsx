import { useState, useEffect } from 'react';
import { collection, getDocs } from 'firebase/firestore';
import { db } from '../config/firebase';
import { TrendingUp } from 'lucide-react';
import { usePreferences } from '../context/PreferencesContext';

const SearchRankings = () => {
  const { t } = usePreferences();
  const [rows, setRows] = useState([]);
  const [totalClicks, setTotalClicks] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    const load = async () => {
      try {
        const snap = await getDocs(collection(db, 'recipe_search_metrics'));
        const list = [];
        snap.forEach((docSnap) => {
          const d = docSnap.data();
          list.push({
            id: docSnap.id,
            title: (d.title && String(d.title).trim()) || docSnap.id,
            count: Number(d.clickCount) || 0,
          });
        });
        const withClicks = list.filter((r) => r.count > 0);
        withClicks.sort((a, b) => b.count - a.count);
        const total = withClicks.reduce((sum, r) => sum + r.count, 0);
        if (!cancelled) {
          setRows(withClicks);
          setTotalClicks(total);
          setLoading(false);
        }
      } catch (e) {
        console.error('Error loading search rankings:', e);
        if (!cancelled) setLoading(false);
      }
    };
    load();
    return () => {
      cancelled = true;
    };
  }, []);

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">{t('search_ranks_title')}</h1>
      </div>

      <div className="glass" style={{ padding: '20px 24px', marginBottom: '20px' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '8px' }}>
          <TrendingUp size={28} color="var(--primary)" />
          <div>
            <div style={{ fontWeight: 600, fontSize: '18px' }}>{t('search_ranks_total_title')}</div>
            <div style={{ color: 'var(--text-muted)', fontSize: '14px' }}>
              {t('search_ranks_total_sub')}
            </div>
          </div>
        </div>
        <div style={{ fontSize: '32px', fontWeight: 700, color: 'var(--primary)' }}>
          {loading ? t('common_ellipsis') : totalClicks}
        </div>
      </div>

      <div className="glass table-container">
        {loading ? (
          <div style={{ padding: '32px', textAlign: 'center', color: 'var(--text-muted)' }}>{t('common_loading')}</div>
        ) : (
          <table>
            <thead>
              <tr>
                <th style={{ width: '72px' }}>{t('search_ranks_th_rank')}</th>
                <th>{t('search_ranks_th_recipe')}</th>
                <th style={{ width: '160px' }}>{t('search_ranks_th_clicks')}</th>
                <th style={{ width: '140px' }}>{t('search_ranks_th_id')}</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((row, index) => (
                <tr key={row.id}>
                  <td>
                    <span
                      style={{
                        display: 'inline-flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        minWidth: '36px',
                        height: '36px',
                        borderRadius: '10px',
                        fontWeight: 700,
                        background:
                          index === 0
                            ? 'linear-gradient(135deg, #f59e0b, #ea580c)'
                            : index === 1
                              ? 'rgba(148, 163, 184, 0.35)'
                              : index === 2
                                ? 'rgba(180, 83, 9, 0.35)'
                                : 'rgba(255,255,255,0.08)',
                        color: index === 0 ? '#fff' : 'var(--text-light)',
                        fontSize: '15px',
                      }}
                    >
                      {index + 1}
                    </span>
                  </td>
                  <td style={{ fontWeight: 500 }}>{row.title}</td>
                  <td style={{ fontVariantNumeric: 'tabular-nums' }}>{row.count}</td>
                  <td style={{ fontSize: '12px', color: 'var(--text-muted)', fontFamily: 'monospace' }}>{row.id}</td>
                </tr>
              ))}
              {rows.length === 0 && (
                <tr>
                  <td colSpan="4" style={{ textAlign: 'center', padding: '40px', color: 'var(--text-muted)' }}>
                    {t('search_ranks_empty')}
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};

export default SearchRankings;
