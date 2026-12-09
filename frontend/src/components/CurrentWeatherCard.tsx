import type { WeatherResponse } from '../types/weather';
import { getWeatherIcon } from '../utils/weatherIcons';

interface Props {
  weather: WeatherResponse;
}

export default function CurrentWeatherCard({ weather }: Props) {
  const { location, current } = weather;
  // Skip null parts, e.g. coordinate searches have no region/country.
  const subtitle = [location.region, location.country].filter(Boolean).join(', ');

  const details = [
    { label: 'Feels like', value: `${Math.round(current.feelsLike)}°C` },
    { label: 'Humidity', value: `${current.humidity}%` },
    { label: 'Wind', value: `${Math.round(current.windSpeed)} km/h` },
  ];

  return (
    <section className="rounded-2xl bg-gradient-to-br from-sky-500 to-indigo-600 p-6 text-white shadow-lg">
      <h2 className="text-2xl font-bold sm:text-3xl">{location.name}</h2>
      {subtitle && <p className="text-sky-100">{subtitle}</p>}

      <div className="mt-4 flex items-center gap-4">
        <span className="text-6xl sm:text-7xl" role="img" aria-label={current.description}>
          {getWeatherIcon(current.weatherCode, current.isDay)}
        </span>
        <div>
          <p className="text-5xl font-light sm:text-6xl">{Math.round(current.temperature)}°C</p>
          <p className="text-lg text-sky-100">{current.description}</p>
        </div>
      </div>

      <dl className="mt-6 grid grid-cols-2 gap-3 sm:grid-cols-3">
        {details.map((d) => (
          <div key={d.label} className="rounded-xl bg-white/15 px-4 py-3">
            <dt className="text-sm text-sky-100">{d.label}</dt>
            <dd className="text-xl font-semibold">{d.value}</dd>
          </div>
        ))}
      </dl>
    </section>
  );
}
