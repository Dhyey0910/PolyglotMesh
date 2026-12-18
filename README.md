# PolyglotMesh: GraalVM Multi-Language Runtime Sandbox

A browser IDE where Python, JavaScript and Java work together. A Spring Boot 3 (WebFlux)
backend runs the Python and JavaScript **inside the same JVM** through GraalVM's Polyglot API,
so there are no extra containers, no REST hops and no serialization between the languages.

## Architecture

```
React + Monaco IDE  --HTTP/JSON-->  Spring WebFlux API
                                        |
                                 PolyglotExecutionService
                                        |
                        Sandboxed GraalVM Context (Python / JS)
                          - no file system, network, threads, processes
                          - statement limit + wall-clock watchdog
                          - Java objects shared in memory (Map, List, db)
```

## Run it

Backend (JDK 21; a GraalVM JDK 21 gives the best speed):

```bash
cd backend
mvn spring-boot:run          # http://localhost:8080
mvn test                     # sandbox, interop, data binding and persistence tests
```

Frontend (Node 18+):

```bash
cd frontend
npm install
npm run dev                  # http://localhost:5173 (proxies /api to :8080)
```

Everything in Docker: `cp .env.example .env && docker compose up --build`, then open http://localhost:3000.

## REST API

| Method | Path | Purpose |
|--------|------|---------|
| POST | `/api/execute` | Run `{language, code, dataset?}` and return output, status, timing |
| GET | `/api/languages` | Supported languages |
| GET | `/api/health` | Status and the JVM the service runs on |
| GET | `/api/interop/demo` | Python changes a Java HashMap in place (Polyglot audit) |
| GET | `/api/benchmark?iterations=200` | Polyglot call vs mocked REST call |
| GET | `/api/datasets` | Mock MongoDB collections available for binding |
| GET/POST/PUT/DELETE | `/api/scripts` | Save, load, update and delete scripts |

Result statuses: `SUCCESS`, `ERROR`, `SYNTAX_ERROR`, `TIMEOUT`, `LIMIT_EXCEEDED`, `BLOCKED`.

## How the sandbox works

| Risk | Protection |
|------|------------|
| Reading files | `allowIO(IOAccess.NONE)` |
| Opening sockets, starting processes, threads | `allowCreateProcess(false)`, `allowCreateThread(false)`, `allowNativeAccess(false)` |
| Reaching arbitrary Java classes | `allowHostClassLookup(c -> false)` and `HostAccess.EXPLICIT` |
| Reading environment variables | `EnvironmentAccess.NONE` |
| Infinite loops | statement limit (`ResourceLimits`) plus a watchdog that cancels the context |
| Output floods | `BoundedOutputStream` caps console output |

Only methods marked `@HostAccess.Export` (the `db` object) plus plain maps and lists are visible to scripts.

## Week-by-week map

| Week | Backend | Frontend |
|------|---------|----------|
| 1 | GraalVM setup, first Python eval | Monaco editor with Python / JavaScript / Java tabs |
| 2 | Context sandboxing, limits, error mapping | Run button, split pane, console, error display |
| Mid review | Java HashMap into Python (`/api/interop/demo`) | Errors from malicious and infinite-loop code |
| 3 | Native image build (`backend/build-native.sh`) | Metric cards: polyglot vs mock REST |
| 4 | Mock MongoDB binding, script persistence (JPA + H2) | Dataset picker, saved scripts panel |

## Native image (Week 3)

```bash
cd backend && ./build-native.sh
```

This needs a GraalVM JDK 21 with `native-image`. Spring Boot's `native` profile does the AOT step.
Embedding Python in a native image is the least mature part of GraalVM, so JavaScript is the
safest language to demonstrate there. Check the result on your own machine before the review.

## Project layout

```
backend/    Spring Boot 3, WebFlux, GraalVM Polyglot, JPA
  src/main/java/com/polyglotmesh/
    api/ model/ sandbox/ service/ data/ script/ config/ bootstrap/
frontend/   React 18, Vite, Monaco
  src/components/  src/styles/  src/api.js  src/templates.js
```
