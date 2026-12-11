# order-service

Java 21 / Spring Boot service built on the
[AI Engineering Guardrails](https://github.com/udayabaski/ai-engineering-guardrails) blueprint.
Every change, whether from a person or an AI assistant, goes through the same instructions,
specialist reviews, quality gates and CI checks.

## Build
Guardrail profile: **enterprise** ([docs/adoption.md](docs/adoption.md)). CI calls the guardrails' workflows from [udayabaski/ai-engineering-guardrails](https://github.com/udayabaski/ai-engineering-guardrails) at the commit pinned in `.github/workflows/ci.yml` (platform mode). Requires JDK 21. `./mvnw` downloads a pinned, checksum-verified Maven.
```sh
./mvnw spotless:apply      # format
./mvnw -B clean verify     # the quality gate: compile checks (Error Prone, NullAway), tests, ArchUnit, PMD, SpotBugs, coverage, SBOM
```

## Working with AI assistants
Start Claude Code, Codex or Copilot in this folder. They load `CLAUDE.md` / `AGENTS.md`, the
reviewer agents and the skills. For example: *"use implement-feature to add an endpoint that ..."*.

- Skills: implement-feature, quality-gate, security-audit, performance-audit, database-change, production-readiness
- Reviewers (read-only): security, performance, reliability, spring, architecture, test, operations, dependency
- Hooks: edits to quality-gate files ask for approval; edited Java files are formatted automatically

## Guardrails
- [docs/guardrails.md](docs/guardrails.md): full toolset and architecture
- [docs/policy.md](docs/policy.md): tool ownership, protected paths, merge policy, finding exceptions

The sample price endpoint (`api/PriceController`, `service/PriceService`) shows the expected
patterns. Replace it with your own code; keep at least one controller and service so the
architecture rules and the coverage gate have code to check.

<!-- count-0 verification: unowned path -->
