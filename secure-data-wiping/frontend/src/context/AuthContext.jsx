import React, { createContext, useContext, useState } from 'react';
import { login as loginApi, register as registerApi } from '../services/authService';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('sdw_user');
    return stored ? JSON.parse(stored) : null;
  });

  const login = async (username, password) => {
    const { data } = await loginApi(username, password);
    persist(data);
    return data;
  };

  const register = async (payload) => {
    const { data } = await registerApi(payload);
    persist(data);
    return data;
  };

  const persist = (data) => {
    localStorage.setItem('sdw_token', data.token);
    const userInfo = { username: data.username, role: data.role, userId: data.userId };
    localStorage.setItem('sdw_user', JSON.stringify(userInfo));
    setUser(userInfo);
  };

  const logout = () => {
    localStorage.removeItem('sdw_token');
    localStorage.removeItem('sdw_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
