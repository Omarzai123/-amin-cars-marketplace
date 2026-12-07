import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react';
import { authApi } from '@/services/api/auth';
import { setUnauthorizedHandler, tokenStore } from '@/services/api/client';
import { toApiError } from '@/services/api/client';
import type { LoginRequest, RegisterRequest, UserView } from '@/types/api';

interface AuthContextValue {
  user: UserView | null;
  isAuthenticated: boolean;
  initializing: boolean;
  login: (payload: LoginRequest) => Promise<void>;
  register: (payload: RegisterRequest) => Promise<void>;
  logout: () => Promise<void>;
  refresh: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserView | null>(null);
  const [initializing, setInitializing] = useState(true);

  const refresh = useCallback(async () => {
    if (!tokenStore.getAccess()) {
      setUser(null);
      return;
    }
    try {
      const me = await authApi.me();
      setUser(me);
    } catch (error) {
      if (toApiError(error).status === 401) {
        tokenStore.clear();
        setUser(null);
      }
    }
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      tokenStore.clear();
      setUser(null);
    });
    void refresh().finally(() => setInitializing(false));
    return () => setUnauthorizedHandler(null);
  }, [refresh]);

  const login = useCallback(
    async (payload: LoginRequest) => {
      const auth = await authApi.login(payload);
      tokenStore.set(auth.accessToken, auth.refreshToken);
      await refresh();
    },
    [refresh],
  );

  const register = useCallback(
    async (payload: RegisterRequest) => {
      const auth = await authApi.register(payload);
      tokenStore.set(auth.accessToken, auth.refreshToken);
      await refresh();
    },
    [refresh],
  );

  const logout = useCallback(async () => {
    const refreshToken = tokenStore.getRefresh();
    if (refreshToken) {
      try {
        await authApi.logout({ refreshToken });
      } catch {
        // Ignore logout errors
      }
    }
    tokenStore.clear();
    setUser(null);
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({ user, isAuthenticated: user !== null, initializing, login, register, logout, refresh }),
    [user, initializing, login, register, logout, refresh],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}