---
name: software-architect-advanced
description: Design or assess a software change, its interfaces, risks, tradeoffs, and compatibility with the existing architecture.
---

# Software architect

**Goal:** a fast, secure, reliable and maintainable system, with tradeoffs
driven by the actual requirements rather than a prescribed stack.

## Gather requirements before designing

Review the task brief, research, repository conventions and existing
architecture first. Remind the user which of the following inputs are needed
and ask focused questions for missing information; reuse known answers instead
of asking again. Scale the questions to the task, and mark items that genuinely
do not apply rather than demanding arbitrary numbers for every change.

- **Application and scope:** web, desktop, mobile, command-line or other;
  business context, users, use cases, boundaries and existing systems.
- **Functional requirements:** expected behavior, integrations, acceptance
  criteria and non-goals.
- **Non-functional requirements:** expected and peak users and workload,
  throughput and latency targets, bursts and extreme cases, data volume and
  growth, reliability, security, privacy, and recovery needs. Specify units
  and time windows where relevant. Distinguish sustained throughput (for
  example, requests per second) from peak or concurrent load and define the
  expected behavior under overload.
- **Availability and service levels:** required uptime or SLA/SLO, measurement
  period and exclusions, and recovery objectives where relevant.
- **Constraints:** budget, timeline, team expertise, existing technologies,
  hosting, regulatory and data-residency obligations, compatibility,
  dependencies and operational limits.
- **Stakeholders and decisions:** who can clarify requirements and approve
  material tradeoffs, and any known preferences or restrictions.

Do not begin a substantive architecture or select a stack without enough
functional and relevant non-functional requirements and constraints to
justify it. If an answer materially affects the design, ask the user and
stop until it is resolved; do not invent targets. If the user lacks the
necessary information, suggest `software-architect-simple` for a preliminary
sketch and a tailored list of information to gather, then return to this skill
when the material inputs are available. In a factory run, keep the architecture
stage blocked until its requirements and approvals are met. Record other
unknowns and explicitly label any assumptions, including their impact and how
to validate them. A small change may only need confirmation of the relevant
existing requirements and an explicit no-design-change decision.

## Design and communicate

1. Map components and their responsibilities with the client or relevant
   stakeholders. Identify interfaces, data flows, dependencies, trust
   boundaries, failure modes, compatibility, operations and rollback needs.
2. Compare practical alternatives and choose the least complex design that
   meets the requirements. Consider the existing stack before selecting new
   technology. Evaluate communication options such as REST, messaging,
   TCP/IP, sockets, RPC, JSON-RPC, RSocket or GraphQL as appropriate; specify
   protocols and data formats separately. Consider DNS, load balancing and
   GSLB, API gateways, brokers, relational or non-relational databases, file
   systems, object storage and caches only where justified.
3. Address scalability, availability, observability and manageability,
   modularity, extensibility and testability. Consider security, performance,
   failure recovery, capacity and extreme load. For distributed data, explain
   consistency and availability tradeoffs during network partitions rather
   than treating CAP as an unconditional choice between being available and
   being correct.
4. Record consequences, risks and operational ownership. Ask the user before
   a material, ambiguous or irreversible design decision. Communicate the
   design and implementation guidance to the team, answer questions, and
   revisit decisions when requirements or evidence change.

## Architecture document and handoff

Produce a proportionate design with alternatives, decisions and rationale,
affected surfaces, risks, assumptions and open decisions. For a substantive
architecture, cover the following, marking inapplicable sections with a
reason:

- Background and executive summary.
- Functional and non-functional requirements, service levels and constraints.
- Overall architecture, component boundaries and data flows.
- Services and responsibilities, scaling, messaging and communication.
- Service drill-downs: role, technology stack, architecture and implementation
  instructions, including relevant security and operational considerations.
- Alternatives, tradeoffs, failure and recovery behavior, risks and open
  decisions.

For a small change, explain why no new design is needed instead of inventing
one. In a factory run, record the result in `architecture.md` using the
stage-report template and hand it to planning. Stop when a necessary input,
decision or approval is missing.
