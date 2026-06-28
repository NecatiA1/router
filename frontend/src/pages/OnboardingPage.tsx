import { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { Canvas } from '@react-three/fiber';
import { useGLTF, useAnimations } from '@react-three/drei';
import { Group } from 'three';
import { motion, AnimatePresence } from 'framer-motion';
import { updateAvatar } from '../lib/api';
import { useAuthStore } from '../store/authStore';
import type { AvatarStats } from '../types';
import './OnboardingPage.css';

function Character({ gender, animation }: { gender: 'male' | 'female'; animation: 'idle' | 'walking' }) {
  const group = useRef<Group>(null);
  const prefix = gender === 'male' ? 'ybot' : 'xbot';
  const { scene } = useGLTF(`/assets/characters/${prefix}-pose.glb`);
  const { animations } = useGLTF(`/assets/characters/${prefix}-${animation}.glb`);
  const { actions } = useAnimations(animations, group);

  useEffect(() => {
    const action = actions[Object.keys(actions)[0]];
    if (action) action.reset().fadeIn(0.5).play();
    return () => { action?.stop(); };
  }, [actions, animation]);

  return (
    <group ref={group} position={[0, -1.4, 0]} scale={1.2}>
      <primitive object={scene} />
    </group>
  );
}

const STAMINA_OPTIONS = [
  { id: 10, label: 'Kısa', sub: '1-2 km' },
  { id: 40, label: 'Orta', sub: '2-4 km' },
  { id: 70, label: 'Aktif', sub: '4-7 km' },
  { id: 100, label: 'Dayanıklı', sub: '7+ km' },
];

const TRAITS = [
  'Sanat', 'Lezzet', 'Gizem', 'Doğa',
  'Tarih', 'Müzik', 'Moda', 'Mimari',
];

const PACE_OPTIONS = [
  { id: 'Yavaş', label: 'Sakin', sub: 'Çok mola, kısa mesafe' },
  { id: 'Orta', label: 'Dengeli', sub: 'Esnek rota, orta tempo' },
  { id: 'Hızlı', label: 'Enerjik', sub: 'Az mola, geniş alan' },
];

const slideVariants = {
  enter: (dir: number) => ({ x: dir > 0 ? 80 : -80, opacity: 0 }),
  center: { x: 0, opacity: 1 },
  exit: (dir: number) => ({ x: dir > 0 ? -80 : 80, opacity: 0 }),
};

export default function OnboardingPage() {
  const navigate = useNavigate();
  const { user, avatar, setAvatar } = useAuthStore();
  const gender = (avatar as any)?.gender ?? 'male';

  const [step, setStep] = useState(0);
  const [direction, setDirection] = useState(1);
  const [stamina, setStamina] = useState<number | null>(null);
  const [traits, setTraits] = useState<string[]>([]);
  const [pace, setPace] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const toggleTrait = (t: string) =>
    setTraits(prev => prev.includes(t) ? prev.filter(x => x !== t) : [...prev, t]);

  const canNext = () => {
    if (step === 0) return stamina !== null;
    if (step === 1) return traits.length > 0;
    if (step === 2) return pace !== null;
    return false;
  };

  const goNext = () => {
    if (!canNext()) return;
    setDirection(1);
    setStep(s => s + 1);
  };

  const goBack = () => {
    setDirection(-1);
    setStep(s => s - 1);
  };

  const charAnimation = pace === 'Hızlı' ? 'walking' : 'idle';

  const handleFinish = async () => {
    if (!user || stamina === null || pace === null) return;
    setLoading(true);
    setError('');
    const stats: AvatarStats = { stamina, pace, traits };
    try {
      await updateAvatar(stats);
      setAvatar(stats);
      navigate('/map');
    } catch {
      setError('Kaydedilirken hata oluştu.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="ob-root">
      <div className="ob-bg" />

      {/* Sol — karakter */}
      <div className="ob-left">
        <motion.div
          className="ob-char-canvas"
          animate={{ scale: stamina !== null ? 1.02 : 1 }}
          transition={{ duration: 0.4 }}
        >
          <Canvas camera={{ position: [0, 0.3, 2.8], fov: 45 }}>
            <ambientLight intensity={2} />
            <directionalLight position={[3, 5, 3]} intensity={3} />
            <directionalLight position={[-3, 5, -3]} intensity={1.5} color="#a29bfe" />
            <Character gender={gender} animation={charAnimation} />
          </Canvas>
        </motion.div>

        <div className="ob-char-badges">
          <AnimatePresence>
            {stamina !== null && (
              <motion.span key="stamina" className="ob-badge"
                initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }} exit={{ opacity: 0, y: -8 }}>
                STM {stamina}
              </motion.span>
            )}
            {traits.map(t => (
              <motion.span key={t} className="ob-badge"
                initial={{ opacity: 0, scale: 0.8 }} animate={{ opacity: 1, scale: 1 }} exit={{ opacity: 0, scale: 0.8 }}>
                {t}
              </motion.span>
            ))}
            {pace && (
              <motion.span key="pace" className="ob-badge"
                initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }} exit={{ opacity: 0, y: -8 }}>
                {pace}
              </motion.span>
            )}
          </AnimatePresence>
        </div>
      </div>

      {/* Sağ — adımlar */}
      <div className="ob-right">
        {/* Progress */}
        <div className="ob-progress">
          {[0, 1, 2].map(i => (
            <motion.div
              key={i}
              className="ob-progress-bar"
              animate={{ opacity: i <= step ? 1 : 0.2, scaleX: i === step ? 1 : i < step ? 1 : 0 }}
              style={{ background: i < step ? '#a29bfe' : i === step ? 'white' : 'rgba(255,255,255,0.2)' }}
            />
          ))}
        </div>

        <AnimatePresence mode="wait" custom={direction}>
          {/* ADIM 0: STAMINA */}
          {step === 0 && (
            <motion.div key="stamina" className="ob-panel"
              custom={direction} variants={slideVariants}
              initial="enter" animate="center" exit="exit"
              transition={{ duration: 0.3, ease: 'easeOut' }}>
              <h2>Ne kadar yürürsün?</h2>
              <div className="ob-grid-2">
                {STAMINA_OPTIONS.map(opt => (
                  <motion.button
                    key={opt.id}
                    className={`ob-card ${stamina === opt.id ? 'selected' : ''}`}
                    onClick={() => setStamina(opt.id)}
                    whileHover={{ y: -4 }}
                    whileTap={{ scale: 0.97 }}
                    animate={stamina === opt.id ? { borderColor: 'rgba(162,155,254,0.8)' } : {}}
                  >
                    <span className="ob-card-label">{opt.label}</span>
                    <span className="ob-card-sub">{opt.sub}</span>
                    {stamina === opt.id && (
                      <motion.div className="ob-card-check"
                        initial={{ scale: 0 }} animate={{ scale: 1 }}
                        transition={{ type: 'spring', stiffness: 400 }}>✓</motion.div>
                    )}
                  </motion.button>
                ))}
              </div>
            </motion.div>
          )}

          {/* ADIM 1: TRAITS */}
          {step === 1 && (
            <motion.div key="traits" className="ob-panel"
              custom={direction} variants={slideVariants}
              initial="enter" animate="center" exit="exit"
              transition={{ duration: 0.3, ease: 'easeOut' }}>
              <h2>Ne ararsın?</h2>
              <p className="ob-hint">Birden fazla seçebilirsin</p>
              <div className="ob-pills">
                {TRAITS.map((t, i) => (
                  <motion.button
                    key={t}
                    className={`ob-pill ${traits.includes(t) ? 'selected' : ''}`}
                    onClick={() => toggleTrait(t)}
                    initial={{ opacity: 0, y: 12 }}
                    animate={{ opacity: 1, y: 0 }}
                    transition={{ delay: i * 0.05 }}
                    whileHover={{ y: -2 }}
                    whileTap={{ scale: 0.95 }}
                  >
                    {t}
                  </motion.button>
                ))}
              </div>
            </motion.div>
          )}

          {/* ADIM 2: PACE */}
          {step === 2 && (
            <motion.div key="pace" className="ob-panel"
              custom={direction} variants={slideVariants}
              initial="enter" animate="center" exit="exit"
              transition={{ duration: 0.3, ease: 'easeOut' }}>
              <h2>Nasıl gezersin?</h2>
              <div className="ob-pace-list">
                {PACE_OPTIONS.map((p, i) => (
                  <motion.button
                    key={p.id}
                    className={`ob-pace-card ${pace === p.id ? 'selected' : ''}`}
                    onClick={() => setPace(p.id)}
                    initial={{ opacity: 0, x: -20 }}
                    animate={{ opacity: 1, x: 0 }}
                    transition={{ delay: i * 0.08 }}
                    whileHover={{ x: 6 }}
                    whileTap={{ scale: 0.98 }}
                  >
                    <div>
                      <span className="ob-pace-label">{p.label}</span>
                      <span className="ob-pace-sub">{p.sub}</span>
                    </div>
                    {pace === p.id && (
                      <motion.div className="ob-pace-dot"
                        initial={{ scale: 0 }} animate={{ scale: 1 }}
                        transition={{ type: 'spring', stiffness: 400 }} />
                    )}
                  </motion.button>
                ))}
              </div>
            </motion.div>
          )}
        </AnimatePresence>

        {error && <p className="ob-error">{error}</p>}

        <div className="ob-nav">
          {step > 0 && (
            <motion.button className="ob-back" onClick={goBack}
              whileHover={{ x: -2 }} whileTap={{ scale: 0.97 }}>
              ← Geri
            </motion.button>
          )}
          <motion.button
            className="ob-next"
            onClick={step < 2 ? goNext : handleFinish}
            disabled={!canNext() || loading}
            whileHover={canNext() ? { y: -2 } : {}}
            whileTap={canNext() ? { scale: 0.97 } : {}}
            animate={canNext() ? { opacity: 1 } : { opacity: 0.4 }}
          >
            {loading ? 'Kaydediliyor...' : step < 2 ? 'Devam Et →' : 'Maceraya Başla →'}
          </motion.button>
        </div>
      </div>
    </div>
  );
}

useGLTF.preload('/assets/characters/ybot-pose.glb');
useGLTF.preload('/assets/characters/ybot-idle.glb');
useGLTF.preload('/assets/characters/ybot-walking.glb');
useGLTF.preload('/assets/characters/xbot-pose.glb');
useGLTF.preload('/assets/characters/xbot-idle.glb');
useGLTF.preload('/assets/characters/xbot-walking.glb');