import ErrorPanel from './ErrorPanel.jsx';
import StatusBadge from './StatusBadge.jsx';
import '../styles/console.css';

export default function ConsolePanel({ result, running }) {
  const failed = result && result.status !== 'SUCCESS';

  return (
    <section className="console">
      <header className="console-head">
        <span className="console-title">Console Output</span>
        {result && <StatusBadge status={result.status} />}
        {result && <span className="muted">{result.durationMs} ms</span>}
      </header>
      <div className="console-body">
        {running && <p className="muted">Running…</p>}
        {!running && !result && <p className="muted">Press Run to execute the active tab.</p>}
        {result?.output && <pre className="stdout">{result.output}</pre>}
        {failed && <ErrorPanel result={result} />}
      </div>
    </section>
  );
}
