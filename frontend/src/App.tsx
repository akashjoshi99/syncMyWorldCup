import { AnimatePresence } from 'framer-motion';
import { useCallback, useEffect, useState } from 'react';
import {
  AppPhase,
  CalendarAction,
  fetchMe,
  fetchTeams,
  loginWithGoogle,
  removeFromCalendar,
  syncCalendar,
  SyncResult,
  Team,
  User,
} from './api';
import { Background } from './components/Background';
import { DonePanel } from './components/DonePanel';
import { LandingHero } from './components/LandingHero';
import { SyncOverlay } from './components/SyncOverlay';
import { TeamSelector } from './components/TeamSelector';

export default function App() {
  const [phase, setPhase] = useState<AppPhase>('landing');
  const [user, setUser] = useState<User | null>(null);
  const [teams, setTeams] = useState<Team[]>([]);
  const [selected, setSelected] = useState<Set<string>>(new Set());
  const [selectAll, setSelectAll] = useState(false);
  const [syncResult, setSyncResult] = useState<SyncResult | null>(null);
  const [lastAction, setLastAction] = useState<CalendarAction>('sync');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const loadTeams = useCallback(async () => {
    const teamList = await fetchTeams();
    setTeams(teamList);
  }, []);

  const bootstrap = useCallback(async (retries = 0) => {
    setLoading(true);
    setError(null);
    try {
      const me = await fetchMe();
      if (!me.authenticated && retries < 3 && window.location.search.includes('login=success')) {
        await new Promise((resolve) => setTimeout(resolve, 400));
        return bootstrap(retries + 1);
      }

      setUser(me);
      if (me.authenticated) {
        await loadTeams();
        setPhase('teamSelect');
      } else {
        setPhase('landing');
      }
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to load app');
    } finally {
      setLoading(false);
    }
  }, [loadTeams]);

  useEffect(() => {
    bootstrap();
    if (window.location.search.includes('login=success')) {
      window.history.replaceState({}, '', '/');
    }
  }, [bootstrap]);

  const handleToggleTeam = (teamId: string) => {
    setSelectAll(false);
    setSelected((prev) => {
      const next = new Set(prev);
      if (next.has(teamId)) {
        next.delete(teamId);
      } else {
        next.add(teamId);
      }
      return next;
    });
  };

  const handleSelectAll = () => {
    setSelectAll((prev) => !prev);
    setSelected(new Set());
  };

  const runCalendarAction = async (action: CalendarAction) => {
    if (!selectAll && selected.size === 0) {
      return;
    }

    if (action === 'remove') {
      const removable = selectAll
        ? teams.filter((team) => team.subscribed).length
        : [...selected].filter((id) => teams.find((team) => team.id === id)?.subscribed).length;
      const label = selectAll ? 'all subscribed teams' : `${removable} subscribed team${removable === 1 ? '' : 's'}`;
      if (!window.confirm(`Remove ${label} from your World Cup calendar?`)) {
        return;
      }
    }

    setLastAction(action);
    setPhase('syncing');
    setError(null);
    try {
      const result =
        action === 'sync'
          ? await syncCalendar([...selected], selectAll)
          : await removeFromCalendar([...selected], selectAll);
      setSyncResult(result);
      await loadTeams();
      setSelected(new Set());
      setSelectAll(false);
      setPhase('done');
    } catch (e) {
      setError(e instanceof Error ? e.message : action === 'sync' ? 'Sync failed' : 'Remove failed');
      setPhase('teamSelect');
    }
  };

  const handleReset = async () => {
    setSyncResult(null);
    try {
      await loadTeams();
    } catch {
      // keep existing team list if refresh fails
    }
    setPhase('teamSelect');
  };

  return (
    <div className="relative min-h-screen overflow-hidden">
      <Background />
      <main className="relative z-10 mx-auto max-w-6xl px-4 py-10 md:py-16">
        <header className="mb-10 text-center">
          <p className="text-xs uppercase tracking-[0.4em] text-slate-500">Sync My World Cup</p>
        </header>

        {loading && (
          <div className="glass-panel mx-auto max-w-md rounded-2xl p-8 text-center text-slate-300">
            Warming up the pitch...
          </div>
        )}

        {error && (
          <div className="mx-auto mb-6 max-w-2xl rounded-2xl border border-red-400/30 bg-red-500/10 px-4 py-3 text-red-200">
            {error}
          </div>
        )}

        <AnimatePresence mode="wait">
          {!loading && phase === 'landing' && <LandingHero key="landing" onLogin={loginWithGoogle} />}
          {!loading && phase === 'teamSelect' && (
            <TeamSelector
              key="teams"
              teams={teams}
              selected={selected}
              selectAll={selectAll}
              onToggle={handleToggleTeam}
              onSelectAll={handleSelectAll}
              onSync={() => runCalendarAction('sync')}
              onRemove={() => runCalendarAction('remove')}
              userName={user?.name}
            />
          )}
          {!loading && phase === 'done' && syncResult && (
            <DonePanel key="done" result={syncResult} action={lastAction} onReset={handleReset} />
          )}
        </AnimatePresence>
      </main>

      <AnimatePresence>
        {phase === 'syncing' && <SyncOverlay key="sync" action={lastAction} />}
      </AnimatePresence>
    </div>
  );
}
