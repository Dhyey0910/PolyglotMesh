import Editor from '@monaco-editor/react';
import '../styles/editor.css';

export default function CodeEditor({ language, value, onChange, readOnly = false }) {
  return (
    <div className="editor-frame">
      <Editor
        height="100%"
        theme="vs-dark"
        language={language}
        value={value}
        onChange={(next) => onChange(next ?? '')}
        options={{
          fontSize: 14,
          minimap: { enabled: false },
          automaticLayout: true,
          scrollBeyondLastLine: false,
          readOnly,
        }}
      />
    </div>
  );
}
