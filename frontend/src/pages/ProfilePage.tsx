import { useEffect, useState } from 'react';
import { Button, Chip, Container, Stack, TextField, Typography } from '@mui/material';
import { useTranslation } from 'react-i18next';
import { useAuth } from '@/contexts/AuthContext';
import { usersApi } from '@/services/api/users';
import { useToast } from '@/components/common/ToastContext';
import { toApiError } from '@/services/api/client';

export function ProfilePage() {
  const { t } = useTranslation();
  const { user, refresh } = useAuth();
  const { show } = useToast();
  const [fullName, setFullName] = useState(user?.fullName ?? '');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    setFullName(user?.fullName ?? '');
  }, [user?.fullName]);

  const onSave = async () => {
    setSaving(true);
    try {
      await usersApi.updateMe(fullName);
      await refresh();
      show(t('profile.update'), 'success');
    } catch (error) {
      show(toApiError(error).message || t('errors.generic'), 'error');
    } finally {
      setSaving(false);
    }
  };

  if (!user) return null;

  return (
    <Container maxWidth="sm">
      <Typography variant="h2" sx={{ mb: 3 }}>
        {t('profile.heading')}
      </Typography>
      <Stack spacing={2}>
        <TextField label={t('auth.fullName')} value={fullName} onChange={(e) => setFullName(e.target.value)} fullWidth />
        <TextField label={t('auth.email')} value={user.email} fullWidth disabled />
        <TextField label={t('auth.phone')} value={user.phone ?? '—'} fullWidth disabled />
        <Stack direction="row" spacing={1} alignItems="center">
          <Typography color="text.secondary">{t('profile.status')}:</Typography>
          <Chip size="small" label={user.status} color={user.status === 'ACTIVE' ? 'success' : 'default'} />
        </Stack>
        <Button variant="contained" onClick={onSave} disabled={saving}>
          {t('profile.update')}
        </Button>
      </Stack>
    </Container>
  );
}