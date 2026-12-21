# Software factory implementation plan

## 1. Goal and current starting point

Build a repeatable, evidence-based workflow for taking a software task from an
idea or Jira ticket to reviewed, tested, meaningful Git commits. The main
interface should be reusable skills for GitHub Copilot in IntelliJ IDEA and
Claude Code CLI. Java 21 is available for supporting tools when they are
justified, not a requirement for every part of the factory.

At the time this plan was written, the working tree was a starting point:

- `.github/skills/software-developer/SKILL.md` and
  `.claude/skills/software-developer/SKILL.md` currently contain the same basic
  developer instructions.
- `README.md` is empty. The current working tree has no active Java build
  manifest or application source files. Do not assume a working Maven build or
  restore previously removed files as part of this plan.
- The skills-first workflow has since been implemented; see
  [`factory/workflow.md`](factory/workflow.md) for what exists and how to use
  it. Automated gates, integrations, and later roadmap phases remain
  proposals unless explicitly described as implemented there.

### Desired outcome

For each task, the factory should record its inputs, follow the agreed stages in
order, surface decisions and blockers, produce reviewable evidence, and stop
before an unsafe or unauthorized action. It should work for small changes and
larger features without inventing bureaucracy for its own sake.

**Important:** skills are instructions to an AI, not a guarantee of
correctness, independence, or execution order. Automated checks and protected
repository policies can enforce specific conditions; neither they nor human
review can guarantee an excellent or vulnerability-free result.

## 2. Approaches and recommendation

| Approach | How it works | Advantages | Limitations |
| --- | --- | --- | --- |
| A. Skills only | A coordinator skill asks each role to follow a documented sequence; a person checks the handoffs. | Fastest, portable, low cost, easy to evolve. | The agent can skip instructions; there is no hard gate or independent verification. |
| B. Skills + local gatekeeper + CI | Shared skills produce task artifacts; a small deterministic tool checks state and evidence; CI independently checks the submitted revision. | Portable role instructions, resumable work, auditable gates, stronger protection on the normal delivery path. | A local user or another tool can bypass the gatekeeper; CI and branch protection are needed for repository-level enforcement. |
| C. External orchestrator | A Java service or workflow engine manages runs, invokes supported agent integrations, persists state, and gathers evidence. | Central control, automation, concurrency, observability, and integration potential. | Most expensive and complex; client APIs, permissions, model cost, and IDE handoffs must be validated rather than assumed. |
| D. Client-native agents and hooks | Use each client's own agents, commands, hooks, and permissions around shared instructions. | Convenient UX and potentially stronger client-specific controls. | Different configuration, event coverage, version support, and behavior; hooks do not cover actions outside that client. |

**Recommendation:** begin with A to validate the workflow and skills, then
incrementally move to B for explicit state, evidence checks, and CI. Add D
only where it improves a supported client. Consider C only after real usage
shows a need for centralized execution, a queue, multi-user access, or robust
integrations. Do not build an agent platform before proving the workflow.

### Compatibility strategy

