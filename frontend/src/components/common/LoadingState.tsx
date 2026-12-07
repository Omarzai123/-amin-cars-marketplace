import { Box, CircularProgress } from '@mui/material';
import { useTranslation } from 'react-i18next';

export function LoadingState({ label }: { label?: string }) {
  const { t } = useTranslation();
  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 1, py: 6 }}>
      <CircularProgress />
      <Box component="span" sx={{ color: 'text.secondary' }}>
        {label ?? t('common.loading')}
      </Box>
    </Box>
  );
}