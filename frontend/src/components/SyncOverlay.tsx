import { motion } from 'framer-motion';
import type { CalendarAction } from '../api';

interface SyncOverlayProps {
  action: CalendarAction;
}

export function SyncOverlay({ action }: SyncOverlayProps) {
  const isRemove = action === 'remove';

  return (
    <motion.div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-md"
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      exit={{ opacity: 0 }}
    >
      <div className="glass-panel relative w-[min(90vw,420px)] overflow-hidden rounded-3xl p-10 text-center">
        <motion.div
          className="mx-auto mb-6 text-6xl"
          animate={{ rotate: isRemove ? 0 : 360 }}
          transition={{ duration: 2, repeat: isRemove ? 0 : Infinity, ease: 'linear' }}
        >
          {isRemove ? '🗑️' : '⚽'}
        </motion.div>
        <h3 className="font-display text-3xl">{isRemove ? 'Removing from Calendar' : 'Adding to Calendar'}</h3>
        <p className="mt-2 text-slate-400">
          {isRemove ? 'Clearing selected matches from your schedule...' : 'Kicking off your World Cup schedule...'}
        </p>
        <div className="mt-8 h-2 overflow-hidden rounded-full bg-white/10">
          <motion.div
            className={`h-full bg-gradient-to-r ${isRemove ? 'from-amber-400 to-red-500' : 'from-emerald-400 to-red-400'}`}
            initial={{ width: '0%' }}
            animate={{ width: '100%' }}
            transition={{ duration: 2.5, ease: 'easeInOut' }}
          />
        </div>
        {[0, 1, 2].map((i) => (
          <motion.span
            key={i}
            className="absolute text-2xl"
            initial={{ x: -80, y: 120, opacity: 0 }}
            animate={{ x: 180, y: 20, opacity: [0, 1, 0] }}
            transition={{ duration: 1.8, repeat: Infinity, delay: i * 0.4 }}
          >
            📅
          </motion.span>
        ))}
      </div>
    </motion.div>
  );
}
