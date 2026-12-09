import { useState } from 'react';
import { fetchWeather } from './api/weather';
import CurrentWeatherCard from './components/CurrentWeatherCard';
import ErrorBanner from './components/ErrorBanner';
import ForecastGrid from './components/ForecastGrid';
import SearchBar from './components/SearchBar';
import type { WeatherResponse } from './types/weather';

export default function App() {
  const [weather, setWeather] = useState<WeatherResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleSearch(q: string) {
    setLoading(true);
    setError(null);
    try {
      setWeather(await fetchWeather(q));
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Something went wrong.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="min-h-screen bg-slate-100">
      <main className="mx-auto flex max-w-5xl flex-col gap-6 p-4 sm:p-6">
        <header>
          <h1 className="text-3xl font-bold text-slate-900">Weather App</h1>
          <p className="text-slate-600">by Abdullah</p>
        </header>

        <SearchBar onSearch={handleSearch} loading={loading} />

        {error && <ErrorBanner message={error} onDismiss={() => setError(null)} />}

        {loading && <p className="text-slate-600" aria-live="polite">Loading weather…</p>}

        {weather && !loading && (
          <>
            <CurrentWeatherCard weather={weather} />
            <ForecastGrid days={weather.daily} />
          </>
        )}

        {!weather && !loading && !error && (
          <p className="text-center text-slate-500">
            Search for a city, postal code, or coordinates to see the weather.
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
