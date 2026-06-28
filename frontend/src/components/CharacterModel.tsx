import { useEffect, useRef } from 'react';
import { useGLTF, useAnimations } from '@react-three/drei';
import { Group } from 'three';

interface Props {
    gender: 'male' | 'female';
    animation: 'idle' | 'walking' | 'texting' | 'pose';
    position?: [number, number, number];
    scale?: number;
}

export default function CharacterModel({ gender, animation, position = [0, 0, 0], scale = 1 }: Props) {
    const group = useRef<Group>(null);
    const prefix = gender === 'male' ? 'ybot' : 'xbot';

    const { scene } = useGLTF(`/assets/characters/${prefix}-pose.glb`);
    const { animations } = useGLTF(`/assets/characters/${prefix}-${animation}.glb`);
    const { actions } = useAnimations(animations, group);

    useEffect(() => {
        const action = actions[Object.keys(actions)[0]];
        if (action) {
            action.reset().fadeIn(0.3).play();
        }
        return () => {
            action?.fadeOut(0.3);
        };
    }, [actions, animation]);

    return (
        <group ref={group} position={position} scale={scale}>
            <primitive object={scene} />
        </group>
    );
}

useGLTF.preload('/assets/characters/ybot-pose.glb');
useGLTF.preload('/assets/characters/xbot-pose.glb');