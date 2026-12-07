import { useEffect, useMemo, useState } from 'react';
import {
  Box,
  Button,
  Grid,
  MenuItem,
  Pagination,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { catalogApi } from '@/services/api/catalog';
import { listingsApi } from '@/services/api/listings';
import type { ListingSearchParams } from '@/types/api';
import { ListingCard } from '@/components/vehicles/ListingCard';
import { LoadingState } from '@/components/common/LoadingState';
import { ErrorState } from '@/components/common/ErrorState';
import { EmptyState } from '@/components/common/EmptyState';
import { toApiError } from '@/services/api/client';

interface FilterState {
  makeId: string;
  modelId: string;
  fuelType: string;
  transmission: string;
  color: string;
  minYear: string;
  maxYear: string;
  minPrice: string;
  maxPrice: string;
  province: string;
}

const EMPTY: FilterState = {
  makeId: '',
  modelId: '',
  fuelType: '',
  transmission: '',
  color: '',
  minYear: '',
  maxYear: '',
  minPrice: '',
  maxPrice: '',
  province: '',
};

export function ListingsPage() {
  const { t } = useTranslation();
  const [filters, setFilters] = useState<FilterState>(EMPTY);
  const [page, setPage] = useState(0);
  const [sortBy, setSortBy] = useState('publishedAt');
  const [sortDir, setSortDir] = useState<'ASC' | 'DESC'>('DESC');

  const makesQuery = useQuery({ queryKey: ['catalog', 'makes'], queryFn: () => catalogApi.makes() });
  const modelsQuery = useQuery({
    queryKey: ['catalog', 'models', filters.makeId],
    queryFn: () => catalogApi.models(Number(filters.makeId)),
    enabled: filters.makeId !== '',
  });

  useEffect(() => {
    setFilters((prev) => ({ ...prev, modelId: '' }));
  }, [filters.makeId]);

  const params = useMemo<ListingSearchParams>(() => {
    const base: ListingSearchParams = { page, size: 12, sortBy, sortDir };
    if (filters.makeId) base.makeId = Number(filters.makeId);
    if (filters.modelId) base.modelId = Number(filters.modelId);
    if (filters.fuelType) base.fuelType = filters.fuelType;
    if (filters.transmission) base.transmission = filters.transmission;
    if (filters.color) base.color = filters.color;
    if (filters.minYear) base.minYear = Number(filters.minYear);
    if (filters.maxYear) base.maxYear = Number(filters.maxYear);
    if (filters.minPrice) base.minPrice = Number(filters.minPrice);
    if (filters.maxPrice) base.maxPrice = Number(filters.maxPrice);
    if (filters.province) base.province = filters.province;
    return base;
  }, [filters, page, sortBy, sortDir]);

  const listingsQuery = useQuery({
    queryKey: ['listings', 'search', params],
    queryFn: () => listingsApi.search(params),
  });

  const update = (key: keyof FilterState) => (event: React.ChangeEvent<HTMLInputElement>) => {
    setFilters((prev) => ({ ...prev, [key]: event.target.value }));
  };

  const apply = () => setPage(0);

  return (
    <Box>
      <Typography variant="h2" sx={{ mb: 3 }}>
        {t('listings.heading')}
      </Typography>

      <Grid container spacing={3}>
        <Grid item xs={12} md={3}>
          <Stack component="aside" spacing={2} sx={{ p: 2, bgcolor: 'paper', borderRadius: 3 }}>
            <Typography variant="h3">{t('listings.filters')}</Typography>
            <TextField
              select
              label={t('listings.make')}
              value={filters.makeId}
              onChange={update('makeId')}
              fullWidth
            >
              <MenuItem value="">{t('common.clear')}</MenuItem>
              {(makesQuery.data ?? []).map((make) => (
                <MenuItem key={make.id} value={make.id}>
                  {make.nameEn}
                </MenuItem>
              ))}
            </TextField>
            <TextField
              select
              label={t('listings.model')}
              value={filters.modelId}
              onChange={update('modelId')}
              fullWidth
              disabled={!filters.makeId}
            >
              <MenuItem value="">{t('common.clear')}</MenuItem>
              {(modelsQuery.data ?? []).map((model) => (
                <MenuItem key={model.id} value={model.id}>
                  {model.nameEn}
                </MenuItem>
              ))}
            </TextField>
            <TextField label={t('listings.fuelType')} value={filters.fuelType} onChange={update('fuelType')} fullWidth />
            <TextField label={t('listings.transmission')} value={filters.transmission} onChange={update('transmission')} fullWidth />
            <TextField label={t('listings.color')} value={filters.color} onChange={update('color')} fullWidth />
            <Stack direction="row" spacing={1}>
              <TextField label={t('listings.minYear')} type="number" value={filters.minYear} onChange={update('minYear')} fullWidth />
              <TextField label={t('listings.maxYear')} type="number" value={filters.maxYear} onChange={update('maxYear')} fullWidth />
            </Stack>
            <Stack direction="row" spacing={1}>
              <TextField label={t('listings.minPrice')} type="number" value={filters.minPrice} onChange={update('minPrice')} fullWidth />
              <TextField label={t('listings.maxPrice')} type="number" value={filters.maxPrice} onChange={update('maxPrice')} fullWidth />
            </Stack>
            <TextField label={t('listings.province')} value={filters.province} onChange={update('province')} fullWidth />
            <Stack direction="row" spacing={1}>
              <Button variant="contained" onClick={apply} fullWidth>
                {t('common.apply')}
              </Button>
              <Button
                variant="outlined"
                onClick={() => {
                  setFilters(EMPTY);
                  setPage(0);
                }}
              >
                {t('common.clear')}
              </Button>
            </Stack>
          </Stack>
        </Grid>

        <Grid item xs={12} md={9}>
          <Stack direction="row" spacing={2} sx={{ mb: 2 }} alignItems="center">
            <TextField
              select
              label={t('listings.sort')}
              value={`${sortBy}:${sortDir}`}
              onChange={(e) => {
                const [by, dir] = e.target.value.split(':');
                setSortBy(by ?? 'publishedAt');
                setSortDir(dir === 'ASC' ? 'ASC' : 'DESC');
                setPage(0);
              }}
              sx={{ minWidth: 200 }}
            >
              <MenuItem value="publishedAt:DESC">{t('home.latest')}</MenuItem>
              <MenuItem value="priceAmount:ASC">{t('listings.minPrice')}</MenuItem>
              <MenuItem value="priceAmount:DESC">{t('listings.maxPrice')}</MenuItem>
              <MenuItem value="createdAt:DESC">{t('home.latest')}</MenuItem>
            </TextField>
            {listingsQuery.data && (
              <Typography color="text.secondary">
                {t('listings.results', { count: listingsQuery.data.totalElements })}
              </Typography>
            )}
          </Stack>

          {listingsQuery.isLoading && <LoadingState />}
          {listingsQuery.isError && <ErrorState error={toApiError(listingsQuery.error)} onRetry={() => listingsQuery.refetch()} />}
          {listingsQuery.data && listingsQuery.data.content.length === 0 && <EmptyState message={t('listings.empty')} />}
          {listingsQuery.data && listingsQuery.data.content.length > 0 && (
            <Grid container spacing={3}>
              {listingsQuery.data.content.map((listing) => (
                <Grid key={listing.id} item xs={12} sm={6}>
                  <ListingCard listing={listing} />
                </Grid>
              ))}
            </Grid>
          )}

          {listingsQuery.data && listingsQuery.data.totalPages > 1 && (
            <Stack alignItems="center" sx={{ mt: 4 }}>
              <Pagination
                count={listingsQuery.data.totalPages}
                page={page + 1}
                onChange={(_, value) => setPage(value - 1)}
                color="primary"
              />
            </Stack>
          )}
        </Grid>
      </Grid>
    </Box>
  );
}