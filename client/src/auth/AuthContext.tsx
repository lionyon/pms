import { createContext, useContext, useState, useEffect, useCallback, type ReactNode } from 'react';
import type { User, UserRole, LoginResponse } from '../types';
import { authApi } from '../api';
import { setTokens, clearTokens, getToken } from '../api/client';

interface AuthState {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
}

interface AuthContextValue extends AuthState {
  login: (username: string, password: string) => Promise<void>;
  logout: () => Promise<void>;
  register: (data: {
    username: string;
    password: string;
    display_name: string;
    email?: string;
    phone?: string;
    department?: string;
  }) => Promise<void>;
  hasRole: (role: UserRole) => boolean;
}

const AuthContext = createContext<AuthContextValue | null>(null);

function parseStoredUser(): User | null {
  try {
    const raw = localStorage.getItem('user');
    if (raw) return JSON.parse(raw);
  } catch {}
  return null;
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<AuthState>(() => {
    const user = parseStoredUser();
    return {
      user,
      isAuthenticated: !!user && !!getToken(),
      isLoading: !!getToken(),
    };
  });

  const setAuth = useCallback((user: User | null) => {
    if (user) {
      localStorage.setItem('user', JSON.stringify(user));
      setState({ user, isAuthenticated: true, isLoading: false });
    } else {
      localStorage.removeItem('user');
      setState({ user: null, isAuthenticated: false, isLoading: false });
    }
  }, []);

  useEffect(() => {
    const token = getToken();
    if (token) {
      authApi
        .getProfile()
        .then((res) => {
          if (res && res.data) {
            setAuth(res.data);
          } else {
            setAuth(null);
          }
        })
        .catch(() => {
          setAuth(null);
        });
    } else {
      setState((prev) => ({ ...prev, isLoading: false }));
    }
  }, [setAuth]);

  const login = useCallback(
    async (username: string, password: string) => {
      const res = await authApi.login({ username, password });
      const data = res.data as LoginResponse;
      setTokens(data.access_token, data.refresh_token);
      setAuth(data.user);
    },
    [setAuth]
  );

  const register = useCallback(
    async (data: {
      username: string;
      password: string;
      display_name: string;
      email?: string;
      phone?: string;
      department?: string;
    }) => {
      const res = await authApi.register(data);
      const loginData = res.data as LoginResponse;
      setTokens(loginData.access_token, loginData.refresh_token);
      setAuth(loginData.user);
    },
    [setAuth]
  );

  const logout = useCallback(async () => {
    try {
      await authApi.logout();
    } catch {}
    clearTokens();
    setAuth(null);
  }, [setAuth]);

  const hasRole = useCallback(
    (role: UserRole): boolean => {
      if (!state.user) return false;
      const hierarchy: Record<UserRole, number> = {
        admin: 100,
        manager: 80,
        engineer: 50,
        viewer: 20,
      };
      return (hierarchy[state.user.role] || 0) >= (hierarchy[role] || 0);
    },
    [state.user]
  );

  return (
    <AuthContext.Provider
      value={{ ...state, login, logout, register, hasRole }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return ctx;
}

export function usePermission(role: UserRole): boolean {
  const { hasRole } = useAuth();
  return hasRole(role);
}