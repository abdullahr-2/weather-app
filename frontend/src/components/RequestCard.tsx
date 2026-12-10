import { useState } from 'react';
import { deleteRequest, updateRequest } from '../api/requests';
import type { WeatherRequestInput, WeatherRequestRecord } from '../types/requests';
import { daysInRange, formatLongDate, formatTimestamp } from '../utils/dates';
import { getWeatherIcon } from '../utils/weatherIcons';
import ExportLinks from './ExportLinks';
import RequestForm from './RequestForm';

interface Props {
  record: WeatherRequestRecord;
  onUpdated: (record: WeatherRequestRecord) => void;
  onDeleted: (id: number) => void;
}

type Mode = 'view' | 'edit' | 'confirmDelete';

export default function RequestCard({ record, onUpdated, onDeleted }: Props) {
  const [mode, setMode] = useState<Mode>('view');
  const [showDays, setShowDays] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const { location, summary } = record;
  const place = [location.region, location.country].filter(Boolean).join(', ');
  const days = daysInRange(record.startDate, record.endDate);
  // Show what the user typed only when it differs from the resolved name ("eiffel tower" → "Eiffel Tower").
  const showQuery = record.locationQuery.toLowerCase() !== location.name.toLowerCase();

  async function handleUpdate(input: WeatherRequestInput) {
    const updated = await updateRequest(record.id, input); // errors are shown by the form
    onUpdated(updated);
    setMode('view');
  }

  async function handleDelete() {
    setDeleting(true);
    setError(null);
    try {
      await deleteRequest(record.id);
      onDeleted(record.id);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Could not delete this request.');
      setDeleting(false);
      setMode('view');
    }
  }

  if (mode === 'edit') {
    return (
      <article className="rounded-2xl border-2 border-sky-300 bg-white p-4 shadow-sm sm:p-6">
        <h3 className="mb-4 text-lg font-semibold text-slate-800">Edit request #{record.id}</h3>
        <RequestForm
          initial={{
            location: record.locationQuery,
            startDate: record.startDate,
            endDate: record.endDate,
            notes: record.notes ?? '',
          }}
          submitLabel="Save changes"
          onSubmit={handleUpdate}
          onCancel={() => setMode('view')}
        />
        <p className="mt-3 text-xs text-slate-500">
          Temperatures are re-fetched automatically if you change the location or dates.
        </p>
      </article>
    );
  }

  return (
    <article className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm sm:p-6">
      {/* Header: stacks on phones, title left / buttons right from sm up. */}
      <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
        <div className="min-w-0">
          <h3 className="text-xl font-bold text-slate-900">{location.name}</h3>
          {place && <p className="text-slate-600">{place}</p>}
          {showQuery && (
            <p className="text-xs text-slate-400">You searched: “{record.locationQuery}”</p>
          )}
          <p className="mt-1 text-sm font-medium text-sky-700">
            {formatLongDate(record.startDate)}
            {record.endDate !== record.startDate && <> – {formatLongDate(record.endDate)}</>}
            <span className="text-slate-500"> · {days} day{days > 1 ? 's' : ''}</span>
          </p>
        </div>

        {mode === 'confirmDelete' ? (
          <div className="flex items-center gap-2 rounded-xl bg-red-50 p-2" role="group" aria-label="Confirm delete">
            <span className="px-1 text-sm text-red-800">Delete this request?</span>
            <button
              type="button"
              onClick={handleDelete}
              disabled={deleting}
              className="rounded-lg bg-red-600 px-3 py-1.5 text-sm font-semibold text-white hover:bg-red-700 disabled:opacity-60"
            >
              {deleting ? 'Deleting…' : 'Delete'}
            </button>
            <button
              type="button"
              onClick={() => setMode('view')}
              disabled={deleting}
              className="rounded-lg px-3 py-1.5 text-sm font-semibold text-slate-700 hover:bg-white"
            >
              Cancel
            </button>
          </div>
        ) : (
          <div className="flex gap-2">
            <button
              type="button"
              onClick={() => setMode('edit')}
              className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm font-semibold text-slate-700 hover:bg-slate-50"
            >
              Edit
            </button>
            <button
              type="button"
              onClick={() => setMode('confirmDelete')}
              className="rounded-lg border border-red-200 px-3 py-1.5 text-sm font-semibold text-red-700 hover:bg-red-50"
            >
              Delete
            </button>
          </div>
        )}
      </div>

      {record.notes && (
        <p className="mt-3 rounded-lg bg-slate-50 px-3 py-2 text-sm text-slate-700">📝 {record.notes}</p>
      )}

      {error && (
        <p role="alert" className="mt-3 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </p>
      )}

      {/* Summary stats: 2 columns on phones, 4 from sm up. */}
      <dl className="mt-4 grid grid-cols-2 gap-2 sm:grid-cols-4">
        <Stat label="Avg high / low" value={`${temp(summary.avgHigh)} / ${temp(summary.avgLow)}`} />
        <Stat label="Warmest" value={temp(summary.highest)} />
        <Stat label="Coldest" value={temp(summary.lowest)} />
        <Stat
          label="Total precipitation"
          value={summary.totalPrecipitation == null ? '–' : `${summary.totalPrecipitation} mm`}
        />
      </dl>
      {summary.daysWithData < days && (
        <p className="mt-2 text-xs text-amber-700">
          Data is available for {summary.daysWithData} of {days} days (very recent days may not be in the archive yet).
        </p>
      )}

      <button
        type="button"
        onClick={() => setShowDays((s) => !s)}
        aria-expanded={showDays}
        className="mt-4 text-sm font-semibold text-sky-700 hover:underline"
      >
        {showDays ? '▾ Hide daily temperatures' : '▸ Show daily temperatures'}
      </button>

      {showDays && (
        // overflow-x-auto: on narrow phones the table scrolls sideways instead of breaking the layout.
        <div className="mt-2 overflow-x-auto">
          <table className="w-full min-w-[28rem] text-left text-sm">
            <thead className="border-b border-slate-200 text-slate-500">
              <tr>
                <th scope="col" className="py-2 pr-3 font-medium">Date</th>
                <th scope="col" className="py-2 pr-3 font-medium">Conditions</th>
                <th scope="col" className="py-2 pr-3 text-right font-medium">High</th>
                <th scope="col" className="py-2 pr-3 text-right font-medium">Low</th>
                <th scope="col" className="py-2 text-right font-medium">Precip.</th>
              </tr>
            </thead>
            <tbody>
              {record.temperatures.map((d) => (
                <tr key={d.date} className="border-b border-slate-100 last:border-0">
                  <td className="py-2 pr-3 whitespace-nowrap text-slate-700">{formatLongDate(d.date)}</td>
                  <td className="py-2 pr-3 text-slate-700">
                    {d.weatherCode != null && (
                      <span aria-hidden="true" className="mr-1">{getWeatherIcon(d.weatherCode)}</span>
                    )}
                    {d.description ?? '–'}
                  </td>
                  <td className="py-2 pr-3 text-right font-semibold text-slate-900">{temp(d.tempMax)}</td>
                  <td className="py-2 pr-3 text-right text-slate-600">{temp(d.tempMin)}</td>
                  <td className="py-2 text-right text-slate-600">
                    {d.precipitation == null ? '–' : `${d.precipitation} mm`}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <div className="mt-4 flex flex-col gap-2 border-t border-slate-100 pt-3 sm:flex-row sm:items-center sm:justify-between">
        <p className="text-xs text-slate-400">
          Saved {formatTimestamp(record.createdAt)}
          {record.updatedAt !== record.createdAt && <> · Updated {formatTimestamp(record.updatedAt)}</>}
        </p>
        <ExportLinks id={record.id} />
      </div>
    </article>
  );
}

function Stat({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-xl bg-slate-50 px-3 py-2">
      <dt className="text-xs text-slate-500">{label}</dt>
      <dd className="font-semibold text-slate-900">{value}</dd>
    </div>
  );
}

function temp(value: number | null): string {
  return value == null ? '–' : `${Math.round(value)}°C`;
}
