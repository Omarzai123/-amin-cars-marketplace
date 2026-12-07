import { useState } from 'react';
import { Link as RouterLink, useNavigate } from 'react-router-dom';
import { Box, Button, Container, Stack, TextField, Typography } from '@mui/material';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useTranslation } from 'react-i18next';
import { useAuth } from '@/contexts/AuthContext';
import { useToast } from '@/components/common/ToastContext';
import { toApiError } from '@/services/api/client';

const schema = z.object({
  fullName: z.string().min(1, 'validation.fullNameRequired'),
  email: z.string().min(1, 'validation.emailRequired').email('validation.emailInvalid'),
  phone: z.string().optional(),
  password: z.string().min(8, 'validation.passwordRequired'),
});
type RegisterValues = z.infer<typeof schema>;

export function RegisterPage() {
  const { t } = useTranslation();
  const { register: registerAccount } = useAuth();
  const { show } = useToast();
  const navigate = useNavigate();
  const [submitting, setSubmitting] = useState(false);

  const { register, handleSubmit, formState } = useForm<RegisterValues>({
    resolver: zodResolver(schema),
  });

  const onSubmit = handleSubmit(async (values) => {
    setSubmitting(true);
    try {
      await registerAccount({
        fullName: values.fullName,
        email: values.email,
        password: values.password,
        phone: values.phone || undefined,
      });
      navigate('/', { replace: true });
    } catch (error) {
      show(toApiError(error).message || t('errors.generic'), 'error');
    } finally {
      setSubmitting(false);
    }
  });

  const fieldError = (name: keyof RegisterValues) =>
    formState.errors[name] ? t(formState.errors[name]?.message ?? '') : undefined;

  return (
    <Container maxWidth="xs">
      <Box sx={{ mt: 8 }}>
        <Typography variant="h2" align="center" sx={{ mb: 4 }}>
          {t('auth.registerTitle')}
        </Typography>
        <Stack component="form" spacing={2} onSubmit={onSubmit}>
          <TextField label={t('auth.fullName')} fullWidth {...register('fullName')} error={!!formState.errors.fullName} helperText={fieldError('fullName')} />
          <TextField label={t('auth.email')} type="email" fullWidth {...register('email')} error={!!formState.errors.email} helperText={fieldError('email')} />
          <TextField label={t('auth.phone')} fullWidth {...register('phone')} error={!!formState.errors.phone} helperText={fieldError('phone')} />
          <TextField label={t('auth.password')} type="password" fullWidth {...register('password')} error={!!formState.errors.password} helperText={fieldError('password')} />
          <Button type="submit" variant="contained" size="large" fullWidth disabled={submitting}>
            {t('auth.registerSubmit')}
          </Button>
          <Typography align="center" color="text.secondary">
            {t('auth.hasAccount')}{' '}
            <Button component={RouterLink} to="/login" size="small">
              {t('nav.login')}
            </Button>
          </Typography>
        </Stack>
      </Box>
    </Container>
  );
}