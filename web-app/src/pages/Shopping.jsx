import { useEffect, useMemo, useState } from 'react';
import { ShoppingCart, Plus, Trash2, X } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLocale } from '../context/LocaleContext';
import {
  subscribeShoppingList,
  addItem,
  updateChecked,
  removeItem,
  removeGroup,
  removeAllItems,
} from '../services/shoppingService';
import './Shopping.css';

export default function Shopping() {
  const { userId } = useAuth();
  const { strings: s } = useLocale();
  const [items, setItems] = useState([]);
  const [showAdd, setShowAdd] = useState(false);
  const [showClear, setShowClear] = useState(false);
  const [name, setName] = useState('');
  const [qty, setQty] = useState('');

  useEffect(() => {
    if (!userId) return;
    return subscribeShoppingList(userId, setItems);
  }, [userId]);

  const { toBuy, bought } = useMemo(() => {
    const unchecked = items.filter((i) => !i.checked);
    const checked = items.filter((i) => i.checked);
    return { toBuy: unchecked, bought: checked };
  }, [items]);

  const groupedToBuy = useMemo(() => {
    const groups = {};
    const manual = [];
    toBuy.forEach((item) => {
      if (item.groupId) {
        if (!groups[item.groupId]) {
          groups[item.groupId] = { title: item.recipeTitle, items: [] };
        }
        groups[item.groupId].items.push(item);
      } else {
        manual.push(item);
      }
    });
    return { groups: Object.values(groups), manual };
  }, [toBuy]);

  async function handleAdd(e) {
    e.preventDefault();
    if (!name.trim()) return;
    await addItem(userId, name.trim(), qty.trim());
    setName('');
    setQty('');
    setShowAdd(false);
  }

  async function handleClear() {
    await removeAllItems(userId);
    setShowClear(false);
  }

  return (
    <div className="page-content shopping-page">
      <div className="site-container">
        <div className="shopping-header">
          <div className="page-header-block">
            <h1 className="page-title">{s.shoppingTitle}</h1>
            <p className="page-subtitle">{s.shoppingEmptyHint}</p>
          </div>
          <div className="shopping-header__actions">
            <button className="btn btn--primary" onClick={() => setShowAdd(true)}>
              <Plus size={18} />
              {s.addBtn}
            </button>
            {items.length > 0 && (
              <button className="btn btn--danger" onClick={() => setShowClear(true)}>
                <Trash2 size={18} />
                {s.deleteAllBtn}
              </button>
            )}
          </div>
        </div>

        {items.length === 0 ? (
          <div className="empty-state">
            <ShoppingCart size={56} strokeWidth={1.5} />
            <h2>{s.shoppingEmptyTitle}</h2>
            <p>{s.shoppingEmptyHint}</p>
          </div>
        ) : (
          <div className="shopping-columns">
            {toBuy.length > 0 && (
              <section className="shopping-column">
                <h2>{s.needToBuy} <span className="shopping-count">{toBuy.length}</span></h2>
                {groupedToBuy.groups.map((group) => (
                  <div key={group.title} className="shopping-group">
                    <div className="shopping-group__header">
                      <span>{group.title || s.dishFallback}</span>
                      <button onClick={() => removeGroup(group.items[0].groupId)}>
                        <X size={16} />
                      </button>
                    </div>
                    {group.items.map((item) => (
                      <ShoppingRow
                        key={item.id}
                        item={item}
                        onToggle={() => updateChecked(item.id, !item.checked)}
                        onRemove={() => removeItem(item.id)}
                      />
                    ))}
                  </div>
                ))}
                {groupedToBuy.manual.length > 0 && (
                  <div className="shopping-group">
                    {groupedToBuy.manual.map((item) => (
                      <ShoppingRow
                        key={item.id}
                        item={item}
                        onToggle={() => updateChecked(item.id, !item.checked)}
                        onRemove={() => removeItem(item.id)}
                      />
                    ))}
                  </div>
                )}
              </section>
            )}

            {bought.length > 0 && (
              <section className="shopping-column shopping-column--bought">
                <h2>{s.bought} <span className="shopping-count">{bought.length}</span></h2>
                <div className="shopping-group">
                  {bought.map((item) => (
                    <ShoppingRow
                      key={item.id}
                      item={item}
                      checked
                      onToggle={() => updateChecked(item.id, !item.checked)}
                      onRemove={() => removeItem(item.id)}
                    />
                  ))}
                </div>
              </section>
            )}
          </div>
        )}
      </div>

      {showAdd && (
        <div className="modal-overlay" onClick={() => setShowAdd(false)}>
          <form className="modal" onClick={(e) => e.stopPropagation()} onSubmit={handleAdd}>
            <h3>{s.addProductDialogTitle}</h3>
            <input
              placeholder={s.productNameLabel}
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
            />
            <input
              placeholder={s.productQtyLabel}
              value={qty}
              onChange={(e) => setQty(e.target.value)}
            />
            <div className="modal__actions">
              <button type="button" className="btn btn--outline" onClick={() => setShowAdd(false)}>
                {s.cancel}
              </button>
              <button type="submit" className="btn btn--primary">{s.addBtn}</button>
            </div>
          </form>
        </div>
      )}

      {showClear && (
        <div className="modal-overlay" onClick={() => setShowClear(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h3>{s.clearListTitle}</h3>
            <p>{s.clearListMessage}</p>
            <div className="modal__actions">
              <button className="btn btn--outline" onClick={() => setShowClear(false)}>
                {s.cancel}
              </button>
              <button className="btn btn--danger-fill" onClick={handleClear}>
                {s.deleteAllBtn}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function ShoppingRow({ item, checked, onToggle, onRemove }) {
  return (
    <div className={`shopping-row${checked ? ' shopping-row--checked' : ''}`}>
      <label>
        <input type="checkbox" checked={checked} onChange={onToggle} />
        <span className="shopping-row__name">{item.ingredient}</span>
        {item.quantity && <span className="shopping-row__qty">{item.quantity}</span>}
      </label>
      <button className="shopping-row__remove" onClick={onRemove}>
        <X size={16} />
      </button>
    </div>
  );
}
