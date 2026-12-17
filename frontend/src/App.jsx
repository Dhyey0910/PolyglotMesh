import { useEffect, useState } from 'react';
import CodeEditor from './components/CodeEditor.jsx';
import ConsolePanel from './components/ConsolePanel.jsx';
import EditorTabs from './components/EditorTabs.jsx';
import MetricCards from './components/MetricCards.jsx';
import ScriptsPanel from './components/ScriptsPanel.jsx';
import { executeCode, fetchBenchmark, listDatasets } from './api.js';
import { TABS, TEMPLATES } from './templates.js';

export default function App() {
  const [activeId, setActiveId] = useState('python');
  const [sources, setSources] = useState(TEMPLATES);
  const [result, setResult] = useState(null);
  const [running, setRunning] = useState(false);
  const [metrics, setMetrics] = useState(null);
  const [measuring, setMeasuring] = useState(false);
  const [datasets, setDatasets] = useState([]);
  const [dataset, setDataset] = useState('');
  const tab = TABS.find((t) => t.id === activeId);

  const updateSource = (code) => setSources((prev) => ({ ...prev, [activeId]: code }));

  const measure = () => {
    setMeasuring(true);
    fetchBenchmark()
      .then(setMetrics)
      .catch(() => setMetrics(null))
      .finally(() => setMeasuring(false));
  };

  useEffect(() => {
    measure();
    listDatasets()
      .then(setDatasets)
      .catch(() => setDatasets([]));
  }, []);

  const run = async () => {
    setRunning(true);
    try {
      setResult(await executeCode(tab.language, sources[activeId], dataset || null));
    } catch (e) {
      setResult({ status: 'ERROR', output: '', error: e.message, stackTrace: '', durationMs: 0 });
    } finally {
      setRunning(false);
    }
  };

  // Loading a saved script puts its code into the tab for that language.
  const loadScript = (script) => {
    setActiveId(script.language);
    setSources((prev) => ({ ...prev, [script.language]: script.code }));
  };

  return (
    <div className="app">
      <header className="topbar">
        <div className="brand">
          PolyglotMesh <small>Python, JavaScript and Java in one JVM</small>
        </div>
        <label className="dataset-picker">
          Dataset
          <select value={dataset} onChange={(e) => setDataset(e.target.value)}>
            <option value="">None</option>
            {datasets.map((d) => (
              <option key={d.name} value={d.name}>
                {d.name} ({d.count})
              </option>
            ))}
          </select>
        </label>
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
        <div className="side">
          <ConsolePanel result={result} running={running} />
          <ScriptsPanel
            current={{ language: tab.language, code: sources[activeId], runnable: tab.runnable }}
            onLoad={loadScript}
          />
        </div>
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
