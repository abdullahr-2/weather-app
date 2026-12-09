/**
 * Shared fetch wrapper for our backend. Every failure becomes an ApiError whose message is
 * safe to show to users. Validation failures also carry fieldErrors (field → message),
 * taken from the backend's ProblemDetail "errors" property, so forms can show each
 * message next to the right input.
 */
export class ApiError extends Error {
  status: number;
  fieldErrors: Record<string, string>;

  constructor(message: string, status: number, fieldErrors: Record<string, string> = {}) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

export async function apiFetch<T>(path: string, init: RequestInit = {}): Promise<T> {
  let res: Response;
  try {
    res = await fetch(path, {
      ...init,
      headers: init.body ? { 'Content-Type': 'application/json', ...init.headers } : init.headers,
    });
  } catch {
    // fetch only rejects when the request couldn't be made at all (network down).
    throw new ApiError('Cannot reach the server. Please check your connection and try again.', 0);
  }

  if (!res.ok) {
    // Our backend returns ProblemDetail JSON: { title, status, detail, errors? }.
    // When the backend isn't running, the Vite proxy returns a 5xx without JSON.
    const body = await res.json().catch(() => null);
    const message =
      body?.detail ??
      (res.status >= 500
        ? 'The server is unavailable right now. Please try again shortly.'
        : `Something went wrong (HTTP ${res.status}).`);
    throw new ApiError(message, res.status, body?.errors ?? {});
  }

  // 204 No Content (e.g. DELETE) has no body to parse.
  if (res.status === 204) return undefined as T;
  return res.json() as Promise<T>;
}
