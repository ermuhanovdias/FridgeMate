import { createContext, useCallback, useContext, useEffect, useLayoutEffect, useMemo, useState } from 'react';
import { translations } from '../i18n/translations';

const STORAGE_LANG = 'fridgemate_admin_lang';
const STORAGE_TITLE = 'fridgemate_admin_site_title';
const STORAGE_THEME = 'fridgemate_admin_theme';

const PreferencesContext = createContext(null);

const DEFAULT_TITLE = 'FridgeMate';

function applyThemeClass(theme) {
  const root = document.documentElement;
  if (theme === 'light') {
    root.classList.add('theme-light');
  } else {
    root.classList.remove('theme-light');
  }
}

export function PreferencesProvider({ children }) {
  const [language, setLanguageState] = useState(() => {
    const v = localStorage.getItem(STORAGE_LANG);
    return v === 'ru' || v === 'en' || v === 'kk' ? v : 'kk';
  });
  const [siteTitle, setSiteTitleState] = useState(
    () => (localStorage.getItem(STORAGE_TITLE) || '').trim() || DEFAULT_TITLE
  );
  const [theme, setThemeState] = useState(() => {
    const v = localStorage.getItem(STORAGE_THEME);
    return v === 'light' ? 'light' : 'dark';
  });

  useEffect(() => {
    document.documentElement.lang = language === 'kk' ? 'kk' : language === 'ru' ? 'ru' : 'en';
  }, [language]);

  useLayoutEffect(() => {
    applyThemeClass(theme);
  }, [theme]);

  const setLanguage = useCallback((lang) => {
    if (lang !== 'kk' && lang !== 'ru' && lang !== 'en') return;
    setLanguageState(lang);
    localStorage.setItem(STORAGE_LANG, lang);
  }, []);

  const setSiteTitle = useCallback((title) => {
    const trimmed = (title || '').trim().slice(0, 48) || DEFAULT_TITLE;
    setSiteTitleState(trimmed);
    localStorage.setItem(STORAGE_TITLE, trimmed);
  }, []);

  const setTheme = useCallback((next) => {
    const v = next === 'light' ? 'light' : 'dark';
    setThemeState(v);
    localStorage.setItem(STORAGE_THEME, v);
  }, []);

  const t = useCallback(
    (key, params = {}) => {
      const pack = translations[language] || translations.kk;
      let str = pack[key] ?? translations.kk[key] ?? key;
      if (params && typeof params === 'object') {
        Object.entries(params).forEach(([k, val]) => {
          str = String(str).split(`{${k}}`).join(String(val));
        });
      }
      return str;
    },
    [language]
  );

  const displayTitle = siteTitle.trim() || DEFAULT_TITLE;

  useEffect(() => {
    document.title = t('doc_title', { 0: displayTitle });
  }, [language, displayTitle, t]);

  const value = useMemo(
    () => ({
      language,
      setLanguage,
      siteTitle: displayTitle,
      setSiteTitle,
      theme,
      setTheme,
      t,
    }),
    [language, setLanguage, displayTitle, setSiteTitle, theme, setTheme, t]
  );

  return <PreferencesContext.Provider value={value}>{children}</PreferencesContext.Provider>;
}

export function usePreferences() {
  const ctx = useContext(PreferencesContext);
  if (!ctx) {
    throw new Error('usePreferences must be used within PreferencesProvider');
  }
  return ctx;
}
