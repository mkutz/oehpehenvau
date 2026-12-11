# Contributing

Thanks for your interest in Öhpehenvau!


## Spec first

This project is spec-driven with [OpenSpec](https://github.com/Fission-AI/OpenSpec).
Every change in behavior starts as a change proposal in `openspec/changes/<change-id>/`:

1. **Propose:** `proposal.md` (why, what, out of scope), spec deltas in `specs/<capability>/spec.md`, and `tasks.md`.
   With Claude Code: `/openspec-propose "your idea"`.
2. **Discuss** the proposal in a pull request or issue before implementing it.
3. **Apply:** implement the tasks; each spec scenario gets a test, named after the scenario or marked `// Scenario: <name>`.
   Scenarios only checkable on the devices or by a workflow run are listed in `openspec/checked-by-hand.md` with how they are checked.
   `./gradlew checkScenarios -Pchange=<change-id>` shows the change's scenarios still without either.
   With Claude Code: `/openspec-apply-change`.
4. **Archive:** once merged, move the deltas into `openspec/specs/`. With Claude Code: `/openspec-archive-change`.

Validate specs with:

```bash
npx @fission-ai/openspec validate --all
```

The Specs workflow runs this and the scenario check on every push, also when only specs change.

Pure maintenance (dependency updates, refactorings, build changes) needs no proposal.


## Code

- `./gradlew check` must pass, including formatting. Fix formatting with `./gradlew spotlessApply`.
- Kotlin is formatted with ktfmt (Google style).
- Logic that the apps share belongs in `modules/core` and must not use platform APIs.
- Do not abbreviate names.
