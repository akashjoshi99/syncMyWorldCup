import { motion } from 'framer-motion';

interface LandingHeroProps {
  onLogin: () => void;
}

export function LandingHero({ onLogin }: LandingHeroProps) {
  return (
    <motion.section
      className="flex min-h-[70vh] flex-col items-center justify-center text-center"
      initial={{ opacity: 0, y: 40 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, scale: 0.95 }}
      transition={{ duration: 0.7 }}
    >
      <motion.div
        className="mb-8 text-8xl animate-float"
        animate={{ rotate: [0, 8, -8, 0] }}
        transition={{ duration: 4, repeat: Infinity }}
      >
        🏆
      </motion.div>
      <p className="mb-2 text-sm uppercase tracking-[0.35em] text-emerald-300/80">USA · MEXICO · CANADA</p>
      <h1 className="font-display text-6xl md:text-8xl tracking-wide bg-gradient-to-r from-white via-emerald-200 to-red-300 bg-clip-text text-transparent">
        WORLD CUP 2026
      </h1>
      <p className="mt-6 max-w-xl text-lg text-slate-300">
        Sync your favorite teams&apos; matches straight to Google Calendar. One login. One click. All the drama.
      </p>
      <motion.button
        onClick={onLogin}
        className="glass-button mt-10 rounded-full px-10 py-4 text-lg font-semibold animate-pulseGlow"
        whileHover={{ scale: 1.05 }}
        whileTap={{ scale: 0.98 }}
      >
        Sign in with Google
      </motion.button>
    </motion.section>
  );
}
