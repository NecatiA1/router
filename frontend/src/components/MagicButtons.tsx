import { useState } from 'react';
import './MagicButtons.css';

interface Props {
  onFocusChange: (focus: string) => void;
  disabled?: boolean;
}

export default function MagicButtons({ onFocusChange, disabled = false }: Props) {
  const [active, setActive] = useState<string>('');

  const buttons = [
    { id: 'Sanat',  icon: '🎨', label: 'Sanat Odaklı' },
    { id: 'Lezzet', icon: '🍕', label: 'Lezzet Odaklı' },
    { id: 'Yavas',  icon: '🐢', label: 'Dinlenerek Gez' },
    { id: 'Hizli',  icon: '⚡', label: 'Hızlı Gez' },
  ];

  const handleClick = (id: string) => {
    if (disabled) return;
    setActive(id);
    onFocusChange(id);
  };

  return (
    <div className={`magic-buttons-container ${disabled ? 'disabled' : ''}`}>
      {buttons.map((btn) => (
        <button
          key={btn.id}
          id={`magic-btn-${btn.id}`}
          className={`magic-btn ${active === btn.id ? 'active' : ''} ${disabled ? 'loading' : ''}`}
          onClick={() => handleClick(btn.id)}
          aria-pressed={active === btn.id}
          disabled={disabled}
        >
          <span className="icon">{btn.icon}</span>
          <span className="label">{btn.label}</span>
          {active === btn.id && <div className="glow-effect" />}
        </button>
      ))}
    </div>
  );
}
