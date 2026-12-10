import { useEffect, useState } from 'react';
import { fetchInsights } from '../api/insights';
import type { Insight } from '../types/insights';

interface Props {
  latitude: number;
  longitude: number;
}

type State =
  | { status: 'loading' }
  | { status: 'ready'; insights: Insight[] }
  | { status: 'error'; message: string };

// Colour by level; the level is also written out in words (not colour alone) for accessibility.
const LEVEL_STYLES: Record<Insight['level'], { card: string; badge: string; label: string }> = {
  good: { card: 'border-emerald-200 bg-emerald-50', badge: 'bg-emerald-100 text-emerald-800', label: 'Good' },
  moderate: { card: 'border-amber-200 bg-amber-50', badge: 'bg-amber-100 text-amber-800', label: 'Heads up' },
  warning: { card: 'border-red-200 bg-red-50', badge: 'bg-red-100 text-red-800', label: 'Take care' },
};

/** "Things you might not think to check": UV, air quality, rain, feels-like, daylight, packing, wind. */
export default function TravelInsights({ latitude, longitude }: Props) {
  const [state, setState] = useState<State>({ status: 'loading' });

  useEffect(() => {
    let ignore = false; // drop a stale response if the location changed meanwhile
    fetchInsights(latitude, longitude).then(
      (res) => {
        if (!ignore) setState({ status: 'ready', insights: res.insights });
      },
      (e) => {
        if (!ignore) setState({ status: 'error', message: e instanceof Error ? e.message : 'Could not load travel insights.' });
      },
    );
    return () => {
      ignore = true;
    };
  }, [latitude, longitude]);

  return (
    <section className="flex flex-col gap-3">
      <div>
        <h2 className="text-xl font-semibold text-slate-800">Travel insights</h2>
        <p className="text-sm text-slate-600">Things worth knowing before you head out.</p>
      </div>

      {state.status === 'loading' && <p className="text-sm text-slate-500">Analysing conditions…</p>}
      {state.status === 'error' && <p className="text-sm text-red-700">{state.message}</p>}

      {state.status === 'ready' && (
        // 1 column on phones, 2 on tablets, 3 on desktops.
        <ul className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {state.insights.map((i) => {
            const style = LEVEL_STYLES[i.level];
            return (
              <li key={i.id} className={`flex flex-col gap-1 rounded-2xl border p-4 ${style.card}`}>
                <div className="flex items-start justify-between gap-2">
                  <p className="text-sm font-medium text-slate-600">
                    <span aria-hidden="true" className="mr-1">{i.icon}</span>
                    {i.title}
                  </p>
                  <span className={`shrink-0 rounded-full px-2 py-0.5 text-xs font-semibold ${style.badge}`}>
                    {style.label}
                  </span>
                </div>
                <p className="text-lg font-semibold text-slate-900">{i.value}</p>
                <p className="text-sm text-slate-700">{i.advice}</p>
              </li>
            );
          })}
        </ul>
      )}
    </section>
  );
}
