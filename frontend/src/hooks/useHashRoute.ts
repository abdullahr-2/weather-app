import { useEffect, useState } from 'react';

export type Route = 'weather' | 'history' | 'about';

function readRoute(): Route {
  if (window.location.hash === '#/history') return 'history';
  if (window.location.hash === '#/about') return 'about';
  return 'weather';
}

/**
 * Minimal routing with the URL hash (#/history). Two pages don't need a router library,
 * and using the hash means the browser's back button and shared links still work.
 */
export function useHashRoute(): [Route, (route: Route) => void] {
  const [route, setRoute] = useState<Route>(readRoute);

  useEffect(() => {
    const onChange = () => setRoute(readRoute());
    window.addEventListener('hashchange', onChange);
    return () => window.removeEventListener('hashchange', onChange); // clean up on unmount
  }, []);

  function navigate(next: Route) {
    window.location.hash = next === 'weather' ? '/' : `/${next}`;
    window.scrollTo({ top: 0 });
  }

  return [route, navigate];
}
