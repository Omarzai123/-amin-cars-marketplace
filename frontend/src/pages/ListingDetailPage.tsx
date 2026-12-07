import { Link as RouterLink, useParams } from 'react-router-dom';
import { Box, Button, Chip, Divider, Grid, Stack, Typography } from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { ArrowLeft } from 'lucide-react';
import { listingsApi } from '@/services/api/listings';
import { LoadingState } from '@/components/common/LoadingState';
import { ErrorState } from '@/components/common/ErrorState';
import { EmptyState } from '@/components/common/EmptyState';
import { toApiError } from '@/services/api/client';
import { formatMileage, formatPrice } from '@/utils/format';

export function ListingDetailPage() {
  const { id } = useParams<{ id: string }>();
  const { t } = useTranslation();
  const listingId = Number(id);
  const query = useQuery({
    queryKey: ['listings', 'detail', listingId],
    queryFn: () => listingsApi.detail(listingId),
    enabled: Number.isFinite(listingId),
  });

  if (query.isLoading) return <LoadingState />;
  if (query.isError) return <ErrorState error={toApiError(query.error)} />;
  if (!query.data) return <EmptyState message={t('errors.notFound')} />;

  const listing = query.data;
  const vehicle = listing.vehicle;

  return (
    <Box>
      <Button startIcon={<ArrowLeft size={18} />} component={RouterLink} to="/listings" sx={{ mb: 3 }}>
        {t('common.back')}
      </Button>

      <Grid container spacing={4}>
        <Grid item xs={12} md={7}>
          <Box sx={{ height: 320, bgcolor: 'grey.200', borderRadius: 3, display: 'flex', alignItems: 'center', justifyContent: 'center', mb: 3 }}>
            <Typography color="text.secondary">{vehicle ? `${vehicle.year} ${vehicle.color}` : '—'}</Typography>
          </Box>
          <Typography variant="h2" sx={{ mb: 1 }}>
            {listing.title}
          </Typography>
          <Stack direction="row" spacing={1} sx={{ mb: 3 }}>
            <Chip label={listing.status} color={listing.status === 'PUBLISHED' ? 'success' : 'default'} />
            {listing.negotiable && <Chip label={t('detail.negotiable')} variant="outlined" />}
          </Stack>

          <Typography variant="h3" sx={{ mb: 2 }}>
            {t('detail.description')}
          </Typography>
          <Typography sx={{ whiteSpace: 'pre-wrap', mb: 4 }}>
            {listing.description || '—'}
          </Typography>
        </Grid>

        <Grid item xs={12} md={5}>
          <Box sx={{ p: 3, bgcolor: 'paper', borderRadius: 3, boxShadow: 1 }}>
            <Typography variant="h3" color="primary" sx={{ mb: 1 }}>
              {formatPrice(listing.priceAmount, listing.currency)}
            </Typography>
            {listing.negotiable && (
              <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                {t('detail.negotiable')}
              </Typography>
            )}
            <Divider sx={{ my: 2 }} />
            <Typography variant="h3" sx={{ mb: 2 }}>
              {t('detail.specifications')}
            </Typography>
            {vehicle && (
              <Stack spacing={1.5}>
                <Spec label={t('detail.year')} value={String(vehicle.year)} />
                <Spec label={t('listings.make')} value={String(vehicle.makeId)} />
                <Spec label={t('listings.model')} value={String(vehicle.modelId)} />
                <Spec label={t('detail.engine')} value={vehicle.engine} />
                <Spec label={t('listings.transmission')} value={vehicle.transmission} />
                <Spec label={t('listings.fuelType')} value={vehicle.fuelType} />
                <Spec label={t('detail.mileage')} value={formatMileage(vehicle.mileageKm)} />
                <Spec label={t('listings.color')} value={vehicle.color} />
                {vehicle.vin && <Spec label={t('detail.vin')} value={vehicle.vin} />}
              </Stack>
            )}
            <Divider sx={{ my: 2 }} />
            <Spec label={t('detail.location')} value={listing.province ?? '—'} />
            <Divider sx={{ my: 2 }} />
            <Typography variant="h3" sx={{ mb: 1 }}>
              {t('detail.seller')}
            </Typography>
            <Typography sx={{ mb: 1 }}>{listing.seller.fullName}</Typography>
            {listing.seller.dealerVerified && <Chip size="small" color="success" label={t('detail.verified')} />}
          </Box>
        </Grid>
      </Grid>
    </Box>
  );
}

function Spec({ label, value }: { label: string; value: string }) {
  return (
    <Stack direction="row" justifyContent="space-between">
      <Typography color="text.secondary">{label}</Typography>
      <Typography>{value}</Typography>
    </Stack>
  );
}