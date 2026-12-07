import { useState } from 'react';
import { Link as RouterLink, useLocation, useNavigate } from 'react-router-dom';
import { Box, Button, Container, Stack, TextField, Typography } from '@mui/material';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useTranslation } from 'react-i18next';
import { useAuth } from '@/contexts/AuthContext';
import { useToast } from '@/components/common/ToastContext';
import { toApiError } from '@/services/api/client';

const schema = z.object({
  email: z.string().min(1, 'validation.emailRequired').email('validation.emailInvalid'),
  password: z.string().min(1, 'validation.passwordRequired'),
});
type LoginValues = z.infer<typeof schema>;

export function LoginPage() {
  const { t } = useTranslation();
  const { login } = useAuth();
  const { show } = useToast();
  const navigate = useNavigate();
  const location = useLocation();
  const [submitting, setSubmitting] = useState(false);
  const from = (location.state as { from?: string } | null)?.from ?? '/';

  const { register, handleSubmit, formState } = useForm<LoginValues>({
    resolver: zodResolver(schema),
  });

  const onSubmit = handleSubmit(async (values) => {
    setSubmitting(true);
    try {
      await login(values);
      navigate(from, { replace: true });
    } catch (error) {
      show(toApiError(error).message || t('errors.generic'), 'error');
    } finally {
      setSubmitting(false);
    }
  });

  return (
    <Container maxWidth="xs">
      <Box sx={{ mt: 8 }}>
        <Typography variant="h2" align="center" sx={{ mb: 4 }}>
          {t('auth.loginTitle')}
        </Typography>
        <Stack component="form" spacing={2} onSubmit={onSubmit}>
          <TextField label={t('auth.email')} type="email" fullWidth {...register('email')} error={!!formState.errors.email} helperText={formState.errors.email && t(formState.errors.email.message ?? '')} />
          <TextField label={t('auth.password')} type="password" fullWidth {...register('password')} error={!!formState.errors.password} helperText={formState.errors.password && t(formState.errors.password.message ?? '')} />
          <Button type="submit" variant="contained" size="large" fullWidth disabled={submitting}>
            {t('auth.loginSubmit')}
          </Button>
          <Typography align="center" color="text.secondary">
            {t('auth.noAccount')}{' '}
            <Button component={RouterLink} to="/register" size="small">
              {t('nav.register')}
            </Button>
          </Typography>
        </Stack>
      </Box>
    </Container>
  );
}