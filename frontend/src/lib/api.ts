// src/lib/api.ts
// Tüm backend API çağrılarının tek merkezi.
//
// Neden axios ve withCredentials?
// Backend JWT'yi HttpOnly cookie olarak gönderiyor.
// Tarayıcı bu cookie'yi sadece "credentialed" isteklerde ekler.
// axios global instance'a { withCredentials: true } yazarak
// her istekte cookie'nin otomatik gönderilmesini sağlarız.

import axios from 'axios';
import type { AiRouteResponse, AuthResponse, AvatarStats, PlaceDto } from '../types';

const api = axios.create({
  baseURL: 'http://localhost:8080',
  withCredentials: true, // HttpOnly JWT cookie için şart
  headers: { 'Content-Type': 'application/json' },
});

// ——— AUTH ———
export const register = (data: {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
}): Promise<AuthResponse> =>
  api.post('/api/auth/register', data).then(r => r.data);

export const login = (data: {
  email: string;
  password: string;
}): Promise<AuthResponse> =>
  api.post('/api/auth/login', data).then(r => r.data);

export const logout = (): Promise<void> =>
  api.post('/api/auth/logout').then(() => undefined);

// ——— AVATAR ———
export const updateAvatar = (stats: AvatarStats): Promise<string> =>
  api.put('/api/auth/avatar', stats).then(r => r.data);

// ——— PLACES ———
export const getPlacesByCity = (city: string, category?: string): Promise<PlaceDto[]> =>
  api.get('/api/places', { params: { city, category } }).then(r => r.data);

export const discoverPlace = (placeId: number): Promise<{ message: string; newBadges: string[] }> =>
  api.post(`/api/places/${placeId}/discover`).then(r => r.data);

// ——— ROUTES ———
export const generateRoute = (city: string, focus: string): Promise<AiRouteResponse> =>
  api.post('/api/routes/generate', null, { params: { city, focus } }).then(r => r.data);

export default api;
