import { useCallback, useEffect, useState } from 'react';
import { createRequest, listRequests } from '../api/requests';
import ErrorBanner from '../components/ErrorBanner';
import ExportLinks from '../components/ExportLinks';
import RequestCard from '../components/RequestCard';
import RequestForm from '../components/RequestForm';
import type { WeatherRequestInput, WeatherRequestRecord } from '../types/requests';

interface Props {
  /** Location handed over from the Weather page ("Save a date range for…"). */
  prefill: { location: string; key: number } | null;
}

/**
 * Saved weather requests: create (form), read (list), update and delete (on each card).
 * The list is kept in local state and patched after each successful call, so the page
 * doesn't need to reload everything after every change.
 */
export default function HistoryPage({ prefill }: Props) {
  const [records, setRecords] = useState<WeatherRequestRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [justSavedId, setJustSavedId] = useState<number | null>(null);

  /** Fetches the list; state is only updated when the response arrives. */
  const fetchRecords = useCallback(() => {
    return listRequests()
      .then(
        (rs) => {
          setRecords(rs);
          setLoadError(null);
        },
        (e) => setLoadError(e instanceof Error ? e.message : 'Could not load saved requests.'),
      )
      .finally(() => setLoading(false));
  }, []);

  // Load once when the page mounts (loading already starts as true).
  useEffect(() => {
    fetchRecords();
  }, [fetchRecords]);

  function handleRefresh() {
    setLoading(true);
    fetchRecords();
  }

  async function handleCreate(input: WeatherRequestInput) {
    const created = await createRequest(input); // errors are shown by the form
    setRecords((rs) => [created, ...rs]); // newest first, same order as the API
    setJustSavedId(created.id);
  }

  return (
    <div className="flex flex-col gap-6">
      <section className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm sm:p-6">
        <h2 className="text-xl font-semibold text-slate-800">Look up temperatures for a date range</h2>
        <p className="mb-4 text-sm text-slate-600">
          Past dates use historical records; upcoming dates use the forecast. Each lookup is saved below.
        </p>
        {/* key: remount the form (resetting its fields) when a new location is handed over. */}
        <RequestForm
          key={prefill?.key ?? 'empty'}
          initial={prefill ? { location: prefill.location } : undefined}
          submitLabel="Get temperatures & save"
          onSubmit={handleCreate}
          resetOnSuccess
        />
        {justSavedId !== null && (
          <p role="status" className="mt-3 text-sm text-green-700">
            ✓ Saved as request #{justSavedId}.
          </p>
        )}
      </section>

      <section className="flex flex-col gap-4">
        <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
          <h2 className="text-xl font-semibold text-slate-800">
            Saved requests {!loading && !loadError && <span className="text-slate-400">({records.length})</span>}
          </h2>
          <div className="flex flex-wrap items-center gap-3">
            {records.length > 0 && <ExportLinks label="Export all:" />}
            <button
              type="button"
              onClick={handleRefresh}
              disabled={loading}
              className="text-sm font-semibold text-sky-700 hover:underline disabled:opacity-50"
            >
              ↻ Refresh
            </button>
          </div>
        </div>

        {loadError && <ErrorBanner message={loadError} onDismiss={() => setLoadError(null)} />}

        {loading && <p className="text-slate-600" aria-live="polite">Loading saved requests…</p>}

        {!loading && !loadError && records.length === 0 && (
          <p className="rounded-2xl border border-dashed border-slate-300 p-8 text-center text-slate-500">
            No saved requests yet. Use the form above to look up your first date range.
          </p>
        )}

        {!loading &&
          records.map((r) => (
            <RequestCard
              key={r.id}
              record={r}
              onUpdated={(updated) => setRecords((rs) => rs.map((x) => (x.id === updated.id ? updated : x)))}
              onDeleted={(id) => setRecords((rs) => rs.filter((x) => x.id !== id))}
            />
          ))}
      </section>
    </div>
  );
}
