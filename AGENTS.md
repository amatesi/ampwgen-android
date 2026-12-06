# AGENTS.md
- Do not preserve backward compatibility. Remove obsolete paths instead of adding compatibility layers, fallbacks, or migrations.
- Choose the simplest implementation that fully meets the current requirements. Avoid speculative abstractions, configuration, and indirection.
- Grow the system in layers. Start from the smallest version that works end to end, and add each capability on top of a product that already works. Never trade a working product for unfinished complexity.
- Keep components modular and concerns clearly separated.
- Prefer established, well-maintained libraries when they reduce overall complexity or improve readability. Do not reimplement common functionality without a clear reason.
- Lean on the dependencies already in the project before writing your own implementation or adding packages. Do not assume a library lacks a capability without checking its documentation and types.
- Make architectural decisions that remain consistent as the system grows. Prefer simple designs that can evolve naturally over speculative future-proofing.
- Study how established products solve the problem before designing a solution. Adopt their proven patterns and conventions rather than inventing an approach from scratch.
Priority order:
1. Correctness
2. Simplicity
3. Maintainability
4. Extensibility
- Never sacrifice a higher priority for a lower one.
- Do not create branches unless I explicitly ask.
- Do not rewrite history unless I explicitly ask.
- Do not introduce large-scale refactors without explaining the trade-offs.
- 🚫 Never `git add -A` / `git add .`: read `git status`, stage explicit paths. The user's working files never enter commits.
- ✅ Ok to `git add`, `git commit`, `git push` (explicit request, only what it names).
- ❌ Not ok to `git pull`, `git rebase`, `git merge`, `git reset --hard`, `git clean -fdx`, `git branch -D`.
- Delete dead code instead of commenting it out or leaving it unused.
- Preserve ampwGEN's 100% local, zero-external-network-calls privacy posture: no analytics, no telemetry, no third-party CDNs, and no external font/icon requests.
- Enforce zero Android permissions in `AndroidManifest.xml` (not even `INTERNET`) so the OS guarantees 100% local execution.