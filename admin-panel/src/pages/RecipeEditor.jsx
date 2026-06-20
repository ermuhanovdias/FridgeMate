import { useState, useEffect } from 'react';
import { collection, doc, getDoc, setDoc, addDoc } from 'firebase/firestore';
import { db } from '../config/firebase';
import { useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, Save, Plus, Trash2 } from 'lucide-react';
import { usePreferences } from '../context/PreferencesContext';

const RecipeEditor = () => {
  const { t } = usePreferences();
  const { id } = useParams();
  const navigate = useNavigate();
  const isEditing = Boolean(id);

  const [loading, setLoading] = useState(isEditing);
  const [recipe, setRecipe] = useState({
    title: '',
    description: '',
    image: '',
    cookTime: 0,
    calories: 0,
    difficulty: 'Легко',
    cuisine: '',
    category: '',
    rating: 0.0,
    popular: false,
    ingredients: [],
    steps: []
  });

  useEffect(() => {
    if (isEditing) {
      const fetchRecipe = async () => {
        try {
          const docSnap = await getDoc(doc(db, 'recipes', id));
          if (docSnap.exists()) {
            setRecipe({ id: docSnap.id, ...docSnap.data() });
          }
        } catch (error) {
          console.error("Error fetching recipe:", error);
        } finally {
          setLoading(false);
        }
      };
      fetchRecipe();
    }
  }, [id, isEditing]);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setRecipe(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : (type === 'number' ? Number(value) : value)
    }));
  };

  const handleIngredientChange = (index, field, value) => {
    const newIngredients = [...recipe.ingredients];
    newIngredients[index] = { ...newIngredients[index], [field]: value };
    setRecipe(prev => ({ ...prev, ingredients: newIngredients }));
  };

  const addIngredient = () => {
    setRecipe(prev => ({ ...prev, ingredients: [...prev.ingredients, { name: '', quantity: '' }] }));
  };
  const removeIngredient = (index) => {
    setRecipe(prev => ({ ...prev, ingredients: prev.ingredients.filter((_, i) => i !== index) }));
  };

  const handleStepChange = (index, value) => {
    const newSteps = [...recipe.steps];
    newSteps[index] = { step: index + 1, description: value };
    setRecipe(prev => ({ ...prev, steps: newSteps }));
  };

  const addStep = () => {
    setRecipe(prev => ({ ...prev, steps: [...prev.steps, { step: prev.steps.length + 1, description: '' }] }));
  };
  const removeStep = (index) => {
    setRecipe(prev => {
      const newSteps = prev.steps.filter((_, i) => i !== index).map((s, i) => ({ ...s, step: i + 1 }));
      return { ...prev, steps: newSteps };
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (isEditing) {
        await setDoc(doc(db, 'recipes', id), recipe);
      } else {
        await addDoc(collection(db, 'recipes'), recipe);
      }
      navigate('/recipes');
    } catch (error) {
      console.error("Error saving recipe:", error);
      alert(t('recipe_save_failed'));
    }
  };

  if (loading) return <div style={{ padding: '40px' }}>{t('common_loading')}</div>;

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">{isEditing ? t('recipe_edit_title') : t('recipe_new_title')}</h1>
        <div style={{ display: 'flex', gap: '12px' }}>
          <button type="button" onClick={() => navigate('/recipes')} className="btn btn-secondary">
            <ArrowLeft size={18} /> {t('recipe_cancel')}
          </button>
          <button type="button" onClick={handleSubmit} className="btn">
            <Save size={18} /> {t('recipe_save')}
          </button>
        </div>
      </div>

      <form className="glass" style={{ padding: '32px' }} onSubmit={handleSubmit}>
        <div className="form-grid">
          
          <div className="form-group full-width">
            <label>{t('recipe_label_title')}</label>
            <input type="text" name="title" className="form-control" value={recipe.title} onChange={handleChange} required />
          </div>

          <div className="form-group full-width">
            <label>{t('recipe_label_desc')}</label>
            <textarea name="description" className="form-control" value={recipe.description} onChange={handleChange} />
          </div>

          <div className="form-group full-width">
            <label>{t('recipe_label_image')}</label>
            <input type="text" name="image" className="form-control" value={recipe.image} onChange={handleChange} placeholder="https://..." />
          </div>

          <div className="form-group">
            <label>{t('recipe_label_category')}</label>
            <input type="text" name="category" className="form-control" value={recipe.category} onChange={handleChange} />
          </div>

          <div className="form-group">
            <label>{t('recipe_label_cuisine')}</label>
            <input type="text" name="cuisine" className="form-control" value={recipe.cuisine} onChange={handleChange} />
          </div>

          <div className="form-group">
            <label>{t('recipe_label_cook_time')}</label>
            <input type="number" name="cookTime" className="form-control" value={recipe.cookTime} onChange={handleChange} />
          </div>

          <div className="form-group">
            <label>{t('recipe_label_calories')}</label>
            <input type="number" name="calories" className="form-control" value={recipe.calories} onChange={handleChange} />
          </div>

          <div className="form-group">
            <label>{t('recipe_label_difficulty')}</label>
            <select name="difficulty" className="form-control" value={recipe.difficulty} onChange={handleChange}>
              <option value="Легко">{t('recipe_diff_easy')}</option>
              <option value="Средне">{t('recipe_diff_medium')}</option>
              <option value="Сложно">{t('recipe_diff_hard')}</option>
            </select>
          </div>

          <div className="form-group">
            <label style={{ display: 'flex', alignItems: 'center', gap: '8px', cursor: 'pointer', marginTop: '10px' }}>
              <input type="checkbox" name="popular" checked={recipe.popular} onChange={handleChange} style={{ width: '18px', height: '18px' }} />
              <span style={{ fontSize: '16px', color: 'var(--text-light)' }}>{t('recipe_popular_label')}</span>
            </label>
          </div>

        </div>

        <hr style={{ border: '1px solid var(--border-color)', margin: '32px 0' }} />

        <div style={{ marginBottom: '32px' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
            <h2>{t('recipe_section_ingredients')}</h2>
            <button type="button" onClick={addIngredient} className="btn btn-secondary">
              <Plus size={18} /> {t('recipe_add_ingredient')}
            </button>
          </div>
          
          {recipe.ingredients.map((ing, i) => (
            <div key={i} className="dynamic-list-item glass" style={{ padding: '16px' }}>
              <input 
                type="text" 
                placeholder={t('recipe_ph_ing_name')} 
                className="form-control" 
                value={ing.name} 
                onChange={e => handleIngredientChange(i, 'name', e.target.value)} 
                style={{ flex: 2 }}
              />
              <input 
                type="text" 
                placeholder={t('recipe_ph_ing_qty')} 
                className="form-control" 
                value={ing.quantity} 
                onChange={e => handleIngredientChange(i, 'quantity', e.target.value)} 
                style={{ flex: 1 }}
              />
              <button type="button" onClick={() => removeIngredient(i)} className="action-btn delete" style={{ padding: '12px' }}>
                <Trash2 size={20} />
              </button>
            </div>
          ))}
          {recipe.ingredients.length === 0 && <p style={{ color: 'var(--text-muted)' }}>{t('recipe_no_ingredients')}</p>}
        </div>

        <hr style={{ border: '1px solid var(--border-color)', margin: '32px 0' }} />

        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
            <h2>{t('recipe_section_steps')}</h2>
            <button type="button" onClick={addStep} className="btn btn-secondary">
              <Plus size={18} /> {t('recipe_add_step')}
            </button>
          </div>
          
          {recipe.steps.map((st, i) => (
            <div key={i} className="dynamic-list-item glass" style={{ padding: '16px', alignItems: 'flex-start' }}>
              <div style={{ padding: '12px', background: 'var(--primary)', borderRadius: '8px', fontWeight: 'bold' }}>
                {st.step}
              </div>
              <textarea 
                placeholder={t('recipe_ph_step')} 
                className="form-control" 
                value={st.description} 
                onChange={e => handleStepChange(i, e.target.value)} 
                style={{ flex: 1, minHeight: '60px' }}
              />
              <button type="button" onClick={() => removeStep(i)} className="action-btn delete" style={{ padding: '12px' }}>
                <Trash2 size={20} />
              </button>
            </div>
          ))}
          {recipe.steps.length === 0 && <p style={{ color: 'var(--text-muted)' }}>{t('recipe_no_steps')}</p>}
        </div>

      </form>
    </div>
  );
};

export default RecipeEditor;
