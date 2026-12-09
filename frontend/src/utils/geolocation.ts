export interface Coordinates {
  latitude: number;
  longitude: number;
}

/**
 * Promise wrapper around the browser's callback-based geolocation API.
 * Rejects with an Error whose message is safe to show to the user.
 */
export function getCurrentPosition(): Promise<Coordinates> {
  return new Promise((resolve, reject) => {
    // Browsers only allow geolocation on HTTPS or localhost.
    if (!window.isSecureContext) {
      reject(new Error('Location is only available over a secure (HTTPS) connection. Please search for a city instead.'));
      return;
    }
    if (!('geolocation' in navigator)) {
      reject(new Error('Your browser does not support location. Please search for a city instead.'));
      return;
    }

    navigator.geolocation.getCurrentPosition(
      (pos) => resolve({ latitude: pos.coords.latitude, longitude: pos.coords.longitude }),
      (err) => reject(new Error(messageFor(err))),
      {
        enableHighAccuracy: false, // city-level is plenty for weather, and it's faster
        timeout: 10_000,           // don't leave the user waiting forever
        maximumAge: 5 * 60_000,    // reuse a position from the last 5 minutes
      },
    );
  });
}

function messageFor(err: GeolocationPositionError): string {
  switch (err.code) {
    case err.PERMISSION_DENIED:
      return 'Location access was denied. Allow location for this site in your browser settings, or search for a city instead.';
    case err.POSITION_UNAVAILABLE:
      return 'Your location could not be determined. Please search for a city instead.';
    case err.TIMEOUT:
      return 'Finding your location took too long. Please try again or search for a city.';
    default:
      return 'Something went wrong while finding your location.';
  }
}
