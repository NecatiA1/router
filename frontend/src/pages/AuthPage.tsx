import { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { Canvas } from '@react-three/fiber';
import { useGLTF, useAnimations } from '@react-three/drei';
import { Group } from 'three';
import { login, register } from '../lib/api';
import { useAuthStore } from '../store/authStore';
import './AuthPage.css';

function Character({ gender, selected }: { gender: 'male' | 'female'; selected: boolean }) {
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
    <group ref={group} position={[0, -1.4, 0]} scale={1.2}>
      <primitive object={scene} />
    </group>
  );
}

type Tab = 'login' | 'register';

export default function AuthPage() {
  const navigate = useNavigate();
  const setUser = useAuthStore(s => s.setUser);
  const [tab, setTab] = useState<Tab>('login');
  const [gender, setGender] = useState<'male' | 'female' | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    firstName: '', lastName: '',
    email: '', password: '',
  });

  const set = (k: keyof typeof form) =>
    (e: React.ChangeEvent<HTMLInputElement>) =>
      setForm(prev => ({ ...prev, [k]: e.target.value }));

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (tab === 'register' && !gender) {
      setError('Lütfen bir karakter seç.');
      return;
    }
    setError('');
    setLoading(true);
    try {
      let user;
      if (tab === 'register') {
        user = await register({ ...form, gender });
      } else {
        user = await login({ email: form.email, password: form.password });
      }
      setUser(user);
      navigate(tab === 'register' ? '/onboarding' : '/map');
    } catch (err: any) {
      const msg = err?.response?.data?.message || err?.response?.data || 'Bir hata oluştu.';
      setError(typeof msg === 'string' ? msg : 'Bir hata oluştu.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-root">
      {/* Sol panel — form */}
      <div className="auth-left">
        <div className="auth-brand">
          <h1>ROUTE</h1>
          <p>Şehri keşfet, hikayeni yaz</p>
        </div>

        <div className="auth-tabs">
          <button
            className={`auth-tab ${tab === 'login' ? 'active' : ''}`}
            onClick={() => setTab('login')}>
            Giriş
          </button>
          <button
            className={`auth-tab ${tab === 'register' ? 'active' : ''}`}
            onClick={() => setTab('register')}>
            Kayıt
          </button>
        </div>

        <form className="auth-form" onSubmit={handleSubmit}>
          {tab === 'register' && (
            <div className="form-row">
              <div className="field">
                <label>Ad</label>
                <input value={form.firstName} onChange={set('firstName')}
                  placeholder="Ahmet" required />
              </div>
              <div className="field">
                <label>Soyad</label>
                <input value={form.lastName} onChange={set('lastName')}
                  placeholder="Yılmaz" required />
              </div>
            </div>
          )}

          <div className="field">
            <label>E-posta</label>
            <input type="email" value={form.email} onChange={set('email')}
              placeholder="ornek@mail.com" required />
          </div>

          <div className="field">
            <label>Şifre</label>
            <input type="password" value={form.password} onChange={set('password')}
              placeholder="••••••••" required minLength={8} />
          </div>

          {tab === 'register' && !gender && (
            <p className="gender-hint">→ Sağdan bir karakter seç</p>
          )}
          {tab === 'register' && gender && (
            <p className="gender-selected">
              ✓ {gender === 'male' ? 'Erkek' : 'Kadın'} karakter seçildi
            </p>
          )}

          {error && <div className="auth-error">{error}</div>}

          <button className="auth-submit" type="submit" disabled={loading}>
            {loading ? 'Yükleniyor...' : tab === 'login' ? 'Giriş Yap' : 'Maceraya Başla →'}
          </button>
        </form>
      </div>

      {/* Sağ panel — karakterler */}
      <div className="auth-right">
        {tab === 'register' && (
          <p className="char-hint">Karakterini seç</p>
        )}
        <div className="char-grid">
          {/* Erkek */}
          <div
            className={`char-card ${gender === 'male' ? 'selected' : ''} ${tab === 'login' ? 'inactive' : ''}`}
            onClick={() => tab === 'register' && setGender('male')}
          >
            <Canvas camera={{ position: [0, 0.3, 2.8], fov: 45 }}>
              <ambientLight intensity={2} />
              <directionalLight position={[3, 5, 3]} intensity={3} color="#ffffff" />
              <directionalLight position={[-3, 5, -3]} intensity={1.5} color="#a29bfe" />
              <Character gender="male" selected={gender === 'male'} />
            </Canvas>
            <span className="char-label">Erkek</span>
            {gender === 'male' && <div className="char-check">✓</div>}
          </div>

          {/* Kadın */}
          <div
            className={`char-card ${gender === 'female' ? 'selected' : ''} ${tab === 'login' ? 'inactive' : ''}`}
            onClick={() => tab === 'register' && setGender('female')}
          >
            <Canvas camera={{ position: [0, 0.3, 2.8], fov: 45 }}>
              <ambientLight intensity={2} />
              <directionalLight position={[3, 5, 3]} intensity={3} color="#ffffff" />
              <directionalLight position={[-3, 5, -3]} intensity={1.5} color="#a29bfe" />
              <Character gender="female" selected={gender === 'female'} />
            </Canvas>
            <span className="char-label">Kadın</span>
            {gender === 'female' && <div className="char-check">✓</div>}
          </div>
        </div>
      </div>
    </div>
  );
}

useGLTF.preload('/assets/characters/ybot-pose.glb');
useGLTF.preload('/assets/characters/ybot-idle.glb');
useGLTF.preload('/assets/characters/xbot-pose.glb');
useGLTF.preload('/assets/characters/xbot-idle.glb');