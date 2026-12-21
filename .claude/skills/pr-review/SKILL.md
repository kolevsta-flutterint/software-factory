---
name: pr-review
description: Review a proposed change like a senior pull request reviewer for bugs, regressions, missing tests, and maintainability.
---

# Pull request review

**Input:** task, base revision, actual candidate diff, prior reports and tests.

1. Inspect the candidate against the correct base, including relevant
   uncommitted and task-owned untracked files. Read surrounding code and
   verify suspected issues; distinguish pre-existing problems from regressions.
2. Look for correctness, compatibility, error handling, security, test gaps
   and maintainability issues. Prioritize actionable findings rather than
   stylistic preferences.
3. Report each finding with location, impact, confidence and disposition, or
   explicitly record no findings and the scope and limitations of the review.

**Output:** prioritized findings and decisions. In a factory run, record
them in `review.md` and hand them to simplification. Return to development
for fixes and rerun affected stages. This skill does not create a PR.
