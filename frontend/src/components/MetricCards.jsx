import '../styles/metrics.css';

function Card({ label, value, unit, tone }) {
  return (
    <div className={tone ? `metric-card ${tone}` : 'metric-card'}>
      <div className="metric-label">{label}</div>
      <div className="metric-value">
        {value}
        {unit && <span className="metric-unit">{unit}</span>}
      </div>
    </div>
  );
}

export default function MetricCards({ metrics, lastMs, loading, onRefresh }) {
  const fmt = (n) => (n === undefined || n === null ? '–' : n);

  return (
    <section className="metrics" aria-label="Performance metrics">
      <header className="metrics-head">
        <h2>Polyglot engine vs mock REST call</h2>
        <button className="ghost-button" onClick={onRefresh} disabled={loading}>
          {loading ? 'Measuring…' : 'Measure again'}
        </button>
      </header>
      <div className="metric-grid">
        <Card label="Polyglot call (avg)" value={fmt(metrics?.polyglotMs)} unit=" ms" tone="good" />
        <Card label="Mock REST call (avg)" value={fmt(metrics?.mockRestMs)} unit=" ms" />
        <Card label="Speedup" value={fmt(metrics?.speedup)} unit="x" tone="good" />
        <Card label="Your last run" value={lastMs ?? '–'} unit={lastMs != null ? ' ms' : ''} />
      </div>
      <p className="muted metrics-note">
        The mock REST call adds a fixed network delay and a JSON round trip. The polyglot call
        stays inside the JVM.
      </p>
    </section>
  );
}
