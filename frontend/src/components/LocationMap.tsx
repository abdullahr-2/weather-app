import 'leaflet/dist/leaflet.css';
import { CircleMarker, MapContainer, Popup, TileLayer } from 'react-leaflet';
import type { WeatherResponse } from '../types/weather';

interface Props {
  location: WeatherResponse['location'];
}

/**
 * Interactive map with OpenStreetMap tiles via Leaflet (free, no API key), plus a link
 * to open the same point in Google Maps.
 *
 * A CircleMarker is used instead of Leaflet's default pin image, which doesn't load
 * correctly with bundlers like Vite without extra setup.
 */
export default function LocationMap({ location }: Props) {
  const center: [number, number] = [location.latitude, location.longitude];
  const label = [location.name, location.region, location.country].filter(Boolean).join(', ');
  const googleMapsUrl = `https://www.google.com/maps/search/?api=1&query=${location.latitude},${location.longitude}`;

  return (
    <section className="flex flex-col gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
      <div className="flex items-baseline justify-between gap-2">
        <h2 className="text-xl font-semibold text-slate-800">Map</h2>
        <a
          href={googleMapsUrl}
          target="_blank"
          rel="noreferrer"
          className="text-sm font-semibold text-sky-700 hover:underline"
        >
          Open in Google Maps ↗
        </a>
      </div>
      {/* key: MapContainer only reads `center` once, so remount it when the place changes. */}
      <MapContainer
        key={`${location.latitude},${location.longitude}`}
        center={center}
        zoom={11}
        scrollWheelZoom={false} // so scrolling the page doesn't zoom the map by accident
        className="h-72 w-full rounded-xl sm:h-80"
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        <CircleMarker center={center} radius={10} pathOptions={{ color: '#0284c7', fillOpacity: 0.5 }}>
          <Popup>{label}</Popup>
        </CircleMarker>
      </MapContainer>
      <p className="text-xs text-slate-500">
        {location.latitude.toFixed(4)}, {location.longitude.toFixed(4)}
      </p>
    </section>
  );
}
