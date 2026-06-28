// src/hooks/useRoute.ts
// AI rota çekme custom hook'u.
//
// Neden custom hook?
// API çağrısı, yükleme state'i, hata yönetimi ve cache mantığı
// App.tsx içinde büyüdükçe okunaksız olur. Custom hook bu sorumluluğu
// tek bir yerde toplar. Herhangi bir komponent bunu kullanabilir.

import { useState, useCallback } from 'react';
import { generateRoute, getPlacesByCity } from '../lib/api';
import type { AiRouteResponse, PlaceDto } from '../types';

type RouteState =
  | { status: 'idle' }
  | { status: 'loading' }
  | { status: 'success'; data: AiRouteResponse }
  | { status: 'error'; message: string };

export function useRoute(city: string) {
  const [state, setState] = useState<RouteState>({ status: 'idle' });
  const [seedPlaces, setSeedPlaces] = useState<PlaceDto[]>([]);

  // Haritanın ilk yüklemesinde veritabanındaki seed mekanları çek
  const fetchSeedPlaces = useCallback(async (category?: string) => {
    try {
      const places = await getPlacesByCity(city, category);
      setSeedPlaces(places);
    } catch {
      // Seed mekan çekme hatasında uygulamayı bloklama; harita boş kalır
      setSeedPlaces([]);
    }
  }, [city]);

  // Magic Button'a basıldığında AI çağrısı yap
  const fetchRoute = useCallback(async (focus: string) => {
    setState({ status: 'loading' });
    try {
      const data = await generateRoute(city, focus);
      setState({ status: 'success', data });
    } catch (err: any) {
      // 429 = Rate limit aşıldı
      // 401 = Oturum süresi doldu
      const status = err?.response?.status;
      let message = 'Bir hata oluştu. Lütfen tekrar deneyin.';
      if (status === 429) message = 'Çok fazla istek gönderdiniz. Lütfen 1 dakika bekleyin.';
      if (status === 401) message = 'Oturumunuz sona erdi. Lütfen tekrar giriş yapın.';
      if (status === 500) message = 'Sunucu hatası. AI servisi şu an yanıt vermiyor.';
      setState({ status: 'error', message });
    }
  }, [city]);

  const reset = () => setState({ status: 'idle' });

  return { state, seedPlaces, fetchRoute, fetchSeedPlaces, reset };
}
