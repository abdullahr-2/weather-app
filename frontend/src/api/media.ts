import type { Video } from '../types/media';
import { apiFetch } from './client';

/** YouTube travel videos for a place. Rejects with ApiError status 503 if not configured. */
export function fetchVideos(location: string): Promise<Video[]> {
  return apiFetch(`/api/media/videos?location=${encodeURIComponent(location)}`);
}
