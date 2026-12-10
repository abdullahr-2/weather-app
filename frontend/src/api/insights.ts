import type { InsightsResponse } from '../types/insights';
import { apiFetch } from './client';

/** Travel insights (UV, air quality, rain, daylight, packing…) for a point. */
export function fetchInsights(lat: number, lon: number): Promise<InsightsResponse> {
  return apiFetch(`/api/insights?lat=${lat}&lon=${lon}`);
}
