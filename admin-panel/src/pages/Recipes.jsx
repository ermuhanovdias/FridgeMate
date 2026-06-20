import { useState, useEffect } from 'react';
import { collection, getDocs, deleteDoc, doc } from 'firebase/firestore';
import { db } from '../config/firebase';
import { Link } from 'react-router-dom';
import { Plus, Edit2, Trash2, Search } from 'lucide-react';
import { usePreferences } from '../context/PreferencesContext';

const Recipes = () => {
  const { t } = usePreferences();
  const [recipes, setRecipes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');

  const fetchRecipes = async () => {
    try {
      const snapshot = await getDocs(collection(db, 'recipes'));
      const data = snapshot.docs.map(doc => ({ id: doc.id, ...doc.data() }));
      setRecipes(data);
    } catch (error) {
      console.error("Error fetching recipes:", error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRecipes();
  }, []);

  const handleDelete = async (id) => {
    if (window.confirm(t('recipes_confirm_delete'))) {
      try {
        await deleteDoc(doc(db, 'recipes', id));
        setRecipes(recipes.filter(r => r.id !== id));
      } catch (error) {
        console.error("Error deleting recipe:", error);
      }
    }
  };

  const filteredRecipes = recipes.filter(r => 
    r.title?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">{t('recipes_title')}</h1>
        <Link to="/recipes/new" className="btn">
          <Plus size={20} />
          {t('recipes_add_new')}
        </Link>
      </div>

      <div className="glass" style={{ marginBottom: '24px', padding: '16px', display: 'flex', gap: '16px', alignItems: 'center' }}>
        <Search size={20} color="var(--text-muted)" />
        <input 
          type="text" 
          placeholder={t('recipes_search_ph')} 
          className="form-control"
          style={{ marginBottom: 0, padding: '8px 12px', background: 'transparent', border: 'none' }}
          value={searchTerm}
          onChange={e => setSearchTerm(e.target.value)}
        />
      </div>

      <div className="glass table-container">
        {loading ? (
          <div style={{ padding: '32px', textAlign: 'center', color: 'var(--text-muted)' }}>{t('common_loading')}</div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>{t('recipes_th_image')}</th>
                <th>{t('recipes_th_title')}</th>
                <th>{t('recipes_th_category')}</th>
                <th>{t('recipes_th_time_cal')}</th>
                <th>{t('recipes_th_popular')}</th>
                <th>{t('recipes_th_actions')}</th>
              </tr>
            </thead>
            <tbody>
              {filteredRecipes.map(recipe => (
                <tr key={recipe.id}>
                  <td>
                    {recipe.image ? (
                      <img src={recipe.image} alt={recipe.title} style={{ width: '48px', height: '48px', objectFit: 'cover', borderRadius: '8px' }} />
                    ) : (
                      <div style={{ width: '48px', height: '48px', background: 'rgba(255,255,255,0.1)', borderRadius: '8px' }} />
                    )}
                  </td>
                  <td style={{ fontWeight: 500 }}>{recipe.title}</td>
                  <td>{recipe.category}</td>
                  <td>
                    <div>{recipe.cookTime} {t('recipes_min')}</div>
                    <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>{recipe.calories} {t('recipes_kcal')}</div>
                  </td>
                  <td>
                    <span style={{ 
                      padding: '4px 8px', borderRadius: '12px', fontSize: '12px',
                      background: recipe.popular ? 'rgba(59, 130, 246, 0.2)' : 'rgba(255, 255, 255, 0.1)',
                      color: recipe.popular ? '#60a5fa' : 'var(--text-muted)'
                    }}>
                      {recipe.popular ? t('recipes_yes') : t('recipes_no')}
                    </span>
                  </td>
                  <td>
                    <div className="actions">
                      <Link to={`/recipes/edit/${recipe.id}`} className="action-btn">
                        <Edit2 size={18} />
                      </Link>
                      <button onClick={() => handleDelete(recipe.id)} className="action-btn delete">
                        <Trash2 size={18} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {filteredRecipes.length === 0 && (
                <tr>
                  <td colSpan="6" style={{ textAlign: 'center', padding: '32px', color: 'var(--text-muted)' }}>{t('recipes_empty')}</td>
                </tr>
              )}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};

export default Recipes;
