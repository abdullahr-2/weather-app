import type { WeatherResponse } from './weather';

/** Body for POST /api/requests and PUT /api/requests/{id}. Dates are "YYYY-MM-DD". */
export interface WeatherRequestInput {
  location: string;
  startDate: string;
  endDate: string;
  notes: string;
}

/** Mirrors the backend's WeatherRequestResponse record. */
export interface WeatherRequestRecord {
  id: number;
  locationQuery: string;
  location: WeatherResponse['location'];
  startDate: string;
  endDate: string;
  notes: string | null;
  summary: {
    avgHigh: number | null;
    avgLow: number | null;
    highest: number | null;
    lowest: number | null;
    totalPrecipitation: number | null;
    daysWithData: number;
  };
  temperatures: DayTemperature[];
  createdAt: string;
  updatedAt: string;
}

export interface DayTemperature {
  date: string;
  tempMax: number | null;
  tempMin: number | null;
  weatherCode: number | null;
  description: string | null;
  precipitation: number | null;
}
