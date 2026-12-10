/**
 * About: who built this, PM Accelerator, and what the app does.
 *
 * PM_ACCELERATOR_DESCRIPTION is PM Accelerator's own wording from their About page
 * (pmaccelerator.io/about-us). Replace it with the text from their LinkedIn page if preferred.
 */
const PM_ACCELERATOR_DESCRIPTION = [
  'Welcome to PM Accelerator, a beacon of guidance for aspiring and experienced PMs alike. ' +
    'We’ve designed this platform to offer training, education, and job opportunities for Product ' +
    'Managers, creating room for constant improvement and shaping the next generation of PMs.',
  'By making industry-leading tools and education available to individuals from all backgrounds, ' +
    'we level the playing field for future PM leaders. This is the PM Accelerator motto, as we grant ' +
    'aspiring and experienced PMs what they need most – Access.',
];

const FEATURES = [
  ['Search anywhere', 'City, postal/zip code, landmark or GPS coordinates, or your current location.'],
  ['Current weather & 5-day forecast', 'Conditions, feels-like, humidity and wind, with icons.'],
  ['Travel insights', 'UV, air quality, rain days, wind chill, daylight hours and what to pack.'],
  ['Date-range history (CRUD)', 'Look up temperatures for any dates from 1940 to two weeks ahead; saved to a database you can edit and delete.'],
  ['Export', 'Download saved requests as PDF, CSV, Markdown or JSON.'],
  ['Map & videos', 'An OpenStreetMap map of the place and YouTube travel videos.'],
];

export default function AboutPage() {
  return (
    <div className="flex flex-col gap-6">
      <section className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm sm:p-6">
        <h2 className="text-2xl font-bold text-slate-900">About this app</h2>
        <p className="mt-2 text-slate-700">
          Built by <strong>Abdullah</strong> for the PM Accelerator AI Engineer Intern technical assessment.
          Both parts were completed: <strong>Tech Assessment #1 (frontend)</strong> and{' '}
          <strong>Tech Assessment #2 (backend)</strong>.
        </p>
        {/* 1 column on phones, 2 from sm up. */}
        <ul className="mt-4 grid gap-3 sm:grid-cols-2">
          {FEATURES.map(([title, text]) => (
            <li key={title} className="rounded-xl bg-slate-50 p-3">
              <p className="font-semibold text-slate-800">{title}</p>
              <p className="text-sm text-slate-600">{text}</p>
            </li>
          ))}
        </ul>
        <p className="mt-4 text-sm text-slate-500">
          React + TypeScript + Tailwind frontend · Java Spring Boot REST API · H2 database ·
          Open-Meteo, OpenStreetMap/Nominatim and YouTube Data APIs.
        </p>
      </section>

      <section className="rounded-2xl border border-sky-200 bg-sky-50 p-4 shadow-sm sm:p-6">
        <h2 className="text-2xl font-bold text-slate-900">About PM Accelerator</h2>
        {PM_ACCELERATOR_DESCRIPTION.map((p) => (
          <p key={p.slice(0, 20)} className="mt-3 text-slate-700">
            {p}
          </p>
        ))}
        <div className="mt-4 flex flex-wrap gap-3 text-sm font-semibold">
          <a
            href="https://www.linkedin.com/company/pmaccelerator/"
            target="_blank"
            rel="noreferrer"
            className="text-sky-700 hover:underline"
          >
            PM Accelerator on LinkedIn ↗
          </a>
          <a href="https://www.pmaccelerator.io/" target="_blank" rel="noreferrer" className="text-sky-700 hover:underline">
            pmaccelerator.io ↗
          </a>
        </div>
      </section>
    </div>
  );
}
