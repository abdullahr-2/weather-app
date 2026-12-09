import { useState } from 'react';
import { fetchWeather } from './api/weather';
import CurrentWeatherCard from './components/CurrentWeatherCard';
import ErrorBanner from './components/ErrorBanner';
import ForecastGrid from './components/ForecastGrid';
import SearchBar from './components/SearchBar';
import type { WeatherResponse } from './types/weather';
import { getCurrentPosition } from './utils/geolocation';

export default function App() {
  const [weather, setWeather] = useState<WeatherResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  // null = idle; otherwise the message to show while we wait.
  const [loadingMessage, setLoadingMessage] = useState<string | null>(null);
  const loading = loadingMessage !== null;

  /** Shared wrapper: shows a loading message, clears old errors, and catches new ones. */
  async function run(task: () => Promise<WeatherResponse>) {
    setError(null);
    try {
      setWeather(await task());
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Something went wrong.');
    } finally {
      setLoadingMessage(null);
    }
  }

  function handleSearch(q: string) {
    setLoadingMessage('Loading weather…');
    run(() => fetchWeather(q));
  }

  function handleUseLocation() {
    setLoadingMessage('Finding your location…');
    run(async () => {
      const { latitude, longitude } = await getCurrentPosition();
      setLoadingMessage('Loading weather…');
      // The backend already accepts "lat,lon"; 4 decimals is ~11 m, plenty for weather.
      return fetchWeather(`${latitude.toFixed(4)},${longitude.toFixed(4)}`);
    });
  }

  return (
    <div className="min-h-screen bg-slate-100">
      <main className="mx-auto flex max-w-5xl flex-col gap-6 p-4 sm:p-6">
        <header>
          <h1 className="text-3xl font-bold text-slate-900">Weather App</h1>
          <p className="text-slate-600">by Abdullah</p>
        </header>

        <SearchBar onSearch={handleSearch} onUseLocation={handleUseLocation} loading={loading} />

        {error && <ErrorBanner message={error} onDismiss={() => setError(null)} />}

        {loading && <p className="text-slate-600" aria-live="polite">{loadingMessage}</p>}

        {weather && !loading && (
          <>
            <CurrentWeatherCard weather={weather} />
            <ForecastGrid days={weather.daily} />
          </>
        )}

        {!weather && !loading && !error && (
          <p className="text-center text-slate-500">
            Search for a city, postal code, landmark, or coordinates, or use your current location.
          </p>
        )}

        <footer className="mt-4 border-t border-slate-200 pt-4 text-center text-xs text-slate-500">
          Weather data by{' '}
          <a href="https://open-meteo.com/" className="underline hover:text-slate-700" target="_blank" rel="noreferrer">
            Open-Meteo
          </a>
          . Location search uses data ©{' '}
          <a href="https://www.openstreetmap.org/copyright" className="underline hover:text-slate-700" target="_blank" rel="noreferrer">
            OpenStreetMap contributors
          </a>
          .
        </footer>
      </main>
    </div>
  );
}
