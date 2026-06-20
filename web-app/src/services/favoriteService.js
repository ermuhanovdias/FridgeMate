import {
  addDoc,
  collection,
  deleteDoc,
  doc,
  getDocs,
  onSnapshot,
  query,
  where,
} from 'firebase/firestore';
import { db } from '../config/firebase';

const favoritesCol = collection(db, 'favorites');

export function subscribeFavorites(userId, callback) {
  if (!userId) {
    callback([]);
    return () => {};
  }
  const q = query(favoritesCol, where('userId', '==', userId));
  return onSnapshot(
    q,
    (snap) => callback(snap.docs.map((d) => ({ id: d.id, ...d.data() }))),
    () => callback([])
  );
}

export async function addFavorite(userId, recipeId) {
  const ref = await addDoc(favoritesCol, { userId, recipeId });
  return ref.id;
}

export async function removeFavorite(favoriteId) {
  await deleteDoc(doc(db, 'favorites', favoriteId));
}

export async function getFavoriteId(userId, recipeId) {
  const q = query(
    favoritesCol,
    where('userId', '==', userId),
    where('recipeId', '==', recipeId)
  );
  const snap = await getDocs(q);
  return snap.docs[0]?.id ?? null;
}

export async function isFavorite(userId, recipeId) {
  return (await getFavoriteId(userId, recipeId)) !== null;
}
