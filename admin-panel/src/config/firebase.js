import { initializeApp } from "firebase/app";
import { getFirestore } from "firebase/firestore";

// TODO: Firebase веб-қолданба конфигін осы жерге қойыңыз
export const firebaseConfig = {
  apiKey: "AIzaSyCUll1SG5dt6kKa1Wew9V3l1zEq3pEZFDM",
  authDomain: "fridgemate-e5953.firebaseapp.com",
  projectId: "fridgemate-e5953",
  storageBucket: "fridgemate-e5953.firebasestorage.app",
  messagingSenderId: "REPLACE_WITH_SENDER_ID",
  appId: "REPLACE_WITH_APP_ID"
};

// Firebase іске қосу
const app = initializeApp(firebaseConfig);
export const db = getFirestore(app);
