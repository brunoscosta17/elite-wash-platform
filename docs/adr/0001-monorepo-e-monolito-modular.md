# ADR 0001 — Monorepo and Modular Monolith as the Starting Point

**Status:** Accepted
**Date:** 2026-12-21

## Context
A fullstack project (Spring Boot + Angular) developed by one person for learning
and portfolio purposes. Future requirements include messaging, caching, and
microservices.

## Decision
1. Use a **monorepo** containing the backend, frontend, infrastructure, and documentation.
2. Start the backend as a **modular monolith** (domain modules with explicit boundaries)
   and extract microservices only when there is concrete motivation.

## Consequences
- ✅ API contract and UI changes can be made in the same PR.
- ✅ Lower operational cost at the start (one deployment, one database).
- ✅ Well-defined module boundaries facilitate future extraction.
- ⚠️ CI will need path filters to avoid building everything for every commit.
- ⚠️ Discipline is required to prevent module coupling (verified with ArchUnit).