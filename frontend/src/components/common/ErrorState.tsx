import { Box, Button, Typography } from '@mui/material';
import { AlertTriangle } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import type { ApiError } from '@/types/api';

function messageFor(error: ApiError | null, t: (key: string) => string): string {
  if (!error) return t('errors.generic');
  switch (error.status) {
    case 401:
      return t('errors.unauthorized');
    case 403:
      return t('errors.forbidden');
    case 404:
      return t('errors.notFound');
    case 429:
      return t('errors.rateLimited');
    case 500:
    case 502:
    case 503:
      return t('errors.server');
    case 0:
      return t('errors.network');
    default:
      return error.message || t('errors.generic');
  }
}

export function ErrorState({
  error,
  onRetry,
}: {
  error: ApiError | null;
  onRetry?: () => void;
}) {
  const { t } = useTranslation();
  return (
    <Box sx={{ textAlign: 'center', py: 6, color: 'error.main' }}>
      <AlertTriangle size={44} strokeWidth={1.5} style={{ margin: '0 auto 12px' }} />
      <Typography sx={{ mb: 2 }}>{messageFor(error, t)}</Typography>
      {onRetry && (
        <Button variant="outlined" color="error" onClick={onRetry}>
          {t('common.retry')}
        </Button>
      )}
    </Box>
  );
}