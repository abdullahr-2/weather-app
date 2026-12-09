import type { WeatherResponse } from '../types/weather';
import { apiFetch } from './client';

/** Live weather: current conditions + 5-day forecast. */
export function fetchWeather(q: string): Promise<WeatherResponse> {
  // encodeURIComponent: "Paris, France" or "São Paulo" would otherwise break the URL.
  return apiFetch<WeatherResponse>(`/api/weather?q=${encodeURIComponent(q)}`);
}
