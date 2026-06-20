import { doc, onSnapshot, setDoc, updateDoc } from 'firebase/firestore';
import { db } from '../config/firebase';

export function subscribeProfile(userId, callback) {
  if (!userId) {
    callback(null);
    return () => {};
  }
  const ref = doc(db, 'users', userId);
  return onSnapshot(
    ref,
    (snap) => {
      if (!snap.exists()) {
        callback(null);
        return;
      }
      callback({ userId, ...snap.data() });
    },
    () => callback(null)
  );
}

export async function updateProfile(userId, data) {
  const ref = doc(db, 'users', userId);
  await updateDoc(ref, { ...data, updatedAt: Date.now() });
}

export async function ensureProfile(userId, email) {
  const ref = doc(db, 'users', userId);
  await setDoc(
    ref,
    {
      email,
      displayName: 'Пользователь',
      status: 'Кулинар',
      notificationsEnabled: true,
      languageCode: 'ru',
      privacyLevel: 'standard',
      updatedAt: Date.now(),
    },
    { merge: true }
  );
}