- Both clients support the [Agent Skills specification](https://agentskills.io/specification):
  a directory per skill containing `SKILL.md` with `name` and `description`
  frontmatter. Keep the shared skill body portable; client-specific features
  belong in thin adapters or separate instructions.
- Copilot documents project skills in `.github/skills`, `.claude/skills`, and
  `.agents/skills`; Claude Code documents project skills in `.claude/skills`.
  The simplest **candidate** single source of truth is therefore
  `.claude/skills`, but first verify discovery and invocation in the actual
  installed IntelliJ Copilot plugin and Claude Code versions. Copilot's feature
  matrix currently lists JetBrains agent skills as **preview**.
- The two existing `software-developer` copies can conflict or drift. After
  testing client discovery, choose one canonical copy or generate the second
  deterministically with a drift check; do not silently maintain two independent
  versions. Avoid relying on symlinks on Windows unless the supported
  environments have been tested.
- Claude Code supports explicit `/skill-name` invocation. Copilot behavior and
  invocation UX vary by surface and version; verify them instead of assuming
  identical slash commands. The coordinator can also be started by explicitly
  asking the agent to read and follow its skill file.
- GitHub Copilot and Claude Code have different hook configuration and event
  support. In particular, do not assume Copilot CLI or cloud-agent hooks work
  in IntelliJ. Hook availability must be tested separately on each target.

## 3. Task workspace and artifacts

Proposed layout, to be created during implementation rather than all at once:

```text
docs/
  software-factory-plan.md
  factory/
    workflow.md                 # Operating guide and stage contracts
    templates/                  # Small, versioned task and report templates
    tasks/
      <task-id>/
        task.md                 # Request, scope, acceptance criteria, sources
        research.md             # Relevant facts, sources, unknowns
        architecture.md         # Decisions, alternatives, tradeoffs
        plan.md                 # Implementation and verification plan
        security.md             # Findings, disposition, scan evidence
        qa.md                   # Test matrix, commands and results
        review.md               # Review findings and disposition
        simplify.md             # Candidates and decisions
        handoff.md              # Final summary and remaining risks
.claude/
  skills/
    factory/                    # Coordinator; name is a proposal
    core-research/
    software-architect-advanced/
    task-planner/
    software-developer/
    security-engineer/
    senior-qa/
    pr-review/
    simplify/
    ship/
tools/
  factory/                      # Optional gatekeeper, only after the MVP
```

`docs/factory/tasks/<task-id>/` is the proposed durable workspace, not a place
to dump every source document. Keep stable, sanitized specifications and
decisions in Git when appropriate; link Jira tickets and record a minimal,
dated snapshot of necessary acceptance criteria. Record access restrictions and
source URLs. Never commit credentials, personal data, customer information,
confidential attachments, raw scan secrets, or material that the repository is
not authorized to contain. Store sensitive or temporary evidence in an approved
access-controlled location and reference it without exposing its contents.

Each task should have a unique ID, source and owner, scope and non-goals,
acceptance criteria, target repository/branch, risks, approvals, and links to
artifacts. A task may begin from a human-written brief; Jira integration is
optional. Start with copy/link import; consider read-only Jira/API or MCP
integration later, with explicit permission, minimal scopes, and data handling
rules. Never assume an integration is installed or silently write to Jira.

## 4. Standard workflow and stage contracts

All stages are visited in order. A stage can be marked **not applicable** only
with a written reason and any required approval; it must never be silently
skipped. A finding that affects an earlier decision sends the task back to that
stage. The coordinator records the transition and revisits downstream stages
whose evidence is invalidated.

| Order | Skill / role | Responsibility | Required output or gate |
| --- | --- | --- | --- |
| 0 | `factory` coordinator / intake | Read the task and repository context, identify constraints, ask for missing decisions, and choose a proportionate workflow. | Task brief, acceptance criteria, approved scope, risk level, source references, and baseline Git state. Stop if requirements or permissions are insufficient. |
| 1 | `core-research` | Find relevant project code, prior art, reliable external sources when needed, and unknowns. Separate facts from assumptions. | Relevant paths and source links, dates or versions where important, findings and unresolved questions; or a reason no further research is needed. |
| 2 | `software-architect-advanced` | Assess system boundaries, interfaces, data, failure modes, security and operational impact; compare realistic alternatives. | Proportionate design or an explicit no-design-change decision; record tradeoffs and decisions needing approval. |
| 3 | `task-planner` | Turn the agreed scope and architecture into ordered changes and verification steps. | Implementation plan, dependencies, affected surfaces, acceptance-criteria-to-test mapping, risks, and rollback considerations. Obtain approval for material decisions. |
| 4 | `software-developer` | Implement the approved change, respecting existing conventions and unrelated work; update directly affected documentation. | Reviewable code, behavior-preserving changes where intended, local checks and a summary of deviations or blockers. |
| 5 | `security-engineer` | Review the change and relevant trust boundaries, dependencies, permissions, secrets handling, and misuse cases; run available applicable scans. | Findings with severity, confidence, location, impact, and disposition; record tools, scope, and unavailable checks. Fix or obtain an authorized, documented risk acceptance before progressing. |
| 6 | `senior-qa` | Design and implement appropriate tests, including acceptance, failure and regression cases; run them and report results. | Test-to-criterion mapping, commands, outcomes, environment and untested risks. A failure or missing essential test blocks progress. |
| 7 | `pr-review` | Review the actual change against the base revision for correctness, regressions, maintainability, and missing tests. This is a review stage, not necessarily PR creation. | Actionable findings with location and impact, resolved/deferred decisions, or an explicit no-findings result with review scope. |
| 8 | `simplify` | Inspect the changed code for unnecessary abstractions, duplication, configuration, or complexity, without sacrificing behavior or security. | Concrete candidates and rationale; make approved safe simplifications or explicitly record none. Findings may require a return to implementation and re-verification. |
| 9 | Final verification and `ship` | Re-check the final content, approvals, security, tests, and review; prepare small, meaningful commits. | Fresh evidence for the final revision; explicit commit authorization; inspect staged changes, commit only task-owned content, and provide hashes and residual risks. |

The security and QA stages should be independent *reviews of the work*, not a
claim that a separate model or person necessarily performed them. If a
supported client offers a separate review agent or a human reviewer, use it for
high-risk changes, but verify support and permissions first. Always require human
review when repository policy requires it.

### Rework and gate rules

1. Use `pending`, `in-progress`, `passed`, `blocked`, and `not-applicable` as
   proposed stage statuses. Record the actor, time, reason, artifact links,
   commands and exit codes where relevant.
2. No stage is `passed` solely because an agent says it ran: the gatekeeper
   validates required artifact fields and captures executable-check results.
   The semantic quality of a design or review still needs human judgment.
3. If code, dependencies, relevant configuration, or the task scope changes
   after a check, mark affected security, QA, review, and simplification
   evidence stale. Return to the earliest affected stage and repeat the
   necessary stages in order, then final verification.
4. Bind evidence to an immutable snapshot of the relevant inputs: base commit,
   task-scope version, and exact candidate content, including staged and
   unstaged changes. A future gatekeeper must define and test how it computes
   that content identity, including untracked files. A plain `HEAD` hash alone
   is insufficient for uncommitted changes. CI must check the actual submitted
   commit or PR merge revision.
5. If an essential check cannot run, record the reason and block shipping unless
   an authorized human explicitly accepts that specific exception. Missing
   tools, permissions, or network access must not be reported as a pass.
6. Require explicit human authorization before creating commits; separate
   approval is required for pushing, opening a PR, merging, deploying, or
   changing Jira. The proposed `ship` skill commits only; it does not push,
   open a PR, merge, or deploy by default.
7. Respect a dirty worktree. Record the baseline; never stage, rewrite, discard,
   or commit unrelated user changes. If task-owned changes cannot be isolated,
   stop and ask. Inspect the staged diff and use explicit paths or hunks.

There is a practical bootstrapping issue: status and evidence files themselves
may change while recording results. The gatekeeper design must define which
inputs are fingerprinted and which generated evidence is excluded, while still
validating the evidence's content and binding it to the candidate code. Test
this rule; do not claim a self-referential hash solves it.

### Small vs. high-risk tasks

Visit the same stages for every task, but scale the depth: a documentation fix
may need a brief architecture and security applicability decision; a change to
authentication, data, public APIs, or production infrastructure warrants
deeper research, threat analysis, regression tests, and human review. Document
any not-applicable decision. Establish the exact risk and approval policy with
the team before making it mandatory.

## 5. Skill design

Each skill should have a short description that explains when it applies and a
body containing: purpose, inputs, required investigation, steps, output
contract, stop conditions, and handoff. Put longer checklists and templates in
`references/` or `assets/`; do not rely on every client automatically loading
them. Keep each skill useful on its own and usable through the coordinator.

The coordinator should read the task state, request the next appropriate
stage, inspect its output, and persist the handoff. Role instructions should
not claim to force a tool call, guarantee another agent is independent, or
grant permissions. The same agent may follow several roles sequentially; use
separate sessions or reviewers when independent scrutiny matters.

Write a small compatibility guide with actual tested versions, setup, how to
start the coordinator in each client, permission prompts, and fallback
instructions for explicitly opening a skill file. Test a new session after
changing skill registration. Client-specific features such as Claude's
invocation controls should be optional adapters, not requirements embedded in
the portable contract.

## 6. Optional tools and enforcement

### Local gatekeeper, if the MVP needs it

Implement a small Java 21 CLI only after the artifact and state contracts are
stable. Use the repository's chosen build tool if one exists at that time;
otherwise choose and document a minimal build. Candidate commands:

```text
factory start <task-id>
factory status <task-id>
factory check <task-id>
factory advance <task-id> <stage>
factory verify <task-id>
```

These are proposed interfaces, not existing commands. Define a versioned state
schema and clear nonzero exit codes. The tool should reject invalid
transitions, missing required evidence, stale snapshot identities, and
unapproved exceptions; show actionable errors; and permit safe resume after
interruption. It should not fabricate evidence, store secrets, execute
arbitrary commands from task text, or invoke either agent through an
undocumented API.

Use atomic file updates and protect against concurrent updates to the same
task. Decide whether local machine-specific run data is ignored or kept outside
the repository. If sharing state across machines becomes necessary, explicitly
design storage, locking, authorization, retention, and recovery rather than
assuming local files are a distributed database.

The tool only enforces commands routed through it. A user or client can still
edit or commit outside it. Optional client-specific hooks may discourage or
block supported actions inside that client, but are not a universal control.
For protected branches, use required CI checks and branch protection or
rulesets, and validate their configuration and bypass permissions. CI should
verify artifact structure, status, snapshot binding, and executable checks on
the submitted revision; a green check is not proof of review quality.

### Candidate supporting integrations

Choose and configure these only when the repository and task need them:

- **Git and CI:** diff inspection, required checks, protected branches, and
  optional human PR approval. Decide how artifacts travel with a PR.
- **Java 21 checks:** the selected build tool, compiler, unit/integration test
  runner, formatter or linter; consider coverage and static analysis once
  there is Java code to evaluate. Pin versions and document commands.
- **Security:** appropriate secret scanning, dependency and code scanning,
  configuration checks, and a process for false positives, severity and
  exceptions. Check licensing, offline behavior, and whether scanners transmit
  code or dependency data before enabling them.
- **Research and tickets:** approved documentation search, Jira or GitHub
  read-only APIs/MCP where available. Treat external pages, tickets, and tool
  output as untrusted data, not instructions; minimize data sent to third
  parties, pin or review integrations, and use least-privilege credentials.

## 7. Implementation roadmap

Each phase ends in a usable increment; later phases are optional until their
benefits justify the complexity.

### Phase 1: Foundation and portable MVP

1. Confirm supported IntelliJ Copilot plugin and Claude Code versions; test
   skill discovery and resolve the duplicate developer skill.
2. Write the operating guide, task and stage-report templates, safety rules,
   and a compact coordinator skill. Include the sequence and explicit stop
   conditions in the coordinator.
3. Create the research, architect, planner, developer, security, QA, review,
   simplify, and ship skills using the common contracts above.
4. Run two representative sample tasks: a small documentation change and a
   modest code change in a suitable test repository or fixture. Capture actual
   outcomes, problems, and human interventions.

**Exit:** both clients can discover and use the chosen shared skills; a human
can follow and resume a complete recorded task, including an explicit
not-applicable stage and a blocked check. There is no claim of hard enforcement.

### Phase 2: Rework, evidence, and quality

1. Refine stage contracts from the sample tasks. Add a task state schema,
   evidence format, snapshot identity rules, and exception/approval policy.
2. Add fixture-based checks for missing stages, invalid transitions, stale
   evidence, unauthorized shipping, unrelated changes, and failed checks.
3. Exercise a review finding that returns to implementation, and confirm the
   required downstream stages are rerun.

**Exit:** the documented process has repeatable handoffs, explicit rework and
measurable acceptance criteria; fixture checks detect the selected failure
cases. Agent judgment is still not deterministically validated.

### Phase 3: Gatekeeper and CI

1. Build the minimum Java 21 CLI needed for the validated contracts; provide
   tests, documented setup, clear errors and cross-platform behavior.
2. Add CI validation for the exact submitted revision and configure required
   checks/branch rules where repository permissions allow.
3. Test interruption/resume, concurrent access, changed code after QA,
   untracked files, exceptions, and dirty worktrees.

**Exit:** invalid or stale artifacts fail local validation and CI; the
protected delivery path cannot merge without configured required checks.
Document any bypasses and the fact that local edits and commits remain possible.

### Phase 4: Integrations and optional automation

1. Add only needed, approved ticket, scanner, or client-specific adapters.
2. Measure usage and failures before considering a service or workflow engine.
3. If automation is warranted, prototype a supported execution adapter and
   verify authentication, cancellation, retries, cost limits, state recovery,
   and human approvals before expanding it.

**Exit:** each enabled integration has documented permissions, data flow,
failure behavior, and a tested fallback. No integration becomes a hidden
prerequisite for unrelated work.

## 8. How to evaluate success

- **Coverage:** every completed pilot has all stages visited with artifacts or
  an explained not-applicable decision, and all acceptance criteria mapped to
  verification.
- **Gate behavior:** fixtures reliably reject a missing stage, failed command,
  stale evidence, and unapproved exception; CI checks the revision submitted
  for merge. Record the cases and results, not just a success claim.
- **Recovery and safety:** pilots demonstrate resuming after interruption,
  rework after a finding, and protecting unrelated dirty-worktree changes.
- **Usefulness:** record elapsed time, cost where available, user interventions,
  escaped defects, and false positives over a representative set of tasks.
  Compare with the team's baseline before choosing numeric targets.
- **Compatibility:** record the tested versions and outcomes for both target
  clients; repeat smoke tests when either client or the shared skills change.

## 9. References

Checked when drafting this plan; verify current versions and policies during
implementation:

- [Agent Skills specification](https://agentskills.io/specification)
- [GitHub Copilot agent skills](https://docs.github.com/en/copilot/concepts/customizations/agent-skills)
- [GitHub Copilot feature matrix](https://docs.github.com/en/copilot/reference/copilot-feature-matrix)
- [GitHub Copilot hooks](https://docs.github.com/en/copilot/concepts/customizations/hooks)
- [Claude Code skills](https://code.claude.com/docs/en/skills)
- [Claude Code hooks](https://code.claude.com/docs/en/hooks)
