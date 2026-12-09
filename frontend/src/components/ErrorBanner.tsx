interface Props {
  message: string;
  onDismiss: () => void;
}

export default function ErrorBanner({ message, onDismiss }: Props) {
  return (
    // role="alert" makes screen readers announce the error as soon as it appears.
    <div
      role="alert"
      className="flex items-start justify-between gap-4 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-red-800"
    >
      <p>
        <span aria-hidden="true">⚠️ </span>
        {message}
      </p>
      <button
        type="button"
        onClick={onDismiss}
        aria-label="Dismiss error"
        className="text-xl leading-none text-red-500 hover:text-red-700"
      >
        ×
      </button>
    </div>
  );
}
