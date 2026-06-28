import './LoadingOverlay.css';

export function LoadingOverlay() {
  return (
    <div className="loading-overlay">
      <div className="loading-parchment">
        <div className="parchment-ring" />
        <div className="parchment-ring" />
        <div className="parchment-ring" />
      </div>
      <p className="loading-text">AI rotanızı çiziyor...</p>
      <p className="loading-subtext">Gizli mekanlar keşfediliyor 🔮</p>
    </div>
  );
}

export function ErrorOverlay({ message, onDismiss }: { message: string; onDismiss: () => void }) {
  return (
    <div className="error-overlay">
      <div className="error-icon">⚠️</div>
      <p className="error-msg">{message}</p>
      <button className="error-dismiss" onClick={onDismiss}>Tamam</button>
    </div>
  );
}
