import { useId, useState, type FormEvent, type ReactNode } from 'react';
import { ApiError } from '../api/client';
import type { WeatherRequestInput } from '../types/requests';
import { daysInRange, todayISO } from '../utils/dates';

// Keep in sync with the backend's DateRangeValidator (the backend is the source of truth;
// these just stop obviously invalid input before a round trip).
const EARLIEST = '1940-01-01';
const MAX_DAYS_AHEAD = 14;
const MAX_RANGE_DAYS = 31;

const EMPTY: WeatherRequestInput = { location: '', startDate: '', endDate: '', notes: '' };

interface Props {
  initial?: Partial<WeatherRequestInput>;
  submitLabel: string;
  /** Should throw (ApiError) on failure; the form shows the errors. */
  onSubmit: (input: WeatherRequestInput) => Promise<void>;
  onCancel?: () => void;
  /** Clear the fields after a successful submit (for "create", not "edit"). */
  resetOnSuccess?: boolean;
}

type Errors = Partial<Record<keyof WeatherRequestInput, string>>;

export default function RequestForm({ initial, submitLabel, onSubmit, onCancel, resetOnSuccess }: Props) {
  const id = useId(); // unique ids so several forms (create + edits) can be on screen at once
  const [values, setValues] = useState<WeatherRequestInput>({ ...EMPTY, ...initial });
  const [errors, setErrors] = useState<Errors>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const latest = todayISO(MAX_DAYS_AHEAD);

  function set<K extends keyof WeatherRequestInput>(field: K, value: string) {
    setValues((v) => ({ ...v, [field]: value }));
    setErrors((e) => ({ ...e, [field]: undefined })); // clear a field's error once it's edited
  }

  /** Quick checks in the browser; the backend re-checks everything. */
  function validate(v: WeatherRequestInput): Errors {
    const e: Errors = {};
    if (!v.location.trim()) e.location = 'Please enter a location';
    if (!v.startDate) e.startDate = 'Please choose a start date';
    if (!v.endDate) e.endDate = 'Please choose an end date';
    if (v.startDate && v.endDate) {
      if (v.startDate > v.endDate) e.endDate = 'End date must be on or after the start date';
      else if (daysInRange(v.startDate, v.endDate) > MAX_RANGE_DAYS)
        e.endDate = `Date range can be at most ${MAX_RANGE_DAYS} days`;
    }
    return e;
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setFormError(null);
    const clientErrors = validate(values);
    setErrors(clientErrors);
    if (Object.keys(clientErrors).length > 0) return;

    setSubmitting(true);
    try {
      await onSubmit({ ...values, location: values.location.trim() });
      if (resetOnSuccess) setValues(EMPTY);
    } catch (err) {
      if (err instanceof ApiError && Object.keys(err.fieldErrors).length > 0) {
        setErrors(err.fieldErrors as Errors); // show each backend message under its input
      } else {
        setFormError(err instanceof Error ? err.message : 'Something went wrong.');
      }
    } finally {
      setSubmitting(false);
    }
  }

  const rangeDays =
    values.startDate && values.endDate && values.startDate <= values.endDate
      ? daysInRange(values.startDate, values.endDate)
      : null;

  return (
    <form onSubmit={handleSubmit} noValidate className="flex flex-col gap-4">
      <Field id={`${id}-location`} label="Location" error={errors.location}>
        <input
          id={`${id}-location`}
          type="text"
          value={values.location}
          onChange={(e) => set('location', e.target.value)}
          placeholder="City, postal code, landmark, or lat,lon"
          maxLength={200}
          aria-invalid={!!errors.location}
          aria-describedby={errors.location ? `${id}-location-error` : undefined}
          className={inputClass(!!errors.location)}
        />
      </Field>

      {/* Stacked on phones, side by side from the sm breakpoint up. */}
      <div className="grid gap-4 sm:grid-cols-2">
        <Field id={`${id}-startDate`} label="Start date" error={errors.startDate}>
          <input
            id={`${id}-startDate`}
            type="date"
            value={values.startDate}
            min={EARLIEST}
            max={latest}
            onChange={(e) => set('startDate', e.target.value)}
            aria-invalid={!!errors.startDate}
            aria-describedby={errors.startDate ? `${id}-startDate-error` : undefined}
            className={inputClass(!!errors.startDate)}
          />
        </Field>
        <Field id={`${id}-endDate`} label="End date" error={errors.endDate}>
          <input
            id={`${id}-endDate`}
            type="date"
            value={values.endDate}
            min={values.startDate || EARLIEST}
            max={latest}
            onChange={(e) => set('endDate', e.target.value)}
            aria-invalid={!!errors.endDate}
            aria-describedby={errors.endDate ? `${id}-endDate-error` : undefined}
            className={inputClass(!!errors.endDate)}
          />
        </Field>
      </div>
      <p className="-mt-2 text-xs text-slate-500">
        {rangeDays ? `${rangeDays} day${rangeDays > 1 ? 's' : ''} selected. ` : ''}
        Any dates from 1940 up to {MAX_DAYS_AHEAD} days from today, at most {MAX_RANGE_DAYS} days per request.
      </p>

      <Field id={`${id}-notes`} label="Notes (optional)" error={errors.notes}>
        <textarea
          id={`${id}-notes`}
          value={values.notes}
          onChange={(e) => set('notes', e.target.value)}
          placeholder="e.g. Family trip, conference week…"
          maxLength={500}
          rows={2}
          className={inputClass(!!errors.notes)}
        />
      </Field>

      {formError && (
        <p role="alert" className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">
          {formError}
        </p>
      )}

      <div className="flex flex-col-reverse gap-2 sm:flex-row sm:justify-end">
        {onCancel && (
          <button
            type="button"
            onClick={onCancel}
            disabled={submitting}
            className="rounded-xl border border-slate-300 bg-white px-5 py-2.5 font-semibold text-slate-700 hover:bg-slate-50 disabled:opacity-50"
          >
            Cancel
          </button>
        )}
        <button
          type="submit"
          disabled={submitting}
          className="rounded-xl bg-sky-600 px-5 py-2.5 font-semibold text-white shadow-sm hover:bg-sky-700 disabled:cursor-wait disabled:opacity-60"
        >
          {submitting ? 'Fetching temperatures…' : submitLabel}
        </button>
      </div>
    </form>
  );
}

function Field({ id, label, error, children }: {
  id: string; label: string; error?: string; children: ReactNode;
}) {
  return (
    <div className="flex flex-col gap-1">
      <label htmlFor={id} className="text-sm font-medium text-slate-700">{label}</label>
      {children}
      {error && (
        <p id={`${id}-error`} className="text-sm text-red-600">
          {error}
        </p>
      )}
    </div>
  );
}

function inputClass(invalid: boolean): string {
  return `w-full rounded-xl border bg-white px-3 py-2.5 text-slate-900 outline-none focus:ring-2 ${
    invalid ? 'border-red-400 focus:ring-red-200' : 'border-slate-300 focus:border-sky-500 focus:ring-sky-200'
  }`;
}
