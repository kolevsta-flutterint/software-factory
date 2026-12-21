# Software factory

This repository contains a skills-first workflow for taking a software task
from intake through research, architecture, planning, development, security,
QA, review, simplification, and an explicitly authorized commit.

Start with the [operating guide](docs/factory/workflow.md). In Claude Code,
invoke `/factory` with your task; in Copilot agent mode, ask it to use the
`factory` skill. The guide explains task artifacts, safety, compatibility,
and how to resume work.

The workflow is guided by AI instructions, not enforced orchestration. Review
its evidence and use your repository's own checks and approvals. The
[implementation plan](docs/software-factory-plan.md) describes the remaining
optional gatekeeper, CI, and integration phases.