import { Link as RouterLink } from 'react-router-dom';
import { Box, Button, Container, Grid, Stack, Typography } from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { listingsApi } from '@/services/api/listings';
import { ListingCard } from '@/components/vehicles/ListingCard';
import { LoadingState } from '@/components/common/LoadingState';
import { ErrorState } from '@/components/common/ErrorState';
import { EmptyState } from '@/components/common/EmptyState';
import { toApiError } from '@/services/api/client';

export function HomePage() {
  const { t } = useTranslation();
  const featured = useQuery({
    queryKey: ['listings', 'featured'],
    queryFn: () => listingsApi.search({ status: 'PUBLISHED', size: 4, sortBy: 'publishedAt', sortDir: 'DESC' }),
  });
  const latest = useQuery({
    queryKey: ['listings', 'latest'],
    queryFn: () => listingsApi.search({ status: 'PUBLISHED', size: 8, sortBy: 'createdAt', sortDir: 'DESC' }),
  });

  return (
    <Box>
      <Box
        sx={{
          bgcolor: 'primary.main',
          color: 'white',
          py: { xs: 8, md: 12 },
          borderRadius: 4,
          px: { xs: 3, md: 8 },
          mb: 6,
        }}
      >
        <Container maxWidth="lg" disableGutters>
          <Typography variant="h1" sx={{ mb: 2, maxWidth: '18ch' }}>
            {t('home.heroTitle')}
          </Typography>
          <Typography sx={{ mb: 4, opacity: 0.9, maxWidth: '50ch' }}>{t('home.heroSubtitle')}</Typography>
          <Button variant="contained" color="secondary" size="large" component={RouterLink} to="/listings">
            {t('home.browseListings')}
          </Button>
        </Container>
      </Box>

      <Container maxWidth="lg">
        <Section title={t('home.featured')} query={featured} />
        <Section title={t('home.latest')} query={latest} />
      </Container>
    </Box>
  );
}

function Section({
  title,
  query,
}: {
  title: string;
  query: ReturnType<typeof useQuery<{ content: import('@/types/api').ListingView[] }>>;
}) {
  const { t } = useTranslation();
  return (
    <Stack sx={{ mb: 6 }}>
      <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 2 }}>
        <Typography variant="h2">{title}</Typography>
        <Button component={RouterLink} to="/listings">
          {t('common.viewAll')}
        </Button>
      </Stack>
      {query.isLoading && <LoadingState />}
      {query.isError && <ErrorState error={toApiError(query.error)} onRetry={() => query.refetch()} />}
      {query.data && query.data.content.length === 0 && <EmptyState message={t('listings.empty')} />}
      {query.data && query.data.content.length > 0 && (
        <Grid container spacing={3}>
          {query.data.content.map((listing) => (
            <Grid key={listing.id} item xs={12} sm={6} md={3}>
              <ListingCard listing={listing} />
            </Grid>
          ))}
        </Grid>
      )}
    </Stack>
  );
}