---
name: simplify
description: Examine changed code for avoidable complexity, duplication, unnecessary abstractions, and safe simplification opportunities.
---

# Simplify

**Input:** requirements, design, actual change and review findings.

1. Inspect changed code for unnecessary layers, configuration, duplication,
   speculative features and complex control flow. Consider whether existing
   abstractions and conventions already solve the problem.
2. Propose concrete simplifications with benefits and tradeoffs. Preserve
   behavior, security, tests and public contracts; do not perform broad,
   unrelated refactors.
3. Apply only changes within the authorized scope. Ask before changing
   behavior or design materially. Revisit affected stages after any edits.

**Output:** candidates, decisions and reasons, or an explicit no-candidates
result. In a factory run, record them in `simplify.md` and hand the final
candidate to verification.
