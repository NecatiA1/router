// src/store/authStore.ts
// Zustand ile global auth + avatar state yönetimi.
//
// Neden Zustand?
// Context API her prop değişiminde tüm ağacı re-render eder.
// Zustand sadece o state'i okuyan komponentleri re-render eder.
// Redux'a kıyasla boilerplate sıfır, TypeScript desteği tam.

import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { AuthResponse, AvatarStats } from '../types';

interface AuthState {
  user: AuthResponse | null;
  avatar: AvatarStats | null;
  isAuthenticated: boolean;

  setUser: (user: AuthResponse) => void;
  setAvatar: (avatar: AvatarStats) => void;
  clearAuth: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      user: null,
      avatar: null,
      isAuthenticated: false,

      setUser: (user) => set({ user, isAuthenticated: true }),
      setAvatar: (avatar) => set({ avatar }),
      clearAuth: () => set({ user: null, avatar: null, isAuthenticated: false }),
    }),
    {
      name: 'route-auth', // localStorage key (sadece userId/email gibi public veriler)
    }
  )
);
