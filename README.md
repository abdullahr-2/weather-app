# Weather App: PM Accelerator Technical Assessment

**Candidate:** Abdullah · **Role:** AI Engineer Intern

**Assessments completed: both. Tech Assessment #1 (Frontend) and Tech Assessment #2 (Backend).**

A full-stack weather app. Search any place (city, postal/zip code, landmark, GPS coordinates, or your current location) to get current weather, a 5-day forecast and travel insights. Look up temperatures for a date range, which are saved to a database you can view, edit, delete and export.

> 🎥 **Demo video:** _add link here_

---

## Contents

- [Features](#features)
- [Quick start (Docker)](#quick-start-docker)
- [Run without Docker](#run-without-docker)
- [Configuration](#configuration)
- [REST API](#rest-api)
- [Tech stack and requirements files](#tech-stack-and-requirements-files)
- [Project structure](#project-structure)
- [Design decisions](#design-decisions)
- [Testing](#testing)
- [Known limitations](#known-limitations)
- [Data sources and attribution](#data-sources-and-attribution)

---

## Features

### Tech Assessment #1: Frontend (React + TypeScript)

| Requirement | Implementation |
|---|---|
| Enter a location: zip/postal code, GPS coordinates, landmark, town, city | One search box handles all of them: `Toronto`, `M5V 3L9`, `90210`, `Eiffel Tower`, `43.65,-79.38` |
| Show the weather clearly with useful details | Current conditions card: temperature, feels-like, humidity, wind, description |
| Weather for the user's current location | "📍 Use my location" (browser Geolocation API), reverse-geocoded to a place name |
| Icons or images | Weather icon for every condition code, with day/night variants |
| **1.1** 5-day forecast | Responsive grid: high/low, conditions, chance of rain |
| **1.2** Error handling | Location not found, API/server down, geolocation denied/unavailable/timed out, invalid form input, each with a specific, readable message |
| Responsive (desktop, tablet, phone) | See [Responsive design](#responsive-design) |

### Tech Assessment #2: Backend (Java + Spring Boot)

| Requirement | Implementation |
|---|---|
| **2.1 CREATE:** location + date range → temperatures, stored in a DB | `POST /api/requests` fetches daily temperatures from Open-Meteo and saves them in H2 (SQL) |
| Validate date ranges | Start ≤ end, max 31 days, dates between 1940-01-01 and 14 days ahead (what the weather APIs actually cover) |
| Validate the location exists (fuzzy match) | Geocoded through Open-Meteo, with OpenStreetMap Nominatim as a fallback; unknown places are rejected with a field error |
| **READ** | `GET /api/requests` (everyone's requests) and `GET /api/requests/{id}` |
| **UPDATE** with validation | `PUT /api/requests/{id}` edits location, dates, notes; same validation; temperatures are re-fetched when location or dates change |
| **DELETE** | `DELETE /api/requests/{id}` |
| **2.2 API integration** | YouTube travel videos · interactive map (OpenStreetMap / Leaflet) with "Open in Google Maps" · air-quality API · travel insights |
| **2.3 Data export** | **PDF, CSV, Markdown and JSON**, for all requests or a single one |

### "Things users might not consider": Travel insights

For any searched place the app adds plain-language advice:

- **UV index** with sun protection advice (WHO scale)
- **Air quality** (US AQI, PM2.5) with advice for sensitive groups (EPA categories)
- **Rain over the next 5 days**: which days to pack an umbrella for
- **Feels-like vs actual**: wind chill and humidity explained
- **Daylight hours**, sunrise and sunset (including polar night and midnight sun)
- **What to pack**, based on the temperature range and day/night swing
- **Strong wind** warnings (shown only when relevant)

### Also included

- Name and an **About** page describing PM Accelerator (tab in the app header)
- "Save a date range" shortcut from search results to the history form
- Graceful degradation: if YouTube isn't configured or air-quality data is unavailable, only that section is hidden

---

## Quick start (Docker)

Requires [Docker Desktop](https://www.docker.com/products/docker-desktop/).

```bash
git clone <this repo>
cd <repo folder>
docker compose up --build
```

Open **http://localhost:3000**. The REST API is also exposed at http://localhost:8080/api.

Stop with `Ctrl+C` or `docker compose down`. Saved requests persist in a Docker volume (`docker compose down -v` deletes them).

To enable YouTube videos, create a `.env` file first (see [Configuration](#configuration)).

---

## Run without Docker

**Prerequisites:** Java 25 (JDK), Node.js 22.12+ (or 24).

```bash
# Terminal 1: backend (http://localhost:8080)
cd backend
./mvnw spring-boot:run          # Windows: .\mvnw.cmd spring-boot:run

# Terminal 2: frontend (http://localhost:5173)
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173**. Vite proxies `/api` to the backend, so no CORS setup is needed.

Stop the backend with `Ctrl+C` so the H2 database closes cleanly.

---

## Configuration

Copy `.env.example` to `.env` in the repo root (it is gitignored) and fill in what you need:

| Variable | Required | Purpose |
|---|---|---|
| `YOUTUBE_API_KEY` | No | Enables location videos. Create a key in Google Cloud Console with the *YouTube Data API v3* enabled. Without it, the videos section shows "not configured" and everything else works. |
| `NOMINATIM_ENABLED` | No (default `true`) | Turns the OpenStreetMap geocoding fallback on or off without a code change. |

Weather, forecast, archive, geocoding and air-quality data come from Open-Meteo, which needs **no API key**.

---

## REST API

All errors use one JSON shape ([RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457)):

```json
{ "status": 400, "title": "Validation failed",
  "detail": "Some fields are invalid. Please check the highlighted fields.",
  "errors": { "location": "Could not find a location matching \"asdfgh\"",
              "endDate": "End date must be on or after the start date" } }
```

| Method & path | Description | Success | Errors |
|---|---|---|---|
| `GET /api/weather?q={location}` | Current weather + 5-day forecast | 200 | 400, 404, 502 |
| `GET /api/insights?lat=&lon=` | Travel insights | 200 | 400, 502 |
| `GET /api/media/videos?location=` | YouTube travel videos | 200 | 400, 503 |
| `POST /api/requests` | Create: location + date range → temperatures | 201 + `Location` | 400, 502 |
| `GET /api/requests` | List all saved requests (newest first) | 200 | |
| `GET /api/requests/{id}` | Read one | 200 | 404 |
| `PUT /api/requests/{id}` | Update location, dates, notes | 200 | 400, 404 |
| `DELETE /api/requests/{id}` | Delete | 204 | 404 |
| `GET /api/requests/export?format=` | Export all (`pdf`, `csv`, `md`, `json`) | 200 (download) | 400 |
| `GET /api/requests/{id}/export?format=` | Export one | 200 (download) | 400, 404 |

Example create request:

```bash
curl -X POST http://localhost:8080/api/requests -H "Content-Type: application/json" \
  -d '{"location":"Eiffel Tower","startDate":"2024-07-01","endDate":"2024-07-07","notes":"Summer trip"}'
```

---

## Tech stack and requirements files

The dependency ("requirements") files are **`backend/pom.xml`** (Maven) and **`frontend/package.json`** (npm). The Maven wrapper (`mvnw`) downloads Maven itself, so only a JDK is needed.

| Layer | Technology |
|---|---|
| Frontend | React 19, TypeScript, Vite, Tailwind CSS v4, Leaflet / react-leaflet |
| Backend | Java 25, Spring Boot 4 (Web MVC, Data JPA, Validation), Lombok, OpenPDF |
| Database | H2 (SQL, file-based, via JPA/Hibernate) |
| External APIs | Open-Meteo (forecast, historical archive, geocoding, air quality), OpenStreetMap Nominatim (geocoding fallback), YouTube Data API v3, OpenStreetMap tiles |
| Deployment | Docker multi-stage builds, nginx, Docker Compose |

---

## Project structure

```
backend/src/main/java/ca/abdullahr2/weather_api/
  controller/   REST endpoints (weather, requests CRUD + export, insights, media)
  service/      business logic: LocationResolver, WeatherRequestService,
                DateRangeValidator, TravelInsightsService, WeatherService
  client/       external API clients: Open-Meteo, Nominatim, YouTube
  entity/       JPA entities: WeatherRequest, DailyTemperature
  repository/   Spring Data repository
  dto/          request/response records (API shapes, kept separate from entities)
  export/       one Exporter per format (JSON, CSV, Markdown, PDF)
  exception/    custom exceptions + GlobalExceptionHandler (consistent JSON errors)
  config/       Clock bean (lets tests fix "today")

frontend/src/
  pages/        WeatherPage, HistoryPage, AboutPage
  components/   SearchBar, CurrentWeatherCard, ForecastGrid, TravelInsights, LocationMap,
                VideoList, RequestForm, RequestCard, ExportLinks, ErrorBanner
  api/          fetch wrappers; client.ts turns every failure into a readable ApiError
  hooks/        useHashRoute (minimal routing)
  types/        TypeScript mirrors of the backend DTOs
  utils/        dates, geolocation, weather icons
```

---

## Design decisions

**Layered backend.** Controllers handle HTTP only; services hold the rules; clients wrap each external API; DTOs (records) are separate from JPA entities, so the database schema and the API's JSON can change independently.

**Location resolution** (`LocationResolver`), shared by search and saved requests:
1. `lat,lon` → used directly, then reverse-geocoded to a name (rounded to ~1 km before being sent, to share less of the user's position).
2. Open-Meteo geocoding (fast, no rate limit): cities and US zip codes.
3. Nominatim fallback: landmarks, Canadian/UK postal codes. Follows the usage policy: identifying User-Agent, ≤ 1 request/second, results cached, can be switched off, OSM attribution shown.

**Date ranges** use the right data source automatically: the forecast API for recent and upcoming dates, the historical archive for older ones. Temperatures are fetched *before* saving, so a failed API call never leaves a half-saved record.

**Update rules.** Users can edit location, dates and notes. Temperatures are never edited by hand (that would store made-up weather); they are re-fetched whenever location or dates change.

**Validation in two layers.** The browser gives instant feedback; the backend is the source of truth and returns per-field errors that the form shows under each input.

**Security and robustness.** The YouTube key stays on the server (never sent to the browser or written to logs). CSV exports neutralise spreadsheet formula injection. Unexpected errors return a generic 500 without stack traces. External results are cached to respect rate limits and quotas.

### Responsive design

- **Mobile-first Tailwind breakpoints**: base styles target phones; `sm:` / `lg:` override for tablets and desktops.
- **CSS Grid that changes column count**: forecast 2 → 3 → 5 columns; insights and videos 1 → 2 → 3; summary stats 2 → 4.
- **Flexbox direction switches**: search bar, form buttons and card headers stack vertically on phones and sit in a row on wider screens.
- **Max-width container** (`max-w-5xl`) keeps line lengths readable on large monitors.
- **Overflow handling**: the daily temperature table scrolls horizontally on narrow screens instead of breaking the layout; the map height adapts.
- **Viewport meta tag** and relative units; touch-friendly button sizes.

---

## Testing

```bash
cd backend && ./mvnw test      # 26 tests
cd frontend && npm run build && npm run lint   # type-check + lint
```

Unit tests cover date-range validation (with a fixed clock), CSV escaping and formula-injection protection, and all travel-insight rules (including edge cases like polar night). The endpoints were also exercised end-to-end against the live APIs.

---

## Known limitations

- **H2 durability:** H2 file mode writes to disk with a short delay; force-killing the backend right after a change can lose that change. Stopping normally (Ctrl+C / `docker compose down`) is safe. A production deployment would use PostgreSQL (the driver is already in `pom.xml`).
- **Nominatim** is limited to 1 request/second, so uncached landmark/postal-code searches take about a second. Real traffic would need a paid or self-hosted geocoder.
- **YouTube** free quota allows roughly 100 uncached searches per day.
- Date ranges are limited to 31 days per request.

---

## Data sources and attribution

- Weather, forecast, historical and air-quality data: [Open-Meteo](https://open-meteo.com/) (CC BY 4.0)
- Geocoding fallback and map tiles: © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright) (ODbL)
- Videos: [YouTube Data API](https://developers.google.com/youtube/v3)

---

## About PM Accelerator

PM Accelerator offers training, education, and job opportunities for Product Managers, with the mission of making industry-leading tools and education available to individuals from all backgrounds. See [PM Accelerator on LinkedIn](https://www.linkedin.com/company/pmaccelerator/).
