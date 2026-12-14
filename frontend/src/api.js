// Thin wrapper around the Spring WebFlux API. The Vite dev server proxies /api to port 8080.

async function parse(response) {
  if (!response.ok) {
    const body = await response.text();
    throw new Error(body || response.statusText);
  }
  return response.json();
}

export function executeCode(language, code, dataset = null) {
  return fetch('/api/execute', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ language, code, dataset }),
  }).then(parse);
}

export function fetchBenchmark(iterations = 200) {
  return fetch(`/api/benchmark?iterations=${iterations}`).then(parse);
}
