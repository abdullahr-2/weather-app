import type { DailyForecast } from '../types/weather';
import { formatDate, weekday } from '../utils/dates';
import { getWeatherIcon } from '../utils/weatherIcons';

interface Props {
  days: DailyForecast[];
}

export default function ForecastGrid({ days }: Props) {
  return (
    <section>
      <h2 className="mb-3 text-xl font-semibold text-slate-800">5-Day Forecast</h2>
      {/* Mobile-first: 2 columns on phones, 3 on tablets, all 5 in a row on desktop. */}
      <ul className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
        {days.map((day, i) => (
          <li
            key={day.date}
            className="flex flex-col items-center rounded-2xl border border-slate-200 bg-white p-4 text-center shadow-sm"
          >
            <p className="font-semibold text-slate-800">{i === 0 ? 'Today' : weekday(day.date)}</p>
            <p className="text-sm text-slate-500">{formatDate(day.date)}</p>
            <span className="my-2 text-4xl" role="img" aria-label={day.description}>
              {getWeatherIcon(day.weatherCode)}
            </span>
            <p className="text-sm text-slate-600">{day.description}</p>
            <p className="mt-2 text-lg">
              <span className="font-semibold text-slate-900">{Math.round(day.tempMax)}°</span>{' '}
              <span className="text-slate-500">{Math.round(day.tempMin)}°</span>
            </p>
            {day.precipChance != null && (
              <p className="text-sm text-sky-700">💧 {day.precipChance}%</p>
            )}
          </li>
        ))}
      </ul>
    </section>
  );
}
