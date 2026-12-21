---
name: ship
description: Verify a completed change and create meaningful, authorized Git commits without including unrelated work.
---

# Ship

**Input:** task scope, candidate changes, stage reports, required approvals and
the original worktree baseline.

1. Inspect the current branch, status, candidate changes and untracked files.
   Confirm every preceding stage has a current result or justified not-applicable
   decision, required findings are resolved or explicitly accepted by an
   authorized person, and necessary approvals exist.
2. Re-run applicable final checks against the actual candidate and record
   commands and results. Do not rely on `HEAD` alone for uncommitted content.
   If evidence may be stale, return to the affected stage and repeat it.
   Missing or failing essential checks block shipping unless an authorized
   person explicitly accepts the specific exception.
3. Ask for explicit authorization to commit if it was not already given.
   Never assume authorization to push, create a PR, merge, deploy or update
   Jira. Preserve unrelated staged, unstaged and untracked changes; if task
   changes cannot be safely isolated, stop and ask.
4. Stage only approved task-owned paths or hunks, inspect the complete staged
   diff, and confirm it contains no unrelated changes or secrets. Create
   meaningful commits following repository conventions. Do not amend or
   rewrite history without explicit authorization.

**Output:** final check results, commit hashes, outstanding risks and any
separately authorized next action. In a factory run, record the evidence and
handoff in `final-verification.md` and `handoff.md`. If authorization is
missing, record the blocked state and stop without committing. A handoff
updated with the resulting commit hash is a post-commit change: do not
silently create another commit or amend the existing one to include it.
