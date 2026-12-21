---
name: task-planner
description: Create an actionable implementation and verification plan for a software task using its requirements, research, and architecture.
---

# Task planner

**Input:** task brief, research, architecture and repository state.

1. Break the work into ordered, testable changes and identify dependencies,
   affected files or surfaces, migration and compatibility concerns.
2. Map each acceptance criterion to a specific verification method. Include
   failure, security and regression cases where applicable, plus rollback or
   recovery considerations.
3. Identify assumptions, risks, required tools and approvals. Do not change
   scope or commit to an ambiguous behavior without asking the user.

**Output:** ordered steps, acceptance-to-verification mapping, risks, needed
decisions and rollback considerations. In a factory run, record these in
`plan.md` and hand it to development. Stop for unresolved material decisions.
