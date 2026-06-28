import type { Pin } from './MapCanvas';
import { useState } from 'react';
import { discoverPlace } from '../lib/api';
import './PlaceDetailPanel.css';

interface Props {
  pin: Pin;
  onClose: () => void;
}

export default function PlaceDetailPanel({ pin, onClose }: Props) {
  const [isDiscovering, setIsDiscovering] = useState(false);
  const [discoverMessage, setDiscoverMessage] = useState<string | null>(null);

  const handleDiscover = async () => {
    try {
      setIsDiscovering(true);
      const res = await discoverPlace(pin.id);
      setDiscoverMessage(res.message);
    } catch (err) {
      console.error(err);
      setDiscoverMessage("Zaten keşfedildi veya bir hata oluştu.");
    } finally {
      setIsDiscovering(false);
    }
  };

  return (
    <div className="detail-panel">
      <div className="detail-category">{pin.category}</div>
      <h3 className="detail-title">{pin.name}</h3>
      {pin.description && <p className="detail-description">{pin.description}</p>}
      {pin.reason && <div className="detail-reason">✨ {pin.reason}</div>}
      
      {discoverMessage ? (
        <div className="detail-message">{discoverMessage}</div>
      ) : (
        <button 
          className="detail-discover" 
          onClick={handleDiscover} 
          disabled={isDiscovering}
        >
          {isDiscovering ? 'Keşfediliyor...' : 'Keşfet & XP Kazan'}
        </button>
      )}

      <button className="detail-close" onClick={onClose}>Kapat</button>
    </div>
  );
}
