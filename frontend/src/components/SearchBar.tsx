import { useState, type FormEvent } from 'react';

interface Props {
  onSearch: (query: string) => void;
  onUseLocation: () => void;
  loading: boolean;
}

export default function SearchBar({ onSearch, onUseLocation, loading }: Props) {
  const [query, setQuery] = useState('');

  // A <form> means pressing Enter submits too, not just clicking the button.
  function handleSubmit(e: FormEvent) {
    e.preventDefault(); // stop the browser from reloading the page
    const q = query.trim();
    if (q) onSearch(q);
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-2 sm:flex-row" role="search">
      <label htmlFor="location" className="sr-only">
        Location
      </label>
      <input
        id="location"
        type="text"
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        placeholder="City, postal code, or lat,lon (e.g. 43.65,-79.38)"
        className="flex-1 rounded-xl border border-slate-300 bg-white px-4 py-3 text-slate-900 shadow-sm outline-none focus:border-sky-500 focus:ring-2 focus:ring-sky-200"
      />
      <button
        type="submit"
        disabled={loading || !query.trim()}
        className="rounded-xl bg-sky-600 px-6 py-3 font-semibold text-white shadow-sm transition hover:bg-sky-700 disabled:cursor-not-allowed disabled:opacity-50"
      >
        {loading ? 'Searching…' : 'Search'}
      </button>
      {/* type="button" so clicking it doesn't submit the form. */}
      <button
        type="button"
        onClick={onUseLocation}
        disabled={loading}
        className="rounded-xl border border-sky-600 bg-white px-4 py-3 font-semibold text-sky-700 shadow-sm transition hover:bg-sky-50 disabled:cursor-not-allowed disabled:opacity-50"
      >
        <span aria-hidden="true">📍 </span>Use my location
      </button>
    </form>
  );
}
