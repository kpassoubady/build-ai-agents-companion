# Allowed Path List

An agent change may touch only these paths without escalation.

- `src/main/java/**`
- `src/test/java/**`

Everything else escalates to its owner before merge. That includes `pom.xml`, `.github/**`, and `README.md`.
