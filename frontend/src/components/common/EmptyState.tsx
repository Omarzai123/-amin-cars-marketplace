import type { ReactNode } from 'react';
import { Box, Typography } from '@mui/material';
import { Inbox } from 'lucide-react';

export function EmptyState({ message, action }: { message: string; action?: ReactNode }) {
  return (
    <Box sx={{ textAlign: 'center', py: 8, color: 'text.secondary' }}>
      <Inbox size={48} strokeWidth={1.4} style={{ margin: '0 auto 12px' }} />
      <Typography sx={{ mb: 2 }}>{message}</Typography>
      {action}
    </Box>
  );
}