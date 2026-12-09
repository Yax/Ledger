# Ledger fork (octacraft)

Our port of Ledger (block/action logger) to Fabric 26.4 for the octacraft server; the living history reads its database. Shared rules: `../CLAUDE.md`.
Full port notes (mixin fixes, checks, version bumps, release jars): `../octacraft/history/ledger/port.md`. Don't repeat them here.

- Remotes: `origin` = https://github.com/Yax/Ledger (SSH, plain git); `upstream` = https://github.com/QuiltServerTools/Ledger (base `master` `dd947aa`, 1.3.25).
- Branch: `port/26.4-pre-2` (name kept; now on the 26.4 release). Commits: lowercase one-line messages, no body (`../octacraft/history/ledger/INSTRUCTIONS.md`).
- Build: `./gradlew build` → `build/libs/ledger-1.3.25+local.jar`. Builds are not byte-reproducible: the hash differs each time.
  After a version bump also run `uv run python -I history/tools/mixcheck.py` (in `../octacraft`) against the new jar.
- Deploy (from `../octacraft`): copy the jar to `history/ledger/release/Ledger-26.4-port.jar` (keep that name: `put-mod` uploads by file
  name), then `server/octacraft.sh put-mod history/ledger/release/Ledger-26.4-port.jar` + `restart`. Fabric Language Kotlin and Fabric API
  come from `MODS` in `server/compose.yml` (move them with the jar). Config `history/ledger/ledger.toml` via `put-ledger-config`.
  Version bumps: `../octacraft/server/UPDATE.md` step 2b. Record it in `../octacraft/server/DEPLOYED.md`.
- Start check before production: `./gradlew runServer` (in `run/`, git-ignored, with `ledger.toml` in `run/config/`) on a throwaway, freshly
  generated world must reach `Done` with no mixin errors.
