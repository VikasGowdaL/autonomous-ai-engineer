# Autonomous AI Software Engineer

A human-in-the-loop coding agent built with Java 21, Spring Boot, Spring AI, Gemini and React + Vite.

## MVP capabilities
- Inspect a repository using workspace-scoped file listing and reading tools.
- Ask Gemini to reason over the repository and requested engineering task.
- Stage complete-file changes as proposals. Nothing is written until a human approves.
- Run a fixed Maven test command; arbitrary shell commands are not exposed.
- Review and approve/reject proposals in the React dashboard.

## Run locally
1. Set `GEMINI_API_KEY` in your shell (never commit it).
2. Place a repository checkout in `./workspace`.
3. Start the backend: `./mvnw spring-boot:run`.
4. Start the UI: `cd frontend && npm install && npm run dev`.
5. Open http://localhost:5173.

## API
- `POST /api/agent/tasks` with JSON `{"requirement":"Inspect this repository"}`
- `GET /api/agent/proposals`
- `POST /api/agent/proposals/{id}/approve`
- `POST /api/agent/proposals/{id}/reject`

## Safety
Paths are confined to `AGENT_WORKSPACE_ROOT`; absolute paths and traversal are rejected. Proposed file writes require approval. The only process tool runs Maven tests. Use a dedicated disposable checkout, not a sensitive host directory.

## Known limitations
Proposal state is in-memory, the test runner currently targets Maven only, and GitHub PR automation, persistent task history, multi-agent orchestration and production isolation are future milestones. This is an MVP foundation, not an unrestricted autonomous executor.
