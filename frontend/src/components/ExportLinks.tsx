const FORMATS = [
  { format: 'pdf', label: 'PDF' },
  { format: 'csv', label: 'CSV' },
  { format: 'md', label: 'Markdown' },
  { format: 'json', label: 'JSON' },
] as const;

interface Props {
  /** Export one saved request; leave out to export all of them. */
  id?: number;
  label?: string;
}

/**
 * Plain links are enough for downloads: the backend sends Content-Disposition: attachment
 * with a filename, so the browser saves the file instead of navigating away.
 */
export default function ExportLinks({ id, label = 'Export:' }: Props) {
  const base = id == null ? '/api/requests/export' : `/api/requests/${id}/export`;
  return (
    <div className="flex flex-wrap items-center gap-1.5 text-sm">
      <span className="text-slate-500">{label}</span>
      {FORMATS.map((f) => (
        <a
          key={f.format}
          href={`${base}?format=${f.format}`}
          download
          className="rounded-md border border-slate-300 bg-white px-2 py-1 font-medium text-slate-700 hover:bg-slate-50"
        >
          {f.label}
        </a>
      ))}
    </div>
  );
}
