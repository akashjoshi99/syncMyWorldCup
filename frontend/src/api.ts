export interface User {
  authenticated: boolean;
  email: string | null;
  name: string | null;
  pictureUrl: string | null;
}

export interface Team {
  id: string;
  name: string;
  group: string;
  subscribed: boolean;
}

export interface SyncResult {
  created: number;
  deleted: number;
  skipped: number;
  totalMatches: number;
  calendarUrl: string;
  warnings: string[];
}

export type CalendarAction = 'sync' | 'remove';

export type AppPhase = 'landing' | 'teamSelect' | 'syncing' | 'done';

async function readJson<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const body = await response.text();
    if (body) {
      try {
        const data = JSON.parse(body) as { error?: string };
        if (data.error) {
          throw new Error(data.error);
        }
      } catch (e) {
        if (e instanceof Error && e.message !== response.statusText) {
          throw e;
        }
      }
    }
    throw new Error(body || response.statusText);
  }
  return response.json() as Promise<T>;
}

function getCsrfToken(): string | null {
  const match = document.cookie.match(/XSRF-TOKEN=([^;]+)/);
  return match ? decodeURIComponent(match[1]) : null;
}

export async function fetchMe(): Promise<User> {
  return readJson<User>(await fetch('/api/me', { credentials: 'include' }));
}

export async function fetchTeams(): Promise<Team[]> {
  return readJson<Team[]>(await fetch('/api/teams', { credentials: 'include' }));
}

async function postCalendarAction(
  path: string,
  teamIds: string[],
  selectAll: boolean,
): Promise<SyncResult> {
  const csrf = getCsrfToken();
  const headers: Record<string, string> = { 'Content-Type': 'application/json' };
  if (csrf) {
    headers['X-XSRF-TOKEN'] = csrf;
  }

  return readJson<SyncResult>(
    await fetch(path, {
      method: 'POST',
      credentials: 'include',
      headers,
      body: JSON.stringify({
        teamIds: selectAll ? ['ALL'] : teamIds,
        timezone: Intl.DateTimeFormat().resolvedOptions().timeZone,
        selectAll,
      }),
    }),
  );
}

export async function syncCalendar(teamIds: string[], selectAll: boolean): Promise<SyncResult> {
  return postCalendarAction('/api/calendar/sync', teamIds, selectAll);
}

export async function removeFromCalendar(teamIds: string[], selectAll: boolean): Promise<SyncResult> {
  return postCalendarAction('/api/calendar/remove', teamIds, selectAll);
}

export function loginWithGoogle() {
  window.location.href = '/oauth2/authorization/google';
}

export function logout() {
  window.location.href = '/api/logout';
}
