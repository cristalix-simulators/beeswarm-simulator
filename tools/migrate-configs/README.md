# `tools/migrate-configs`

The scripted migration from the monolith's Spring config tree to this platform's
`simulator.beeswarm.*` key layout, and the checklist that tracks everything it
deliberately left behind.

## Running it

**From anywhere.** The tool resolves the repository from its own location, not from
`$PWD`, so these are equivalent and none of them is the "right" one:

```sh
python3 tools/migrate-configs/migrate_configs.py           # write the generated artifacts
python3 tools/migrate-configs/migrate_configs.py --check   # verify; exit 1 on drift
python3 tools/migrate-configs/test_migrate_configs.py      # the suite
```

`cd tools/migrate-configs && python3 test_migrate_configs.py` and running either script
from `/tmp` all work. That is deliberate and it is tested — see
`LocationIndependenceTest`. It was not always true: `git ls-tree <commit> <pathspec>`
resolves the pathspec **relative to the current directory**, so before the `cwd` pin the
tool returned all 136 files from the repo root and **zero** from its own directory, and 33
of the suite's tests errored with `No .yml files under ... at e08774ee` — a message that
points at the commit rather than at the working directory. Both `git` calls are pinned now,
and the error names the directory it resolved from.

`--monolith-dir <path>` reads an extracted monolith tree instead of going through git, for
when the commit is not in this clone.

**The test count below is approximate.** It is written by hand because a README cannot
count its own suite, and a hand-written count is exactly the class of thing that goes
stale — the round-1 review found three of them. Trust `python3 … test_migrate_configs.py`
for the real number.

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

`PLATFORM_SUPERSEDED` is the set of prefixes the platform owns outright, and it is
short on purpose: `simulator.database.mongo`, `simulator.permission`,
`simulator.whitelist`, `simulator.resourcePack` and `simulator.chat`. **`simulator.stat`
and `simulator.world` are not on it** — they are this project's own content, and
dropping them would leave the seed as the final state and lose every stat name the
monolith declared.

**It is not the drop-list, and the difference is load-bearing.** The guard scans on
`status == "dropped"`, not on membership of this tuple. Keying off the tuple meant that
re-targeting a rule — pointing `resource-pack` somewhere else, say — silently switched
its guard off, which is exactly the shape of edit a reviewer would make and not re-test
the guard for. `status` is the decision, so status is what is enforced; the tuple is
then only a documentation aid. `test_the_guard_follows_the_status_not_the_target` pins
it.

**Task 43 moved two rules off `dropped` and onto `migrated`, so this tuple and the
drop-list no longer agree.** `sprukkit/core/permission.yml` and `sprukkit/wada/chat.yml`
were restored verbatim by owner order, and a restored value under a still-`dropped` rule
is a `--check` failure — 26 of them, exit 1, which is what the run before the status
change produced. Both prefixes are still listed here because the platform still owns
them; both files are `migrated` because the owner asked for the values back. **The
consequence is that five real player identities and one per-realm id are in the shipped
tree outside the guard's scope.** They are inert — see the two rules in
`migrate_configs.py` for why — and
`test_the_restored_uuids_are_out_of_the_guard_because_their_rule_is_migrated` pins the
scope boundary in both directions so it stays a decision rather than a drift.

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

## Three things it deliberately does not do

**It prints no value from a dropped or superseded prefix.** It reads key paths, type
discriminators and placeholder *names*. The monolith's `beeswarm/discord.yml` holds a bot
token and `sprukkit/core/permission.yml` holds five player UUIDs — the latter as *mapping
keys* under `groupMembers`, which is why `identifying_values` collects a UUID found in a
key as well as one found in a value, and lifts a UUID out of a longer string rather than
only matching it whole. `check_superseded` asserts this over the whole tree the run
produces: the merged `configs/*.yml`, the artifacts about to be written, the 250-line
`configs/README.md`, and this tool's own source.

Values from `reconciled` and `partial` prefixes *are* quoted, because a divergence is the
finding. There are exactly two such sites — `check_realm` (`readableName`, `maxPlayers`,
`groupName`, `extraSlots`) and `check_world` (the map ids) — and neither prefix holds a
secret.

> **This constrains how the tool may be commented.** `migrate_configs.py` and **this
> file** are both part of the scanned tree, so a comment or a doc example in either that
> quotes a value from a dropped or superseded prefix — a UUID, a pinned URL, a group name —
> will fail `--check`, and would have committed that value to the repository on the way.
> Describe such values by *shape* ("the five player UUIDs under `groupMembers`", "a pinned
> resource-pack URL"), which is what this file does. Neither embeds one today, and that is a
> property worth keeping rather than an accident. The **test suite is deliberately excluded**
> from the scan: it has to hold the real UUIDs and a real leaked URL as fixtures, so
> including it would make the guard permanently red.

**It never guesses.** A monolith type it has no mapping for raises rather than defaulting;
a file no rule matches raises; a YAML construct the reader does not implement raises; a
monolith root with no `GAME_ROOTS` entry raises. The module docstring's promise is
load-bearing, and `test_an_unmapped_type_is_an_error_not_a_guess` is what keeps it honest —
note it covers `"compound"` as well as the one type that happens to be in the table, because
covering only that one is what let the `.get(..., "flat")` default hide.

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
