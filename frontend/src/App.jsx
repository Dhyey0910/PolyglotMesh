import { useEffect, useState } from 'react';
import CodeEditor from './components/CodeEditor.jsx';
import ConsolePanel from './components/ConsolePanel.jsx';
import EditorTabs from './components/EditorTabs.jsx';
import MetricCards from './components/MetricCards.jsx';
import { executeCode, fetchBenchmark } from './api.js';
import { TABS, TEMPLATES } from './templates.js';

export default function App() {
  const [activeId, setActiveId] = useState('python');
  const [sources, setSources] = useState(TEMPLATES);
  const [result, setResult] = useState(null);
  const [running, setRunning] = useState(false);
  const [metrics, setMetrics] = useState(null);
  const [measuring, setMeasuring] = useState(false);
  const tab = TABS.find((t) => t.id === activeId);

  const updateSource = (code) => setSources((prev) => ({ ...prev, [activeId]: code }));

  const measure = () => {
    setMeasuring(true);
    fetchBenchmark()
      .then(setMetrics)
      .catch(() => setMetrics(null))
      .finally(() => setMeasuring(false));
  };

  useEffect(measure, []);

  const run = async () => {
    setRunning(true);
    try {
      setResult(await executeCode(tab.language, sources[activeId]));
    } catch (e) {
      setResult({ status: 'ERROR', output: '', error: e.message, stackTrace: '', durationMs: 0 });
    } finally {
      setRunning(false);
    }
  };

  return (
    <div className="app">
      <header className="topbar">
        <div className="brand">
          PolyglotMesh <small>Python, JavaScript and Java in one JVM</small>
        </div>
        <button className="run-button" onClick={run} disabled={running || !tab.runnable}>
          {running ? 'Running…' : 'Run'}
        </button>
      </header>
      <main className="workspace">
        <section className="editor-pane">
          <EditorTabs tabs={TABS} activeId={activeId} onSelect={setActiveId} />
          <CodeEditor
            language={tab.language}
            value={sources[activeId]}
            onChange={updateSource}
            readOnly={!tab.runnable}
          />
        </section>
        <ConsolePanel result={result} running={running} />
      </main>
      <MetricCards
        metrics={metrics}
        lastMs={result?.durationMs}
        loading={measuring}
        onRefresh={measure}
      />
    </div>
  );
}
