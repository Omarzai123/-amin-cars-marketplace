import { Link as RouterLink } from 'react-router-dom';
import { Card, CardContent, CardMedia, Chip, Stack, Typography } from '@mui/material';
import { Fuel, MapPin, Gauge } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import type { ListingView } from '@/types/api';
import { formatMileage, formatPrice } from '@/utils/format';

export function ListingCard({ listing }: { listing: ListingView }) {
  const { t } = useTranslation();
  const vehicle = listing.vehicle;
  return (
    <Card
      component={RouterLink}
      to={`/listings/${listing.id}`}
      sx={{ textDecoration: 'none', transition: 'transform .15s, box-shadow .15s', '&:hover': { transform: 'translateY(-3px)', boxShadow: 6 } }}
    >
      <CardMedia
        component="div"
        sx={{ height: 180, bgcolor: 'grey.200', display: 'flex', alignItems: 'center', justifyContent: 'center' }}
      >
        <Typography color="text.secondary">{vehicle ? `${vehicle.year} ${vehicle.color}` : '—'}</Typography>
      </CardMedia>
      <CardContent>
        <Stack direction="row" justifyContent="space-between" alignItems="baseline" sx={{ mb: 1 }}>
          <Typography variant="h3" noWrap sx={{ maxWidth: '70%' }}>
            {listing.title}
          </Typography>
          <Chip size="small" label={listing.status} color={listing.status === 'PUBLISHED' ? 'success' : 'default'} />
        </Stack>
        <Typography variant="h2" color="primary" sx={{ fontSize: '1.15rem', mb: 1 }}>
          {formatPrice(listing.priceAmount, listing.currency)}
          {listing.negotiable && (
            <Typography component="span" variant="caption" color="text.secondary" sx={{ ml: 1 }}>
              ({t('detail.negotiable')})
            </Typography>
          )}
        </Typography>
        <Stack direction="row" spacing={2} sx={{ color: 'text.secondary', flexWrap: 'wrap' }}>
          {vehicle && (
            <>
              <Stack direction="row" spacing={0.5} alignItems="center">
                <Gauge size={16} />
                <Typography variant="caption">{formatMileage(vehicle.mileageKm)}</Typography>
              </Stack>
              <Stack direction="row" spacing={0.5} alignItems="center">
                <Fuel size={16} />
                <Typography variant="caption">{vehicle.fuelType}</Typography>
              </Stack>
            </>
          )}
          {listing.province && (
            <Stack direction="row" spacing={0.5} alignItems="center">
              <MapPin size={16} />
              <Typography variant="caption">{listing.province}</Typography>
            </Stack>
          )}
        </Stack>
      </CardContent>
    </Card>
  );
}