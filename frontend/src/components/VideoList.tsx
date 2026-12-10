import { useEffect, useState } from 'react';
import { ApiError } from '../api/client';
import { fetchVideos } from '../api/media';
import type { Video } from '../types/media';

interface Props {
  /** e.g. "Paris, France" */
  place: string;
}

type State =
  | { status: 'loading' }
  | { status: 'ready'; videos: Video[] }
  | { status: 'unavailable'; message: string } // not configured / over quota: hide quietly
  | { status: 'error'; message: string };

/** YouTube travel videos about the place. Click a thumbnail to play it here. */
export default function VideoList({ place }: Props) {
  const [state, setState] = useState<State>({ status: 'loading' });
  const [playing, setPlaying] = useState<Video | null>(null);

  useEffect(() => {
    // "ignore" stops an old, slow response from overwriting a newer search's videos.
    let ignore = false;
    fetchVideos(place).then(
      (videos) => {
        if (!ignore) setState({ status: 'ready', videos });
      },
      (e) => {
        if (ignore) return;
        const message = e instanceof Error ? e.message : 'Could not load videos.';
        setState(e instanceof ApiError && e.status === 503 ? { status: 'unavailable', message } : { status: 'error', message });
      },
    );
    return () => {
      ignore = true;
    };
  }, [place]);

  return (
    <section className="flex flex-col gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
      <h2 className="text-xl font-semibold text-slate-800">Videos about {place}</h2>

      {state.status === 'loading' && <p className="text-sm text-slate-500">Loading videos…</p>}
      {(state.status === 'unavailable' || state.status === 'error') && (
        <p className="text-sm text-slate-500">{state.message}</p>
      )}
      {state.status === 'ready' && state.videos.length === 0 && (
        <p className="text-sm text-slate-500">No videos found for this place.</p>
      )}

      {playing && (
        <div className="flex flex-col gap-2">
          {/* youtube-nocookie.com: YouTube's privacy-enhanced embed (no tracking cookies until play). */}
          <iframe
            className="aspect-video w-full rounded-xl"
            src={`https://www.youtube-nocookie.com/embed/${playing.videoId}?autoplay=1`}
            title={playing.title}
            allow="accelerometer; autoplay; encrypted-media; gyroscope; picture-in-picture"
            allowFullScreen
          />
          <button
            type="button"
            onClick={() => setPlaying(null)}
            className="self-end text-sm font-semibold text-slate-600 hover:underline"
          >
            Close player
          </button>
        </div>
      )}

      {state.status === 'ready' && state.videos.length > 0 && (
        // 1 column on phones, 2 on tablets, 3 on desktops.
        <ul className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {state.videos.map((v) => (
            <li key={v.videoId}>
              <button
                type="button"
                onClick={() => setPlaying(v)}
                className="group flex w-full flex-col gap-1 text-left"
                aria-label={`Play video: ${v.title}`}
              >
                <div className="relative overflow-hidden rounded-xl bg-slate-200">
                  {v.thumbnailUrl && (
                    <img src={v.thumbnailUrl} alt="" loading="lazy" className="aspect-video w-full object-cover transition group-hover:scale-105" />
                  )}
                  <span className="absolute inset-0 flex items-center justify-center text-4xl text-white opacity-80 drop-shadow group-hover:opacity-100">
                    ▶
                  </span>
                </div>
                <span className="line-clamp-2 text-sm font-medium text-slate-800">{v.title}</span>
                <span className="text-xs text-slate-500">{v.channel}</span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
