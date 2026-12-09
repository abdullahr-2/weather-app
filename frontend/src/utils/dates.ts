/**
 * Date helpers. Dates travel as "YYYY-MM-DD" strings (what <input type="date"> and the
 * backend both use). Appending T00:00 when parsing makes JavaScript read them as LOCAL
 * midnight; without it they're read as UTC and show as the previous day west of UTC.
 */

function parse(date: string): Date {
  return new Date(`${date}T00:00`);
}

/** Date → "YYYY-MM-DD" in the user's local time zone. */
export function toISODate(d: Date): string {
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

export function todayISO(offsetDays = 0): string {
  const d = new Date();
  d.setDate(d.getDate() + offsetDays);
  return toISODate(d);
}

/** "2026-12-09" → "Wed" */
export function weekday(date: string): string {
  return parse(date).toLocaleDateString(undefined, { weekday: 'short' });
}

/** "2026-12-09" → "Dec 9" */
export function formatDate(date: string): string {
  return parse(date).toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
}

/** "2026-12-09" → "Wed, Dec 9, 2026" */
export function formatLongDate(date: string): string {
  return parse(date).toLocaleDateString(undefined, {
    weekday: 'short', month: 'short', day: 'numeric', year: 'numeric',
  });
}

/** Number of days in an inclusive range. */
export function daysInRange(start: string, end: string): number {
  return Math.round((parse(end).getTime() - parse(start).getTime()) / 86_400_000) + 1;
}

/** ISO timestamp → "Dec 9, 2026, 5:32 PM" */
export function formatTimestamp(iso: string): string {
  return new Date(iso).toLocaleString(undefined, { dateStyle: 'medium', timeStyle: 'short' });
}
