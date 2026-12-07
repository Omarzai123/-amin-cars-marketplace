import { Link as RouterLink } from 'react-router-dom';
import { Box, Button, Container, Typography } from '@mui/material';
import { useTranslation } from 'react-i18next';

export function NotFoundPage() {
  const { t } = useTranslation();
  return (
    <Container maxWidth="sm">
      <Box sx={{ textAlign: 'center', py: 10 }}>
        <Typography variant="h1" sx={{ mb: 2 }}>
          404
        </Typography>
        <Typography sx={{ mb: 4 }}>{t('errors.notFound')}</Typography>
        <Button variant="contained" component={RouterLink} to="/">
          {t('nav.home')}
        </Button>
      </Box>
    </Container>
  );
}