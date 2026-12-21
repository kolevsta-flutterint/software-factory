# Software factory workflow

This is the operating guide for the skills-first factory. It is a guided
workflow, **not an enforced pipeline**: an agent can miss an instruction, and
the reports do not prove that a review was thorough. A local gatekeeper,
automated task-state validation, CI enforcement and branch protection are not
implemented. Use repository checks and human review independently.

## Start or resume

1. Make these project skills and this guide available in the target repository
   before starting there. For another repository, copy or otherwise install the
   `.claude/skills/` directories and `docs/factory/` guide and templates using
   that repository's approved process; do not assume project skills from this
   repository are discovered in an unrelated repository. Keep the compatibility
   copy only if needed for that client.
2. Start a new agent session in the target repository. Use the `factory` skill
   and provide the task or a ticket link, desired outcome, relevant
   constraints and repository/branch. For Claude Code, `/factory` is the
   explicit skill invocation. In Copilot agent mode, ask it to use the
   `factory` skill; if discovery is unavailable, ask it to read
   `.claude/skills/factory/SKILL.md` and this guide.
   For architecture work, also provide the application type, functional
   requirements, expected and peak load, performance and availability
   targets, data volume and growth, and relevant security, operational and
   technology constraints where applicable. Start with
   `software-architect-advanced`, reusing known answers and asking focused
   questions about missing material inputs. If those inputs are unavailable,
   record them and a prioritized, task-specific list of questions in
   `architecture.md` and any separately requested result file. Identify who
   can answer and how the answers could affect the design. Then use
   `software-architect-simple` for a clearly labeled preliminary sketch,
   options, risks and assumptions, and record the sketch in `architecture.md`.
   Mark the architecture stage blocked in `task.md` and return to
   `software-architect-advanced` when material inputs are available. The simple
   skill does not replace the architecture stage or unblock dependent stages
   without the necessary inputs and approvals.
3. Choose a unique, filesystem-safe task ID. Create
   `docs/factory/tasks/<task-id>/` in the target repository only if that is an
   approved location for the information; otherwise use an approved private
   location and tell the agent where it is. Copy `templates/task.md` to
   `task.md` there. Do not overwrite an existing task.
4. Fill in the request, source and access constraints, owner, scope, non-goals,
   acceptance criteria, risk, target branch, base revision, permissions and
   worktree baseline. Capture whether changes are staged, unstaged or
   untracked, without copying sensitive contents. Ask the user when material
   requirements or authorization are unclear.
5. Visit the stages below in order. For each stage, copy
   `templates/stage-report.md` to the specified report name, fill it out and
   update the status table in `task.md`. Do not advance on an unresolved
   blocker. On resumption, read the task and reports and verify that prior
   evidence still applies to the actual candidate.

Keep artifacts concise and proportionate. Record only information authorized
for their storage location. Never commit secrets, credentials, personal data,
restricted tickets or customer information. Link to approved private sources
instead of copying them. Jira access is optional and may require separate
authorization; do not assume an integration or write back to Jira.
Store approved task-specific source documents in a `sources/` directory within
the task workspace when necessary; keep reusable, authorized specifications
in `docs/factory/specs/`. A Jira ticket can be linked or summarized in
`task.md` rather than exported in full.

## Ordered stages

| Stage | Skill | Report | Minimum result before the next stage |
| --- | --- | --- | --- |
| research | `core-research` | `research.md` | Relevant evidence, sources and unknowns, or a reason no further research is needed. |
| architecture | `software-architect-advanced` | `architecture.md` | Design and tradeoffs, or a reason no design change is needed; material decisions approved. |
| planning | `task-planner` | `plan.md` | Ordered steps and acceptance-criteria-to-verification mapping. |
| development | `software-developer` | `development.md` | Candidate implementation, relevant documentation, tests and local check results. |
| security | `security-engineer` | `security.md` | Review scope, findings and dispositions, checks and limitations. |
| qa | `senior-qa` | `qa.md` | Acceptance mapping, test coverage, commands, results and remaining risks. |
| review | `pr-review` | `review.md` | Review of the candidate, findings and dispositions, or scoped no-findings result. |
| simplify | `simplify` | `simplify.md` | Concrete simplification decisions, or a scoped no-candidates result. |
| final-verification | `ship` | `final-verification.md` | Current evidence, required approvals, final checks and candidate identification. |
| ship | `ship` | `handoff.md` | Explicit commit authorization and resulting commit hashes, or a blocked state without a commit. |

