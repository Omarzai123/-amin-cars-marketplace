import { useEffect, useState } from 'react';
import { Box, Button, Container, Grid, Paper, Stack, TextField, Typography } from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { messagingApi } from '@/services/api/messaging';
import type { Conversation } from '@/types/api';
import { LoadingState } from '@/components/common/LoadingState';
import { ErrorState } from '@/components/common/ErrorState';
import { EmptyState } from '@/components/common/EmptyState';
import { useToast } from '@/components/common/ToastContext';
import { toApiError } from '@/services/api/client';
import { formatDate } from '@/utils/format';

export function MessagingPage() {
  const { t } = useTranslation();
  const { show } = useToast();
  const queryClient = useQueryClient();
  const [selected, setSelected] = useState<Conversation | null>(null);
  const [content, setContent] = useState('');

  const conversationsQuery = useQuery({
    queryKey: ['conversations'],
    queryFn: () => messagingApi.conversations(0, 50),
  });

  useEffect(() => {
    if (!selected && conversationsQuery.data && conversationsQuery.data.content.length > 0) {
      setSelected(conversationsQuery.data.content[0] ?? null);
    }
  }, [conversationsQuery.data, selected]);

  const messagesQuery = useQuery({
    queryKey: ['conversations', selected?.id, 'messages'],
    queryFn: () => messagingApi.messages(selected!.id, 0, 50),
    enabled: selected !== null,
  });

  const sendMutation = useMutation({
    mutationFn: (text: string) => messagingApi.send(selected!.id, text),
    onSuccess: () => {
      setContent('');
      void queryClient.invalidateQueries({ queryKey: ['conversations', selected?.id, 'messages'] });
    },
    onError: (error) => show(toApiError(error).message || t('errors.generic'), 'error'),
  });

  return (
    <Container maxWidth="lg">
      <Typography variant="h2" sx={{ mb: 3 }}>
        {t('messages.heading')}
      </Typography>

      {conversationsQuery.isLoading && <LoadingState />}
      {conversationsQuery.isError && <ErrorState error={toApiError(conversationsQuery.error)} onRetry={() => conversationsQuery.refetch()} />}
      {conversationsQuery.data && conversationsQuery.data.content.length === 0 && <EmptyState message={t('messages.empty')} />}

      {conversationsQuery.data && conversationsQuery.data.content.length > 0 && (
        <Grid container spacing={2}>
          <Grid item xs={12} md={4}>
            <Stack spacing={1}>
              {conversationsQuery.data.content.map((conversation) => (
                <Paper
                  key={conversation.id}
                  onClick={() => setSelected(conversation)}
                  sx={{ p: 2, cursor: 'pointer', outline: selected?.id === conversation.id ? 2 : 0, outlineColor: 'primary.main' }}
                >
                  <Typography variant="h3" sx={{ fontSize: '1rem' }}>
                    {t('messages.heading')} #{conversation.id}
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    {formatDate(conversation.createdAt)}
                  </Typography>
                </Paper>
              ))}
            </Stack>
          </Grid>

          <Grid item xs={12} md={8}>
            {selected && (
              <Box sx={{ display: 'flex', flexDirection: 'column', height: 480 }}>
                <Box sx={{ flexGrow: 1, overflowY: 'auto', mb: 2 }}>
                  {messagesQuery.isLoading && <LoadingState />}
                  {messagesQuery.data && messagesQuery.data.content.length === 0 && (
                    <EmptyState message={t('messages.empty')} />
                  )}
                  <Stack spacing={1}>
                    {messagesQuery.data?.content.map((message) => (
                      <Paper key={message.id} sx={{ p: 1.5, bgcolor: 'grey.100' }}>
                        <Typography>{message.content}</Typography>
                        <Typography variant="caption" color="text.secondary">
                          {formatDate(message.createdAt)}
                        </Typography>
                      </Paper>
                    ))}
                  </Stack>
                </Box>
                <Stack direction="row" spacing={1}>
                  <TextField
                    value={content}
                    onChange={(e) => setContent(e.target.value)}
                    placeholder={t('messages.placeholder')}
                    fullWidth
                  />
                  <Button
                    variant="contained"
                    disabled={!content.trim() || sendMutation.isPending}
                    onClick={() => sendMutation.mutate(content)}
                  >
                    {t('messages.send')}
                  </Button>
                </Stack>
              </Box>
            )}
          </Grid>
        </Grid>
      )}
    </Container>
  );
}