import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import en from './locales/en.json';
import ps from './locales/ps.json';
import fa from './locales/fa.json';
import { LANGUAGE_STORAGE_KEY, type Language } from './languages';

export const resources = {
  en: { translation: en },
  ps: { translation: ps },
  fa: { translation: fa },
} as const;

export function getStoredLanguage(): Language {
  try {
    const stored = window.localStorage.getItem(LANGUAGE_STORAGE_KEY);
    if (stored === 'en' || stored === 'ps' || stored === 'fa') return stored;
  } catch {
    /* ignore */
  }
  return 'en';
}

void i18n.use(initReactI18next).init({
  resources,
  lng: getStoredLanguage(),
  fallbackLng: 'en',
  interpolation: { escapeValue: false },
  returnNull: false,
});

export default i18n;