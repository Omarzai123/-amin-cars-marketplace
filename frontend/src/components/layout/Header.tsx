import { useState } from 'react';
import { Link as RouterLink, NavLink, useNavigate } from 'react-router-dom';
import {
  AppBar,
  Avatar,
  Box,
  Button,
  IconButton,
  Menu,
  MenuItem,
  Toolbar,
  Typography,
} from '@mui/material';
import { Car, Globe, LogIn, Menu as MenuIcon } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '@/contexts/AuthContext';
import { useLanguage } from '@/contexts/LanguageContext';
import { LANGUAGES } from '@/i18n/languages';

export function Header() {
  const { t } = useTranslation();
  const { isAuthenticated, user, logout } = useAuth();
  const { language, setLanguage } = useLanguage();
  const navigate = useNavigate();
  const [mobileAnchor, setMobileAnchor] = useState<HTMLElement | null>(null);
  const [langAnchor, setLangAnchor] = useState<HTMLElement | null>(null);

  const navItems = [
    { to: '/', label: t('nav.home'), end: true },
    { to: '/listings', label: t('nav.listings'), end: false },
  ];
  const authItems = isAuthenticated
    ? [
        { to: '/my-listings', label: t('nav.myListings') },
        { to: '/saved', label: t('nav.saved') },
        { to: '/messages', label: t('nav.messages') },
        { to: '/profile', label: t('nav.profile') },
      ]
    : [];

  return (
    <AppBar position="sticky" color="primary" elevation={1}>
      <Toolbar sx={{ gap: 1 }}>
        <IconButton
          color="inherit"
          sx={{ display: { xs: 'inline-flex', md: 'none' } }}
          onClick={(e) => setMobileAnchor(e.currentTarget)}
        >
          <MenuIcon size={22} />
        </IconButton>
        <Box
          component={RouterLink}
          to="/"
          sx={{ display: 'flex', alignItems: 'center', gap: 1, color: 'inherit', textDecoration: 'none' }}
        >
          <Car size={26} />
          <Typography variant="h3" sx={{ fontSize: '1.1rem' }}>
            {t('app.name')}
          </Typography>
        </Box>

        <Box sx={{ display: { xs: 'none', md: 'flex', alignItems: 'center', gap: 0.5, mx: 2 } }}>
          {navItems.map((item) => (
            <Button key={item.to} color="inherit" component={NavLink} to={item.to} end={item.end}>
              {item.label}
            </Button>
          ))}
          {authItems.map((item) => (
            <Button key={item.to} color="inherit" component={NavLink} to={item.to}>
              {item.label}
            </Button>
          ))}
        </Box>

        <Box sx={{ flexGrow: 1 }} />

        <IconButton color="inherit" onClick={(e) => setLangAnchor(e.currentTarget)} title={t('common.language')}>
          <Globe size={20} />
        </IconButton>
        <Menu anchorEl={langAnchor} open={langAnchor !== null} onClose={() => setLangAnchor(null)}>
          {LANGUAGES.map((lang) => (
            <MenuItem
              key={lang.code}
              selected={lang.code === language}
              onClick={() => {
                setLanguage(lang.code);
                setLangAnchor(null);
              }}
            >
              {lang.label}
            </MenuItem>
          ))}
        </Menu>

        {isAuthenticated ? (
          <>
            <Avatar sx={{ width: 30, height: 30, bgcolor: 'secondary.main' }}>
              {user?.fullName?.charAt(0) ?? '?'}
            </Avatar>
            <Button
              color="inherit"
              onClick={() => {
                logout();
                navigate('/');
              }}
            >
              {t('nav.logout')}
            </Button>
          </>
        ) : (
          <>
            <Button
              color="inherit"
              startIcon={<LogIn size={18} />}
              component={RouterLink}
              to="/login"
              sx={{ display: { xs: 'none', sm: 'inline-flex' } }}
            >
              {t('nav.login')}
            </Button>
            <Button color="secondary" variant="contained" component={RouterLink} to="/register">
              {t('nav.register')}
            </Button>
          </>
        )}
      </Toolbar>

      <Menu anchorEl={mobileAnchor} open={mobileAnchor !== null} onClose={() => setMobileAnchor(null)}>
        {navItems.map((item) => (
          <MenuItem key={item.to} component={RouterLink} to={item.to} onClick={() => setMobileAnchor(null)}>
            {item.label}
          </MenuItem>
        ))}
        {authItems.map((item) => (
          <MenuItem key={item.to} component={RouterLink} to={item.to} onClick={() => setMobileAnchor(null)}>
            {item.label}
          </MenuItem>
        ))}
      </Menu>
    </AppBar>
  );
}