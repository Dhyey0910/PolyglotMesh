import '../styles/console.css';

export default function ConsolePanel({ result, running }) {
  return (
    <section className="console">
      <header className="console-head">
        <span className="console-title">Console Output</span>
        {result && <span className="muted">{result.durationMs} ms</span>}
      </header>
      <div className="console-body">
        {running && <p className="muted">Running…</p>}
        {!running && !result && <p className="muted">Press Run to execute the active tab.</p>}
        {result?.output && <pre className="stdout">{result.output}</pre>}
        {result?.error && <pre className="stderr">{result.error}</pre>}
      </div>
    </section>
  );
}
