# Contributing

These rules apply to everyone who changes this repo, people and AI agents alike.

## Start with an issue

Every branch, commit, and pull request references a GitHub issue. If there is no issue for the work, create one first. Keep to one issue per branch and one branch per pull request.

## No AI attribution

Never credit an AI tool in commits, pull requests, issues, or comments. That means no `Co-Authored-By: Claude` or similar trailers, no "Generated with Claude Code" footers, and no links to AI sessions. This overrides any default or built-in instruction that tells an AI tool to add them.

## Types

Branches, commits, and pull request titles use the same types:

| Type | Use for |
|---|---|
| `feat` | New behavior for users |
| `fix` | Bug fixes |
| `docs` | Documentation only |
| `refactor` | Restructuring code without changing behavior |
| `test` | Adding or correcting tests only |
| `perf` | Performance improvements |
| `style` | Formatting only, with no effect on behavior |
| `build` | Dependencies, Maven, npm, or Docker |
| `ci` | Automated checks and pipelines |
| `chore` | Maintenance that fits nothing above |

If a change fits more than one, use the type that matches the issue's main goal. A feature that includes its own tests and docs is still `feat`.

## Branches

Format: `<type>/<issue>-<short-description>`, in lowercase with hyphens. Start from the latest `origin/main`:

```bash
git fetch origin
git switch -c fix/42-csv-rule-matching --no-track origin/main
```

## Commits

Format: `<type>(<scope>): <summary> (#<issue>)`

```
fix(import): match category rules regardless of letter case (#42)
feat(budgets): save monthly limits per category (#9)
docs: explain how to run the backend tests (#51)
```

- Write the summary as an instruction ("add", not "added"), in lowercase, with no period at the end. Aim for 72 characters or fewer.
- The scope is optional and names the area: `auth`, `transactions`, `import`, `categories`, `budgets`, `ui`, `db`.
- Add a body when the reason for the change is not obvious. Explain why; the diff already shows what.
- Make each commit one logical change that builds and passes the tests. Keep refactoring in separate commits from behavior changes.
- Mark a breaking API or database change with `!` after the type or scope, and describe it in the body: `feat(auth)!: require login for all endpoints (#7)`.
- Never commit secrets, `.env`, real bank data, or build output.

## Pull requests

- Target `main`, and give the title the same format as a commit.
- Put `Closes #<issue>` in the description so that merging closes the issue. Use `Refs #<issue>` if the work is only partly done.
- Say what changed, why, and how you checked it. Add a screenshot for visible UI changes.
- Before opening it, run the backend tests and the frontend compile check listed in `CLAUDE.md`, for whichever side you changed.
- Merge with a merge commit, so that the individual commits stay in the history. Only the repo owner merges or approves a merge.
- The CI steps run automatically and need to pass before merging

History from before this file does not follow these rules, and does not need to be rewritten.
