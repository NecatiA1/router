import { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';
import { Canvas } from '@react-three/fiber';
import { useGLTF, useAnimations } from '@react-three/drei';
import { Group } from 'three';
import MapCanvas, { type Pin } from '../components/MapCanvas';
import { useRoute } from '../hooks/useRoute';
import { useAuthStore } from '../store/authStore';
import { logout } from '../lib/api';
import './MapPage.css';

const DEFAULT_CITY = 'İstanbul';
const CENTER_LAT = 41.015;
const CENTER_LON = 28.979;

const FOCUS_OPTIONS = [
  { id: 'Sanat', label: 'Sanat & Kültür', desc: 'Galeriler, tarihi köşeler' },
  { id: 'Lezzet', label: 'Yerel Lezzetler', desc: 'Gizli kafeler, sokak tatları' },
  { id: 'Keşif', label: 'Keşfet & Dolaş', desc: 'Sakin tempo, geniş alan' },
  { id: 'Aktif', label: 'Aktif Gez', desc: 'Hızlı rota, çok yer' },
];

function CharacterOnMap({ gender }: { gender: 'male' | 'female' }) {
  const group = useRef<Group>(null);
  const prefix = gender === 'male' ? 'ybot' : 'xbot';
  const { scene } = useGLTF(`/assets/characters/${prefix}-pose.glb`);
  const { animations } = useGLTF(`/assets/characters/${prefix}-idle.glb`);
  const { actions } = useAnimations(animations, group);

  useEffect(() => {
    const action = actions[Object.keys(actions)[0]];
    if (action) action.reset().fadeIn(0.5).play();
    return () => { action?.stop(); };
  }, [actions]);

  return (
    <group ref={group} position={[0, -1.2, 0]} scale={1}>
      <primitive object={scene} />
    </group>
  );
}

export default function MapPage() {
  const navigate = useNavigate();
  const { user, avatar, clearAuth } = useAuthStore();
  const { state, seedPlaces, fetchRoute, fetchSeedPlaces, reset } = useRoute(DEFAULT_CITY);
  const gender = (avatar as any)?.gender ?? 'male';

  const [selectedPin, setSelectedPin] = useState<Pin | null>(null);
  const [showPanel, setShowPanel] = useState(false);
  const [activeFocus, setActiveFocus] = useState<string | null>(null);
  const [isDay, setIsDay] = useState(true);

  useEffect(() => {
    const hour = new Date().getHours();
    setIsDay(hour >= 6 && hour < 20);
  }, []);

  useEffect(() => {
    fetchSeedPlaces();
  }, [fetchSeedPlaces]);

  useEffect(() => {
    if (!user) navigate('/auth', { replace: true });
  }, [user, navigate]);

  const activePins: Pin[] = state.status === 'success'
    ? state.data.places : seedPlaces;

  const handleFocus = (focus: string) => {
    setActiveFocus(focus);
    setShowPanel(false);
    setSelectedPin(null);
    fetchRoute(focus);
  };

  const handleLogout = async () => {
    await logout();
    clearAuth();
    navigate('/auth');
  };

  return (
    <div className="map-root">
      {/* Harita — tam ekran */}
      <div className="map-container">
        <MapCanvas
          places={activePins}
          centerLat={CENTER_LAT}
          centerLon={CENTER_LON}
          onPinSelect={setSelectedPin}
          isDay={isDay}
        />
      </div>

      {/* Karakter — sol alt */}
      <div className="map-character">
        <Canvas camera={{ position: [0, 0.5, 2.5], fov: 45 }}>
          <ambientLight intensity={isDay ? 1.5 : 0.8} />
          <directionalLight position={[3, 5, 3]} intensity={isDay ? 2 : 1} />
          <CharacterOnMap gender={gender} />
        </Canvas>
      </div>

      {/* Header */}
      <div className="map-header">
        <div className="map-header-left">
          <span className="map-logo">ROUTE</span>
          <span className={`map-time-badge ${isDay ? 'day' : 'night'}`}>
            {isDay ? 'Gündüz' : 'Gece'}
          </span>
        </div>
        <div className="map-header-right">
          {state.status === 'success' && (
            <motion.span className="map-route-title"
              initial={{ opacity: 0, x: 10 }}
              animate={{ opacity: 1, x: 0 }}>
              {state.data.routeTitle}
            </motion.span>
          )}
          <button className="map-logout" onClick={handleLogout}>Çıkış</button>
        </div>
      </div>

      {/* Pin detay paneli */}
      <AnimatePresence>
        {selectedPin && (
          <motion.div className="map-pin-panel"
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: 20 }}>
            <button className="map-pin-close" onClick={() => setSelectedPin(null)}>×</button>
            <div className="map-pin-category">{selectedPin.category}</div>
            <h3>{selectedPin.name}</h3>
            {selectedPin.description && <p>{selectedPin.description}</p>}
            {selectedPin.reason && (
              <div className="map-pin-reason">{selectedPin.reason}</div>
            )}
          </motion.div>
        )}
      </AnimatePresence>

      {/* Rota oluşturma paneli */}
      <AnimatePresence>
        {showPanel && (
          <motion.div className="map-route-panel"
            initial={{ opacity: 0, y: 60 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: 60 }}>
            <div className="map-route-panel-header">
              <h3>Ne keşfetmek istiyorsun?</h3>
              <button onClick={() => setShowPanel(false)}>×</button>
            </div>
            <div className="map-focus-grid">
              {FOCUS_OPTIONS.map((f, i) => (
                <motion.button
                  key={f.id}
                  className={`map-focus-card ${activeFocus === f.id ? 'active' : ''}`}
                  onClick={() => handleFocus(f.id)}
                  initial={{ opacity: 0, y: 20 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: i * 0.06 }}
                  whileHover={{ y: -3 }}
                  whileTap={{ scale: 0.97 }}>
                  <span className="map-focus-label">{f.label}</span>
                  <span className="map-focus-desc">{f.desc}</span>
                  {activeFocus === f.id && (
                    <motion.div className="map-focus-check"
                      initial={{ scale: 0 }} animate={{ scale: 1 }}>✓</motion.div>
                  )}
                </motion.button>
              ))}
            </div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Alt buton */}
      <div className="map-bottom">
        {state.status === 'loading' && (
          <motion.div className="map-loading"
            initial={{ opacity: 0 }} animate={{ opacity: 1 }}>
            Rota oluşturuluyor...
          </motion.div>
        )}
        {state.status === 'error' && (
          <motion.div className="map-error-bar"
            initial={{ opacity: 0 }} animate={{ opacity: 1 }}>
            <span>{state.message}</span>
            <button onClick={reset}>Tekrar Dene</button>
          </motion.div>
        )}
        <motion.button
          className="map-create-btn"
          onClick={() => setShowPanel(s => !s)}
          disabled={state.status === 'loading'}
          whileHover={{ y: -2 }}
          whileTap={{ scale: 0.97 }}>
          {showPanel ? 'Kapat' : '+ Rota Oluştur'}
        </motion.button>
      </div>
    </div>
  );
}

useGLTF.preload('/assets/characters/ybot-pose.glb');
useGLTF.preload('/assets/characters/ybot-idle.glb');
useGLTF.preload('/assets/characters/xbot-pose.glb');
useGLTF.preload('/assets/characters/xbot-idle.glb');