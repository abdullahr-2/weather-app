export interface WeatherResponse {
  location: { name: string; region: string | null; country: string | null; latitude: number; longitude: number };
  current: { time: string; temperature: number; feelsLike: number; humidity: number;
             windSpeed: number; weatherCode: number; description: string; isDay: boolean };
  daily: DailyForecast[];
}
export interface DailyForecast {
  date: string; weatherCode: number; description: string;
  tempMax: number; tempMin: number; precipChance: number | null;
}