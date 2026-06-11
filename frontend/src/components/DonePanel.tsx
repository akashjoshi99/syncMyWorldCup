import { motion } from 'framer-motion';
import type { CalendarAction, SyncResult } from '../api';

interface DonePanelProps {
  result: SyncResult;
  action: CalendarAction;
  onReset: () => void;
}

export function DonePanel({ result, action, onReset }: DonePanelProps) {
  const isRemove = action === 'remove';

  return (
    <motion.section
      className="glass-panel mx-auto max-w-2xl rounded-3xl p-10 text-center"
      initial={{ opacity: 0, scale: 0.8 }}
      animate={{ opacity: 1, scale: 1 }}
      exit={{ opacity: 0, y: -20 }}
      transition={{ type: 'spring', stiffness: 180, damping: 16 }}
    >
      <motion.div
        className="mx-auto mb-4 text-7xl"
        animate={{ scale: [1, 1.2, 1], rotate: [0, 10, -10, 0] }}
        transition={{ duration: 1.2 }}
      >
        {isRemove ? '🗑️' : '🎉'}
      </motion.div>
      <h2 className="font-display text-5xl">{isRemove ? 'Calendar Updated' : "You're Match Ready!"}</h2>
      <p className="mt-4 text-lg text-slate-300">
        {isRemove
          ? result.deleted > 0
            ? `${result.deleted} events removed${result.skipped > 0 ? ` · ${result.skipped} not found` : ''} · ${result.totalMatches} total matches`
            : `No events removed · ${result.skipped} not found · ${result.totalMatches} total matches`
          : `${result.created} new events added · ${result.skipped} already synced · ${result.totalMatches} total matches`}
      </p>
      {result.warnings?.length > 0 && (
        <p className="mt-2 text-sm text-amber-300/90">{result.warnings.join(' ')}</p>
      )}
      <div className="mt-8 flex flex-col gap-3 sm:flex-row sm:justify-center">
        <a
          href={result.calendarUrl}
          target="_blank"
          rel="noreferrer"
          className="glass-button rounded-full px-6 py-3 font-semibold"
        >
          Open Google Calendar
        </a>
        <button onClick={onReset} className="rounded-full bg-white/10 px-6 py-3 font-semibold hover:bg-white/20">
          {isRemove ? 'Back to Teams' : 'Sync More Teams'}
        </button>
      </div>
    </motion.section>
  );
}
