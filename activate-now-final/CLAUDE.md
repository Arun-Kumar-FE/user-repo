# CLAUDE.md

Read `AGENTS.md` first. It holds the project structure, commands, conventions and definition of done.

Claude-specific notes:
- Prefer small, reviewable diffs; run `mvn test` in `backend/` before declaring backend work done.
- If the Figma fields differ from the DTOs in `AGENTS.md`/`docs/api.md`, change the contract (DTO, migration,
  docs) first, then the UI.
- Record notable prompts and corrections in `docs/ai-usage-log.md`.
