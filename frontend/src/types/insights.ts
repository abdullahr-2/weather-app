/** Mirrors the backend's InsightsResponse. */
export interface Insight {
  id: string;
  icon: string;
  title: string;
  value: string;
  level: 'good' | 'moderate' | 'warning';
  advice: string;
}

export interface InsightsResponse {
  insights: Insight[];
}
