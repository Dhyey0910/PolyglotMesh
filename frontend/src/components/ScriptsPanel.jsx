import { useEffect, useState } from 'react';
import { deleteScript, listScripts, saveScript } from '../api.js';
import { DATA_EXAMPLE } from '../templates.js';
import '../styles/scripts.css';

export default function ScriptsPanel({ current, onLoad }) {
  const [scripts, setScripts] = useState([]);
  const [name, setName] = useState('');
  const [message, setMessage] = useState('');

  const refresh = () =>
    listScripts()
      .then(setScripts)
      .catch(() => setMessage('Could not reach the backend.'));

  useEffect(() => {
    refresh();
  }, []);

  const save = async () => {
    if (!name.trim()) {
      setMessage('Enter a name for the script first.');
      return;
    }
    try {
      await saveScript({ name: name.trim(), language: current.language, code: current.code });
      setName('');
      setMessage('Script saved.');
      refresh();
    } catch (e) {
      setMessage(`Save failed: ${e.message}`);
    }
  };

  const remove = async (id) => {
    await deleteScript(id);
    refresh();
  };

  return (
    <section className="scripts">
      <header className="scripts-head">
        <h2>Saved scripts</h2>
        <button
          className="ghost-button"
          onClick={() => onLoad({ language: 'python', code: DATA_EXAMPLE })}
        >
          Insert MongoDB example
        </button>
      </header>

      <div className="save-row">
        <input
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="Script name"
          aria-label="Script name"
          maxLength={120}
        />
        <button className="ghost-button" onClick={save} disabled={!current.runnable}>
          Save current tab
        </button>
      </div>
      {message && <p className="muted scripts-message">{message}</p>}

      {scripts.length === 0 ? (
        <p className="muted">No saved scripts yet. Name the active tab and save it.</p>
      ) : (
        <ul className="script-list">
          {scripts.map((script) => (
            <li key={script.id}>
              <button className="script-open" onClick={() => onLoad(script)}>
                <span>{script.name}</span>
                <span className="muted">{script.language}</span>
              </button>
              <button
                className="script-delete"
                onClick={() => remove(script.id)}
                aria-label={`Delete ${script.name}`}
              >
                Delete
              </button>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
