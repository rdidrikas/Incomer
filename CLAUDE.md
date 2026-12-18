# Incomer

Personal budgeting app: users record income and expenses, import bank CSV exports, and auto-categorize transactions with keyword rules. Currency is euros. The project is being revived, so the goals are finishing features, improving structure and readability, and adding tests.

## Stack

- **Backend:** Java 21, Spring Boot 3.5 (Web, Data JPA, Security, Validation), Lombok, commons-csv, MySQL. Built with Maven.
- **Frontend:** React 19 (plain JSX, no TypeScript), Vite, Tailwind 3, axios, react-router 6, lucide-react icons.

## Commands

Run from the repo root unless noted.

| Task | Command |
|---|---|
| Start everything | `docker compose up -d` |
| Rebuild the backend after Java changes | `docker compose up -d --build backend` |
| Backend tests (in-memory H2, no Docker needed) | `./mvnw test` |
| One test class | `./mvnw test -Dtest=ClassName` |
| Install frontend packages | `cd frontend && npm ci` |
| Check the frontend compiles | `cd frontend && npx vite build --outDir node_modules/.tmp-build` |

- Frontend runs on http://localhost:3000, backend on http://localhost:8080.
- Docker Compose needs a `.env` file; `.env.example` lists the variables. Never print, commit, or copy values from `.env`.
- The Vite proxy targets `http://backend:8080`, a hostname that only exists inside Docker, so a frontend started on the host cannot reach the API.
- `npm run build` writes into `src/main/resources/static`, which is not git-ignored. Use the check command above, and do not commit build output.
- CI (`.github/workflows/ci.yml`) runs the backend tests and the frontend compile check on every pull request to `main`.
- There is no linter and no frontend test setup yet.

## Layout

Backend, under `src/main/java/com/incomer/budget/`:

- `controllers/`: REST endpoints under `/api/user`, `/api/transaction`, `/api/categories`
- `services/<area>/`: each service is an interface plus an `Impl` class (user, transaction, category). CSV import lives in `services/transaction/ImportService`.
- `repositories/`: Spring Data JPA interfaces
- `models/`: JPA entities. `Transaction` holds both income and expenses in the `transactions` table, told apart by `TransactionType`.
- `enums/`: `TransactionType` and the fixed income and expense category lists
- `dto/`: request and response records
- `exceptions/`: `AppException` and the global `AppExceptionHandler`
- `security/`, `config/`: Spring Security and CORS

Frontend, under `frontend/src/`: `pages/` for routes, `components/<area>/` for UI, `utils/` for helpers.

## Conventions

- Constructor injection with `final` fields. Controllers stay thin; logic belongs in services.
- New DTOs are records in `dto/`. Do not return JPA entities from controllers.
- Money is `BigDecimal` in Java, never `double` or `float`.
- Expected errors throw `AppException` with an HTTP status and error code. Codes are listed in `docs.md`; add new ones there.
- A new endpoint must be covered in `WebSecurityConfig`. Do not add to its `permitAll` list without saying so in the PR.
- Hibernate `ddl-auto=update` manages the schema; there are no migrations. Renaming or removing an entity field will not migrate existing data, so call it out.
- Backend changes come with tests (JUnit 5, Mockito or MockMvc) in the matching package under `src/test/java`.
- Use style already present in the file. Keep refactors separate from behavior changes.

### Keep it simple

- Write the simplest code that meets the issue. Solve the problem in front of you, not problems that might come later.
- Add a helper, base class, generic type, or configuration option only when a second real use exists, not in case one appears.
- Prefer a few plain lines a reader can follow over a clever one-liner or a stream chain that needs a comment to explain.
- Do not add a library for something a short method can do.
- When a simpler design would mean changing existing structure, such as the service interfaces, note it as a refactor candidate instead of doing it inside a feature or fix.

## Current state to be aware of

- The frontend does not use the login session yet: it keeps `isLoggedIn` and `userId` in localStorage, sends `userId` with its requests, and sends no CSRF token, so it cannot reach the backend until #35 is done. The backend ignores any `userId` it is sent and uses the logged-in user. Do not treat the frontend's approach as a pattern to copy.
- CSV import supports only SEB bank exports (Lithuanian column names).

Remove an entry here in the same PR that fixes it.

## Git and GitHub

Follow the contribution rules for issues, branches, commits, and pull requests: @CONTRIBUTING.md

- Every branch and commit needs an issue number. If you were not given one, stop and ask for it; never make one up.
- Never commit to `main`. Never merge a PR unless the repo owner asks for that specific merge.
- Issues and PRs live in `rdidrikas/Incomer` and are managed with `gh`.

## Agent workflow

This section is for the main session, which orchestrates. If you are a subagent, follow your own instructions and the task you were given.

1. **Audit:** run `codebase-auditor` once per area, in parallel when there are several. Merge and deduplicate the findings, then let the user choose which to keep.
2. **File issues:** `issue-writer` drafts the chosen findings. Show the drafts to the user, and have it post them only after they approve.
3. **Implement:** give one issue to `backend-dev` or `frontend-dev`. They work in their own worktree and commit locally. If an issue needs both, settle the API contract first and include it in both prompts.
4. **Review:** give `reviewer` the issue number and branch. Send real problems back to the same developer agent, then review again. After two rounds without a pass, bring it to the user.
5. **Ship:** summarize the result and ask the user before pushing or opening a PR.
6. **Clean up:** after the owner merges the PR, update `main` with `git pull --ff-only`, then remove what the developer agent left behind:
   - its worktree, with `git worktree remove .claude/worktrees/agent-<id>`, then `git worktree prune`
   - its local branches, the feature branch and `worktree-agent-<id>`, with `git branch -d`

   Never add `--force` or use `git branch -D`. If either command refuses because of uncommitted changes or unmerged commits, leave it and tell the user. If the PR was closed without merging, ask the user before removing anything.

Subagents do not see this conversation. Put the issue number, relevant files, decisions already made, and what to report back in every prompt.
