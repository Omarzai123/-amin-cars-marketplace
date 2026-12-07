import { CssBaseline, ThemeProvider } from '@mui/material';
import { QueryClientProvider } from '@tanstack/react-query';
import { BrowserRouter } from 'react-router-dom';
import { useMemo } from 'react';
import { LanguageProvider, useLanguage } from '@/contexts/LanguageContext';
import { AuthProvider } from '@/contexts/AuthContext';
import { ToastProvider } from '@/components/common/ToastContext';
import { buildTheme } from '@/theme/theme';
import { queryClient } from '@/services/queryClient';
import { AppRoutes } from '@/routes/AppRoutes';

function ThemedApp() {
  const { dir } = useLanguage();
  const theme = useMemo(() => buildTheme(dir), [dir]);
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <QueryClientProvider client={queryClient}>
        <ToastProvider>
          <BrowserRouter>
            <AppRoutes />
          </BrowserRouter>
        </ToastProvider>
      </QueryClientProvider>
    </ThemeProvider>
  );
}

export default function App() {
  return (
    <LanguageProvider>
      <AuthProvider>
        <ThemedApp />
      </AuthProvider>
    </LanguageProvider>
  );
}