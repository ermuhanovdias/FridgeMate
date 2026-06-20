import {
  addDoc,
  collection,
  deleteDoc,
  doc,
  getDocs,
  onSnapshot,
  query,
  updateDoc,
  where,
  writeBatch,
} from 'firebase/firestore';
import { db } from '../config/firebase';

const shoppingCol = collection(db, 'shopping_list');

export function subscribeShoppingList(userId, callback) {
  if (!userId) {
    callback([]);
    return () => {};
  }
  const q = query(shoppingCol, where('userId', '==', userId));
  return onSnapshot(
    q,
    (snap) => callback(snap.docs.map((d) => ({ id: d.id, ...d.data() }))),
    () => callback([])
  );
}

export async function addItem(userId, ingredient, quantity) {
  await addDoc(shoppingCol, {
    userId,
    ingredient,
    quantity,
    checked: false,
    recipeTitle: '',
    groupId: '',
  });
}

export async function updateChecked(itemId, checked) {
  await updateDoc(doc(db, 'shopping_list', itemId), { checked });
}

export async function removeItem(itemId) {
  await deleteDoc(doc(db, 'shopping_list', itemId));
}

export async function addIngredients(userId, recipeTitle, ingredients) {
  if (!ingredients?.length) return;
  const groupId = crypto.randomUUID();
  for (const ing of ingredients) {
    await addDoc(shoppingCol, {
      userId,
      ingredient: ing.name,
      quantity: ing.quantity,
      checked: false,
      recipeTitle,
      groupId,
    });
  }
}

export async function removeGroup(groupId) {
  const q = query(shoppingCol, where('groupId', '==', groupId));
  const snap = await getDocs(q);
  if (snap.empty) return;
  const batch = writeBatch(db);
  snap.docs.forEach((d) => batch.delete(d.ref));
  await batch.commit();
}

export async function removeAllItems(userId) {
  while (true) {
    const q = query(shoppingCol, where('userId', '==', userId));
    const snap = await getDocs(q);
    if (snap.empty) break;
    const batch = writeBatch(db);
    snap.docs.forEach((d) => batch.delete(d.ref));
    await batch.commit();
  }
}
