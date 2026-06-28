import { useRef, useEffect, useState } from 'react';
import mapboxgl from 'mapbox-gl';
import 'mapbox-gl/dist/mapbox-gl.css';

mapboxgl.accessToken = import.meta.env.VITE_MAPBOX_TOKEN;

export type Pin = {
  name: string;
  latitude: number;
  longitude: number;
  category: string;
  description?: string;
  reason?: string;
};

interface Props {
  places: Pin[];
  centerLat: number;
  centerLon: number;
  onPinSelect: (pin: Pin) => void;
  isDay: boolean;
}

export default function MapCanvas({ places, centerLat, centerLon, onPinSelect, isDay }: Props) {
  const mapContainer = useRef<HTMLDivElement>(null);
  const map = useRef<mapboxgl.Map | null>(null);
  const markers = useRef<mapboxgl.Marker[]>([]);
  const [loaded, setLoaded] = useState(false);

  useEffect(() => {
    if (!mapContainer.current) return;

    map.current = new mapboxgl.Map({
      container: mapContainer.current,
      style: isDay
        ? 'mapbox://styles/mapbox/standard'
        : 'mapbox://styles/mapbox/standard-satellite',
      center: [28.9784, 41.0082],
      zoom: 15.5,
      pitch: 60,
      bearing: -17,
      antialias: true,
    });

    map.current.on('load', () => {
      if (!map.current) return;
      setLoaded(true);
    });

    return () => {
      map.current?.remove();
    };
  }, []);

  // Pinleri ekle
  useEffect(() => {
    if (!map.current || !loaded) return;

    // Eski pinleri temizle
    markers.current.forEach(m => m.remove());
    markers.current = [];

    places.forEach((pin, i) => {
      const el = document.createElement('div');
      el.className = 'map-pin';
      el.style.cssText = `
        width: 14px;
        height: 14px;
        border-radius: 50%;
        background: #a29bfe;
        border: 3px solid white;
        box-shadow: 0 0 12px rgba(162,155,254,0.6);
        cursor: pointer;
        transition: transform 0.2s;
        animation: pinDrop 0.4s ease ${i * 0.1}s both;
      `;

      el.addEventListener('mouseenter', () => {
        el.style.transform = 'scale(1.5)';
      });
      el.addEventListener('mouseleave', () => {
        el.style.transform = 'scale(1)';
      });
      el.addEventListener('click', () => onPinSelect(pin));

      const marker = new mapboxgl.Marker(el)
        .setLngLat([pin.longitude, pin.latitude])
        .addTo(map.current!);

      markers.current.push(marker);
    });
  }, [places, loaded]);

  return (
    <>
      <style>{`
        @keyframes pinDrop {
          from { opacity: 0; transform: translateY(-20px) scale(0.5); }
          to { opacity: 1; transform: translateY(0) scale(1); }
        }
      `}</style>
      <div ref={mapContainer} style={{ width: '100%', height: '100%' }} />
    </>
  );
}