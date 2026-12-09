import type { WeatherRequestInput, WeatherRequestRecord } from '../types/requests';
import { apiFetch } from './client';

/** CRUD calls for saved weather requests (backend: WeatherRequestController). */

const BASE = '/api/requests';

export function listRequests(): Promise<WeatherRequestRecord[]> {
  return apiFetch(BASE);
}

export function createRequest(input: WeatherRequestInput): Promise<WeatherRequestRecord> {
  return apiFetch(BASE, { method: 'POST', body: JSON.stringify(input) });
}

export function updateRequest(id: number, input: WeatherRequestInput): Promise<WeatherRequestRecord> {
  return apiFetch(`${BASE}/${id}`, { method: 'PUT', body: JSON.stringify(input) });
}

export function deleteRequest(id: number): Promise<void> {
  return apiFetch(`${BASE}/${id}`, { method: 'DELETE' });
}
