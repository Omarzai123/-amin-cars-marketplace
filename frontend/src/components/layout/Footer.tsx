import { Box, Container, Typography } from '@mui/material';
import { Link as RouterLink } from 'react-router-dom';
import { useTranslation } from 'react-i18next';

export function Footer() {
  const { t } = useTranslation();
  return (
    <Box component="footer" sx={{ mt: 8, py: 4, bgcolor: 'primary.dark', color: 'white' }}>
      <Container sx={{ display: 'flex', flexDirection: { xs: 'column', sm: 'row' }, gap: 2, justifyContent: 'space-between' }}>
        <Box>
          <Typography variant="h3" sx={{ fontSize: '1.1rem', mb: 0.5 }}>
            {t('app.name')}
          </Typography>
          <Typography variant="body2" sx={{ opacity: 0.8 }}>
            {t('app.tagline')}
          </Typography>
        </Box>
        <Box sx={{ display: 'flex', gap: 2, flexWrap: 'wrap' }}>
          <Typography component={RouterLink} to="/listings" variant="body2" sx={{ color: 'inherit', textDecoration: 'none' }}>
            {t('nav.listings')}
          </Typography>
          <Typography component={RouterLink} to="/login" variant="body2" sx={{ color: 'inherit', textDecoration: 'none' }}>
            {t('nav.login')}
          </Typography>
          <Typography component={RouterLink} to="/register" variant="body2" sx={{ color: 'inherit', textDecoration: 'none' }}>
            {t('nav.register')}
          </Typography>
        </Box>
      </Container>
    </Box>
  );
}