import { useState } from 'react';
import { fetchWeather } from '../api/weather';
import CurrentWeatherCard from '../components/CurrentWeatherCard';
import ErrorBanner from '../components/ErrorBanner';
import ForecastGrid from '../components/ForecastGrid';
import LocationMap from '../components/LocationMap';
import SearchBar from '../components/SearchBar';
import TravelInsights from '../components/TravelInsights';
import VideoList from '../components/VideoList';
import type { WeatherResponse } from '../types/weather';
import { getCurrentPosition } from '../utils/geolocation';

interface Props {
  /** Jump to the History page with this location filled in. */
  onSaveRange: (location: string) => void;
}

/** Live weather: search or "use my location" → current conditions + 5-day forecast. */
export default function WeatherPage({ onSaveRange }: Props) {
  const [weather, setWeather] = useState<WeatherResponse | null>(null);
  const [lastQuery, setLastQuery] = useState('');
  const [error, setError] = useState<string | null>(null);
  // null = idle; otherwise the message to show while we wait.
  const [loadingMessage, setLoadingMessage] = useState<string | null>(null);
  const loading = loadingMessage !== null;

  /** Shared wrapper: shows a loading message, clears old errors, and catches new ones. */
  async function run(task: () => Promise<{ data: WeatherResponse; query: string }>) {
    setError(null);
    try {
      const { data, query } = await task();
      setWeather(data);
      setLastQuery(query);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Something went wrong.');
    } finally {
      setLoadingMessage(null);
    }
  }

  function handleSearch(q: string) {
    setLoadingMessage('Loading weather…');
    run(async () => ({ data: await fetchWeather(q), query: q }));
  }

  function handleUseLocation() {
    setLoadingMessage('Finding your location…');
    run(async () => {
      const { latitude, longitude } = await getCurrentPosition();
      setLoadingMessage('Loading weather…');
      // The backend already accepts "lat,lon"; 4 decimals is ~11 m, plenty for weather.
      const query = `${latitude.toFixed(4)},${longitude.toFixed(4)}`;
      return { data: await fetchWeather(query), query };
    });
  }

  return (
    <div className="flex flex-col gap-6">
      <SearchBar onSearch={handleSearch} onUseLocation={handleUseLocation} loading={loading} />

      {error && <ErrorBanner message={error} onDismiss={() => setError(null)} />}

      {loading && <p className="text-slate-600" aria-live="polite">{loadingMessage}</p>}

      {weather && !loading && (
        <>
          <CurrentWeatherCard weather={weather} />
          <ForecastGrid days={weather.daily} />
          {/* key: a new place remounts the component, resetting it to "loading". */}
          <TravelInsights
            key={`${weather.location.latitude},${weather.location.longitude}`}
            latitude={weather.location.latitude}
            longitude={weather.location.longitude}
          />
          <LocationMap location={weather.location} />
          {/* Videos need a real place name (not raw coordinates out at sea).
              key: a new place remounts the list, resetting its loading state. */}
          {weather.location.country && (
            <VideoList key={videoPlace(weather)} place={videoPlace(weather)} />
          )}
          <div className="flex flex-col items-start gap-2 rounded-2xl border border-sky-200 bg-sky-50 p-4 sm:flex-row sm:items-center sm:justify-between">
            <p className="text-sm text-sky-900">
              Planning a trip? Look up and save temperatures for specific dates in {weather.location.name}.
            </p>
            <button
              type="button"
              onClick={() => onSaveRange(lastQuery)}
              className="shrink-0 rounded-xl bg-sky-600 px-4 py-2 text-sm font-semibold text-white hover:bg-sky-700"
            >
              📅 Save a date range
            </button>
          </div>
        </>
      )}

      {!weather && !loading && !error && (
        <p className="text-center text-slate-500">
          Search for a city, postal code, landmark, or coordinates, or use your current location.
        </p>
      )}
    </div>
  );
}

/** "Eiffel Tower, France" — name + country is specific enough for a good video search. */
function videoPlace(weather: WeatherResponse): string {
  return [weather.location.name, weather.location.country].filter(Boolean).join(', ');
}
