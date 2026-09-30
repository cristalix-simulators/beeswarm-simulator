# `tools/migrate-configs`

The scripted migration from the monolith's Spring config tree to this platform's
`simulator.beeswarm.*` key layout, and the checklist that tracks everything it
deliberately left behind.

```sh
python3 tools/migrate-configs/migrate_configs.py           # write the generated artifacts
python3 tools/migrate-configs/migrate_configs.py --check   # verify; exit 1 on drift
python3 -m unittest discover -s tools/migrate-configs      # 57 tests, no dependencies
```

## Why a script and not 136 hand-edits

The monolith's key paths are not its file names. Its 136 config files root at
**fourteen different top-level keys** — `beeswarm`, `hive`, `item`, `mob`,
`sprout`, `structure`, `shop`, `field`, `badge`, `challenge`, `kit`, `game`,
`sprukkit`, `spring` — and several files that sit next to each other land on
completely unrelated keys. `beeswarm/item/inventory.yml` is at `item.base.other`.
`beeswarm/structure/structure.yml` is at `game.world.uniqueBoundingBoxes`. The 17
files under `ability/` hold **35** abilities, so even "one file, one entry" is wrong by
a factor of two. A migration done by reading files would have to re-derive that
mapping 136 times, and would get it wrong.

## What it owns

Exactly two artifacts. Nothing else in the repository is written by this tool.

| Artifact | What it holds |
|---|---|
| `plugin/src/main/resources/configs/stat-monolith.yml` | the 16 monolith `StatName`s `stat.yml` does not already declare |
| the `BEGIN/END GENERATED` region of `plugin/src/main/resources/configs/README.md` | the 136-row parity checklist, the Spring-profile and `${}` inventory, and the dynamic stat-name gaps |

`stat.yml` stays the authority on the names it already declares. The tool only ever
*adds*, and only names the monolith declared — which is what makes a second run a
no-op. `--check` exists so that can be asserted in CI rather than assumed.

## How the re-keying works

`classify()` maps each monolith file to a platform prefix and a status from an ordered
rule table. A file that matches no rule is a **hard error**, not a skip: a silently
skipped subsystem is the failure mode the table exists to prevent. `beeswarm/` has a
catch-all rule that derives the target from the file's key path, so a monolith file
added later is classified rather than rejected; anything outside `beeswarm/` needs a
rule of its own.

`PLATFORM_SUPERSEDED` is the drop-list, and it is short on purpose:
`simulator.database.mongo`, `simulator.permission`, `simulator.whitelist`,
`simulator.resourcePack` and `simulator.chat`. **`simulator.stat` and
`simulator.world` are not on it** — they are this project's own content, and dropping
them would leave the seed as the final state and lose every stat name the monolith
declared.

`deferred` means structure only: the key, the owning wave, and the reason. The values
wait for the wave that has a subsystem to read them, because a prefix with nothing
behind it would be config for fiction.

## No dependencies, on purpose

There is no `requirements.txt` because there is no PyYAML: the environment has no
package to add one to, and a committed migration tool should run in a bare CI
container. So the YAML reader is a strict subset parser that understands exactly what
the two trees use — block mappings and sequences, single-line flow collections,
plain/quoted scalars, folded block scalars, comments — and **raises on anything else**.
A duplicate key, a tab, an anchor, an alias, a tag or a multi-document stream all stop
the run rather than being interpreted. A parser that mis-reads a value produces a
plausible, wrong migration, which is worse than no migration.

## Two things it deliberately does not do

**It never prints a value.** It reads key paths, type discriminators and placeholder
*names*. The monolith's `beeswarm/discord.yml` holds a bot token and
`sprukkit/core/permission.yml` holds five player UUIDs; neither can reach a generated
file, because the tool only ever writes out what it invented.

**It does not overwrite a migrated value.** Where this project's tree deliberately
diverges from the monolith — `core.yml`'s `maxPlayers`, `field.yml`'s placeholder
geometry — the tool reports the divergence as a note and leaves the decision alone.
The one exception is `stat.yml`, which it will not touch at all.

## Extending it

- **A new monolith file under `beeswarm/`** needs nothing: the catch-all classifies it
  and it appears in the checklist as `deferred`.
- **A new root key** needs a `GAME_ROOTS` entry. A new *concept* under
  `beeswarm/` is just a nested key; a new one alongside it is a prefix decision and
  belongs in `RULES`.
- **A new migrated stat** needs a `STAT_DISPLAY` row (a `StatDefinition` requires a
  non-blank `displayName` and `description`, and the monolith's `stats.yml` had neither)
  and, if the mechanical type mapping is wrong for it, a `STAT_TYPE_OVERRIDES` row.
  `test_every_review_table_entry_is_used` fails if either table grows a stale row.
