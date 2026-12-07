import { useState } from 'react';
import { Box, Button, Container, Grid, Stack, Typography } from '@mui/material';
import { useMutation, useQuery, useQueryClient, useQueries } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Trash2 } from 'lucide-react';
import { favoritesApi } from '@/services/api/favorites';
import { listingsApi } from '@/services/api/listings';
import { LoadingState } from '@/components/common/LoadingState';
import { ErrorState } from '@/components/common/ErrorState';
import { EmptyState } from '@/components/common/EmptyState';
import { ConfirmDialog } from '@/components/common/ConfirmDialog';
import { useToast } from '@/components/common/ToastContext';
import { toApiError } from '@/services/api/client';
import { formatPrice } from '@/utils/format';

export function SavedPage() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const { show } = useToast();
  const [pendingRemove, setPendingRemove] = useState<number | null>(null);

  const favoritesQuery = useQuery({
    queryKey: ['favorites'],
    queryFn: () => favoritesApi.list(0, 50),
  });

  const listingQueries = useQueries({
    queries: (favoritesQuery.data?.content ?? []).map((favorite) => ({
      queryKey: ['listings', 'detail', favorite.listingId],
      queryFn: () => listingsApi.detail(favorite.listingId),
      enabled: favoritesQuery.isSuccess,
    })),
  });

  const removeMutation = useMutation({
    mutationFn: (listingId: number) => favoritesApi.remove(listingId),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['favorites'] });
      setPendingRemove(null);
    },
    onError: (error) => show(toApiError(error).message || t('errors.generic'), 'error'),
  });

  return (
    <Container maxWidth="lg">
      <Typography variant="h2" sx={{ mb: 3 }}>
        {t('saved.heading')}
      </Typography>

      {favoritesQuery.isLoading && <LoadingState />}
      {favoritesQuery.isError && <ErrorState error={toApiError(favoritesQuery.error)} onRetry={() => favoritesQuery.refetch()} />}
      {favoritesQuery.data && favoritesQuery.data.content.length === 0 && <EmptyState message={t('saved.empty')} />}

      {favoritesQuery.data && favoritesQuery.data.content.length > 0 && (
        <Grid container spacing={3}>
          {favoritesQuery.data.content.map((favorite, index) => {
            const listing = listingQueries[index]?.data;
            return (
              <Grid key={favorite.id} item xs={12} sm={6} md={4}>
                <Box sx={{ p: 2, bgcolor: 'paper', borderRadius: 3, boxShadow: 1 }}>
                  <Typography variant="h3" sx={{ mb: 1 }}>
                    {listing ? listing.title : '—'}
                  </Typography>
                  <Stack spacing={0.5} sx={{ mb: 2 }}>
                    <Typography variant="body2" color="text.secondary">
                      {listing ? formatPrice(listing.priceAmount, listing.currency) : ''}
                    </Typography>
                    {listing?.province && (
                      <Typography variant="body2" color="text.secondary">
                        {listing.province}
                      </Typography>
                    )}
                  </Stack>
                  <Button
                    color="error"
                    startIcon={<Trash2 size={16} />}
                    onClick={() => setPendingRemove(favorite.listingId)}
                  >
                    {t('common.delete')}
                  </Button>
                </Box>
              </Grid>
            );
          })}
        </Grid>
      )}

      <ConfirmDialog
        open={pendingRemove !== null}
        title={t('common.delete')}
        danger
        onCancel={() => setPendingRemove(null)}
        onConfirm={() => pendingRemove !== null && removeMutation.mutate(pendingRemove)}
      />
    </Container>
  );
}