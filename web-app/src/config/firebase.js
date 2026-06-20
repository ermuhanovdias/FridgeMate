import { initializeApp } from 'firebase/app';
import { getAuth } from 'firebase/auth';
import { getFirestore } from 'firebase/firestore';

export const firebaseConfig = {
  apiKey: 'AIzaSyCUll1SG5dt6kKa1Wew9V3l1zEq3pEZFDM',
  authDomain: 'fridgemate-e5953.firebaseapp.com',
  projectId: 'fridgemate-e5953',
  storageBucket: 'fridgemate-e5953.firebasestorage.app',
  messagingSenderId: '60595708344',
  appId: '1:60595708344:web:fridgemate-web',
};

const app = initializeApp(firebaseConfig);
export const auth = getAuth(app);
export const db = getFirestore(app);
