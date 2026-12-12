const HINTS = {
  TIMEOUT: 'The script ran longer than the time limit. Check for an endless loop.',
  LIMIT_EXCEEDED: 'The script executed too many statements in one run.',
  BLOCKED: 'The sandbox does not allow file, network, process or Java class access.',
  SYNTAX_ERROR: 'Fix the syntax and run again.',
  ERROR: 'The script raised an error while running.',
};

export default function ErrorPanel({ result }) {
  return (
    <div className="error-panel" role="alert">
      <p className="error-hint">{HINTS[result.status] ?? HINTS.ERROR}</p>
      {result.error && <pre className="stderr">{result.error}</pre>}
      {result.stackTrace && (
        <details>
          <summary>Stack trace</summary>
          <pre className="stack">{result.stackTrace}</pre>
        </details>
      )}
    </div>
  );
}
