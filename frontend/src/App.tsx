import { useState } from 'react';
import { useHashRoute, type Route } from './hooks/useHashRoute';
import AboutPage from './pages/AboutPage';
import HistoryPage from './pages/HistoryPage';
import WeatherPage from './pages/WeatherPage';

const TABS: { route: Route; label: string }[] = [
  { route: 'weather', label: 'Weather' },
  { route: 'history', label: 'History' },
  { route: 'about', label: 'About' },
];

export default function App() {
  const [route, navigate] = useHashRoute();
  const [prefill, setPrefill] = useState<{ location: string; key: number } | null>(null);

  function handleSaveRange(location: string) {
    setPrefill({ location, key: Date.now() }); // new key → the form picks up the new location
    navigate('history');
  }

  return (
    <div className="min-h-screen bg-slate-100">
      <main className="mx-auto flex max-w-5xl flex-col gap-6 p-4 sm:p-6">
        <header className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <h1 className="text-3xl font-bold text-slate-900">Weather App</h1>
            <p className="text-slate-600">
              by Abdullah ·{' '}
              <a href="#/about" className="text-sky-700 hover:underline">
                About PM Accelerator
              </a>
            </p>
          </div>
          <nav aria-label="Main" className="flex gap-1 rounded-xl bg-slate-200 p-1">
            {TABS.map((t) => (
              <a
                key={t.route}
                href={t.route === 'weather' ? '#/' : `#/${t.route}`}
                aria-current={route === t.route ? 'page' : undefined}
                className={`flex-1 rounded-lg px-4 py-2 text-center text-sm font-semibold whitespace-nowrap transition sm:flex-none ${
                  route === t.route ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-600 hover:text-slate-900'
                }`}
              >
                {t.label}
              </a>
            ))}
          </nav>
        </header>

        {/* Both pages stay mounted (just hidden), so switching tabs keeps your search
            results and the loaded history instead of starting over. */}
        <div hidden={route !== 'weather'}>
          <WeatherPage onSaveRange={handleSaveRange} />
        </div>
        <div hidden={route !== 'history'}>
          <HistoryPage prefill={prefill} />
        </div>
        {route === 'about' && <AboutPage />}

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
