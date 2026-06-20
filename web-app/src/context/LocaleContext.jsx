import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { getStrings } from '../i18n/translations';
import { recipeForLanguage } from '../data/recipeLocale';
import { useAuth } from './AuthContext';
import { subscribeProfile, updateProfile } from '../services/profileService';

const LocaleContext = createContext(null);
const STORAGE_KEY = 'fridgemate_lang';

export function LocaleProvider({ children }) {
  const { userId } = useAuth();
  const [languageCode, setLanguageCode] = useState(
    () => localStorage.getItem(STORAGE_KEY) || 'ru'
  );
  const [profileLang, setProfileLang] = useState(null);

  useEffect(() => {
    if (!userId) return;
    return subscribeProfile(userId, (profile) => {
      if (profile?.languageCode) {
        setProfileLang(profile.languageCode);
      }
    });
  }, [userId]);

  useEffect(() => {
    if (profileLang) {
      setLanguageCode(profileLang);
      localStorage.setItem(STORAGE_KEY, profileLang);
    }
  }, [profileLang]);

  const setLanguage = useCallback(
    async (code) => {
      setLanguageCode(code);
      localStorage.setItem(STORAGE_KEY, code);
      if (userId) {
        await updateProfile(userId, { languageCode: code });
      }
    },
    [userId]
  );

  const strings = useMemo(() => getStrings(languageCode), [languageCode]);

  const localizeRecipe = useCallback(
    (recipe) => (recipe ? recipeForLanguage(recipe, languageCode) : null),
    [languageCode]
  );

  const value = useMemo(
    () => ({
      languageCode,
      strings,
      setLanguage,
      localizeRecipe,
    }),
    [languageCode, strings, setLanguage, localizeRecipe]
  );

  return <LocaleContext.Provider value={value}>{children}</LocaleContext.Provider>;
}

export function useLocale() {
  const ctx = useContext(LocaleContext);
  if (!ctx) throw new Error('useLocale must be used within LocaleProvider');
  return ctx;
}
