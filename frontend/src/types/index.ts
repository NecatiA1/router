// src/types/index.ts
// Projedeki tüm TypeScript tip tanımları tek yerden yönetilir.
// Bu sayede backend API contract değiştiğinde tek dosyayı güncelleriz.

export interface AiPlaceDto {
  name: string;
  description: string;
  reason: string;
  latitude: number;
  longitude: number;
  category: string;
}

export interface AiRouteResponse {
  routeTitle: string;
  routeTheme: string;
  places: AiPlaceDto[];
}

export interface PlaceDto {
  id: number;
  name: string;
  description: string;
  country: string;
  city: string;
  category: string;
  latitude: number;
  longitude: number;
}

export interface AuthResponse {
  userId: number;
  email: string;
  firstName: string;
}

export interface AvatarStats {
  stamina: number;  // 0-100
  pace: 'Yavaş' | 'Normal' | 'Hızlı';
  traits: string[]; // ['Sanat', 'Lezzet', ...]
  routesGenerated: number;
  placesDiscovered: number;
  badges: string[];
}
