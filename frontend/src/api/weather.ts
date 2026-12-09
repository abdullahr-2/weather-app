import type { WeatherResponse } from '../types/weather';

/**
 * The only place the frontend talks to /api/weather.
 * Throws an Error whose message is safe to show to the user.
 */
export async function fetchWeather(q: string): Promise<WeatherResponse> {
  let res: Response;
  try {
    res = await fetch(`/api/weather?q=${encodeURIComponent(q)}`);
  } catch {
    // fetch only rejects when the request couldn't be made at all (network/backend down).
    throw new Error('Cannot reach the server. Please check your connection and try again.');
  }

  if (!res.ok) {
    // Our backend returns ProblemDetail JSON: { title, status, detail }.
    // The Vite proxy returns a non-JSON 5xx when the backend isn't running.
    const body = await res.json().catch(() => null);
    throw new Error(
      body?.detail ??
        (res.status >= 500
          ? 'The weather service is unavailable right now. Please try again shortly.'
          : `Something went wrong (HTTP ${res.status}).`),
    );
  }

  return res.json();
}
