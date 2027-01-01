# Autonomous AI Software Engineer

A human-in-the-loop coding agent built with Java 21, Spring Boot, Spring AI, Gemini and React + Vite.

## MVP capabilities
- Inspect a repository using workspace-scoped file listing and reading tools.
- Ask Gemini to reason over the repository and requested engineering task.
- Stage complete-file changes as proposals. Nothing is written until a human approves.
- Run a fixed Maven test command; arbitrary shell commands are not exposed.
- Review and approve/reject proposals in the React dashboard.

## Prerequisites
- Java 21
- Maven 3.9+
- Node.js 20+ and npm
- A Gemini Developer API key

## Run locally

### 1. Configure Gemini
Set the API key in the terminal. Do not commit it:

```bash
export GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
```

The default model is `gemini-3.5-flash-lite`. You can override it if needed:

```bash
export GEMINI_MODEL="gemini-3.5-flash-lite"
```

### 2. Prepare the agent workspace
The agent operates only inside `./workspace`. Put a disposable Git checkout or test project in that directory. Do not point it at a directory containing secrets or important files.

```bash
mkdir -p workspace
```

### 3. Start the backend
From the repository root:

```bash
mvn spring-boot:run
```

The API starts at http://localhost:8080.

### 4. Start the frontend
Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open the URL printed by Vite (normally http://localhost:5173).

### macOS Maven installation
If the `mvn` command is unavailable and Homebrew is installed:

```bash
brew install maven
```

Then close and reopen the VS Code terminal and verify with `mvn -version`.

## Run with Docker Compose
Set `GEMINI_API_KEY` in your environment, then run:

```bash
docker compose up --build
```

The backend is exposed on port 8080 and the frontend on port 3000.

## API
- `POST /api/agent/tasks` with JSON `{"requirement":"Inspect this repository"}`
- `GET /api/agent/proposals`
- `POST /api/agent/proposals/{id}/approve`
- `POST /api/agent/proposals/{id}/reject`

## Safety
Paths are confined to `AGENT_WORKSPACE_ROOT`; absolute paths and traversal are rejected. Proposed file writes require approval. The only process tool runs Maven tests. Use a dedicated disposable checkout, not a sensitive host directory.

## Known limitations
Proposal state is in-memory, the test runner currently targets Maven only, and GitHub PR automation, persistent task history, multi-agent orchestration and production isolation are future milestones. This is an MVP foundation, not an unrestricted autonomous executor.
