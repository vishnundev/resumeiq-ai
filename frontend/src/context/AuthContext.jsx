import { createContext, useContext, useState, useEffect, useCallback } from 'react';
import axiosInstance from '../api/axios';
import { TOKEN_KEY, REFRESH_TOKEN_KEY, USER_KEY } from '../utils/constants';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const storedUser = localStorage.getItem(USER_KEY);
    const token = localStorage.getItem(TOKEN_KEY);
    if (storedUser && token) {
      try {
        setUser(JSON.parse(storedUser));
      } catch {
        clearAuth();
      }
    }
    setLoading(false);
  }, []);

  const persistAuth = (authData) => {
    localStorage.setItem(TOKEN_KEY, authData.accessToken);
    localStorage.setItem(REFRESH_TOKEN_KEY, authData.refreshToken);
    localStorage.setItem(USER_KEY, JSON.stringify(authData.user));
    setUser(authData.user);
  };

  const clearAuth = () => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(REFRESH_TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    setUser(null);
  };

  const login = async (email, password) => {
    const res = await axiosInstance.post('/auth/login', { email, password });
    persistAuth(res.data.data);
    return res.data;
  };

  const register = async (fullName, email, password, confirmPassword) => {
    const res = await axiosInstance.post('/auth/register', {
      fullName,
      email,
      password,
      confirmPassword,
    });
    persistAuth(res.data.data);
    return res.data;
  };

  const logout = useCallback(async () => {
    const refreshToken = localStorage.getItem(REFRESH_TOKEN_KEY);
    try {
      if (refreshToken) {
        await axiosInstance.post('/auth/logout', { refreshToken });
      }
    } catch {
      // Ignore errors on logout
    } finally {
      clearAuth();
    }
  }, []);

  const updateProfile = async (data) => {
    const res = await axiosInstance.put('/auth/profile', data);
    const updatedUser = res.data.data;
    const currentUser = JSON.parse(localStorage.getItem(USER_KEY) || '{}');
    const merged = { ...currentUser, ...updatedUser };
    localStorage.setItem(USER_KEY, JSON.stringify(merged));
    setUser(merged);
    return res.data;
  };

  const isAuthenticated = !!user;
  const isAdmin = user?.role === 'ADMIN';

  return (
    <AuthContext.Provider
      value={{
        user,
        loading,
        isAuthenticated,
        isAdmin,
        login,
        register,
        logout,
        updateProfile,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}

export default AuthContext;
