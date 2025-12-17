import React from 'react';
import { motion } from 'framer-motion';

const Orb = ({ state }) => {
    // Variants for different states
    const variants = {
        idle: {
            scale: [1, 1.1, 1],
            opacity: 0.5,
            filter: "blur(0px)",
            transition: { duration: 4, repeat: Infinity, ease: "easeInOut" }
        },
        listening: {
            scale: [1, 1.2, 1],
            opacity: 0.8,
            filter: "blur(2px)",
            transition: { duration: 1.5, repeat: Infinity, ease: "easeInOut" }
        },
        processing: {
            scale: [0.8, 1.2],
            rotate: 360,
            opacity: 1,
            filter: "blur(5px)", // "Thinking" blur
            transition: { duration: 1, repeat: Infinity, ease: "linear" }
        },
        speaking: {
            scale: [1, 1.3, 0.9, 1.4, 1], // Voice modulation simulation
            opacity: 1,
            filter: "blur(0px)",
            transition: { duration: 0.5, repeat: Infinity, ease: "easeInOut" }
        }
    };

    const colorVariants = {
        idle: '#00f3ff', // Cyan
        listening: '#00ff88', // Greenish
        processing: '#a855f7', // Purple
        speaking: '#ff0055' // Pink/Red
    };

    return (
        <div style={{ position: 'relative', width: 260, height: 260, display: 'flex', justifyContent: 'center', alignItems: 'center' }}>

            {/* 1. The Aura Field (Background) */}
            <motion.div
                animate={state}
                variants={{
                    idle: { scale: 1.1, opacity: 0.1, rotate: 0 },
                    listening: { scale: 1.3, opacity: 0.2, rotate: 90 },
                    processing: { scale: 1.4, opacity: 0.3, rotate: -90 },
                    speaking: { scale: 1.5, opacity: 0.4, rotate: 180 }
                }}
                transition={{ duration: 10, repeat: Infinity, ease: "linear" }}
                style={{
                    position: 'absolute', width: '100%', height: '100%', borderRadius: '50%',
                    background: `conic-gradient(from 0deg, transparent, ${colorVariants[state] || colorVariants.idle}, transparent)`,
                    filter: 'blur(30px)', zIndex: 0
                }}
            />

            {/* 2. Outer Gyro Ring */}
            <motion.div
                animate={{ rotateX: [0, 360], rotateY: [0, 180], rotateZ: [0, -360] }}
                transition={{ duration: 8, repeat: Infinity, ease: "linear" }}
                style={{
                    position: 'absolute', width: 220, height: 220, borderRadius: '50%',
                    borderWidth: '1px',
                    borderStyle: 'solid',
                    borderLeftColor: colorVariants[state] || colorVariants.idle,
                    borderRightColor: colorVariants[state] || colorVariants.idle,
                    borderBottomColor: colorVariants[state] || colorVariants.idle,
                    borderTopColor: 'transparent',
                    opacity: 0.6, zIndex: 1
                }}
            />

            {/* 3. Inner Gyro Ring */}
            <motion.div
                animate={{ rotateX: [360, 0], rotateY: [180, 0], rotateZ: [0, 90] }}
                transition={{ duration: 5, repeat: Infinity, ease: "linear" }}
                style={{
                    position: 'absolute', width: 180, height: 180, borderRadius: '50%',
                    border: `2px dashed ${colorVariants[state] || colorVariants.idle}`,
                    opacity: 0.8, zIndex: 2
                }}
            />

            {/* 4. The Core Reactor */}
            <motion.div
                animate={state}
                variants={variants}
                style={{
                    width: 100,
                    height: 100,
                    borderRadius: '50%',
                    background: `radial-gradient(circle at 30% 30%, #ffffff, ${colorVariants[state] || colorVariants.idle})`,
                    boxShadow: `0 0 50px ${colorVariants[state] || colorVariants.idle}`,
                    zIndex: 3,
                    position: 'relative'
                }}
            />

            {/* 5. Data Particles (Speaking) */}
            {state === 'speaking' && (
                <motion.div
                    animate={{ scale: [1, 1.5], opacity: [1, 0] }}
                    transition={{ duration: 0.5, repeat: Infinity }}
                    style={{
                        position: 'absolute', width: 100, height: 100, borderRadius: '50%',
                        border: `2px solid #fff`, zIndex: 4
                    }}
                />
            )}
        </div>
    );
};

export default Orb;
