// Thin wrapper around the Spring WebFlux API. The Vite dev server proxies /api to port 8080.

async function parse(response) {
  if (!response.ok) {
    const body = await response.text();
    throw new Error(body || response.statusText);
  }
  return response.status === 204 ? null : response.json();
}

const jsonRequest = (method, url, payload) =>
  fetch(url, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  }).then(parse);

export function executeCode(language, code, dataset = null) {
  return jsonRequest('POST', '/api/execute', { language, code, dataset });
}

export function fetchBenchmark(iterations = 200) {
  return fetch(`/api/benchmark?iterations=${iterations}`).then(parse);
}

export function listDatasets() {
  return fetch('/api/datasets').then(parse);
}

export function listScripts() {
  return fetch('/api/scripts').then(parse);
}

export function saveScript(script) {
  return jsonRequest('POST', '/api/scripts', script);
}

export function deleteScript(id) {
  return fetch(`/api/scripts/${id}`, { method: 'DELETE' }).then(parse);
}
