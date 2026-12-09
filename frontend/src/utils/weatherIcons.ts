/**
 * Maps WMO weather codes (same groups as backend WeatherCodes.java) to an icon.
 * Components only call getWeatherIcon(), so swapping emoji for SVG icons later
 * only means changing this file.
 */
export function getWeatherIcon(code: number, isDay = true): string {
  if (code === 0) return isDay ? '☀️' : '🌙';
  if (code === 1 || code === 2) return isDay ? '⛅' : '☁️';
  if (code === 3) return '☁️';
  if (code === 45 || code === 48) return '🌫️';
  if (code >= 51 && code <= 57) return '🌦️';
  if ((code >= 61 && code <= 67) || (code >= 80 && code <= 82)) return '🌧️';
  if ((code >= 71 && code <= 77) || code === 85 || code === 86) return '❄️';
  if (code >= 95) return '⛈️';
  return '🌡️';
}

/** "2026-12-09" → "Wed". Appending T00:00 parses it as LOCAL midnight, not UTC,
 *  which would otherwise show the previous day in timezones west of UTC. */
export function weekday(date: string): string {
  return new Date(`${date}T00:00`).toLocaleDateString(undefined, { weekday: 'short' });
}

export function formatDate(date: string): string {
  return new Date(`${date}T00:00`).toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
}
