import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import AuthPage from './pages/AuthPage';
import OnboardingPage from './pages/OnboardingPage';
import MapPage from './pages/MapPage';
import { useAuthStore } from './store/authStore';
import './index.css';

// Korumalı rota: giriş yapılmamışsa /auth'a yönlendir
function PrivateRoute({ children }: { children: React.ReactNode }) {
  const isAuthenticated = useAuthStore(s => s.isAuthenticated);
  return isAuthenticated ? <>{children}</> : <Navigate to="/auth" replace />;
}

// Avatar yoksa haritadan önce onboarding'e yönlendir
function AvatarGuard({ children }: { children: React.ReactNode }) {
  const avatar = useAuthStore(s => s.avatar);
  return avatar ? <>{children}</> : <Navigate to="/onboarding" replace />;
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Giriş / Kayıt */}
        <Route path="/auth" element={<AuthPage />} />

        {/* Avatar kurulum (giriş yapıldıktan sonra, avatar yoksa) */}
        <Route path="/onboarding" element={
          <PrivateRoute><OnboardingPage /></PrivateRoute>
        } />

        {/* Ana harita */}
        <Route path="/map" element={
          <PrivateRoute><AvatarGuard><MapPage /></AvatarGuard></PrivateRoute>
        } />

        {/* Kök URL → auth'a yönlendir */}
        <Route path="/" element={<Navigate to="/auth" replace />} />
        <Route path="*" element={<Navigate to="/auth" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
