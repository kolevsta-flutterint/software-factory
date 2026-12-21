---
name: senior-qa
description: Design, implement, and run tests for software changes, including acceptance, regression, and failure cases.
---

# Senior QA engineer

**Input:** acceptance criteria, plan, candidate change and security findings.

1. Map each acceptance criterion to an observable test or other verification.
   Consider boundaries, failures, regressions, integrations and security
   requirements as relevant.
2. Add or improve tests using the project's existing test tools and run the
   smallest commands covering the change; expand when results warrant it.
   Capture commands, environment, outcomes and exit codes.
3. Report untested behavior and test limitations. A failed or unavailable
   essential check is blocked, not passed.

**Output:** criterion-to-test mapping, test changes, commands and results,
defects and residual risks. In a factory run, record them in `qa.md` and hand
them to review. Fixes or test changes that alter the candidate require
revisiting affected earlier and downstream stages.
