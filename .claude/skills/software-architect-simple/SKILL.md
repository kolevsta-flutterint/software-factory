---
name: software-architect-simple
description: Explore a preliminary software architecture when requirements are incomplete and identify the information needed for advanced design.
---

# Software architect simple

Use this skill when the user has an idea but lacks the information needed for
`software-architect-advanced`.

1. Ask about the application's purpose, users and main functions. Reuse
   information already provided and ask focused questions one at a time.
2. Provide a brief, high-level component sketch and describe the main data
   flow and obvious risks, using existing systems and constraints where known.
   Label the sketch as preliminary and identify assumptions and unknowns. Do
   not invent requirements, targets or make binding technology decisions.
3. Give the user a prioritized list of information to gather for
   `software-architect-advanced`, tailored to what is missing:
   - Application type, scope, users, use cases and integrations.
   - Functional requirements, acceptance criteria and non-goals.
   - Expected and peak users and workload, throughput, latency, bursts,
     data volume and growth.
   - Availability or SLA, security, privacy, recovery and operational needs.
   - Budget, timeline, team expertise, existing stack, hosting, compliance
     and other constraints, plus stakeholders who can approve decisions.
4. Explain which missing answers could change the sketch, suggest who or what
   could provide them, and recommend returning to `software-architect-advanced`
   once material inputs are available. Mark irrelevant items as such rather
   than demanding invented numbers.

**Output:** a preliminary sketch, assumptions and risks, and a prioritized
information-gathering checklist. This is not a completed advanced design. In
a factory run, it can help resolve an architecture blocker but does not replace
the advanced architecture stage or its required approvals.
