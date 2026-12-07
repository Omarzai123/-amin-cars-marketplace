import { Container, Grid, Typography } from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { listingsApi } from '@/services/api/listings';
import { ListingCard } from '@/components/vehicles/ListingCard';
import { LoadingState } from '@/components/common/LoadingState';
import { ErrorState } from '@/components/common/ErrorState';
import { EmptyState } from '@/components/common/EmptyState';
import { toApiError } from '@/services/api/client';

export function MyListingsPage() {
  const { t } = useTranslation();
  const query = useQuery({
    queryKey: ['listings', 'mine'],
    queryFn: () => listingsApi.myListings(0, 20),
  });

  return (
    <Container maxWidth="lg">
      <Typography variant="h2" sx={{ mb: 3 }}>
        {t('myListings.heading')}
      </Typography>
      {query.isLoading && <LoadingState />}
      {query.isError && <ErrorState error={toApiError(query.error)} onRetry={() => query.refetch()} />}
      {query.data && query.data.content.length === 0 && <EmptyState message={t('myListings.empty')} />}
      {query.data && query.data.content.length > 0 && (
        <Grid container spacing={3}>
          {query.data.content.map((listing) => (
            <Grid key={listing.id} item xs={12} sm={6} md={4}>
              <ListingCard listing={listing} />
            </Grid>
          ))}
        </Grid>
      )}
    </Container>
  );
}