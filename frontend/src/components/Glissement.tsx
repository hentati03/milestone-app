"use client";

import { AnimatePresence, motion, MotionConfig, type Variants } from "motion/react";
import { useState, type ReactNode } from "react";

interface GlissementProps {
  /** Identifie la vue affichée. */
  cle: string | number;
  /** Position de la vue dans la suite : elle seule décide du sens du mouvement. */
  rang: number;
  className?: string;
  children: ReactNode;
}

const VUES: Variants = {
  entree: (sens: number) => ({ x: 48 * sens, opacity: 0 }),
  place: { x: 0, opacity: 1, transition: { duration: 0.28, ease: "easeOut" } },
  sortie: (sens: number) => ({ x: -48 * sens, opacity: 0, transition: { duration: 0.16, ease: "easeOut" } }),
};

/** Avancer fait entrer la vue par la droite, revenir la fait entrer par la gauche. */
export function Glissement({ cle, rang, className, children }: GlissementProps) {
  const [trace, setTrace] = useState({ rang, sens: 1 });
  if (trace.rang !== rang) setTrace({ rang, sens: rang > trace.rang ? 1 : -1 });

  return (
    <MotionConfig reducedMotion="user">
      <div className="glissement">
        <AnimatePresence mode="popLayout" initial={false} custom={trace.sens}>
          <motion.div
            key={cle}
            className={className}
            custom={trace.sens}
            variants={VUES}
            initial="entree"
            animate="place"
            exit="sortie"
          >
            {children}
          </motion.div>
        </AnimatePresence>
      </div>
    </MotionConfig>
  );
}
