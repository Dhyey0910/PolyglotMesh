import { useState } from 'react';
import CodeEditor from './components/CodeEditor.jsx';
import EditorTabs from './components/EditorTabs.jsx';
import { TABS, TEMPLATES } from './templates.js';

export default function App() {
  const [activeId, setActiveId] = useState('python');
  const [sources, setSources] = useState(TEMPLATES);
  const tab = TABS.find((t) => t.id === activeId);

  const updateSource = (code) => setSources((prev) => ({ ...prev, [activeId]: code }));

  return (
    <div className="app">
      <header className="topbar">
        <div className="brand">
          PolyglotMesh <small>Python, JavaScript and Java in one JVM</small>
        </div>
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
        <p className="muted">Console output arrives in the next commit.</p>
      </main>
    </div>
  );
}
