import { motion } from 'framer-motion';
import { logout, type Team } from '../api';

interface TeamSelectorProps {
  teams: Team[];
  selected: Set<string>;
  selectAll: boolean;
  onToggle: (teamId: string) => void;
  onSelectAll: () => void;
  onSync: () => void;
  onRemove: () => void;
  userName?: string | null;
}

export function TeamSelector({
  teams,
  selected,
  selectAll,
  onToggle,
  onSelectAll,
  onSync,
  onRemove,
  userName,
}: TeamSelectorProps) {
  const subscribedCount = teams.filter((team) => team.subscribed).length;
  const selectedCount = selectAll ? teams.length : selected.size;
  const removableCount = selectAll
    ? subscribedCount
    : [...selected].filter((id) => teams.find((team) => team.id === id)?.subscribed).length;

  return (
    <motion.section
      initial={{ opacity: 0, y: 30 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -20 }}
      transition={{ duration: 0.6 }}
      className="glass-panel mx-auto max-w-5xl rounded-3xl p-6 md:p-10"
    >
      <div className="mb-8 flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
        <div>
          <p className="text-sm uppercase tracking-widest text-emerald-300/70">Welcome {userName?.split(' ')[0] ?? 'fan'}</p>
          <h2 className="font-display text-4xl md:text-5xl">Pick Your Teams</h2>
          <p className="mt-2 text-slate-400">Select nations or grab every match on the schedule.</p>
          {subscribedCount > 0 && (
            <p className="mt-3 text-sm text-teal-300">
              {subscribedCount} team{subscribedCount === 1 ? '' : 's'} already on your calendar — select them to remove.
            </p>
          )}
        </div>
        <div className="flex flex-wrap items-center gap-3">
          <button
            onClick={onSelectAll}
            className={`glass-button rounded-full px-5 py-2 text-sm font-semibold ${selectAll ? 'ring-2 ring-emerald-400/60' : ''}`}
          >
            Select All Teams
          </button>
          <button
            onClick={logout}
            className="rounded-full border border-white/15 px-4 py-2 text-sm text-slate-400 transition hover:border-white/30 hover:text-slate-200"
          >
            Sign out
          </button>
        </div>
      </div>

      <div className="grid max-h-[50vh] grid-cols-2 gap-3 overflow-y-auto pr-1 sm:grid-cols-3 lg:grid-cols-4">
        {teams.map((team, index) => {
          const isSelected = selectAll || selected.has(team.id);
          return (
            <motion.button
              key={team.id}
              onClick={() => onToggle(team.id)}
              initial={{ opacity: 0, scale: 0.9 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ delay: index * 0.015 }}
              whileHover={{ scale: 1.03 }}
              whileTap={{ scale: 0.97 }}
              className={`relative rounded-2xl border px-3 py-4 text-left transition-all ${
                isSelected
                  ? 'border-emerald-400/60 bg-emerald-500/15 shadow-[0_0_24px_rgba(16,185,129,0.25)]'
                  : team.subscribed
                    ? 'border-teal-400/40 bg-teal-500/10 hover:bg-teal-500/15'
                    : 'border-white/10 bg-white/5 hover:bg-white/10'
              }`}
            >
              {team.subscribed && (
                <span className="absolute right-2 top-2 rounded-full bg-teal-500/20 px-2 py-0.5 text-[10px] font-semibold uppercase tracking-wide text-teal-200">
                  On calendar
                </span>
              )}
              <div className="text-xs uppercase tracking-wide text-slate-400">{team.group}</div>
              <div className="mt-1 font-semibold">{team.name}</div>
            </motion.button>
          );
        })}
      </div>

      <div className="mt-8 flex flex-col gap-3 sm:flex-row">
        <motion.button
          onClick={onSync}
          disabled={selectedCount === 0}
          className="flex-1 rounded-2xl bg-gradient-to-r from-emerald-500 via-teal-500 to-red-500 px-6 py-4 text-lg font-bold disabled:cursor-not-allowed disabled:opacity-40"
          whileHover={{ scale: selectedCount > 0 ? 1.02 : 1 }}
          whileTap={{ scale: selectedCount > 0 ? 0.98 : 1 }}
        >
          Sync {selectedCount} Team{selectedCount === 1 ? '' : 's'} to Calendar
        </motion.button>
        <motion.button
          onClick={onRemove}
          disabled={removableCount === 0}
          className="flex-1 rounded-2xl border border-red-400/40 bg-red-500/10 px-6 py-4 text-lg font-bold text-red-100 disabled:cursor-not-allowed disabled:opacity-40"
          whileHover={{ scale: removableCount > 0 ? 1.02 : 1 }}
          whileTap={{ scale: removableCount > 0 ? 0.98 : 1 }}
        >
          Remove {removableCount} Team{removableCount === 1 ? '' : 's'} from Calendar
        </motion.button>
      </div>
    </motion.section>
  );
}
