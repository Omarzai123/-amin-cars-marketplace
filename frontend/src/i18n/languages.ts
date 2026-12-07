export type Language = 'en' | 'ps' | 'fa';

export const LANGUAGES: Array<{ code: Language; label: string; dir: 'ltr' | 'rtl' }> = [
  { code: 'en', label: 'English', dir: 'ltr' },
  { code: 'ps', label: 'پښتو', dir: 'rtl' },
  { code: 'fa', label: 'دری', dir: 'rtl' },
];

export const LANGUAGE_STORAGE_KEY = 'amin-cars.language';

export function isRtl(language: Language): boolean {
  return language === 'ps' || language === 'fa';
}

export function directionFor(language: Language): 'ltr' | 'rtl' {
  return isRtl(language) ? 'rtl' : 'ltr';
}

export function getStoredLanguageSafe(): Language {
  try {
    const stored = window.localStorage.getItem(LANGUAGE_STORAGE_KEY);
    if (stored === 'en' || stored === 'ps' || stored === 'fa') return stored;
  } catch {
    /* ignore */
  }
  return 'en';
}