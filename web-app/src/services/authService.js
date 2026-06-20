import {
  createUserWithEmailAndPassword,
  onAuthStateChanged,
  sendPasswordResetEmail,
  signInWithEmailAndPassword,
  signOut,
  updateProfile,
} from 'firebase/auth';
import { doc, setDoc } from 'firebase/firestore';
import { auth, db } from '../config/firebase';

export function subscribeAuth(callback) {
  return onAuthStateChanged(auth, callback);
}

export async function signIn(email, password) {
  const result = await signInWithEmailAndPassword(auth, email, password);
  return result.user;
}

export async function register(email, password) {
  const result = await createUserWithEmailAndPassword(auth, email, password);
  const user = result.user;
  await setDoc(doc(db, 'users', user.uid), {
    email,
    displayName: 'Пользователь',
    status: 'Кулинар',
    notificationsEnabled: true,
    languageCode: 'ru',
    privacyLevel: 'standard',
    createdAt: Date.now(),
    updatedAt: Date.now(),
  });
  return user;
}

export async function resetPassword(email) {
  await sendPasswordResetEmail(auth, email);
}

export async function updateDisplayName(name) {
  const user = auth.currentUser;
  if (!user) throw new Error('Not signed in');
  await updateProfile(user, { displayName: name.trim() });
}

export function logOut() {
  return signOut(auth);
}

export function getCurrentUser() {
  return auth.currentUser;
}
