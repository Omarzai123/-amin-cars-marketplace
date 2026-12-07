import { createTheme, type Theme } from '@mui/material/styles';

export const COLORS = {
  primary: '#0B3D91',
  primaryDark: '#082C6B',
  secondary: '#F5A623',
  secondaryDark: '#D88910',
  background: '#F7F8FA',
  paper: '#FFFFFF',
  text: '#1A1A1A',
  textSecondary: '#5A5A5A',
  border: '#E2E5EA',
  success: '#2E7D32',
  error: '#C62828',
  warning: '#ED6C02',
} as const;

export function buildTheme(direction: 'ltr' | 'rtl'): Theme {
  return createTheme({
    direction,
    palette: {
      mode: 'light',
      primary: { main: COLORS.primary, dark: COLORS.primaryDark },
      secondary: { main: COLORS.secondary, dark: COLORS.secondaryDark },
      background: { default: COLORS.background, paper: COLORS.paper },
      text: { primary: COLORS.text, secondary: COLORS.textSecondary },
      success: { main: COLORS.success },
      error: { main: COLORS.error },
      warning: { main: COLORS.warning },
    },
    shape: { borderRadius: 10 },
    typography: {
      fontFamily: '"Segoe UI", Tahoma, "Noto Naskh Arabic", Arial, sans-serif',
      h1: { fontSize: '2rem', fontWeight: 700 },
      h2: { fontSize: '1.6rem', fontWeight: 700 },
      h3: { fontSize: '1.3rem', fontWeight: 600 },
      button: { textTransform: 'none', fontWeight: 600 },
    },
    components: {
      MuiButton: { defaultProps: { disableElevation: true }, styleOverrides: { root: { borderRadius: 10 } } },
      MuiPaper: { styleOverrides: { root: { backgroundImage: 'none' } } },
      MuiCard: { styleOverrides: { root: { borderRadius: 14 } } },
    },
  });
}