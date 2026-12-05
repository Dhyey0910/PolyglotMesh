import '../styles/editor.css';

export default function EditorTabs({ tabs, activeId, onSelect }) {
  return (
    <div className="tabs" role="tablist" aria-label="Languages">
      {tabs.map((tab) => {
        const active = tab.id === activeId;
        return (
          <button
            key={tab.id}
            role="tab"
            aria-selected={active}
            className={active ? 'tab active' : 'tab'}
            onClick={() => onSelect(tab.id)}
          >
            {tab.label}
            {!tab.runnable && <span className="tab-note">view only</span>}
          </button>
        );
      })}
    </div>
  );
}
