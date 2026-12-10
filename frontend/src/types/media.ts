/** Mirrors the backend's VideoResult record. */
export interface Video {
  videoId: string;
  title: string;
  channel: string;
  thumbnailUrl: string | null;
  publishedAt: string;
}
