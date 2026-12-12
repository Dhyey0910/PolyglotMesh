const LABELS = {
  SUCCESS: 'Success',
  ERROR: 'Runtime error',
  SYNTAX_ERROR: 'Syntax error',
  TIMEOUT: 'Timed out',
  LIMIT_EXCEEDED: 'Limit exceeded',
  BLOCKED: 'Blocked by sandbox',
};

export default function StatusBadge({ status }) {
  return (
    <span className={`badge badge-${status.toLowerCase().replace('_', '-')}`}>
      {LABELS[status] ?? status}
    </span>
  );
}