Intake is recorded in `task.md` before research. The final two rows use the
same skill but have separate outcomes: verification does not authorize a
commit. Read the actual skill instructions for the stage; do not assume
automatic skill selection or that a separate reviewer is available.

## Status, evidence and rework

Use `pending`, `in-progress`, `passed`, `blocked`, or `not-applicable` for
each stage. `not-applicable` requires a specific reason and any approval
required by the project's policy; a stage is never silently skipped. A report
records the actor, time, scope, inputs, outcome, findings and dispositions,
commands and exit codes where relevant, and limitations. Record no findings
explicitly rather than leaving the report empty. A status is a human/agent
assertion, not a machine-validated certification.

For code, dependency, relevant configuration or scope changes after a review
or check, mark affected evidence stale in the report and status table; return
to the earliest affected stage and repeat affected stages in order. For
example, a review fix normally requires development, security, QA, review,
simplification and final verification again. Adding tests during QA can also
invalidate earlier evidence; use the actual impact. A change to a report alone
does not automatically change the candidate code, but changes to requirements
or policy can invalidate prior decisions.

Describe the candidate being reviewed using the base commit and the actual
task-owned changed paths and content, including staged, unstaged and untracked
files. Inspect the worktree and compare evidence before shipping: `HEAD`
alone does not identify uncommitted content. This manual process is not an
immutable fingerprint and cannot reliably detect all later changes; a future
gatekeeper must define and test exact snapshot binding.

Security findings requiring remediation, failed essential checks, missing
necessary permissions and unresolved decisions block progress. Record the
failure instead of inventing a pass. An authorized human may accept a specific
risk or check exception if project policy allows; record who, what, why and
when. Never silently treat an unavailable tool or a skipped check as success.

## Git and safety

The factory does not commit by default. Require explicit permission to create
commits, and separate permission for push, PR creation, merge, deployment or
external ticket changes. Before committing, inspect the entire staged diff:
do not include unrelated pre-existing staged changes. Isolate task-owned paths
or hunks or stop and ask. Do not reset, discard, amend or rewrite unrelated
work. Commit messages should follow the target repository's rules. Recording
the resulting commit hash in `handoff.md` after the commit changes that file;
leave that update uncommitted or obtain explicit authorization for a separate
commit. A commit cannot contain its own final hash.

Scale review depth to risk while visiting every stage. For high-risk changes,
request independent human review when required by policy. Different skills in
one agent session are roles, not proof of independent reviewers.

## Compatibility and maintenance

Shared skill instructions live in `.claude/skills/`, a project-skill location
documented by both Claude Code and GitHub Copilot. The pre-existing
`.github/skills/software-developer/SKILL.md` is a compatibility copy; update
it alongside the canonical `.claude` copy. Run the contract test below to catch
drift. If your Copilot surface does not discover `.claude/skills`, explicitly
open the relevant skill files; do not assume support from another surface.
The JetBrains Copilot feature matrix lists agent skills as preview, so check the
installed plugin's current support and settings. Client versions and actual
discovery in IntelliJ have not yet been verified for this repository. Claude
Code CLI version 2.1.348 was present when this workflow was implemented;
skill discovery and a complete pilot have not yet been verified in that client.

Claude Code may have bundled skills with overlapping names, including
`simplify`. Project-skill behavior and precedence can change by version; use
the explicit project file if the expected skill does not load. Restart the
session after changing skills and check what the client loaded.

Run the dependency-free Java 21 contract checks from the repository root:

```text
java tests/FactoryContractTest.java
```

These checks validate repository skill and template structure and the
developer-skill copy; they do not execute agents, validate task reports,
verify stage ordering during a real run, or enforce shipping. See
`docs/software-factory-plan.md` for the staged roadmap and optional later
gatekeeper and CI work.
