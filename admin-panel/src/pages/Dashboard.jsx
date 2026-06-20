import { useState, useEffect } from 'react';
import { collection, getDocs } from 'firebase/firestore';
import { db } from '../config/firebase';
import { BookOpen, Search, Users, TrendingUp } from 'lucide-react';
import { usePreferences } from '../context/PreferencesContext';

const Dashboard = () => {
  const { t } = usePreferences();
  const [stats, setStats] = useState({
    recipes: 0,
    topSearchTitle: '—',
    topSearchCount: 0,
    users: 0,
    growth: '0%',
    loading: true
  });

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const recipesSnapshot = await getDocs(collection(db, 'recipes'));
        const metricsSnapshot = await getDocs(collection(db, 'recipe_search_metrics'));
        const usersSnapshot = await getDocs(collection(db, 'users'));

        let topSearchTitle = '—';
        let topSearchCount = 0;
        metricsSnapshot.forEach((docSnap) => {
          const data = docSnap.data();
          const c = Number(data.clickCount) || 0;
          if (c > topSearchCount) {
            topSearchCount = c;
            topSearchTitle = data.title || docSnap.id;
          }
        });
        
        let newUsersCount = 0;
        const thirtyDaysAgo = Date.now() - (30 * 24 * 60 * 60 * 1000);
        
        usersSnapshot.forEach(doc => {
           const data = doc.data();
           if(data.createdAt && data.createdAt > thirtyDaysAgo) {
               newUsersCount++;
           }
        });

        let growthStr = "0%";
        const totalUsers = usersSnapshot.size;
        if (totalUsers > 0) {
            const oldUsers = totalUsers - newUsersCount;
            if (oldUsers > 0) {
                const perc = ((newUsersCount / oldUsers) * 100).toFixed(1);
                growthStr = `+${perc}%`;
            } else {
                growthStr = "+100%";
            }
        }

        setStats({
          recipes: recipesSnapshot.size,
          topSearchTitle,
          topSearchCount,
          users: totalUsers,
          growth: growthStr,
          loading: false
        });
      } catch (error) {
        console.error("Error fetching stats:", error);
        setStats(prev => ({ ...prev, loading: false }));
      }
    };
    
    fetchStats();
  }, []);

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">{t('dashboard_title')}</h1>
      </div>

      <div className="grid">
        <div className="card glass">
          <BookOpen className="card-icon" size={32} />
          <div className="card-header">{t('dashboard_card_recipes')}</div>
          <div className="card-value">{stats.loading ? t('common_ellipsis') : stats.recipes}</div>
        </div>

        <div className="card glass">
          <Search className="card-icon" size={32} />
          <div className="card-header">{t('dashboard_card_search_top')}</div>
          <div className="card-value" style={{ fontSize: stats.loading ? undefined : 'clamp(1.1rem, 2.5vw, 1.75rem)', lineHeight: 1.2 }}>
            {stats.loading ? t('common_ellipsis') : stats.topSearchCount}
          </div>
          <div style={{ marginTop: '8px', fontSize: '13px', color: 'var(--text-muted)', fontWeight: 500, lineHeight: 1.35 }}>
            {stats.loading ? '' : stats.topSearchTitle}
          </div>
        </div>

        <div className="card glass">
          <Users className="card-icon" size={32} />
          <div className="card-header">{t('dashboard_card_users')}</div>
          <div className="card-value">{stats.loading ? t('common_ellipsis') : stats.users}</div>
        </div>

        <div className="card glass">
          <TrendingUp className="card-icon" size={32} />
          <div className="card-header">{t('dashboard_card_growth')}</div>
          <div className="card-value">{stats.loading ? t('common_ellipsis') : stats.growth}</div>
        </div>
      </div>
      
      <div className="glass" style={{ padding: '24px' }}>
        <h2 style={{ marginBottom: '16px' }}>{t('dashboard_welcome_title')}</h2>
        <p style={{ color: 'var(--text-muted)', lineHeight: '1.6' }}>
          {t('dashboard_welcome_text')}
        </p>
      </div>
    </div>
  );
};

export default Dashboard;
