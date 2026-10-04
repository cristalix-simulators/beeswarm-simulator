#!/usr/bin/env python3
"""Migrate the monolith's config tree onto the simulator-core key layout.

The monolith kept its configuration as a Spring Boot property tree, and its key
paths have nothing to do with its file names: 136 files under
``beeswarm-plugin/src/main/resources/configs/`` root at fourteen different
top-level keys (``beeswarm``, ``hive``, ``item``, ``mob``, ``sprout``,
``structure``, ``shop``, ``field``, ``badge``, ``challenge``, ``kit``, ``game``,
``sprukkit``, ``spring``).  This platform keeps the same idea -- keys are paths
inside one merged tree, not file names -- but roots everything at ``simulator.``
and owns the prefixes itself.

So the migration is three separable things, and this tool does all three:

1. **Classify every monolith file.**  ``classify()`` maps each file to the
   platform prefix it belongs to and a status, from an ordered rule table.  A file
   that matches no rule is a hard error, so a monolith file added later cannot be
   skipped silently.
2. **Migrate the values Wave 1 consumes.**  The monolith's ``StatName``s -- all 48 of them,
   counted by :func:`monolith_stats` rather than written down here, because a hard-coded
   count in a docstring is a claim that rots -- are folded into the ``simulator.stat``
   catalogue (which this project owns: it is not platform-owned content and must not be
   dropped).
3. **Record everything else as a checklist.**  Every deferred monolith file lands
   in a generated table in ``configs/README.md`` with its source path, its
   monolith key, its target key, its owning wave and its reason.  That table is
   the Wave 4 parity review's to-do list.

Two generated files are owned by this tool, and nothing else:

* ``plugin/src/main/resources/configs/stat-monolith.yml`` -- the monolith stat
  names that ``stat.yml`` does not already declare.  It appends to the same
  ``simulator.stat.stats`` array, because the platform concatenates arrays across
  files (``JsonMerger.deepMerge`` case 2) and merges them in sorted source order
  (``ConfigurationService.sortedResources``).  The hand-written ``stat.yml`` stays
  the authority on the names it already declares; the tool only adds what is
  missing, which is what makes re-running it a no-op.
* the ``BEGIN/END GENERATED`` region of ``configs/README.md``.

Usage::

    python3 tools/migrate-configs/migrate_configs.py            # write
    python3 tools/migrate-configs/migrate_configs.py --check    # verify, exit 1 on drift

``--check`` also runs the parity assertions in ``assertions.py`` of this package:
the shipped ``field.yml`` entries must still equal the monolith's, every stat
name ``BeeStatNames.allRequired()`` composes must still be declared, and the
platform-superseded prefixes must still hold no monolith content.  Those turn the
tool into a regression net for the slice it migrated.

No third-party dependencies, on purpose: this has to run in a bare CI container
with a stock Python 3, so the YAML reading below is a strict subset parser rather
than PyYAML.  It raises on anything it does not understand instead of guessing.
"""

from __future__ import annotations

import argparse
import re
import subprocess
import sys
import tempfile
from dataclasses import dataclass, field
from pathlib import Path
from typing import Any, Callable, Iterable, Sequence

# --------------------------------------------------------------------------------------
# Layout constants
# --------------------------------------------------------------------------------------

#: The commit the monolith's config tree is read from. Pinned, not "main": the
#: monolith is gone, so an unpinned ref would be unreproducible.
MONOLITH_REF = "e08774ee"

#: Where the monolith's config tree lived inside that commit.
MONOLITH_PREFIX = "beeswarm-plugin/src/main/resources/configs"

#: This project's config root, relative to the repository root.
CONFIGS_DIR = Path("plugin/src/main/resources/configs")

#: The prefix every Beeswarm-owned key lives under. The monolith's `beeswarm:`
#: root is replaced by this, and the monolith's other game roots are folded into
#: it too -- see ``RULE_GAME`` for the per-root remapping.
GAME_PREFIX = "simulator.beeswarm"

#: The platform's pollen colours, mirroring ``PollenColor``. The monolith composed
#: stat names from these at runtime, so its YAML holds only the literals it
#: happened to reach; the composed set is what has to be declared.
POLLEN_COLORS = ("WHITE", "RED", "BLUE", "BOMB", "BEE", "TOOL", "FLAME", "BUBBLE")

#: ``BeeStatNames``' constants, which are also the monolith's ``StatName``s. Kept
#: as data so this tool and the Java side can be diffed by eye.
BEE_STAT_CONSTANTS = (
    "POLLEN",
    "BEE_POLLEN",
    "HONEY_PER_POLLEN",
    "CONVERT_RATE",
    "INSTANT_CONVERSION",
    "GOO",
    "GOO_CONVERSION",
    "CRITICAL_CHANCE",
    "CRITICAL_POWER",
    "SUPER_CRITICAL_CHANCE",
    "SUPER_CRITICAL_POWER",
    "CAPACITY",
    "CAPACITY_MULTIPLIER",
    "MOVE_SPEED",
    "BEE_ATTACK",
    "BEES_AMOUNT",
    # Task 17: a tool's three stats. Declared in simulator.stat before this slice (POLLEN_COLLECT
    # in the hand-written stat.yml, the other two in the generated stat-monolith.yml) but not
    # *required*, so nothing would have noticed their removal.
    "TOOL_SPEED",
    "PATCHES_COLLECT",
    "POLLEN_COLLECT",
    # Task 18: the three an armour piece grants that no tool does. All 48 of the monolith's
    # StatNames were already folded into simulator.stat, so these were declared - just not
    # *required*, which is the state that lets a hand-edited stat.yml lose a name silently.
    "DEFENSE",
    "BEE_ABILITY_RATE",
    "LOOT_LUCK",
    # Task 19: the one name an amulet grants that no tool and no armour piece does and that nothing
    # composed either. BOND_TREATS was declared in simulator.stat before this task (stat-monolith.yml,
    # the generated file) but not *required*, which is the state that lets a hand-edited stat.yml
    # lose a name silently. The other eighteen names the seventeen amulets grant were already covered
    # by the constants above or by POLLEN_COLORS - including the shell amulet's TOOL_POLLEN, which is
    # pollen(PollenColor.TOOL) and so was required already; adding it here would be a second source
    # for a name allRequired() composes, which is exactly how BEE_POLLEN ended up in both lists.
    "BOND_TREATS",
    # Task 32, the mob slice: the one name EnemyMobService reads. Declared in simulator.stat before
    # this slice (stat-monolith.yml, the generated file, and `flat` because of the STAT_TYPE_OVERRIDES
    # row above) but not *required* - so a regeneration that dropped it would have left a green build
    # and a server throwing from getStatValue inside the tick loop. Read BARE: EnemyMobService
    # computes (long)(cooldownMillis * (1 - value)), so a value is a fraction removed, and the
    # platform's "apply 1 + value yourself" rule does not govern a flat stat. The three
    # per-colour attack stats (BEE_COLORLESS_ATTACK, BEE_RED_ATTACK, BEE_BLUE_ATTACK) are NOT here:
    # only the unported ServerBeeAttackHandler's countDamage read them, and see that class's
    # non-registration reasoning - a bee has nothing to attack on this platform yet.
    "MOB_RESPAWN_TIME",
    # Task 36, the sprinkler slice: the three stats SprinklerService.tick reads. Declared in the
    # generated stat-monolith.yml since Task 6, all three `countable` in the monolith and therefore
    # `flat` here by the mechanical mapping - so unlike every other family in this port NONE of them
    # needed a STAT_TYPE_OVERRIDES row, and `configs/sprinkler.yml` says what that looks like. They
    # were not *required*, which is the state that lets the generated file lose a name silently, and
    # the reader is the one place in this repository where losing a name is worst: getStatValue
    # throws from inside the once-per-second sweep, where SafeScheduler catches it and every placed
    # sprinkler in the game stops watering with nothing logged. Read all three BARE and as amounts:
    # RADIUS is cast to an int and RATE is the divisor of `tick % rate`.
    "SPRINKLER_COUNT",
    "SPRINKLER_RADIUS",
    "SPRINKLER_RATE",
)

GENERATED_BEGIN = "<!-- BEGIN GENERATED by tools/migrate-configs/migrate_configs.py -->"
GENERATED_END = "<!-- END GENERATED -->"

#: ``JsonMerger.ENV_PATTERN``. ``${NAME:fallback}`` and ``${a.b.c}`` both resolve;
#: a bare ``${NAME}`` throws when unset, which is why every migrated placeholder
#: has to carry a fallback or a path into the merged tree.
PLACEHOLDER_PATTERN = re.compile(r"\$\{([^}:]+)(?::([^}]*))?\}")


class MigrationError(Exception):
    """Anything that makes the migration untrustworthy. Never caught, always fatal."""


#: One line, for --help. Kept out of the docstring because __doc__ is Optional[str].
SUMMARY = "Migrate the monolith's config tree onto the simulator-core key layout."


#: Resolved by ``repo_root()`` on first use. ``None`` means "not looked up yet", which is
#: why it cannot share a default with the path the walk starts from.
_REPO_ROOT: Path | None = None


#: ``leak_scanned_tree`` includes these alongside the config tree, so a comment or a doc
#: example here that quotes a value from a dropped or superseded prefix fails ``--check``.
#: The test suite is deliberately not here: it has to hold the real UUIDs and a real leaked
#: URL as fixtures, and including it would make the guard permanently red.
TOOL_PROSE = (Path(__file__).resolve(), Path(__file__).resolve().with_name("README.md"))


def repo_root() -> Path:
    """This repository, found from where the tool itself lives rather than from ``$PWD``.

    ``settings.gradle.kts`` rather than ``.git`` because a worktree or a submodule has a
    ``.git`` *file*, not a directory, and because the layout anchor is what the tool already
    depends on. The result is cached: it cannot change while the process runs.
    """
    global _REPO_ROOT
    if _REPO_ROOT is None:
        here = Path(__file__).resolve()
        for candidate in here.parents:
            if (candidate / "settings.gradle.kts").is_file():
                _REPO_ROOT = candidate
                break
        else:
            raise MigrationError(
                "Cannot locate the repository root (no settings.gradle.kts above "
                f"{here}). The tool must live inside the project it migrates."
            )
    return _REPO_ROOT


# --------------------------------------------------------------------------------------
# YAML subset reader
# --------------------------------------------------------------------------------------
#
# The subset the two config trees actually use: block mappings, block sequences,
# single-line flow sequences and mappings, plain/quoted scalars, folded (`>`) and
# literal (`|`) block scalars, and comments. No anchors, aliases, tags, explicit
# keys (`? `), multiple documents, or tab indentation. Anything outside that raises
# -- a parser that silently mis-reads a monolith value would produce a plausible
# and wrong migration, which is worse than no migration.

_KEY_PATTERN = re.compile(r"""^(?:"(?P<dq>[^"]*)"|'(?P<sq>[^']*)'|(?P<plain>[^:#]+?))\s*:(?:\s+(?P<rest>.*))?$""")
_BLOCK_SCALAR_PATTERN = re.compile(r"""^(?:"[^"]*"|'[^']*'|[^:#]+?)\s*:\s*[>|][-+]?\s*(?:#.*)?$""")


@dataclass(frozen=True)
class _Line:
    """One structural line: its indentation, its content, and where it came from."""

    indent: int
    text: str
    number: int


def _strip_comment(raw: str) -> str:
    """Drop a trailing ``#`` comment, respecting quotes. A ``#`` glued to a word is
    part of the value, which is how the monolith's URL fragments survive."""
    quote: str | None = None
    for index, char in enumerate(raw):
        if quote is not None:
            if char == quote:
                quote = None
        elif char in "\"'":
            quote = char
        elif char == "#" and (index == 0 or raw[index - 1].isspace()):
            return raw[:index].rstrip()
    return raw.rstrip()


def _unquote(text: str) -> str:
    if len(text) >= 2 and text[0] == text[-1] and text[0] in "\"'":
        body = text[1:-1]
        return body.replace("''", "'") if text[0] == "'" else body
    return text


def _reject_indicators(token: str, source: str, number: int) -> None:
    """Refuse a node that opens with a YAML indicator this reader does not implement.

    Anchors, aliases and tags are not in either tree today. If one ever is, the reader must
    stop: treating ``*ref`` as the string ``*ref`` would carry a reference into a generated
    file as though it were content, which is worse than not migrating at all.
    """
    if token[:1] in ("&", "*", "!"):
        raise MigrationError(
            f"{source}:{number}: {token[:12]!r} is an anchor, an alias or a tag, none of which "
            f"this reader implements. Add support deliberately, or drop the construct."
        )


def _scalar(text: str, source: str, number: int) -> Any:
    """Interpret a scalar. Plain scalars are typed the way YAML 1.1/1.2 agree on
    booleans and nulls; everything else stays a string, because a config value
    like ``0.01`` must not become a string on the way to a ``double`` field."""
    text = text.strip()
    if text == "":
        return None
    _reject_indicators(text, source, number)
    if text[0] in "\"'":
        if len(text) < 2 or text[-1] != text[0]:
            raise MigrationError(f"{source}:{number}: unterminated quoted scalar {text!r}")
        return _unquote(text)
    if text.startswith("["):
        return _flow_sequence(text, source, number)
    if text.startswith("{"):
        return _flow_mapping(text, source, number)
    lowered = text.lower()
    if lowered in ("null", "~"):
        return None
    if lowered in ("true", "false"):
        return lowered == "true"
    if re.fullmatch(r"[+-]?\d+", text):
        return int(text)
    if re.fullmatch(r"[+-]?(\d+\.\d*|\.\d+|\d+)([eE][+-]?\d+)?", text):
        return float(text)
    return text


def _split_flow(body: str, source: str, number: int) -> list[str]:
    """Split a flow collection's body on top-level commas."""
    parts: list[str] = []
    depth = 0
    quote: str | None = None
    current: list[str] = []
    for char in body:
        if quote is not None:
            current.append(char)
            if char == quote:
                quote = None
            continue
        if char in "\"'":
            quote = char
            current.append(char)
        elif char in "[{":
            depth += 1
            current.append(char)
        elif char in "]}":
            depth -= 1
            if depth < 0:
                raise MigrationError(f"{source}:{number}: unbalanced flow collection")
            current.append(char)
        elif char == "," and depth == 0:
            parts.append("".join(current))
            current = []
        else:
            current.append(char)
    if quote is not None or depth != 0:
        raise MigrationError(f"{source}:{number}: unbalanced flow collection {body!r}")
    tail = "".join(current)
    if tail.strip() or parts:
        parts.append(tail)
    return parts


def _flow_sequence(text: str, source: str, number: int) -> list[Any]:
    if not text.endswith("]"):
        raise MigrationError(f"{source}:{number}: multi-line flow sequences are not supported: {text!r}")
    body = text[1:-1].strip()
    if not body:
        return []
    return [_scalar(part, source, number) for part in _split_flow(body, source, number)]


def _flow_mapping(text: str, source: str, number: int) -> dict[str, Any]:
    if not text.endswith("}"):
        raise MigrationError(f"{source}:{number}: multi-line flow mappings are not supported: {text!r}")
    body = text[1:-1].strip()
    result: dict[str, Any] = {}
    if not body:
        return result
    for part in _split_flow(body, source, number):
        match = _KEY_PATTERN.match(part.strip())
        if not match:
            raise MigrationError(f"{source}:{number}: flow mapping entry is not 'key: value': {part!r}")
        result[_match_key(match)] = _scalar(match.group("rest") or "", source, number)
    return result


def _match_key(match: re.Match[str]) -> str:
    for group in ("dq", "sq", "plain"):
        value = match.group(group)
        if value is not None:
            return value
    raise MigrationError("unreachable: a key pattern match with no group")


def _fold_block_scalars(lines: Sequence[str], source: str) -> list[str]:
    """Collapse ``key: >`` / ``key: |`` regions into one single-quoted line.

    The region is consumed before structural parsing, so a ``#`` or a ``: ``
    inside the scalar text cannot be mistaken for structure. The content is
    re-emitted as a single-quoted scalar, which loses YAML's folding rules but
    keeps the text -- good enough for inventory, and this tool never writes a
    parsed monolith document back out.
    """
    result: list[str] = []
    index = 0
    while index < len(lines):
        raw = lines[index]
        if "\t" in raw[: len(raw) - len(raw.lstrip())]:
            raise MigrationError(f"{source}:{index + 1}: tab indentation is not supported")
        stripped = _strip_comment(raw)
        match = _BLOCK_SCALAR_PATTERN.match(stripped) if stripped.strip() else None
        if match is None:
            result.append(raw)
            index += 1
            continue
        indent = len(stripped) - len(stripped.lstrip())
        body: list[str] = []
        index += 1
        while index < len(lines):
            candidate = lines[index]
            if not candidate.strip():
                body.append("")
                index += 1
                continue
            candidate_indent = len(candidate) - len(candidate.lstrip())
            if candidate_indent <= indent:
                break
            body.append(candidate[candidate_indent:])
            index += 1
        while body and not body[-1].strip():
            body.pop()
        folded = " ".join(line.strip() for line in body)
        # The pattern's key group swallows the indentation, so strip it back off.
        key = match.group(0).split(":", 1)[0].strip()
        result.append(f"{' ' * indent}{key}: '{folded.replace(chr(39), chr(39) * 2)}'")
    return result


def _tokenize(text: str, source: str) -> list[_Line]:
    tokens: list[_Line] = []
    for number, raw in enumerate(_fold_block_scalars(text.splitlines(), source), start=1):
        stripped = _strip_comment(raw)
        if not stripped.strip():
            continue
        if stripped.lstrip().startswith("---") or stripped.strip() == "...":
            raise MigrationError(f"{source}:{number}: multi-document YAML is not supported")
        indent = len(stripped) - len(stripped.lstrip())
        if "\t" in stripped[:indent]:
            raise MigrationError(f"{source}:{number}: tab indentation is not supported")
        tokens.append(_Line(indent, stripped.strip(), number))
    return tokens


def _parse_block(lines: list[_Line], index: int, source: str) -> tuple[Any, int]:
    line = lines[index]
    if line.text == "-" or line.text.startswith("- "):
        return _parse_sequence(lines, index, line.indent, source)
    if _KEY_PATTERN.match(line.text):
        return _parse_mapping(lines, index, line.indent, source)
    if len(lines) > index + 1 and lines[index + 1].indent > line.indent:
        raise MigrationError(f"{source}:{line.number}: unexpected block after a bare scalar")
    return _scalar(line.text, source, line.number), index + 1


def _parse_mapping(lines: list[_Line], index: int, indent: int, source: str) -> tuple[dict[str, Any], int]:
    result: dict[str, Any] = {}
    while index < len(lines) and lines[index].indent == indent:
        line = lines[index]
        if line.text == "-" or line.text.startswith("- "):
            raise MigrationError(f"{source}:{line.number}: sequence item inside a mapping at the same indent")
        match = _KEY_PATTERN.match(line.text)
        if match is None:
            raise MigrationError(f"{source}:{line.number}: not a 'key: value' line: {line.text!r}")
        key = _match_key(match)
        _reject_indicators(key, source, line.number)
        if key in result:
            raise MigrationError(f"{source}:{line.number}: duplicate key {key!r}")
        rest = match.group("rest")
        if rest is None or not rest.strip():
            index += 1
            if index < len(lines):
                following = lines[index]
                if following.indent > indent or (following.indent == indent and following.text.startswith("- ")):
                    value, index = _parse_block(lines, index, source)
                else:
                    value = None
            else:
                value = None
        else:
            value = _scalar(rest, source, line.number)
            index += 1
        result[key] = value
    return result, index


def _parse_sequence(lines: list[_Line], index: int, indent: int, source: str) -> tuple[list[Any], int]:
    items: list[Any] = []
    while index < len(lines) and lines[index].indent == indent:
        line = lines[index]
        if not (line.text == "-" or line.text.startswith("- ")):
            break
        content = line.text[1:]
        if not content.strip():
            index += 1
            if index < len(lines) and lines[index].indent > indent:
                value, index = _parse_block(lines, index, source)
            else:
                value = None
            items.append(value)
            continue
        # `- key: value` is a mapping whose indent is the column `key` starts at.
        # Re-indent the line to that column and parse it as an ordinary block, which
        # is what makes multi-key sequence items fall out for free.
        column = indent + 1 + (len(content) - len(content.lstrip()))
        rewritten = list(lines)
        rewritten[index] = _Line(column, content.strip(), line.number)
        value, index = _parse_block(rewritten, index, source)
        items.append(value)
    return items, index


def parse_yaml(text: str, source: str) -> Any:
    """Parse the supported YAML subset. Raises ``MigrationError`` on anything else."""
    lines = _tokenize(text, source)
    if not lines:
        return None
    value, index = _parse_block(lines, 0, source)
    if index != len(lines):
        raise MigrationError(f"{source}:{lines[index].number}: trailing content {lines[index].text!r}")
    return value


# --------------------------------------------------------------------------------------
# YAML writer
# --------------------------------------------------------------------------------------
#
# Only ever used for files this tool generates, so it handles exactly the shapes it
# emits: nested maps, lists, and str/int/float/bool/None scalars.

_PLAIN_SAFE = re.compile(r"^[A-Za-z0-9_][A-Za-z0-9_ ./+()#-]*$")


def _needs_quotes(text: str) -> bool:
    if text == "":
        return True
    if text.lower() in ("null", "~", "true", "false"):
        return True
    if re.fullmatch(r"[+-]?(\d+\.?\d*|\.\d+)([eE][+-]?\d+)?", text):
        return True
    if text[0] in "\"'[{&*!|>%@`#-" or text[-1].isspace() or text != text.strip():
        return True
    if ": " in text or text.endswith(":") or " #" in text:
        return True
    return not _PLAIN_SAFE.match(text)


def _emit_scalar(value: Any) -> str:
    if value is None:
        return "null"
    if value is True:
        return "true"
    if value is False:
        return "false"
    if isinstance(value, (int, float)):
        return repr(value)
    text = str(value)
    return "'" + text.replace("'", "''") + "'" if _needs_quotes(text) else text


def _emit(value: Any, indent: int, out: list[str]) -> None:
    pad = " " * indent
    if isinstance(value, dict):
        for key, child in value.items():
            rendered_key = _emit_scalar(str(key))
            if isinstance(child, (dict, list)) and child:
                out.append(f"{pad}{rendered_key}:")
                _emit(child, indent + 2, out)
            elif isinstance(child, (dict, list)):
                out.append(f"{pad}{rendered_key}: {'{}' if isinstance(child, dict) else '[]'}")
            else:
                out.append(f"{pad}{rendered_key}: {_emit_scalar(child)}")
    elif isinstance(value, list):
        for item in value:
            if isinstance(item, dict) and item:
                nested: list[str] = []
                _emit(item, indent + 2, nested)
                first = nested[0][indent + 2 :]
                out.append(f"{pad}- {first}")
                out.extend(nested[1:])
            elif isinstance(item, (dict, list)):
                out.append(f"{pad}- {'{}' if isinstance(item, dict) else '[]'}")
            else:
                out.append(f"{pad}- {_emit_scalar(item)}")
    else:
        out.append(f"{pad}{_emit_scalar(value)}")


def dump_yaml(document: Any, header: Sequence[str] = ()) -> str:
    """Render ``document`` as block YAML, prefixed by ``header`` comment lines."""
    out: list[str] = [f"# {line}".rstrip() for line in header]
    if out:
        out.append("")
    _emit(document, 0, out)
    return "\n".join(out).rstrip("\n") + "\n"


# --------------------------------------------------------------------------------------
# Monolith access
# --------------------------------------------------------------------------------------


def load_monolith(ref: str, prefix: str, workdir: Path, cwd: Path | None = None) -> dict[str, str]:
    """Every ``.yml`` under ``prefix`` at ``ref``, keyed by path relative to ``prefix``.

    Read with ``git archive`` rather than by checking the commit out, so the tool
    needs no worktree and cannot disturb one.

    **Both** git invocations run with ``cwd`` pinned to the repository root, and that is not
    belt-and-braces. ``git ls-tree <commit> <pathspec>`` resolves the pathspec **relative to
    the current directory**, so the same call returns 136 paths from the repo root and
    **zero** from ``tools/migrate-configs/`` -- and the failure arrives as "No .yml files
    under ... at e08774ee", which reads like a missing monolith rather than a wrong working
    directory. The resolved file list is repo-root-relative too, so ``archive`` needs the
    same treatment; without it the tar member names would not match ``prefix`` and the
    ``split`` below would return the full path instead of the relative one.

    Defaulting to ``repo_root()`` rather than ``Path.cwd()`` is the whole point: the tool
    resolves its own location, so it does not care where it was invoked from.
    """
    git_cwd = cwd if cwd is not None else repo_root()
    listing = subprocess.run(
        ["git", "ls-tree", "-r", "--name-only", ref, prefix],
        check=True,
        capture_output=True,
        text=True,
        cwd=git_cwd,
    ).stdout.split()
    files = [path for path in listing if path.endswith(".yml")]
    if not files:
        raise MigrationError(
            f"No .yml files under {prefix} at {ref}, resolved from {git_cwd}. If that commit "
            f"really does hold the monolith's config tree, then {git_cwd} is not its repository."
        )
    archive = subprocess.run(
        ["git", "archive", "--format=tar", ref, *files],
        check=True,
        capture_output=True,
        cwd=git_cwd,
    ).stdout
    result: dict[str, str] = {}
    with tarfile_open(archive, workdir) as archive_file:
        for member in archive_file.getmembers():
            if not member.isfile():
                continue
            extracted = archive_file.extractfile(member)
            if extracted is None:
                continue
            relative = member.name.split(prefix + "/", 1)[1]
            result[relative] = extracted.read().decode("utf-8")
    return dict(sorted(result.items()))


def tarfile_open(archive: bytes, workdir: Path):
    """Materialise an in-memory tar under ``workdir`` and return an open TarFile."""
    import io
    import tarfile

    path = workdir / "monolith.tar"
    path.write_bytes(archive)
    return tarfile.open(path, "r")


# --------------------------------------------------------------------------------------
# Classification
# --------------------------------------------------------------------------------------

#: Prefixes the platform genuinely supersedes. The monolith's content under these
#: is dropped rather than migrated: the platform's class is the contract, and its
#: own seeds (Task 2) are load-bearing. Everything else -- notably ``simulator.stat``
#: and ``simulator.world`` -- is this project's content and is migrated, not dropped.
PLATFORM_SUPERSEDED = (
    "simulator.database.mongo",
    "simulator.permission",
    "simulator.whitelist",
    "simulator.resourcePack",
    "simulator.chat",
)

#: The monolith's game-side root keys, and where each lands under
#: ``simulator.beeswarm``. ``hive`` is the abilities tree: the monolith's
#: ``hive.bee.abilities.<name>`` really is this game's ability list, and no subsystem on
#: this platform is called a hive yet. The second element strips a redundant intermediate
#: segment the target prefix already implies.
GAME_ROOTS = {
    "beeswarm": ("", ""),
    "hive": ("ability", "bee.abilities."),
    "badge": ("badge", ""),
    "challenge": ("challenge", ""),
    "item": ("item", ""),
    "kit": ("kit", ""),
    "mob": ("mob", ""),
    "sprout": ("sprout", ""),
    "structure": ("structure", ""),
    "shop": ("shop", ""),
    "field": ("field", ""),
}


@dataclass(frozen=True)
class Record:
    """One monolith config file's migration verdict."""

    source: str
    rule: str
    monolith_key: str
    target: str
    status: str
    wave: str
    note: str
    profiles: tuple[str, ...] = ()
    placeholders: tuple[str, ...] = ()


def document_keys(document: Any, source: str) -> list[str]:
    """Every key path a document occupies, one per top-level key.

    One file is normally one key path in this layout, but the *root* of that path is not
    the directory: ``beeswarm/item/inventory.yml`` is at ``item.base.other`` and
    ``beeswarm/structure/structure.yml`` is at ``game.world.uniqueBoundingBoxes``. Each path
    is the deepest single-child chain, which is where that root's content starts. A file may
    hold more than one (``application.yml`` has four, ``sprukkit/wada/board.yml`` two), and
    that is a fact about the monolith rather than a parse failure, so it is recorded.
    """
    if document is None:
        return []
    if not isinstance(document, dict):
        raise MigrationError(f"{source}: the document root is not a mapping")
    paths: list[str] = []
    for root, node in document.items():
        parts = [str(root)]
        while isinstance(node, dict) and len(node) == 1:
            only = next(iter(node))
            if not isinstance(node[only], dict):
                break
            parts.append(str(only))
            node = node[only]
        paths.append(".".join(parts))
    # Two roots can collapse onto the same short path; say it once.
    return list(dict.fromkeys(paths))


def game_target(monolith_key: str) -> str:
    """``beeswarm.stat`` -> ``simulator.beeswarm.stat``; ``hive.bee.abilities.x``
    -> ``simulator.beeswarm.ability.x``. Anything else is a rule-table gap."""
    root, _, rest = monolith_key.partition(".")
    if root not in GAME_ROOTS:
        raise MigrationError(
            f"No GAME_ROOTS entry for monolith root {root!r}. The game-side roots are "
            f"{sorted(GAME_ROOTS)}; anything else needs a rule, not a guess."
        )
    # An empty mapping is the identity: `beeswarm` already starts with the target prefix.
    mapped, strip = GAME_ROOTS[root]
    bare = strip.rstrip(".")
    if bare and (rest == bare or rest.startswith(strip)):
        rest = rest[len(bare) :].lstrip(".")
    if not rest:
        return f"{GAME_PREFIX}.{mapped}" if mapped else GAME_PREFIX
    return f"{GAME_PREFIX}.{mapped}.{rest}" if mapped else f"{GAME_PREFIX}.{rest}"


@dataclass(frozen=True)
class Rule:
    """One classification rule. ``matches`` returning False falls through to the next."""

    rule_id: str
    matches: Callable[[str], bool]
    target: str | None
    status: str
    wave: str
    note: str


def _path_is(*paths: str) -> Callable[[str], bool]:
    wanted = set(paths)
    return lambda source: source in wanted


def _path_under(*prefixes: str) -> Callable[[str], bool]:
    return lambda source: any(source.startswith(prefix) for prefix in prefixes)


RULES: tuple[Rule, ...] = (
    # ---- Wave 1: migrated, because Wave 1 reads it ------------------------------------
    Rule("stat", _path_is("beeswarm/stats.yml"), "simulator.stat", "migrated", "1",
         "the monolith's {stat_count} StatNames, folded into the platform's stat catalogue"),
    # Still `partial`, and the reason is now only the geometry. All sixteen fields ship, in the
    # monolith's declaration order, with every beesRequired / value / fieldColor / colour weight
    # verbatim -- `check_fields` asserts that equality by name, so a divergence is a `--check`
    # failure rather than a silent rebalance. What is still not the monolith's is `mid`/`radius`/
    # `height`/`world`: the monolith read each cylinder out of the Wada world-objects registry,
    # which does not exist here, so the twelve added take the next free cell of a 20-step grid and
    # configs/field.yml says so. `localizedName` and `itemDrop` are dropped outright -- FieldDefinition
    # declares no field for either, and this project has no i18n layer to resolve the first.
    Rule("field", _path_is("beeswarm/world/field.yml"), "simulator.beeswarm.field", "partial", "1",
         "all 16 fields, every beesRequired/value/fieldColor/colour weight verbatim; mid/radius/"
         "height/world are placeholders because the monolith read them from the world registry, and "
         "localizedName/itemDrop are dropped because FieldDefinition declares neither"),
    Rule("world", _path_is("beeswarm/world.yml"), "simulator.world", "partial", "1",
         "1 of 7 worlds; the monolith's gates need maps this platform does not paste yet"),
    Rule("realm", _path_is("sprukkit/core/realm.yml"), "core.realm", "reconciled", "1",
         "readableName/maxPlayers/groupName differ from the monolith's; see configs/README.md"),
    Rule("map-groups", _path_is("sprukkit/world.yml"), "simulator.world", "reconciled", "1",
         "the monolith's map group 'beeswarm' becomes this project's map group"),
    # ---- Wave 1: dropped, because the platform owns these prefixes ---------------------
    #
    # `permission` and `chat` sat in this block and have been moved out of it by owner order; see
    # the "restored by owner order" block further down, which carries the full accounting. The five
    # personal UUIDs and the per-realm chat id they were dropped to suppress are back in the tree.
    Rule("resource-pack", _path_is("sprukkit/resource-pack.yml"), "simulator.resourcePack", "dropped", "1",
         "platform supersedes: seeded with an env-overridable URL instead of a pinned one"),
    Rule("mongo", _path_is("mongo.yml"), "simulator.database.mongo", "dropped", "1",
         "platform supersedes: seeded with MONGO_* env overrides"),
    Rule("spring-profiles", _path_is("sprukkit/sprukkit-dev.yml", "sprukkit/sprukkit-test.yml",
                                     "sprukkit/sprukkit-prod.yml"),
         "simulator.whitelist", "dropped", "1",
         "platform supersedes: the whitelist is per-realm now, and the queue realmType is the tower's"),
    Rule("application", _path_is("application.yml"), None, "dropped", "1",
         "Spring Boot's own server.port and actuator endpoints; no analogue on this platform"),
    # ---- Wave 1: restored by owner order, against the tool's own recommendation ---------
    #
    # These two were `dropped` and are now `migrated`. The owner was told what that costs and
    # chose it, so this is a decision and not a slip -- but the cost belongs in the rules table
    # rather than only in a task report, because the next reader of this file will otherwise find
    # five real player identities in the tree and assume a regression.
    #
    # WHAT IS BACK: `sprukkit/core/permission.yml` and `sprukkit/wada/chat.yml`, verbatim. That is
    # five real player UUIDs as mapping KEYS under `groupMembers` -- five people with the owner's
    # own name on four of them -- the permission-group names those keys map to, the pinned
    # minecraftcapes gallery URL on GAME_DEVELOPER's cape, and one per-realm chat id. All of it is
    # in tracked files now and will be in every clone, every fork and every build artefact that
    # embeds the resources.
    #
    # WHY THE STATUS HAD TO MOVE RATHER THAN THE TARGET: `check_superseded` scopes its scan on
    # `status == "dropped"`. That is deliberate -- `ce474ae3` re-scoped it off `PLATFORM_SUPERSEDED`
    # precisely so that re-targeting a rule cannot silently switch its guard off, and
    # `test_the_guard_follows_the_status_not_the_target` pins it. So a leaked value under a
    # still-`dropped` rule is a loud `--check` failure (26 of them, exit 1), and there is no way to
    # ship these values while the decision still reads `dropped`. Changing `dropped` -> `migrated`
    # is therefore the only honest spelling, and it is a status change a reviewer can see here and
    # in the counts pinned by `test_status_totals_add_up`.
    #
    # WHAT THE PLATFORM ACTUALLY DOES WITH THEM: nothing. `PermissionConfig` declares exactly one
    # property, `permissions: Map<UUID, Set<String>>`, so the monolith's `groups` and `groupMembers`
    # are unknown properties the mapper ignores -- verified both ways, `permissions: 5` fails
    # `ConfigResourcesTest.everyRegisteredConfigPrefixValidates` while `probeAUnknownKey: 5` beside
    # it passes. `simulator.chat` is not a registered prefix at all: nothing in `ConfigModule` or
    # `BaseConfigModule` binds it, so configs/chat.yml is an inert slice of the merged tree. These
    # two files are a faithful record of the monolith, not live configuration, and nothing in the
    # game reads a permission group, a chat id or a cape URL out of them.
    Rule("permission", _path_is("sprukkit/core/permission.yml"), "simulator.permission", "migrated", "1",
         "restored verbatim BY OWNER ORDER against this tool's own recommendation: the 4 groups, "
         "their permissions, and the 5 personal player UUIDs under groupMembers are all in the tree "
         "again. Inert -- PermissionConfig binds only `permissions: Map<UUID, Set<String>>`, so "
         "groups/groupMembers are ignored unknown properties and nothing reads them"),
    Rule("chat", _path_is("sprukkit/wada/chat.yml"), "simulator.chat", "migrated", "1",
         "restored verbatim BY OWNER ORDER: the per-realm chat id is back in the tree. Inert -- "
         "simulator.chat is not a registered prefix on this platform, so nothing binds it"),
    # ---- Wave 2: a prefix exists, the subsystem does not --------------------------------
    Rule("quest", _path_under("beeswarm/quest/"), "simulator.quest", "deferred", "2",
         "9 bear/bunny quests"),
    # Task 22, the shop slice. The third Wave 2 prefix to move from `deferred` (structure only) to
    # `migrated` (values in the tree today), and like the booster it needed no subsystem: simulator-
    # core already ships ShopService, ShopMenu, the BuyShopProduct/OpenShopMenu payload listeners,
    # the NPC listener, PlayerShopStore and its document, and SimulatorModule builds all of them
    # and calls shopService.init. What it does NOT ship is a ShopHandler - registerShopHandler is
    # called from nowhere in simulator-core - so ShopService.buy throws
    # IllegalStateException("No shop handler proceed purchase") and the one line of Java this slice
    # owes is the grant. The catalogue held one invented `honey-boost` placeholder, which was also
    # a boot failure: ShopService.init calls gameObjectService.create on every product name, and
    # no registered config declares `honey-boost`.
    #
    # Ten shops and twenty-seven products, every honey price the monolith's own honey-priced shops
    # carried, verbatim. `shop.list` becomes `simulator.shop.shops`, `- name:` becomes `id:`, the
    # flat items list becomes `categories` - and the categories are the monolith's OWN `# tools` /
    # `# bags` comment headers, so only two of its five groupings survive. 55 of the 82 monolith
    # entries are omitted for one of three stated reasons, and BssShopTest holds the file to that
    # list: 22 priced in items (ShopProductDefinition.price is a resource map, and carrying the
    # honey half alone would be invented balance), 30 not a registered GameObject (the modifier
    # lootboxes, the eggs, the tickets - and the five sprinklers, which were in that set only until
    # Task 36 gave `simulator.beeswarm.item.shopItem.sprinkler` a prefix; they are honey-priced in
    # the monolith and configs/shop.yml now ships all five in an eleventh `sprinkler-shop`), and 2
    # free - `honeyPrice: 0` fails @Positive on a Map<String, Long> price. See configs/shop.yml.
    Rule("shop", _path_under("beeswarm/shop/"),
         "simulator.shop", "migrated", "2",
         "10 shops and 27 products at the monolith's honey prices; the monolith's two files both "
         "landed on shop.list, shop.list becomes simulator.shop.shops, the flat items list becomes "
         "categories named after the monolith's own '# tools'/'# bags' comment headers, and 55 of "
         "the 82 entries are omitted for a stated reason - priced in items, not a registered "
         "GameObject, or free (honeyPrice 0 fails @Positive)"),
    # Task 26, the battle pass. `deferred` -> `migrated`, and it is the third Wave 2 prefix in a row
    # the platform already owned: ConfigModule binds BattlePassConfig on `simulator.battlePass` and
    # SimulatorModule builds BattlePassService, BattlePassMenu, BattlePassCommand, the four
    # listeners, the BattlePassRequirementDelegateListener and the 1200-tick reset. So the config is
    # nearly all of it - but not all of it, and the two halves that are not are the reason this note
    # is longer than the booster's.
    #
    # The monolith's fifty tiers are NOT here. Their rewards are twelve item names from five
    # families this tree has not ported (`item.base.treat`, `item.special.magicBean`,
    # `item.craftable.usable.boost`, ... - all `deferred | later`) plus two `clazz: "p13n"` client
    # 3-D model ids. A `game-object` reward naming an unregistered name binds, validates, and then
    # throws out of GameObjectService.create on the first claim, AFTER the claim is recorded - so
    # only the four names that resolve are carried (`white-`, `red-`, `blue-` and `luck-local-
    # booster`, which are simulator.booster's StatBoosterItemDefinitions), at the monolith's own
    # quantities. `rewards` and `premiumRewards` are BOTH @NotEmpty, so a level carrying only a
    # migrated free reward cannot bind at all; three levels, not one, because PlayerBattlePassStore.xp
    # is progress WITHIN a level and a one-rung ladder can never be left. `bundleLevels` is 3 for the
    # same reason: it is what a SPECIAL purchase adds, and 50 would hand a buyer tier 51 of a
    # three-tier pass.
    #
    # The monolith's twenty missions are NOT here either, and that is the platform's requirement
    # catalogue rather than this wave's schedule. Eleven of its twelve `type:` values - LOG_IN,
    # EQUIP_ITEM, FEED_TREAT_TO_BEE, KILL_MOB, DESTROY_SPROUT, USE_ITEM,
    # REACH_ANT_CHALLENGE_SCORE, COLLECT_ANY_POLLEN, CRAFT_ITEM - have no `Requirement` subtype at
    # all. Its tenth, BUY_ITEM, becomes `buy-shop-product`, and its eleventh, COMPLETE_QUEST, has a
    # subtype that can be READ but is never WRITTEN (no registered AbstractRequirementListener fires
    # on it), so it is absent rather than shipped inert. Three categories - hourly, daily, seasonal -
    # are the monolith's three `updatePeriod` values.
    #
    # And the criterion is `buy-shop-product` rather than the `resource`/`honey` the previous
    # revision of this file shipped, which is the counting-vs-balance answer with a bytecode
    # reference: BigNumberRequirementHandler OVERRIDES AbstractRequirementHandler.supports with
    # GenericUtils.matchByGenericSuperClass and asks for no delegate, so a `resource` criterion in a
    # battle pass quest reads `player.getResource(name).getValue()` - a BALANCE - and reopens the
    # moment the player spends it at the (ported) shop. BuyShopProductRequirementHandler does not
    # override supports, so it needs a delegate, SimulatorModule gives it a
    # BattlePassRequirementContext.HANDLER, and the read resolves to the platform's own accumulating
    # questProgress table instead. See configs/battlePass.yml's header and
    # BssBattlePassWiringTest.aResourceBackedCriterionReadsTheBalanceAndReopensOnASpend.
    Rule("battle-pass", _path_under("beeswarm/battle-pass/"), "simulator.battlePass", "migrated", "2",
         "three tiers and three quest categories, and NOT the monolith's fifty tiers or twenty "
         "missions: their rewards are twelve item names from five families this tree has not ported "
         "plus two p13n client models, and eleven of their twelve criteria have no platform "
         "Requirement subtype at all. The only registerable item rewards are the four "
         "*-local-booster names, and both reward lists are @NotEmpty, so a level carrying only a "
         "migrated free reward could not bind. Every criterion is a buy-shop-product COUNTER and not "
         "the honey BALANCE the previous revision shipped, because a resource criterion in a battle "
         "pass quest reads the player's pocket - BigNumberRequirementHandler overrides supports and "
         "needs no delegate - and reopens on the first purchase"),

    # Task 20, the booster slice. This is the second Wave 2 prefix to move from `deferred`
    # (structure only) to `migrated` (values in the tree today), and it is the first one where the
    # subsystem was never ported at all: simulator-core already ships StatBoosterItem,
    # BoosterItemFactory, BoosterService with its two stat handlers, UseBoosterItemHandler,
    # BoosterDonateProcessor and the Wada booster GUI, and SimulatorModule makes every registration
    # and SimulatorPlayerInitializer.initializeData hands each player the two StatProviders. So
    # there was no Java to write - only a catalogue, which held one invented `honey-boost`
    # placeholder against the monolith's twelve.
    #
    # The twelve are re-keyed in four ways and every one of them is load-bearing. `type:
    # donate-booster` is gone because there is no such platform type; the monolith's `buff` string
    # becomes a `stat:` object with a `type:` the monolith never declared, and three of the six
    # names - WHITE/RED/BLUE_POLLEN - are `flat` here because simulator.stat declares them flat
    # amounts, where the monolith's own catalogue called its buffs `percentage` (the same
    # Stat.canMerge trap the tool, armour and amulet rules above record). `range:` becomes
    # `boosterType:`. And the values are converted, not copied: the monolith applied `value` as a
    # bare multiplier (`Stat.addMultiplier` does `multiplier *= value`, read as `value *
    # multiplier`) and this platform's getStatValue only ever ADDS a provider stat, so
    # `stat.value` is the monolith's value minus 1.0. See configs/booster.yml.
    Rule("booster", _path_is("beeswarm/item/booster.yml"),
         "simulator.booster", "migrated", "2",
         "all 12 purchased boosters; type: donate-booster is the platform's stat-booster, range: "
         "becomes boosterType:, buff: becomes a stat: with the three *_POLLEN names retyped to flat "
         "because simulator.stat declares them flat, and every value is the monolith's minus 1.0 "
         "because the monolith multiplied and this platform adds"),
    # The pack stays deferred and gets its own row, which is the only reason it was ever shared
    # with the twelve. Both files land under `item.special`, but on different leaves -
    # `item.special.donateboosterpack.list` against `item.special.donatebooster.list` - so the
    # shared row was a statement about the parent, not a key collision. The pack has no platform
    # type either way: `BoosterDonateProcessor` grants one BoosterItemDefinition by id and has no
    # list form, and PlayerSucceedDonateBoosterEventListener is what expanded the list, so this is
    # a Wave 3 donate-menu item rather than a booster definition.
    Rule("booster-pack", _path_is("beeswarm/item/donate-booster-pack.yml"),
         "simulator.booster", "deferred", "2",
         "a donate-booster-pack item holding a LIST of booster names; BoosterDonateProcessor grants "
         "one definition by id and has no list form, so this is a Wave 3 donate-menu item"),
    # Task 27, the special-item slice. FIVE monolith files -> ONE prefix, which is the opposite of
    # every other multi-file rule above and the reason this one exists rather than a `game`
    # catch-all row.
    #
    # Those five files do NOT collide: each sits on its own `item.special.<name>` leaf, so the
    # shared-key finding above reports one entry each and no merge happened. The tool's `game`
    # catch-all would have filed them at `simulator.beeswarm.item.special.gumdrops` (and .jellyBeans
    # and three more) - and each of those prefixes is WRONG, because
    # `ConfigurationService.registerConfig` binds ONE class at ONE prefix and
    # `GameObjectService.registerConfig` takes a single ConfigSupplier. Five prefixes means five
    # beans, five suppliers, five factories, five document classes and five NamedTypes for a family
    # whose members differ only in what a use handler does with them. One prefix, `items:`, five
    # entries: the amulet and armour collapse again, and the reason it was worth a decision here is
    # that these files never forced it.
    #
    # Re-keyed three ways, all mechanical: `item.special.<x>.list` -> `...special.items` because the
    # monolith's ItemConfiguration walked the merged tree until it hit the first `list` array, so the
    # key was structural rather than a name; `type:` -> `kind:` bound to the BssSpecialKind enum
    # because the monolith resolved that string through AbstractItem.TYPE_MAP, a static HashMap two
    # other classes mutated at class-load time and whose getObjectType THREW for an unknown class;
    # and the five TYPE_MAP keys are NOT carried, so all five land in the `other` inventory section -
    # which is what the monolith's five did too, since SimulatorPlayerInventory.getSection is a
    # two-entry switch on "aura"/"pet" with default "other".
    #
    # The VALUES are the monolith's unchanged, and the one number in the family is carried:
    # `beansAmount: 6` off jellyBeans.yml. The other four files hold no number at all - the goo
    # radius, the five-bee gate, the 0.8 capacity threshold and the 12250 time were all Java
    # literals in listeners, and promoting a listener's literal into a file is a claim the file does
    # not make. What is NOT carried is jellyBeans.yml's whole `beans:`/`sharingBonusBean:` block and
    # jellyBeansManager's entire activation body, because all of it is COMMENTED OUT in the monolith
    # - so a config that carried those seven beans would be inventing balance the monolith never
    # committed to. See configs/specialItem.yml.
    Rule("special-item", _path_is("beeswarm/item/special/gumdrops.yml",
                                  "beeswarm/item/special/jellyBeans.yml",
                                  "beeswarm/item/special/magicBean.yml",
                                  "beeswarm/item/special/microConverter.yml",
                                  "beeswarm/item/special/nightBell.yml"),
         "simulator.beeswarm.item.special", "migrated", "2",
         "all 5 items across 5 files that did NOT collide but still collapse to ONE prefix, because "
         "this platform binds one ConfigSupplier per family and five prefixes would mean five beans "
         "and five factories for five items that differ only in what a use handler does with them; "
         "item.special.<x>.list becomes ...special.items, type: becomes the BssSpecialKind enum "
         "rather than the monolith's AbstractItem.TYPE_MAP string, the five names are the "
         "monolith's verbatim (including `jellybeans`, unhyphenated), and beansAmount 6 is the only "
         "number in the family - jellyBeans.yml's seven beans and its sharingBonusBean are NOT "
         "carried because they are commented out in the monolith, as is that item's entire "
         "activation body"),
    # Task 31, the modifiers. `deferred` -> `migrated`, and the FIRST Wave 2 prefix whose 300+
    # definitions are COMPUTED rather than written out - because the monolith computed them too.
    # `ItemModifierConfiguration` held `colors` (8), `gems` (8) and `ModifierRarity.values()` (5)
    # and a `@PostConstruct` walked the cross product, logging "Created 320 modifiers properties".
    # The YAML carried 48 stat ranges, five upgrade tables and a passive table; it did not carry 320
    # entries, and writing them out by hand would have been a second source of truth that a balance
    # edit to one range no longer reaches. `BssModifierConfig.getDefinitions()` is that
    # `@PostConstruct`, called by `GameObjectService.cacheConfig` on every register AND every
    # `/sim reload`.
    #
    # Two retypings the guard catches, on top of the nineteen the earlier slices found:
    #   * `amount` + `stats` -> ONE `StatRangeSet`, because the platform's `StatRangeSet.random()` IS
    #     `StatItemModifierDefinition.createModifier` verbatim - count.random(), new ArrayList<>(stats),
    #     Collections.shuffle, subList(0, count).map(StatRange::random), read out of the resolved jar
    #     with javap because simulator-core's source tree has diverged from what it publishes. So no
    #     slice before this one ever needed to write a roll.
    #   * the 19 names the monolith declared `percentage` and simulator.stat declares `flat`
    #     (RED_POLLEN, FLAME_POLLEN, BEE_RED_ATTACK, RED_FIELD_CAPACITY, BOND_TREATS, BLUE_POLLEN,
    #     BUBBLE_POLLEN, BEE_BLUE_ATTACK, BLUE_FIELD_CAPACITY, TOOL_POLLEN, POLLEN, BOMB_POLLEN,
    #     HONEY_PER_POLLEN, BEE_POLLEN, BEE_ATTACK, WHITE_POLLEN, GOO, BEE_COLORLESS_ATTACK,
    #     WHITE_FIELD_CAPACITY) plus PATCHES_COLLECT and CAPACITY, which were `countable` and became
    #     `flat`. Carried as the monolith had them they would have bound, validated and granted
    #     NOTHING: Stat.canMerge compares getClass() and PercentStatRange.supports() insists on
    #     PercentStat.class, so a mismatch is dropped with no exception and no log. This prefix is in
    #     ConfigResourcesTest.STAT_REFERENCING_PREFIXES and mutating one of those 21 to `percent` fails
    #     the build.
    #
    # The upgrade tables are carried and NOT charged: `SimulatorPlayerService`'s Map<String, Number>
    # overloads are RESOURCES (they call requireResource, which throws for an undeclared name) and the
    # only amount-based item operations are package-private, so `BssModifierService.upgrade` refuses
    # a shipped rarity with an error naming the gap rather than charging the honey half alone.
    Rule("modifier", _path_is("beeswarm/item/modifier/stat-modifier.yml"),
         "simulator.beeswarm.item.modifier", "migrated", "2",
         "all 48 stat ranges, five upgrade tables, eight colours, eight gems and the one declared "
         "modifier verbatim; the 320 definitions are GENERATED (8 colours x 8 gems x 5 rarities) "
         "because the monolith generated them, and each is named with the monolith's ItemModifier.id "
         "rather than its ItemModifier.name - the five rarities of one colour-gem pair shared a name "
         "and were told apart by a separate id, and GameObjectService throws on a duplicate name; "
         "`amount` + `stats` collapse into ONE StatRangeSet because StatRangeSet.random() IS "
         "StatItemModifierDefinition.createModifier; `rarity-multiplier` and `amount-multiplier` are "
         "carried and 1 + rarityMultiplier * ordinal makes ModifierRarity's DECLARATION ORDER a "
         "balance number; 21 stat names are retyped against simulator.stat or the buff is dropped "
         "silently; `passives` is a Set<PassiveAbility> there and a list of opaque ids here because "
         "that subsystem is not ported; `targetType` is dropped because it was commented out at all "
         "three ends in the monolith; the upgrade tables are bound but not charged"),
    # The lootbox file moves OFF `simulator.lootBox`, and that is the substantive change in this rule.
    # The target prefix used to be the platform's own, on the assumption that the platform's lootbox
    # subsystem could express the monolith's crate. It cannot, and not for want of a config: the
    # platform's crate is WORLD-shaped. `LootBoxService.initializeLootBox` calls
    # `worldService.requireLocation(location)`, which resolves a `WorldPoint` baked into a world map,
    # then sets the block to BARRIER, spawns an invisible ArmorStand and requires a Wada WorldText by
    # key. Neither the point nor the text is declarable from this repository - `configs/world.yml` has
    # no `locations` tree and `WorldConfig` carries only startingWorldId, worlds and entityGroups -
    # and one missing point throws inside SimulatorModule.preInit(). The monolith's crate was an
    # INVENTORY item whose only entry point was PlayerUseLootboxEventListener.
    #
    # So the crates moved to `simulator.beeswarm.item.lootbox` and 40 definitions are generated from
    # the 8 colours and this file's 5-entry table, with the monolith's two nested draws (a gem, then
    # a rarity) FLATTENED into one row per (gem, rarity) pair at the product of the two weights -
    # P(gem, rarity) = P(gem) x P(rarity), which is the same distribution sampled in one draw
    # instead of two by the platform's own WeightedRandomPicker. `reward-probability` and all five
    # `probability` tables are verbatim; the OUTER keys stay lower case, so the bean's outer map is a
    # Map<String, ...> because Jackson 3 resolves an enum key by exact name.
    #
    # `simulator.lootBox` KEEPS its one placeholder crate, which needs a map point whoever builds the
    # apiary map has to add.
    Rule("lootbox", _path_is("beeswarm/item/lootbox/modifier-lootbox.yml"),
         "simulator.beeswarm.item.lootbox", "migrated", "2",
         "moved OFF the platform's simulator.lootBox, which is WORLD-shaped - initializeLootBox "
         "resolves a WorldPoint baked into a map, sets the block to BARRIER, spawns an invisible "
         "ArmorStand and requires a Wada WorldText, none of which is declarable from this repo and "
         "one missing point takes the plugin down in preInit(). The monolith's crate was an inventory "
         "item. reward-probability 0.2 and all five probability tables verbatim, the outer keys still "
         "lower case (so the bean's outer map is Map<String,...>; Jackson 3 resolves an enum key by "
         "exact name), and 40 crates generated from the 8 colours x 5 tiers with the monolith's two "
         "nested draws flattened to one row per (gem, rarity) pair at gemWeight x rarityWeight - the "
         "same joint distribution in one WeightedRandomPicker draw instead of two. "
         "simulator.lootBox keeps its one placeholder crate"),
    # Task 25, the perk slice. The fourth Wave 2 prefix to move from `deferred` (structure only) to
    # `migrated` (values in the tree today), and the one where the platform owns so much that the
    # config is not the whole gap. simulator-core ships `Perk` and `VipPerk` in `commons`,
    # `PerkDefinition` / `VipPerkDefinition` / `PerkConfig`, `PerkFactory` / `VipPerkFactory`, the
    # `PerkProvider` extension point and `PerkService` with its `registerPerkProvider` and
    # `initializePerks`. `ConfigModule` line 105 registers `PerkConfig.class` on `simulator.perk`, so
    # the prefix was ALREADY bound before this slice; `SimulatorModule` registers both
    # `GameObject.REGISTRY` subtypes, both factories and the config, builds the `PerkService`, and
    # `SimulatorPlayerInitializer.initializeData` calls `initializePerks` on every login.
    # `SimulatorPlayer.hasPerk(String)` is the monolith's `User.hasPerk`, and the menu is the
    # platform's too - `OpenPlayerInventoryPayload.perks` and simulator-core's own `InventoryMenu`
    # `perkLayout`.
    #
    # NINE entries, not the monolith's seven. The two extras are the platform's and both are
    # load-bearing in opposite ways. `vip-perk` LOUD: `PerkService`'s VIP provider does
    # `gameObjectService.create("vip-perk")` and `GameObjectService` keys definitions by
    # `getName()`, so the entry must be NAMED that, and without it `requireDefinition` throws from
    # `initializePerks` on every VIP login. `cargo-module` is LOUDER because it is silent: it is
    # `CargoModuleDonateProcessor.ID`, which `SimulatorPlayerService.initializeInventory` tests
    # before merging `simulator.player.cargoModuleLimits` into the inventory limits, and a missing
    # definition is never an error - the branch is simply never true. It is the platform's collapsed
    # form of the monolith's `amulet-storage` (50) and `modifier-storage` (300), generalised into one
    # perk over a per-type limit map; the two monolith names are ALSO declared, because the Wave 3
    # donate menu sells them by id, and the 50 and the 300 belong in `simulator.player` on the item
    # wave.
    #
    # The invented `steady-wings` placeholder is gone, and the text is the monolith's own
    # `localization/item/perk/en_US.json` verbatim - including its contradiction with the code,
    # which called `honey_speed` "2 times" and `double_pollen` "double" while multiplying both by
    # 4. The 4 is a Java constant in `BssPerk` because `PerkDefinition` cannot carry a number; that
    # is the whole of the re-keying, because there is no re-keying to do. The dropped
    # `Действует до конца текущего сезона` line is the one thing that did not survive: a platform
    # `Perk` has a single `description` String and no per-perk expiry field. See configs/perk.yml.
    Rule("perk", _path_is("beeswarm/perks.yml"), "simulator.perk", "migrated", "2",
         "all 7 of the monolith's perks, and 9 entries: the platform additionally needs a definition "
         "NAMED `vip-perk` (PerkService creates it by name, so a VIP login throws without it) and one "
         "named `cargo-module` (CargoModuleDonateProcessor.ID, read by SimulatorPlayerService."
         "initializeInventory and silently never true without it, the collapsed form of the two "
         "storage perks); a perk grants NO stat on this platform, so the monolith's 4D multipliers are "
         "BssPerk constants and the prefix must stay out of ConfigResourcesTest."
         "STAT_REFERENCING_PREFIXES"),
    Rule("guide", _path_is("sprukkit/guide.yml"), "simulator.guide", "deferred", "2", ""),
    # Task 17, the tool slice. The first Wave 2 prefix whose subsystem actually exists, so it moves
    # from `deferred` (structure only) to `migrated` (values in the tree today). The rule has to
    # come before the `game` catch-all below, which would otherwise claim it as `later`.
    Rule("tool", _path_is("beeswarm/item/equipable/tool/tool.yml"),
         "simulator.beeswarm.item.shopItem.tool", "migrated", "2",
         "all 20 tools; buffs re-keyed to stats, and the 12 percentage *_POLLEN buffs are flat "
         "here because simulator.stat declares them flat"),
    # Task 18, the armour slice. One rule for all four files, and that is the point rather than a
    # shortcut: all four monolith files declared the SAME key path, item.shopItem.armor.bag.list,
    # so the merged tree kept whichever bound last and three of the four families were unreachable.
    # The `game` catch-all below would have mapped all four to ...armor.bag and faithfully carried
    # that bug forward. One target without the erroneous `bag` segment is the fix; `part:` becomes
    # a per-entry `slot:` bound to the EquipmentSlot enum, so a piece cannot name a slot that does
    # not exist. See configs/armor.yml.
    Rule("armor", _path_under("beeswarm/item/equipable/armor/"),
         "simulator.beeswarm.item.shopItem.armor", "migrated", "2",
         "all 34 pieces across 4 files that ALL declared item.shopItem.armor.bag.list - a monolith "
         "key collision, since the last file merged won; part: is a per-entry slot: bound to "
         "EquipmentSlot, and 14 of the 25 granted stat names are flat where the monolith said "
         "percentage because simulator.stat declares them flat"),
    # Task 19, the amulet slice. Five files that ALL declared beeswarm.amulet.amulets - the same
    # collision shape as the armour's four files on item.shopItem.armor.bag.list, and the tool that
    # reads key paths rather than file names would have carried it forward. One target, all
    # seventeen entries, one `amulets:` array.
    #
    # The target is NOT `simulator.beeswarm.amulet`, which is what the `game` catch-all would have
    # produced. That prefix is also where beeswarm/amulet/amulet.yml lands, and that file is a
    # different thing on the same key: the upgrade economy (upgrade-level-period,
    # upgrade-price-multiplier, changeReward). Filing the catalogue under ...item.shopItem with its
    # two siblings leaves that prefix free for the economy it was really reserved for. amulet.yml
    # keeps the `game` catch-all and stays `deferred`.
    #
    # Also note what the amulet's buffs carry that no other file's did: a `type:`. The monolith's
    # AmuletDefinition.Buff had none - AmuletService.generate built the stat through
    # statService.getStat(name, value), so the type came from the player's stat registry - and ten
    # of the nineteen names the file grants are `flat` here where that registry said `percentage`
    # and four are `percent` where it said `progressive`, a type that does not bind from YAML at all.
    Rule("amulet", _path_is("beeswarm/amulet/ant.yml", "beeswarm/amulet/shell.yml",
                            "beeswarm/amulet/star.yml", "beeswarm/amulet/moon.yml",
                            "beeswarm/amulet/king-beetle.yml"),
         "simulator.beeswarm.item.shopItem.amulet", "migrated", "2",
         "all 17 amulets across 5 files that ALL declared beeswarm.amulet.amulets - a monolith key "
         "collision, since the last file merged won; key: is a per-entry kind: bound to the "
         "AmuletKind enum, buffs are min/max StatRanges rather than values because they are ROLLED "
         "per instance, and 14 of the 19 granted stat names are retyped against simulator.stat"),
    # Task 36, the sprinkler slice. The only `item/equipable/*` rule whose target the mechanical
    # prefix derivation would have produced EXACTLY: the monolith's sprinkler.yml declares the bare
    # key `item.shopItem.sprinkler`, so `simulator.` + that is `simulator.beeswarm.item.shopItem.
    # sprinkler` - the same string. There is no key collision here (the armour had four files on one
    # key, the amulet five) and nothing to re-key but the two things the tool, armour and amulet
    # rules each re-keyed: the per-entry `type: sprinkler` is droppable because the prefix says it,
    # and `buffs: {NAME: {...}}` becomes `stats: [{...}]` because the map key duplicated the stat's
    # own `name` in all five entries, in all fifteen of them.
    #
    # THE RETYPING FINDING, which is the reason this rule's note is longer than its work: all three
    # stats are `countable` in the monolith, `countable -> flat` is MONOLITH_TYPE_TO_PLATFORM's
    # mechanical rule, and all three are `flat` in simulator.stat - so NO STAT_TYPE_OVERRIDES row
    # was needed and none was added. Every other family in this port had at least one, and this is
    # the one where a literal port's only failure mode was reaching for `percentage`, the monolith's
    # most common type. Fifteen buffs of the wrong class would have bound, validated, and been
    # dropped by Stat.canMerge with no exception and no log, and the sprinkler would have watered
    # nothing at all.
    #
    # The sibling file, beeswarm/item/equipable/sprinkler/sprinkler-structure.yml, is NOT this rule:
    # it declares five uniqueBoundingBoxes ids and the boxes themselves came from the Wada
    # registry, which is the `bounding-boxes` rule further down and stays deferred to wave 4.
    Rule("sprinkler", _path_is("beeswarm/item/equipable/sprinkler/sprinkler.yml"),
         "simulator.beeswarm.item.shopItem.sprinkler", "migrated", "3",
         "all five sprinklers; the target is the prefix the mechanical derivation already produced "
         "because the monolith's key was the bare `item.shopItem.sprinkler`, type: is dropped and "
         "buffs becomes a stats list, and NONE of the three stat names needed retyping - all three "
         "are `countable` in the monolith and `flat` in simulator.stat, so a literal port's only "
         "way to be wrong was to write `percentage` and have Stat.canMerge drop all fifteen buffs "
         "silently. The sprinkler-structure.yml sibling is the deferred bounding-boxes rule, not this "
         "one"),
    # Task 23, the bee abilities. The first `hive`-rooted file to move off `later`, and the only
    # prefix family that needed SPLITTING rather than renaming.
    #
    # Sixteen files, seventeen rows below: the sixteen that exist, plus the one that does not. Four
    # of the sixteen - bearMorph, bomb, boost and vicious - all declared the bare `hive.bee.abilities`,
    # so the merged tree kept whichever bound last and three of the four families were unreachable;
    # the `game` catch-all below cannot express that, because a Rule has ONE target and these four
    # need four. So each gets its own Rule, and each carries a `kind:` on its entries where the
    # monolith carried a `class:` string resolved with Class.forName - a typo there threw at boot and
    # a MISSING key returned null and the ability vanished. Here the class IS the prefix.
    #
    # `festive-gift` has no row because the monolith's FestiveGift class has no YAML file anywhere in
    # its tree; there are no values to migrate and inventing some would be inventing balance. The row
    # that says so is in configs/ability.yml, where a reader of the numbers will find it.
    # Task 24, the badges. The last Wave 2 subsystem with no platform support at all - a genuine
    # port rather than a catalogue - and the prefix is the one the `game` catch-all would have
    # produced anyway: the monolith's badge.yml is at the bare top-level `badge` key (one of the
    # fourteen roots that are not their directory name), which GAME_ROOTS maps to
    # `simulator.beeswarm.badge`. So the target is unchanged and the rule exists to move the status.
    #
    # What the slice re-keyed, all of it load-bearing:
    #   badge.badges -> simulator.beeswarm.badge.badges (the `list`-shaped walk is gone; a bean binds
    #     at a prefix)
    #   `localizedName` DROPPED - this project has no i18n layer, so a
    #     `beeswarm.badges.makehoney.localizedname` key names a localisation entry nothing reads.
    #   `imagePath: honey` -> `textureDisplay.path` with the simulator:textures/ prefix every other
    #     file in configs/ uses. The names after the prefix are the monolith's, under
    #     resources/textures/gui/badge/, and nothing reads them yet - the badge menu is client code
    #     and the mod module has no UI.
    #   `requirement` -> the BssBadgeRequirement ENUM, so a typo is a reload() failure rather than a
    #     badge that never matches. Only the NINE the file names; the monolith's QuestRequirement has
    #     27 constants and the other 18 are quest-tree nodes.
    #   `requirementValue` -> `progressKey`, because "value" already means two other things there.
    #   `buff: NAME` + `buffValues: [...]` -> `buffs: [{name, type, value}, ...]`, ONE ENTRY PER RANK.
    #     The monolith declared no type at all - it came from the player's stat registry at merge
    #     time - so a config in that shape cannot express a wrong type and cannot be checked, and a
    #     wrong type is dropped silently (Stat.canMerge compares getClass()). Carrying the stat as a
    #     List<Stat> is what puts all 23 x 7 = 161 of them inside
    #     ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes.
    #
    # The VALUES are the monolith's unchanged, which is the finding rather than an omission: three
    # Wave 2 slices had to convert a number - the boosters' `multiplier - 1.0` and the bear
    # abilities' `defaultValue * (m - 1)` - because the monolith MULTIPLIED where this platform
    # ADDS. A badge buff did neither, because the monolith's own StatUtil summed the value onto the
    # player's stat and read it back with the multiplier still at its default 1. Nine of the
    # eighteen distinct names are `flat` here and `percentage` in the monolith's own stats.yml,
    # because they are amounts. See configs/badge.yml.
    Rule("badge", _path_is("beeswarm/badge.yml"),
         "simulator.beeswarm.badge", "migrated", "2",
         "all 23 badges, and 23 not 24 - the monolith's I18N names two more (coconut, pepper) that "
         "have no entry in its badge.yml, and its 16-field ladder is 15 badges long because no "
         "badge keys on `ant`; localizedName is dropped (no i18n layer here), imagePath becomes "
         "textureDisplay.path under the simulator:textures/ prefix, requirement becomes the "
         "BssBadgeRequirement enum (9 of the monolith's 27), and `buff` + `buffValues` becomes a "
         "List<Stat> of one entry per rank so the 161 stat references are type-checkable at all - "
         "which matters because Stat.canMerge drops a mismatched bonus silently. The 322 numbers "
         "are the monolith's UNCHANGED: this buff was summed, not multiplied, so there is no "
         "minus-1.0 conversion here, and 9 of the 18 stat names are flat where the monolith said "
         "percentage because they are amounts"),
    # Wave 2's egg slice. `deferred | later` -> `migrated | 2`, and it is the first `migrated` rule
    # whose file this project did NOT keep at its reserved prefix in one piece - so this note is the
    # second half of the beeType rule below.
    #
    # All four entries, verbatim in name and rarity; `type: egg` becomes `kind: RANDOM` (the
    # monolith resolved it through a static TYPE_MAP that two classes mutated at class-load time and
    # whose getObjectType THREW for an unregistered class). The 37 CERTAIN eggs are NOT in the file,
    # because they were not in the monolith's either: CertainEggConfiguration was an ItemProvider
    # that looped beeService.getBeeTypes() at config time. Here they are computed by
    # BssCertainEggConfig from simulator.beeswarm.bee - the same loop, returning
    # GameObjectConfig.getDefinitions(), which is the platform's extension point for a generated
    # catalogue. Writing them out as a static list would have been the migration's usual sin: a
    # second place for the same fact to live, so a new species in bee.yml would need a hand-written
    # egg here too and nothing would say so.
    #
    # Nothing is retyped and nothing is converted, because the file holds no stats and no
    # placeholder math. Neither kind carries a texture or a description here, and both absences are
    # the monolith's own: its ItemConfiguration and CertainEggConfiguration set neither, drawing the
    # picture from the item-name convention and the display name through I18NPattern.
    Rule("egg", _path_is("beeswarm/item/egg.yml"),
         "simulator.beeswarm.item.base.egg", "migrated", "2",
         "all 4 declared eggs, verbatim in name and rarity, `type: egg` becomes `kind: RANDOM`; the "
         "37 certain eggs are NOT in the file because they were not in the monolith's either - "
         "CertainEggConfiguration was an ItemProvider that generated one per bee type at config "
         "time, and here they are computed from simulator.beeswarm.bee by BssCertainEggConfig, so a "
         "new species gains an egg with no second edit. No texture and no description in either "
         "kind: the monolith set neither, drawing the picture from the item-name convention and the "
         "display name through I18NPattern"),
    # Wave 2's egg slice again, and the rule that retires the most load-bearing throw in the tree.
    # `deferred | later` -> `migrated | 2`. All 37 bee types, every name, colour, rarity and all
    # three numbers verbatim.
    #
    # THREE of the monolith's nine fields per entry are dropped and each one is a reason rather than
    # an omission. `passives:` was defaulted to empty in the class and appears in NO entry of its own
    # file. `abilities:` is a per-bee probability roll whose abilities are ALREADY ported (all 35, in
    # ability.yml) but whose CONSUMER is not - ServerBeeAbilityHandler does not exist, which is the
    # gap slice 7 recorded - so a roll nothing reads is a dice result nothing reads. `giftedBonus:`
    # is ~30 Stat entries that only a GIFTED bee could read, and no bee on this platform can be
    # gifted: BeeEntry is frozen at type/level/bond and ServerBee.isGifted() is a constant false for
    # that reason. Carrying it would also put ~30 stat references in this prefix where one mistyped
    # type is dropped SILENTLY by Stat.canMerge.
    #
    # So this prefix grants no stat and stays OUT of ConfigResourcesTest.STAT_REFERENCING_PREFIXES,
    # which FAILS any listed prefix yielding zero references. The gifting wave adds giftedBonus AND
    # retypes it in the same commit.
    #
    # The three numbers are boxed Integer + @NotNull + @PositiveOrZero rather than int: `baby` really
    # carries `damage: 0`, so @Positive is wrong for all three, and on a primitive an absent key is
    # indistinguishable from a literal zero - a typo in this 37-entry file would silently halve a
    # bee's income. This is what retired UnportedBeeProduction and UnportedBeeGatherAmount, the two
    # seams that THREW on every hive payout and every completed flight.
    # Wave 2's treat slice. `deferred | later` -> `migrated | 2`, and the reason it moved is the
    # single most functional change any item slice has made: `BeeEntry.bond` has been READ and never
    # WRITTEN since Task 8, so every bee on this platform has been level 1 - and level is what
    # BeeUtil.getSpeed turns into a step size, so the arrival rate and the whole `rate x t x step`
    # economy have been a constant. `BssTreatFeedService` is the writer and this file is its numbers.
    #
    # All 9 entries, verbatim in name and bond: five at 25, `moon-charm` at 25, `neon-berry` at 500,
    # `star-treat` at 1000 and the plain `treat` at 1. `type: treat` is dropped because the prefix
    # already says it and BssTreatDefinition is concrete - this is what replaces the monolith's
    # 56-line ItemMixin, and there is nothing to replace it with.
    #
    # No texture and no description: the monolith's ItemConfiguration set `type`, `name` and `bond`
    # and drew the picture from the item-name convention, with the display name through I18NPattern,
    # which this project has no equivalent of. `moon-charm` has no entry in
    # `resources/textures/item/treat/` either and none is invented for it.
    #
    # The prefix grants NO stat - `Treat` extended InventoryItem and declared no `buffs` - so it must
    # stay out of ConfigResourcesTest's STAT_REFERENCING_PREFIXES, which fails any listed prefix
    # yielding zero references.
    Rule("treat", _path_is("beeswarm/item/treat.yml"),
         "simulator.beeswarm.item.base.treat", "migrated", "2",
         "all 9 treats, verbatim in name and bond; `type: treat` is dropped because the prefix "
         "already says it and the definition is concrete. This is the file that makes bond WRITABLE - "
         "BeeEntry.bond had been read since Task 8 and written by nothing, so every bee was level 1 "
         "and the arrival rate and the whole `rate x t x step` economy were constant. No texture and "
         "no description: the monolith drew the picture from the item-name convention and the display "
         "name through I18NPattern, and `moon-charm` has no texture file either and none is invented"),
    # Wave 2's jelly slice, the same commit. `deferred | later` -> `migrated | 2`, and it is the
    # smaller half of the slice: the jelly's rarity ladder and its transform are portable and its
    # gifting, discovery and quest progress are not.
    #
    # `item.base.jelly.list` -> `...jelly.jellies`, on the prefix the tool had already reserved, for
    # `BssEggConfig`'s reason: the monolith's key path was STRUCTURAL (its ItemConfiguration walked
    # to the first `list` array), so `list` is replaced by a name that says what the array holds.
    #
    # All three of the monolith's payload keys are carried verbatim - `giftedChance`, `chances` and
    # `availableRarities` - and `giftedChance` is read by NOTHING, which is stated rather than
    # dropped: `star-jelly`'s is 1.0, it would gift every bee it touched, and no bee on this platform
    # can be gifted because BeeEntry has no `gifted` field and ServerBee.isGifted() is a constant
    # false. Carrying it is what lets the gifting wave find the number.
    #
    # The transform's exclusions, all four, are BssJellyTransformService's javadoc in full: the
    # gifted roll (twice per use, in the monolith), `JellyUsageSettings.requireGifted`,
    # `getDiscoveredBees`/`addDiscoveredBee`, both quest calls, and the two i18n messages.
    # `JellyUsageSettings.requiredRarity` IS ported, as a method argument, because it is decidable.
    # Task 57, the `item.base.other` family. `deferred | later` -> `partial | 57`, and PARTIAL is the
    # point: the monolith's file declares FOUR entries and exactly one of them is carried.
    #
    # `inventory.yml` is the file the tool's own `document_keys` docstring quotes as its example of a
    # key path that is NOT the directory - `item` -> `base` -> `other`, so the target is
    # `simulator.beeswarm.item.base.other` and not `...item.inventory`. `BssOtherItemConfig` binds
    # there and `configs/otherItem.yml` ships `ant-pass` alone.
    #
    # Why ONE and not four, which is a decision and not a shortcut: the composition root's rule is
    # that a service with no reader is a lie, and the same is true of a config row. `ant-pass` is the
    # only one of the four with a reader in this tree - `configs/structure.yml`'s `items: {ant-pass: 1}`
    # on the ant-pass dispenser, and the ANT_ACCESSOR press rule that spends it, both of which were
    # refusals until Task 57. `ticket` is the vending machines' currency and `ShopProductDefinition
    # .price` is a map of RESOURCE names, so there is nothing to price it with; `slime` is
    # amulet-upgrade material and nothing here reads an item name for a cost; `star-essence` has no
    # reader AND was not an `ItemName` constant in the monolith, so it was already dead upstream.
    #
    # `type: inventory` per entry -> dropped, exactly as the egg and treat rules drop theirs. The
    # monolith's TYPE_MAP key for this class was `inventory` and it is `BssOtherItem.TYPE` verbatim -
    # which is NOT this prefix's `other` tail, and the distinction is load-bearing in three places
    # (both registries, and the NamedType the plugin registers for the READ direction).
    Rule("other-item", _path_is("beeswarm/item/inventory.yml"),
         "simulator.beeswarm.item.base.other", "partial", "57",
         "1 of the monolith's 4 entries: `ant-pass`, verbatim. `item.base.other.list` -> "
         "...other.items because the monolith's ItemConfiguration walked to the first `list` array, so "
         "`list` was a structural key rather than a name; `type: inventory` is dropped and "
         "`BssOtherItem.TYPE` carries the monolith's TYPE_MAP key instead. NOT migrated because the "
         "other three (`ticket`, `slime`, `star-essence`) have no reader here - the first is priced "
         "in items and ShopProductDefinition.price is a resource map, the second is amulet-upgrade "
         "material with no consumer, and the third was not even an ItemName constant in the monolith. "
         "No display name, no description and no texture, because the monolith's inventory.yml declared "
         "none: its ItemConfiguration set `type` and `name` and drew the picture from the item-name "
         "convention and the display name through I18NPattern. Grants NO stat - InventoryItem declared "
         "no `buffs` - so the prefix stays out of ConfigResourcesTest.STAT_REFERENCING_PREFIXES"),
    Rule("jelly", _path_is("beeswarm/item/jelly.yml"),
         "simulator.beeswarm.item.base.jelly", "migrated", "2",
         "both jellies, verbatim in name, giftedChance and every chance; `type: jelly` is dropped "
         "because the prefix already says it. `chances` is a rarity LADDER the transform walks rather "
         "than samples, re-keyed by chance value exactly as the monolith's "
         "`new TreeMap<>(Comparator.comparingDouble(chances::get))` did - so RARE at chance 1.0 is the "
         "CHEAPEST rung at one jelly and MYTHIC the dearest at fifty million, which is the reverse "
         "of both the file's order and the rarity enum and is the single most mis-portable fact about "
         "a jelly. `giftedChance` is carried and read by NOTHING: no bee here can be gifted, because "
         "BeeEntry has no `gifted` field. `availableRarities` is a gate on the BEE's rarity, not a "
         "roll range, and it is the whole of why a jelly refuses an EVENT or SECRET bee. A tie in "
         "`chances` is a config defect that would silently drop a rung in the monolith and is a boot "
         "failure here"),
    # Wave 2's treat slice, and the only prefix in the tree that is a CHILD of another game's prefix.
    # `beeswarm/bee/bee.yml` and `beeswarm/bee/beeType.yml` BOTH collapse onto `beeswarm.bee` (the
    # tool's `document_keys` walks the deepest single-child chain), BssBeeTypeConfig already binds
    # there, and ConfigurationService binds one class at one prefix - so the one key of bee.yml this
    # platform can read needed a prefix of its own, `simulator.beeswarm.bee.feed`.
    #
    # `deferred | later` -> `partial | 2`, and 1 of the file's 5 keys. The other four are each named:
    #
    #   favourite-treat-multiplier: 2   ->  CARRIED, and read. A favourite treat is worth twice its
    #                                        bond, and without this number a bee colour means nothing.
    #   egg-returnable: EVENT, SECRET   ->  NOT carried, and ALREADY ported: it is
    #                                        BssEggHatchService.RETURNABLE_RARITIES, a Java constant,
    #                                        because a config copy would be a second place for the
    #                                        same two strings.
    #   favourite-food                  ->  NOT carried, and DEAD IN THE MONOLITH. Grepping the
    #                                        monolith for `avourite` returns three hits: this key, the
    #                                        BeeConfiguration field that would read it and does not,
    #                                        and the getFavouriteTreatMultiplier call. The authority is
    #                                        BssBeeColor.favoriteTreats(), the monolith's Bee.Color
    #                                        constant, and the treat wiring test asserts every name in
    #                                        it is a treat the treat prefix declares.
    #   treat-giftable (RARE, EPIC,     ->  NOT carried, and unreachable. Both are read only by the
    #     LEGENDARY) and treat-gift-       gifting path, and no bee can be gifted for the reason
    #     amount: 8000                      above, so the gate would pass and the effect would be
    #                                        invisible. The gifting wave brings them.
    Rule("bee-feed", _path_is("beeswarm/bee/bee.yml"),
         "simulator.beeswarm.bee.feed", "partial", "2",
         "1 of the file's 5 keys - `favourite-treat-multiplier: 2`, carried because a favourite treat "
         "is worth twice its bond and without it a bee colour means nothing. It needs a prefix of its "
         "own because `bee.yml` and `beeType.yml` both collapse onto `beeswarm.bee`, "
         "BssBeeTypeConfig already binds there, and ConfigurationService binds one class at one "
         "prefix - so this is the only CHILD prefix in the tree. The other 4 are named: "
         "`egg-returnable` is already `BssEggHatchService.RETURNABLE_RARITIES`; `favourite-food` is "
         "DEAD in the monolith (nothing read it - the authority is the `Bee.Color` enum constant, "
         "which `BssBeeColor.favoriteTreats` carries); and `treat-giftable` plus `treat-gift-amount` "
         "gate a gifting path that cannot fire while `BeeEntry` has no `gifted` field"),
    Rule("bee-type", _path_is("beeswarm/bee/beeType.yml"),
         "simulator.beeswarm.bee", "migrated", "2",
         "all 37 bee types, every name, colour, rarity and all three numbers verbatim; passives: "
         "(empty in the class and in every entry), abilities: (a per-bee probability roll whose "
         "consumer is the unported ServerBeeAbilityHandler) and giftedBonus: (~30 Stats only a "
         "gifted bee could read, and no bee on this platform can be gifted) are dropped, each for a "
         "stated reason. The three numbers are boxed Integer + @NotNull + @PositiveOrZero because "
         "baby carries a real `damage: 0` and a primitive cannot tell an absent key from a zero. "
         "This is what retired UnportedBeeProduction and UnportedBeeGatherAmount, the two seams that "
         "threw on every hive payout and every completed flight"),
    # Task 23. `<kind>` is a PLACEHOLDER, not a prefix, and it is the only target in this table
    # that is one. It cannot be a literal name, for three reasons that are each visible in the
    # tree:
    #
    #   * No monolith ability file declares one. All seventeen `class:` values are FQCNs
    #     (`...ability.vicious.Impale`), so nothing in the source is spelled `<kind>`.
    #   * The file -> kind map is not derivable from the path. `mark.yml` lands on
    #     `pollen-mark`, not `mark`; `celebration/easter-bunny.yml` lands on `easter-bunny`.
    #   * One file carries TWO kinds. `vicious.yml` holds two classes, and became `impale` and
    #     `shooting-spike`. `Rule.target` is one string, so seventeen files and eighteen
    #     prefixes cannot be expressed by this rule at all -- the expansion lives in
    #     configs/ability.yml, whose group comments name the file each prefix came from, and
    #     test_the_kind_placeholder_is_expanded_by_the_shipped_prefixes_and_is_not_one is what
    #     holds the placeholder to it.
    #
    # Which is why this rule has to sit ABOVE the catch-all `game`: four of the seventeen files
    # declare the BARE `hive.bee.abilities` key, and `game_target` collapses all four onto
    # `simulator.beeswarm.ability` -- a prefix no shipped file has. It is the broadest
    # `_path_under` in the table and the only rule whose target needs reading twice.
    Rule("ability", _path_under("beeswarm/bee/ability/"),
         "simulator.beeswarm.ability.<kind>", "migrated", "2",
         "all 35 abilities across 17 files, in 18 prefixes - so <kind> below is a placeholder and "
         "not a name: it is one prefix per kind, configs/ability.yml is where they are written, and "
         "mark.yml lands on `pollen-mark` and vicious.yml on two kinds at once, which is why the "
         "table cannot name one target for seventeen files. class: becomes the prefix (one bean "
         "per kind, since Jackson 3's @JsonTypeInfo lives in com.fasterxml and AGENTS.md forbids "
         "it), 4 of the 17 files shared the bare hive.bee.abilities key and are split four ways, "
         "and bearMorph.yml - the only file that used `multiplier` rather than `value` - became "
         "defaultValue * (m - 1), exact only at the stat's declared default"),
    # Task 32, the mob slice, and the first `mob`-rooted file off `later`. All NINE enemy
    # definitions - the whole of `mob.enemy` - collapse onto one prefix, which is what the
    # catch-all's game_target() already derived from them; this rule exists to move the verdict and
    # to name the drops, not to move the prefix.
    #
    # `deferred | later` -> `partial | 3`. Carried verbatim: name (six with the `%1` format suffix,
    # which is the key the map's `enemy-mob/<name>` spawn point is declared under), type, entityTypeId,
    # level, maxHealth, damage, speed, width, height, scale, respawnCooldown, saveHealth, modelPath,
    # texturePath, boundingBox and spawnArea. Dropped, each for a stated reason and none of them
    # present in the shipped `configs/mob.yml` either, so there is no Jackson unknown-property
    # quiet drop:
    #
    #   class:        ->  dropped. `Class.forName` over TexturedEnemyEntity/BedrockEnemyEntity, so
    #                      Jackson could pick a subclass per entry and the entity's NBT could write
    #                      EITHER a Bedrock model path OR a resource-pack texture. Those classes are
    #                      the mob-entity wave and do not exist here; the information class: selected
    #                      is carried by modelPath/texturePath instead. A config full of FQCNs naming
    #                      classes that are not here is worse than neither key.
    #   reward:       ->  dropped. The largest block in all nine files (scorpion.yml alone lists a
    #                      hundred modifier rolls with per-rarity weights): `List<AbstractReward>` of
    #                      BATTLE_POINTS leaderboard writes, item drops and item-modifier rolls. The
    #                      payout side is UserAttackEnemyMobEvent -> UserDefeatEnemyMobEvent ->
    #                      listeners, none ported, and nothing in this slice reads a reward. Same call
    #                      the bee-type row made dropping `passives:`.
    #   honeyReward:  ->  dropped. Declared by exactly one mob (scorpion, 1000); grepping e08774ee
    #                      for `honeyReward` returns the key and nothing that reads it.
    #
    # Three keys are CARRIED AND READ BY NOTHING (`boundingBox`, `spawnArea`, `scale`) and that is
    # recorded in the shipped file's header rather than left implicit. `spawnArea` is the load-bearing
    # one and it is why this row is `partial` rather than `migrated` in spirit: nothing on this
    # platform resolves it. The monolith's BoundingBoxDeserializer answered a name with a
    # FieldService field if one existed and otherwise a Wada world-object box, and field.yml's own
    # header says that second thing "does not exist on this platform" while twelve of the sixteen
    # fields are deferred - so six of the nine names (spider, mushroom, pineapple, blueflower, rose,
    # cactus) name a field that is not ported and three (cavebear, kingbeetle, stumpsnail) name
    # boxes nothing reads. There is therefore NO SOURCE OF MOBS on this platform, which is why no
    # ServerBeeAttackHandler is registered; see EnemyMobService's class comment.
    Rule("mob", _path_is("beeswarm/mob/spider.yml", "beeswarm/mob/cave-bear.yml",
                         "beeswarm/mob/king-beetle.yml", "beeswarm/mob/ladybug.yml",
                         "beeswarm/mob/mantis.yml", "beeswarm/mob/rhino-beetle.yml",
                         "beeswarm/mob/scorpion.yml", "beeswarm/mob/snail.yml",
                         "beeswarm/mob/werewolf.yml"),
         "simulator.beeswarm.mob", "partial", "3",
         "all 9 enemy definitions verbatim in name, type, entityTypeId, level, maxHealth, damage, "
         "speed, size, scale, respawnCooldown, saveHealth and box; `class:` becomes the "
         "modelPath/texturePath pair it selected, and `reward:` plus `honeyReward:` are dropped "
         "(no ported consumer, and absent from the shipped file so there is no Jackson "
         "unknown-property quiet drop). boundingBox, spawnArea and scale are carried and read by "
         "NOTHING yet - spawnArea resolves to nothing on this platform at all, which is why no "
         "mob can spawn and no ServerBeeAttackHandler is registered"),
    # ---- Wave 3 / 4: platform prefixes owned by later waves ----------------------------
    # Task 34, the donate slice. TWO rules, because the two files answer different questions and the
    # previous single rule was wrong in a way worth recording: it said "the monolith's prices are
    # per-transaction-category and unbindable here", and they are not. `price` is `Map<count, price>`
    # in BOTH files - `{1: 25, 10: 189, 100: 1669}` means ten for 189 - and `category` is a
    # `ru.cristalix.core.invoice.TransactionCategory` in BOTH, the same enum class, so every value
    # binds. Read off the resolved plugin jar: `DonateProductProperties.price` is
    # `Map<Integer,Integer>` with @NotEmpty and @Min(1)/@Max(20000) on the type arguments.
    #
    # What is genuinely NOT portable is named rather than summarised: the price-tier UI, the
    # per-product image paths, the i18n keys and the category grouping were all part of the monolith's
    # own menu and are the platform's here.
    Rule("donate-catalogue", _path_is("sprukkit/core/donate.yml"),
         "simulator.donate", "migrated", "3",
         "35 of the monolith's 62 products, at its own prices key by key: 5 perks, 3 special items, "
         "8 legendary modifier crates, 3 certain eggs, 3 VIP periods, 12 boosters and honey (whose "
         "price KEYS are amounts of honey, because the monolith's listener did "
         "`addHoney(gamePlayer, event.getAmount())`). The other 16 are excluded with a reason each in "
         "configs/donate.yml's header - modifier-slot and the two storage perks grant nothing, the "
         "two booster packs are a list shape no processor has, six have no GameObject here, stardust "
         "has no simulator.resource, and the three battle-pass products ride the tower socket rather "
         "than a DonateProcessor. `globalDiscount: 0` is the monolith's own"),
    # `deferred`, not `dropped`, and the difference matters. `dropped` means the platform supersedes
    # a PREFIX and this project's content must not leak into the tree under it - the guard is
    # test_dropped_only_names_platform_superseded_prefixes plus a value-leak check. The menu file is
    # neither: it is presentation with no prefix of its own, and its product ids and prices are
    # SUPPOSED to match the shipped tree, because it reaches them through Spring placeholders
    # (`${sprukkit.core.donate.items.honey_speed.price.1}`). Marking it `dropped` would make the leak
    # guard fire on exactly the values the migration is supposed to carry. So it keeps the tool's
    # existing idiom for "the platform binds this and we carry none of it" - the same wording the
    # `wada` rule below uses - with the wave set to 3 because this is the slice that decided it.
    Rule("donate-menu", _path_is("sprukkit/wada/menu/donate-menu.yml"),
         "simulator.donate", "deferred", "3",
         "the monolith's donate MENU: five categories, a `type: dropDown` tier picker per product, a "
         "per-item image path and an i18n key. Deferred with nothing carried, because the platform "
         "binds the whole thing - `RequestDonateProductPayload`, `BuyDonateProductPayload`, "
         "`GetDonatePurchaseStatePayload` and `DonateButton` are simulator-core's - and the price "
         "tiers it reads are the `price` map the catalogue rule migrated. No wave will port this "
         "file; it is `deferred` because that is the status the tool has for platform-bound content"),
    Rule("leaderboard", _path_is("sprukkit/wada/board.yml"), "simulator.leaderboard", "deferred", "4",
         "roots at both sprukkit.board and sprukkit.wada"),
    Rule("wada", _path_under("sprukkit/wada/menu/", "sprukkit/wada/npc/", "sprukkit/wada/nametag.yml",
                             "sprukkit/sound.yml", "sprukkit/core/spectate.yml"),
         "wada.*", "deferred", "4",
         "a wada.* platform prefix; deferred, with the content the platform binds"),
    # Task 37, the structure slice. SIX files for TEN structures, and every one of them declared the
    # bare key `structure`, so one list on one prefix is the only shape that can hold them - and the
    # monolith's own StructureConfiguration proves the collision was live: it walked one `structure`
    # array and built Map<String, Structure> keyed by id, so of the last file merged only its three
    # converters survived. Same collision shape as the armour's four files on
    # item.shopItem.armor.bag.list and the amulet's five on beeswarm.amulet.amulets, and the same
    # fix: one target, all ten entries.
    #
    # What the slice re-keyed, all of it load-bearing:
    #   class: -> type:
    #     The monolith did Class.forName(jsonObject.get("class").getAsString()) and cast the result.
    #     A typo there threw ClassNotFoundException at boot; `type:` is an enum member, so a typo is
    #     a binding failure naming the six valid values.
    #   name: DROPPED - and it was ALREADY DEAD. All ten entries declared it and not one of the six
    #     monolith constructors took a name; the family key was hardcoded in each super(...) call and
    #     the monolith's mapper swallowed the unknown property. It is StructureType.getName() now.
    #   location: -> point:
    #     `location: "booster-red"` was always a map POINT NAME and never a location - the monolith's
    #     LocationDeserializer turned it into a Bukkit Location via
    #     GameWorldService.getUniquePointLocation(name), which hid the fact. Calling it `point` is
    #     what keeps the config free of Bukkit, and it is why the structure family needs no world
    #     identity at all.
    #   answer: DROPPED - the answers were Russian localization KEYS
    #     (beeswarm.structure.answer.start / .use / .open / .use-for) rendered only inside a Wada
    #     Dialog. This project has no i18n layer and builds no client, so there is no reader.
    #   items: (dispenser) and the blender's fifteen recipes DROPPED - one reader each
    #     (RewardService.reward and BlenderService.craft), and neither subsystem is ported. Carrying
    #     the data would be a field nothing reads, which is the lie GameServices exists to prevent.
    #
    # `cooldownSeconds:` is stated on every entry, where five of the six kinds had a Java literal and
    # the sixth - the dispenser, whose only cooldown the monolith read from its own `cooldown: "pt2h"`
    # - has no default at all and a named startup failure if the key is left out.
    #
    # The retyping question this family was asked to check comes out clean and for an unusual reason.
    # The booster's one buff is the monolith's `new PercentageStat(StatName.POLLEN, 1)` against a
    # simulator.stat that declares POLLEN `flat` - the usual mismatch - but it is built in JAVA, not in
    # this file, so there is nothing here for a STAT_TYPE_OVERRIDES row to fix. It became a FlatStat
    # in BoosterStructure, and - unlike booster.yml, whose twelve rows carry `monolith value - 1.0`
    # - the value is NOT adjusted: BssEffectMap.fieldBoost sums getValue() raw and PollenManager
    # multiplies by `1 + fieldBoost`, so the `+1` is at the read site in both worlds. Subtracting 1.0
    # here would halve the booster from 2x to 1x, and that is the most likely way to get it wrong.
    #
    # The monolith's SEVENTH structure file, structure.yml, is NOT this rule: it declares only
    # `game.world.uniqueBoundingBoxes` and its boxes came from the Wada registry. That is the
    # `bounding-boxes` rule below and it stays deferred to wave 4.
    Rule("structure", _path_is("beeswarm/structure/antAccessor.yml", "beeswarm/structure/blender.yml",
                               "beeswarm/structure/booster.yml", "beeswarm/structure/dispenser.yml",
                               "beeswarm/structure/instantConverter.yml",
                               "beeswarm/structure/sprout-summoner.yml"),
         "simulator.beeswarm.structure", "migrated", "3",
         "all ten structures across 6 files that ALL declared the bare key `structure` - a monolith "
         "key collision, since only the last file merged survived StructureConfiguration's own walk; "
         "class: becomes an enum type:, name: and answer: are dropped (the first was already dead "
         "and the second has no reader without a dialog), location: becomes point: because it was "
         "always a map point name, and the dispenser's items and the blender's recipes are dropped "
         "with their unported subsystems. The dispenser is the one kind with no default cooldown, "
         "because the monolith read its only one from its own entry. One of the six kinds has a "
         "ported press rule and five answer RULE_NOT_PORTED with the missing link named. The one "
         "retyped buff - the booster's POLLEN, a FlatStat built in Java and NOT adjusted by "
         "booster.yml's minus 1.0 - is not in this file at all, so no STAT_TYPE_OVERRIDES row was "
         "added and required_stat_names is still 50. structure.yml is the deferred bounding-boxes "
         "rule, not this one"),
    # Task 54, the sprout system. `deferred | later` -> `migrated | 54` for all EIGHT files, and
    # they are ONE prefix: the monolith declared the bare key `sprout` on sprout.yml AND on each of
    # the seven kind files, so this is the same one-key-many-files shape as the ten structures and
    # the seventeen amulets above. One ConfigSupplier<SproutConfig> holds both halves, the weights
    # and the two durations on one side and `sprout.type.<kind>` on the other, which is why `type:`
    # becomes `types:` - `type` is the discriminator key on the platform's reward config and this
    # map's values are not rewards.
    #
    # The eight monolith files are verbatim for every min, max and probability: 7 kinds, 15 fields
    # each, 297 drop rows, 26 distinct item names. Two re-keyings and nothing else: `pt8m`/`pt15m`
    # become PT8M/PT15M (Jackson reads java.time.Duration as ISO-8601 where Spring read the
    # shorthand), and each row's `type: "ITEM"` is dropped - all 297 said it, and a sprout drop is
    # a game object by construction. Each kind's redundant `name:` goes too.
    #
    # The `parent:` chain, the per-field `itemDrop` merge and the min > max row are all CARRIED and
    # all three are load-bearing; SproutTables' class comment is the argument for each.
    #
    # sprout-structure.yml is NOT this rule. It declares `game.world.uniqueBoundingBoxes` and its
    # boxes came from the Wada registry, so it stays on the deferred `bounding-boxes` rule below -
    # which is why this rule's matcher names eight files and not nine.
    Rule("sprout", _path_is("beeswarm/sprout/sprout.yml", "beeswarm/sprout/common-sprout.yml",
                            "beeswarm/sprout/rare-sprout.yml", "beeswarm/sprout/epic-sprout.yml",
                            "beeswarm/sprout/legendary-sprout.yml",
                            "beeswarm/sprout/emerald-sprout.yml", "beeswarm/sprout/gummy-sprout.yml",
                            "beeswarm/sprout/moon-sprout.yml"),
         "simulator.beeswarm.sprout", "migrated", "54",
         "all 8 files onto one prefix, because all 8 declared the bare key `sprout`; every min, max "
         "and probability verbatim across 7 kinds, 15 fields and 297 drop rows. `type` becomes "
         "`types` (it is the platform's reward discriminator and these values are not rewards), "
         "`pt8m`/`pt15m` become PT8M/PT15M for Jackson, every row's `type: ITEM` is dropped and so is "
         "each kind's redundant `name`. The parent chain, the per-field itemDrop merge and the one "
         "min > max row are all carried - SproutTables has the argument for each, including the "
         "quirk that a kind with no descendants never sees its own top-level rows. TWELVE of the 26 "
         "item names are not GameObjects in this build and only 10 of the 105 kind/field pairs pay "
         "anything as a result; the tables are carried unchanged and the rule is that one unknown "
         "name refuses a whole table. sprout-structure.yml stays on the deferred bounding-boxes "
         "rule - it is the Wada registry, not this one"),
    # Task 38, the flame and the bubble. `deferred | later` -> `migrated | 3` for both, and the
    # prefix is the one the `game` catch-all would have derived anyway - the monolith's two files
    # declare the bare `beeswarm.flame` and `beeswarm.bubble` key paths, so GAME_ROOTS maps them to
    # the same two strings. So these two rules exist to move the verdict and nothing else, exactly
    # as the badge rule above does.
    #
    # Everything in both files is carried verbatim, and the two are NOT interchangeable: their
    # `pollen-per-color` maps are mirror images (a flame pays RED 4 / WHITE 2 / BLUE 1, a bubble
    # RED 4 / WHITE 6 / BLUE 8), their `patches-collect` values reach different distances through
    # the same `PatchUtil.getSurroundingPatches` arithmetic (9 is a perfect square and is a radius-1
    # disc of five blocks; 29 is not and is thirteen plus four at distance three), and only a
    # bubble has a GIFT term (`gifted-blue-bee-multiplier`), which the flame's bean has no key for
    # while having two of its own instead (`red-bee-multiplier`, `gifted-red-bee-multiplier`).
    #
    # The retyping this family was asked to check is real and is the ONE stat in either file.
    # `flame.yml`'s `flame-heat.buffs` was COMMENTED OUT in the monolith, so the two buffs came from
    # a Java field initialiser as `new PercentageStat(RED_POLLEN, 0.1F)` and
    # `new PercentageStat(BEE_ATTACK, 0.02F)` - and simulator.stat declares BOTH names `flat`, so a
    # literal port would have granted nothing at all: Stat.canMerge compares getClass() and
    # SimulatorPlayer.getStatValue has no else branch. They are written out here as `type: flat`
    # (which the monolith's own commented block got wrong in the other direction - it wrote
    # `value: 0.1` under a `percentage` type), the numbers are unchanged because FlatStat and
    # PercentStat both hold a bare double, and simulator.beeswarm.flame is now in
    # ConfigResourcesTest's STAT_REFERENCING_PREFIXES so a drift fails the build.
    #
    # The flame's red-bee pair belongs to a second spawn path whose producer was
    # PlayerCollectPollenGatheringFlameEventListener on PlayerCollectPollenEvent, and that event is
    # fired from INSIDE PollenManager.collectPollen - the pollen-and-money path - which is why three
    # slices carried these two keys with no reader and refused to invent one. They are READ now:
    # PollenManager fires the notification as a flattened Consumer<PollenCollection> on that exact
    # line, FlameCollectPollenListener is composed into it by the composition root, and
    # FlameService.spawnFlame(User, FieldPosition) sums red-bee-multiplier over every RED bee the
    # player owns. gifted-red-bee-multiplier is read and never applied, because
    # ServerBee.isGifted() is a constant false.
    #
    # TWO re-keyings, and between them they touch every key in both files:
    #
    #   kebab -> camel. `pollen-per-color`, `patches-collect`, `gather-spawn-probability`,
    #     `red-bee-multiplier`, `gifted-red-bee-multiplier`, `bee-level-multiplier`, `flame-heat`
    #     and `gifted-blue-bee-multiplier` all become camelCase. Spring bound both spellings;
    #     this platform binds beans through Jackson, whose naming here is camelCase, and every
    #     other game config in configs/ already is - `maxAmount` was the monolith's own camel case
    #     even between kebab siblings, which is why it is the one key here that is not a re-keying.
    #   Duration shorthand -> ISO-8601. `lifetime: 4s` becomes `PT4S` and `duration: 3s` becomes
    #     `PT3S`. Spring's relaxed Duration binding read `4s`; Jackson reads java.time.Duration,
    #     which parses ISO-8601 and nothing else - the same spelling configs/event.yml's `PT1H`
    #     already uses. Same four seconds, same three seconds.
    Rule("flame", _path_is("beeswarm/flame.yml"),
         "simulator.beeswarm.flame", "migrated", "3",
         "all nine keys, unchanged. This is the only GAME prefix that grants a stat - flame-heat's "
         "two buffs, which the monolith shipped COMMENTED OUT and which therefore came from a Java "
         "field initialiser typed `percentage` against a simulator.stat that declares RED_POLLEN "
         "and BEE_ATTACK `flat`; written out as `type: flat` here, unchanged in value, because "
         "Stat.canMerge compares getClass() and a mismatched class is dropped with no log and no "
         "throw. The flame's red-bee-multiplier and gifted-red-bee-multiplier were carried and read by "
         "nothing for three slices - their spawn path's producer needs PlayerCollectPollenEvent, which "
         "the then-frozen PollenManager never fired - and both now have a reader, because PollenManager "
         "fires that notification as a flattened Consumer<PollenCollection> on its own exact line; "
         "gifted-red-bee-multiplier is still never applied, because ServerBee.isGifted() is a constant "
         "false. Two more re-keyings and neither changes a number: `lifetime: 4s` "
         "and `duration: 3s` become PT4S and PT3S, because Spring's relaxed Duration shorthand does "
         "not parse here and configs/event.yml's PT1H already shows the spelling that does; and "
         "`buffs`, which the monolith wrote as a MAP keyed by stat name whose values repeated that "
         "name, becomes the LIST of {type, name, value} every other stat-granting config in configs/ "
         "is, so there is exactly one place a buff's name comes from"),
    Rule("bubble", _path_is("beeswarm/bubble.yml"),
         "simulator.beeswarm.bubble", "migrated", "3",
         "all six keys, unchanged, and none of them a stat - so this prefix is deliberately NOT in "
         "ConfigResourcesTest's STAT_REFERENCING_PREFIXES, since that test fails a listed prefix "
         "yielding zero references. The mirror image of flame.yml's pollen-per-color and a much "
         "wider patches-collect (29 is not a square, so it is a radius-2 disc of thirteen plus four "
         "axis blocks at distance three, against a flame's five). gifted-blue-bee-multiplier is "
         "carried and never applied because ServerBee.isGifted() is a constant false; no "
         "spawn-probability-multiplier key is here either, because that is a phenomenon-side field "
         "carried on BubbleService at 1. lifetime 4s is the only key not verbatim: it becomes PT4S, "
         "because Spring's relaxed Duration shorthand does not parse here and configs/event.yml's "
         "PT1H already shows the spelling that does"),
    # ---- Wave 3, slice 8: the phenomenon system ----------------------------------------------------------------
    # FOUR prefixes in ONE file, for the reason configs/ability.yml holds eighteen: the monolith's own
    # key paths were `beeswarm.phenomenon` for the picker and `beeswarm.phenomenon.<id>` for each
    # declaration, and `ConfigurationService.registerConfig` binds one class at one prefix. They share
    # configs/phenomenon.yml, exactly as the eighteen abilities share configs/ability.yml.
    #
    # `goo-slime` is deliberately NOT here and stays `deferred`: all four of its numbers are spawn
    # parameters for a subsystem that does not exist (NMS slime entities painting goo through a
    # GooService, kept alive across chunk unload by two Bukkit chunk listeners), so there is no bean
    # to bind and nothing for a bound bean to be read by. Its id and its 0.3 weight stay in
    # `phenomenon.yml`'s probability map, and PhenomenonService filters it out of the picker with a
    # warning rather than deleting a number.
    Rule("phenomenon", _path_is("beeswarm/phenomenon/phenomenon.yml"),
         "simulator.beeswarm.phenomenon", "migrated", "3",
         "both keys verbatim: the four relative weights (rain 0.5, draught 0.5, goo-slime 0.3, "
         "snow 0.25, summing to 1.55 because ProbabilityMap normalises and a weight is a ratio and "
         "not a percentage) and period 15m, which becomes PT15M because Spring's relaxed Duration "
         "shorthand does not parse here. TWO OF THE FOUR IDS HAVE NO HANDLER in this build - snow "
         "needs a FlowerIceStateData in the frozen field/ package, goo-slime needs NMS slimes - so "
         "the service filters them out of its picker and warns once naming them; that is a deliberate "
         "divergence from the monolith, where every configured phenomenon had a handler and a "
         "literal port of its conflict loop made STARTING A DRAUGHT THROW, because draught's "
         "conflictingPhenomenons names snow. Grants NO stat: the monolith's per-phenomenon effect: "
         "blocks are not carried, because there is no global-effect registry on this platform and "
         "effect/ is frozen, so this prefix is deliberately absent from "
         "ConfigResourcesTest's STAT_REFERENCING_PREFIXES"),
    Rule("draught", _path_is("beeswarm/phenomenon/draught.yml"),
         "simulator.beeswarm.phenomenon.draught", "migrated", "3",
         "all three keys, one re-keying: `conflicting-phenomenons` and `flame-lifetime-multiplier` "
         "become camelCase, and duration 10m becomes PT10M. flameLifetimeMultiplier 2 is the number "
         "that finally writes FlameService.setLifetimeMultiplier - the writer slice 38 left missing - "
         "and it is applied at SPAWN, so a flame born during a draught is serviced by eight sweeps "
         "of FlameService.tick instead of four. NOT carried: the effect: block's four buffs (no "
         "global-effect registry), waterStateService/iceStateService.setEnabled(false) (no such flag "
         "exists), and BiomeUtil.changeBiome over +-250 blocks, which is an NMS v1_12_R1 biome-array "
         "write whose stop half overwrote the region with PLAINS and would permanently destroy the "
         "map's own biome"),
    Rule("rain", _path_is("beeswarm/phenomenon/rain.yml"),
         "simulator.beeswarm.phenomenon.rain", "migrated", "3",
         "all three keys, the draught's two re-keyings again. bubbleSpawnProbabilityMultiplier 1.8 "
         "is the number that writes BubbleService.setSpawnProbabilityMultiplier, the other writer "
         "slice 38 left missing. Rain is the only phenomenon with THREE ported effects: the bubble "
         "chance, `world.setStorm(true)` over every game world (the only client-visible part needing "
         "no mod), and FlowerWaterStateData on EVERY flower for the duration, which shortens each "
         "flower's regrowth period from 10_000 to 7_000 ms through FlowerBlock.getNextIncrease(). "
         "READ THIS: that WET state is never removed, because the state-removal sweep was not "
         "ported and FlowerBlock has no removeState, so the first rain leaves every flower in the "
         "game regrowing 43% more often permanently - and a phenomenon starts on the first sweep, "
         "five seconds after boot. NOT carried: the effect: block's three buffs"),
    Rule("snow", _path_is("beeswarm/phenomenon/snow.yml"),
         "simulator.beeswarm.phenomenon.snow", "migrated", "3",
         "both keys, `conflicting-phenomenons` re-keyed to camel and 5m to PT5M. Registered with NO "
         "CONSUMER, which is the fourth case of a convention this module already follows three "
         "times (simulator.beeswarm.mob, simulator.beeswarm.structure, simulator.beeswarm.bee.feed): "
         "a config that binds and validates at boot is a file whose typo is a startup failure. What "
         "is missing is the HANDLER, and its two effects are each refused: the BiomeUtil biome "
         "rewrite for the reason the draught's is, and iceStateService.freeze, which needs a "
         "FlowerIceStateData in the frozen field/ package. What would be left is world.setStorm, and "
         "vanilla renders RAIN for a storm on a temperate biome - a phenomenon announced as snow that "
         "rains is worse than one that does not happen. Its 0.25 weight stays in phenomenon.yml and "
         "is filtered out of the picker. NOT carried: the effect: block's two buffs"),
    # Task 56, the ant challenge. `deferred | later` -> `migrated | 56`, on the ONE file the monolith
    # put under the bare `challenge.ant` key. The reserved target already had the `.ant`, because
    # `document_keys` walks the key path and this file declared `challenge.ant` - so
    # `simulator.beeswarm.challenge.ant` is a CHILD prefix with no parent, the same shape as
    # `simulator.beeswarm.phenomenon.draught`.
    #
    # Everything in the file is carried verbatim: `duration 5m` -> `PT5M` (Jackson reads
    # java.time.Duration as ISO-8601 and Spring's relaxed shorthand does not parse), `lawnmowerRound 6`,
    # `requirementPerRound 2000`, all FIVE wave keys with their thirteen ant counts, and all five
    # reward bands with their eighteen rows. `type:` is dropped from every row - the eighteen rows said
    # `ITEM` or `AMULET` and both are a GameObject on this platform, so there is nothing left to select
    # between, exactly as `configs/sprout.yml` dropped its own 297.
    #
    # The amulet rows are the interesting ones: they stated NO min, NO max and NO probability, which is
    # the monolith's `Reward.min = 1` default plus its `getProbability()` zero-means-one sentinel. So
    # `AntChallengeConfig` fills min 1, max 1 and probability 1.0 for them, and the file writes all
    # three out rather than relying on the defaults, because a row whose meaning depends on a sentinel is
    # worth writing down.
    #
    # NOT carried: the `antsJson` map, which a `@Autowired` setter filled with
    # `Class.forName(...).getAsString()` over the ant entity classes and stored as raw GSON JsonObjects.
    # Those classes (RegularAnt, FireAnt, FlyingAnt, AimingAnt, ArmyAnt, GiantAnt, CollidableAnt,
    # Lawnmower and their NBT-carrying entities) are not ported, and the NAMES they were keyed by are
    # the six ant kinds in `waves:` - which are carried.
    #
    # `antField` and `lawnmowerArea` are not config on this platform at all: the monolith computed them
    # in a setter from `fieldService.getField("ant")`, and `AntChallengeService` reads the same
    # `configs/field.yml` entry instead.
    #
    # `waves` and `lawnmowerRound` are carried with NO reader, which is the finding rather than an
    # oversight: `AntChallengeStartRoundMobEventListener` and `LawnmowerMovementScheduled` are the two
    # that read them and neither is ported, because nothing spawns the ant mobs and no `spawnArea`
    # resolves. They are carried because they are the two numbers the mob-entity wave needs verbatim.
    #
    # Grants NO stat: every reward row is an ITEM or an AMULET, never a Stat leaf, so
    # `simulator.beeswarm.challenge.ant` must stay OUT of
    # `ConfigResourcesTest.STAT_REFERENCING_PREFIXES` - a listed prefix that yields zero references is
    # a build failure rather than coverage.
    Rule("challenge", _path_is("beeswarm/challenge/ant.yml"),
         "simulator.beeswarm.challenge.ant", "migrated", "56",
         "the one monolith file under the bare `challenge.ant` key, on the CHILD prefix the tool had "
         "already reserved; 5m -> PT5M and `type:` dropped from all 18 reward rows because both ITEM "
         "and AMULET are a GameObject here. Every number verbatim: lawnmowerRound 6, "
         "requirementPerRound 2000, five wave keys with their 13 counts, five reward bands with 18 "
         "rows. The 5 amulet rows state no range and no probability, which is the monolith's min=1 "
         "default and its getProbability() zero-means-one sentinel, so min/max/probability are written "
         "out as 1/1/1.0. NOT carried: `antsJson`, which a setter filled with Class.forName over ant "
         "entity classes that do not exist and held as raw GSON JsonObjects - the NAMES it keyed are the "
         "six ant kinds in `waves`, and those are carried; and antField/lawnmowerArea, which the "
         "monolith derived from fieldService.getField('ant') and AntChallengeService reads from "
         "configs/field.yml instead. `waves` and `lawnmowerRound` are carried with NO reader: their only "
         "readers are the mob spawn listener and the lawnmower task, neither ported because nothing "
         "spawns ants. Grants NO stat, so the prefix stays out of "
         "ConfigResourcesTest.STAT_REFERENCING_PREFIXES"),
    # Task 63, the celebration slice. `deferred | later` -> `migrated | 63`, and it is the FOURTH of
    # the eleven `deferred | later` files the ant-challenge slice left behind that now has a
    # subsystem on this platform - and the first of them that was never an arena event at all.
    #
    # The target is the migration tool's OWN already-reserved prefix, verbatim: this file declared the
    # key path `beeswarm.celebration.easter`, the tool derives a target from a file's key path, so
    # `simulator.beeswarm.celebration.easter` was already reserved and nothing had to be invented.
    #
    # Three keys, three values, and NO re-keying of any of them - the monolith wrote `name`,
    # `startDate` and `endDate` in camelCase and this platform binds camelCase. The two
    # `@DateTimeFormat(iso = ISO.DATE)` annotations that used to sit on the dates are gone with
    # nothing replacing them: Jackson reads java.time.LocalDate as ISO-8601, which is what ISO.DATE
    # told Spring to read too. The values stay quoted because the monolith quoted them.
    #
    # Grants NO stat, so the prefix stays OUT of
    # `ConfigResourcesTest.STAT_REFERENCING_PREFIXES` - it holds a name and two dates and no Stat
    # leaf anywhere, and the certain egg the celebration PAYS is a GameObject that
    # `BssCertainEggConfig` generates from `simulator.beeswarm.bee` rather than from any file.
    #
    # THE DATES ARE IN THE PAST (`2025-04-19` to `2025-05-04`), which is why `migrated` and not
    # `partial`: every value the file declared is carried, and the window having closed is the
    # monolith's own state rather than anything left behind. It is also why
    # `CelebrationService` takes a clock - with the real calendar no branch of the sweep is reachable,
    # so the test that proves the window opens on the day AFTER `startDate` has to inject a date.
    Rule("celebration", _path_is("beeswarm/celebration/easter.yml"),
         "simulator.beeswarm.celebration.easter", "migrated", "63",
         "name `easter` and the two dates, verbatim and unquoted-safe; no key re-keyed and no "
         "@DateTimeFormat survives because Jackson reads ISO-8601 LocalDate itself. Grants NO stat, "
         "so the prefix is out of ConfigResourcesTest.STAT_REFERENCING_PREFIXES. THE SHIPPED WINDOW "
         "CLOSED IN MAY 2025 and is carried unchanged, so the subsystem is dormant on a server "
         "started today and an operator moves the dates; that is also why CelebrationService takes "
         "an injected clock, because with the real calendar no branch of its sweep is reachable"),
    # ---- Later: no prefix at all, because the subsystem does not exist ------------------
    Rule("bounding-boxes", _path_is("beeswarm/structure/structure.yml", "beeswarm/sprout/sprout-structure.yml",
                                     "beeswarm/item/equipable/sprinkler/sprinkler-structure.yml"),
         "simulator.beeswarm.world.boxes", "deferred", "4",
         "17 bounding-box ids, and the boxes themselves came from the Wada registry -- "
         "this is the evidence that field geometry was never in config"),
    Rule("game", _path_under("beeswarm/"), None, "deferred", "later",
         "no registered prefix: the subsystem this configures does not exist on this platform yet"),
)

RULES_BY_ID = {rule.rule_id: rule for rule in RULES}


def spring_profiles(document: Any, source: str) -> tuple[str, ...]:
    """The Spring profiles that activate a file, translated to this platform's names.

    Spring's ``spring.config.activate.on-profile: "dev,test,prod"`` becomes a
    ``profiles:`` block here, because ``ConfigurationService.setProfiles`` reads
    ``PROFILE`` out of the environment and merges only the matching blocks.
    """
    activate = document.get("spring", {}) if isinstance(document, dict) else {}
    if not isinstance(activate, dict):
        return ()
    activate = activate.get("config", {})
    if not isinstance(activate, dict):
        return ()
    activate = activate.get("activate", {})
    if not isinstance(activate, dict):
        return ()
    raw = activate.get("on-profile")
    if raw is None:
        # sprukkit-<profile>.yml names its profile in the file name instead.
        stem = source.rsplit("/", 1)[-1].removesuffix(".yml")
        for profile in ("dev", "test", "prod"):
            if stem.endswith("-" + profile):
                return (profile,)
        return ()
    return tuple(part.strip() for part in str(raw).split(",") if part.strip())


def placeholders(text: str) -> tuple[str, ...]:
    """Every ``${...}`` in a file, as a name, deduplicated and sorted."""
    found = {match.group(1) for match in PLACEHOLDER_PATTERN.finditer(text)}
    return tuple(sorted(found))


def classify(source: str, text: str) -> Record:
    """Map one monolith file to its platform prefix and verdict."""
    document = parse_yaml(text, source)
    keys = document_keys(document, source)
    # " + " rather than " | " because this string lands in a markdown table cell, where a
    # pipe would close the cell.
    monolith_key = " + ".join(keys) if keys else "(empty document)"
    profiles = spring_profiles(document, source)
    found = placeholders(text)
    for rule in RULES:
        if not rule.matches(source):
            continue
        target = rule.target
        if target is None and rule.rule_id == "game":
            if len(keys) != 1:
                raise MigrationError(
                    f"{source}: a game-side file must hold exactly one key path to be re-keyed, "
                    f"and this one holds {keys}. Give it a rule of its own."
                )
            target = game_target(keys[0])
        return Record(
            source=source,
            rule=rule.rule_id,
            monolith_key=monolith_key,
            target=target or "—",
            status=rule.status,
            wave=rule.wave,
            note=rule.note,
            profiles=profiles,
            placeholders=found,
        )
    raise MigrationError(
        f"{source}: no classification rule matched. Add one to RULES; an unclassified file is a "
        f"silently skipped subsystem, which is the failure mode this table exists to prevent."
    )


# --------------------------------------------------------------------------------------
# Stat migration
# --------------------------------------------------------------------------------------

#: The monolith's ``type`` -> this platform's. ``percentage`` becomes ``percent`` and
#: ``countable`` becomes ``flat``; ``progressive`` has no platform counterpart at all,
#: because ``StatDefinitionMixin``'s ``@JsonSubTypes`` lists only the first two and does
#: not consult ``Stat.REGISTRY``. That is why a name the monolith called ``progressive``
#: still needs a hand-chosen type here.
MONOLITH_TYPE_TO_PLATFORM = {"percentage": "percent", "countable": "flat", "progressive": None}

#: The names where the mechanical mapping is wrong, and what they are instead.
#:
#: Each row is a *review decision*, not a mechanical one, and each is defensible only
#: against a sibling the monolith also declared:
#:
#:   MOB_RESPAWN_TIME, BOND_TREATS  the monolith called these ``percentage`` but their
#:       siblings SOUL_COUNT and SPRINKLER_COUNT are ``countable``, and the defaults
#:       (0 seconds, 1 treat) are amounts, not fractions.
#:   BEE_COLORLESS_ATTACK / BEE_RED_ATTACK / BEE_BLUE_ATTACK  the same quantity as
#:       BEE_ATTACK, split by colour. BEE_ATTACK is ``flat`` here (it is damage per
#:       bee), so a differently-typed sibling would fail ``Stat.canMerge`` and drop
#:       the bonus silently.
#:   DEFENSE  the monolith's ``progressive``, whose ``max-values`` cap of 0.9 is the
#:       shape of a fraction -- the same shape as CRITICAL_CHANCE's 0.8 cap.
STAT_TYPE_OVERRIDES = {
    "MOB_RESPAWN_TIME": "flat",
    "BOND_TREATS": "flat",
    "BEE_COLORLESS_ATTACK": "flat",
    "BEE_RED_ATTACK": "flat",
    "BEE_BLUE_ATTACK": "flat",
    "DEFENSE": "percent",
}

#: Player-facing text for the migrated names. The monolith's ``stats.yml`` carried no
#: display metadata at all -- it was a numbers file keyed by name -- so these strings and
#: their texture paths are INVENTED, not migrated. They are the least trustworthy thing
#: in the generated file and the first thing a text pass should fix.
STAT_DISPLAY = {
    "MOB_RESPAWN_TIME": ("§7Время возрождения моба", "§7Сколько секунд ждать, пока моб появится снова"),
    "LOOT_LUCK": ("§eУдача добычи", "§7Насколько щедрее выпадает добыча"),
    "BOND_TREATS": ("§6Связь", "§7Сколько конфет тратится на одну связь с пчелой"),
    "BEE_ABILITY_RATE": ("§bСкорость способностей", "§7Насколько быстрее пчела применяет способности"),
    "QUEST_PROGRESS": ("§aПрогресс заданий", "§7Доля задания, которая засчитывается сразу"),
    "JUMP_POWER": ("§fПрыгучесть", "§7Насколько выше прыгает пчела"),
    "DEFENSE": ("§9Защита", "§7Доля урона, которую пчела поглощает"),
    "BEE_COLORLESS_ATTACK": ("§fАтака пчелы (бесцветная)", "§7Сколько урона наносит одна бесцветная пчела"),
    "BEE_RED_ATTACK": ("§cАтака пчелы (красная)", "§7Сколько урона наносит одна красная пчела"),
    "BEE_BLUE_ATTACK": ("§9Атака пчелы (синяя)", "§7Сколько урона наносит одна синяя пчела"),
    "PATCHES_COLLECT": ("§eСбор заплаток", "§7Сколько заплаток даёт один взмах сачком"),
    "TOOL_SPEED": ("§7Скорость инструмента", "§7Насколько быстрее работает инструмент"),
    "SOUL_COUNT": ("§5Душ", "§7Сколько душ нужно для следующего уровня"),
    "SPRINKLER_COUNT": ("§bРазбрызгиватели", "§7Сколько разбрызгивателей работает одновременно"),
    "SPRINKLER_RADIUS": ("§bРадиус разбрызгивателя", "§7На сколько блоков разбрызгиватель бьёт"),
    "SPRINKLER_RATE": ("§bЧастота разбрызгивателя", "§7Как часто разбрызгиватель срабатывает"),
}


def monolith_stats(document: Any, source: str) -> dict[str, Any]:
    """``name -> {default, max, monolithType}`` from the monolith's ``stats.yml``."""
    stat = document.get("beeswarm", {}).get("stat") if isinstance(document, dict) else None
    if not isinstance(stat, dict):
        raise MigrationError(f"{source}: no beeswarm.stat block")
    defaults = stat.get("default-values") or {}
    maxima = stat.get("max-values") or {}
    values = stat.get("values")
    if not isinstance(values, list) or not values:
        raise MigrationError(f"{source}: no beeswarm.stat.values list")
    names: dict[str, Any] = {}
    for entry in values:
        if not isinstance(entry, dict) or "name" not in entry or "type" not in entry:
            raise MigrationError(f"{source}: malformed beeswarm.stat.values entry: {entry!r}")
        name = str(entry["name"])
        if name in names:
            raise MigrationError(f"{source}: duplicate stat name {name!r}")
        names[name] = {
            "default": defaults.get(name),
            "max": maxima.get(name),
            "monolithType": str(entry["type"]),
        }
    return names


def platform_stats(document: Any) -> dict[str, dict[str, Any]]:
    """``name -> definition`` from a shipped ``simulator.stat`` document."""
    stats = document.get("simulator", {}).get("stat", {}).get("stats") if isinstance(document, dict) else None
    if not isinstance(stats, list):
        raise MigrationError("simulator.stat.stats is missing or is not a list")
    result: dict[str, dict[str, Any]] = {}
    for entry in stats:
        if not isinstance(entry, dict) or "name" not in entry:
            raise MigrationError(f"malformed simulator.stat entry: {entry!r}")
        name = str(entry["name"])
        if name in result:
            raise MigrationError(f"simulator.stat declares {name!r} twice")
        result[name] = entry
    return result


def migrated_stat_names(shipped: dict[str, Any], findings: Findings) -> dict[str, dict[str, Any]]:
    """The stat definitions the tool's own generated file currently contributes.

    Empty on the first run, which is the point: the file is written from what
    ``stat.yml`` lacks, not from what a previous run happened to write.
    """
    document = shipped.get("stat-monolith.yml")
    if not document:
        return {}
    try:
        return platform_stats(document)
    except MigrationError as error:
        findings.fail(f"stat-monolith.yml does not parse as simulator.stat: {error}")
        return {}


def required_stat_names() -> list[str]:
    """``BeeStatNames.allRequired()`` recomputed in Python.

    Deliberately a re-derivation rather than a copy: the Java side is the contract,
    and ``ConfigResourcesTest.everyRequiredStatNameIsDeclaredInSimulatorStat`` is what
    actually enforces it. This copy exists so ``--check`` can report a missing name
    without the JVM, and the two are compared in the report.
    """
    names: list[str] = []
    for name in BEE_STAT_CONSTANTS:
        if name not in names:
            names.append(name)
    for color in POLLEN_COLORS:
        for composed in (f"{color}_POLLEN", f"INSTANT_{color}_CONVERSION", f"{color}_FIELD_CAPACITY"):
            if composed not in names:
                names.append(composed)
    return names


def composed_names() -> list[str]:
    """The 24 stat names the monolith composed at runtime, in declaration order.

    Eight ``PollenColor`` values x three templates, so **24** -- not 24+24+24. An earlier
    draft of the shipped prose said "24 composed names" and then "all 24
    ``<COLOR>_POLLEN``", which reads as 24 pollen names when there are 8, and the two
    halves of that sentence cannot both be right. The number is derived here so the
    denominator in the prose is whatever the code says it is.
    """
    return [template.format(color=color) for color in POLLEN_COLORS
            for template in ("{color}_POLLEN", "INSTANT_{color}_CONVERSION",
                             "{color}_FIELD_CAPACITY")]


def platform_type(name: str, monolith_type: str) -> str:
    """The platform's ``type:`` discriminator for a monolith stat name.

    Three outcomes, and the third is the point: an override, a mechanical mapping, or a
    hard error. A ``.get(..., "flat")`` default would turn a fourth monolith type into a
    silent ``flat``, which is the one failure this file must not have -- a wrong ``type`` is
    not an error anywhere downstream, it is a stat that quietly does nothing
    (``Stat.canMerge`` compares ``getClass()``).
    """
    if name in STAT_TYPE_OVERRIDES:
        return STAT_TYPE_OVERRIDES[name]
    if monolith_type not in MONOLITH_TYPE_TO_PLATFORM:
        raise MigrationError(
            f"{name}: the monolith type is {monolith_type!r}, which is not in "
            f"MONOLITH_TYPE_TO_PLATFORM (which knows {sorted(MONOLITH_TYPE_TO_PLATFORM)}). Add "
            f"the mapping, or an override in STAT_TYPE_OVERRIDES. This tool does not guess a type."
        )
    mapped = MONOLITH_TYPE_TO_PLATFORM[monolith_type]
    if mapped is None:
        raise MigrationError(
            f"{name}: the monolith type is {monolith_type!r}, which has no platform counterpart "
            f"and no override in STAT_TYPE_OVERRIDES. Add the reviewed mapping."
        )
    return mapped


#: The cap a name the monolith did not cap gets, by platform type. A `percent` stat is a
#: fraction, so a 1000 cap would read as 100000% on a stat screen; 10.0 is the cap the
#: hand-written `stat.yml` already uses for every `percent` stat, and 1000.0 is the one it
#: uses for every `flat` amount. These are placeholders, flagged as such in the header.
DEFAULT_MAX_BY_TYPE = {"flat": 1000.0, "percent": 10.0}


def migrate_stats(stats: dict[str, Any], shipped: dict[str, dict[str, Any]]) -> dict[str, Any]:
    """Build the ``simulator.stat`` contribution for names ``shipped`` does not declare.

    Only ever additive, and only for names the monolith declared. That is what makes a
    second run a no-op: the names it wrote are declared by then.
    """
    missing = [name for name in stats if name not in shipped]
    entries: list[dict[str, Any]] = []
    for name in sorted(missing):
        record = stats[name]
        display = STAT_DISPLAY.get(name)
        if display is None:
            raise MigrationError(f"{name}: no display text in STAT_DISPLAY; add it or drop the stat")
        stat_type = platform_type(name, record["monolithType"])
        default = record["default"]
        entries.append(
            {
                "type": stat_type,
                "name": name,
                "displayName": display[0],
                "description": display[1],
                "textureDisplay": {
                    "path": "simulator:textures/stat/" + name.lower().replace("_", "-") + ".png"
                },
                "defaultValue": float(default) if default is not None else 0.0,
                # 0.0 rather than the StatDefinition default of Double.MIN_VALUE, which is a
                # tiny POSITIVE number that StatNormalizer.setMin would raise a 0 up to.
                "minValue": 0.0,
                "maxValue": float(record["max"]) if record["max"] is not None
                else DEFAULT_MAX_BY_TYPE[stat_type],
            }
        )
    return {"simulator": {"stat": {"stats": entries}}}


def stat_header(stats: dict[str, Any], migrated: list[str]) -> list[str]:
    return [
        "GENERATED by tools/migrate-configs/migrate_configs.py -- do not edit by hand.",
        f"Source: the monolith's {MONOLITH_REF}:{MONOLITH_PREFIX}/beeswarm/stats.yml at",
        f"{len(stats)} declared StatNames.",
        "",
        f"This file contributes {len(migrated)} of them to simulator.stat; the other",
        f"{len(stats) - len(migrated)} are already declared in stat.yml. Arrays concatenate across",
        "files, so the two merge into one catalogue and the hand-written file stays the",
        "authority on the names it owns. Re-running the tool is a no-op.",
        "",
        "The NAMES and the numbers are the monolith's, verbatim. The `type:` discriminator is",
        "this platform's, and is not mechanical: the monolith's `percentage` and `countable`",
        "become `percent` and `flat`, its third type `progressive` does not bind at all",
        "(StatDefinitionMixin hardcodes @JsonSubTypes), and six names are overridden because",
        "their monolith type describes the wrong quantity. See STAT_TYPE_OVERRIDES.",
        "",
        "displayName, description and textureDisplay are INVENTED. The monolith's stats.yml had no",
        "display metadata, so these strings and paths are new, not migrated -- they are the first",
        "thing a text pass should review.",
        "",
        "A name declared here that nothing reads costs nothing. A name a later wave's quest,",
        "booster or aura grants by name and stat.yml does not declare is dropped SILENTLY, which",
        "is why all of them are declared now rather than when their wave arrives.",
    ]


# --------------------------------------------------------------------------------------
# Parity assertions
# --------------------------------------------------------------------------------------


@dataclass
class Findings:
    """What the tool checked. ``failures`` is what makes ``--check`` exit non-zero."""

    failures: list[str] = field(default_factory=list)
    notes: list[str] = field(default_factory=list)

    def fail(self, message: str) -> None:
        self.failures.append(message)

    def note(self, message: str) -> None:
        self.notes.append(message)

    def require(self, condition: bool, message: str) -> None:
        if not condition:
            self.fail(message)


def check_fields(monolith_document: Any, shipped_document: Any, findings: Findings) -> None:
    """The shipped ``field.yml`` entries must still be the monolith's, and no others."""
    monolith_entries = {str(entry.get("name")): entry for entry in
                        (monolith_document.get("field", {}).get("fields") or [])}
    shipped_entries = {str(entry.get("name")): entry for entry in
                       (shipped_document.get("simulator", {}).get("beeswarm", {})
                        .get("field", {}).get("fields") or [])}
    shared = sorted(set(monolith_entries) & set(shipped_entries))
    for name in shared:
        expected = monolith_entries[name]
        actual = shipped_entries[name]
        for key in ("beesRequired", "value", "fieldColor", "colors"):
            findings.require(
                actual.get(key) == expected.get(key),
                f"field.yml: field {name!r} has {key}={actual.get(key)!r}, the monolith has "
                f"{expected.get(key)!r}. Task 9 copied these verbatim; a divergence means someone "
                f"edited a migrated value.",
            )
    for name in sorted(set(shipped_entries) - set(monolith_entries)):
        findings.fail(f"field.yml: field {name!r} is not in the monolith's field.yml")
    deferred = sorted(set(monolith_entries) - set(shipped_entries))
    findings.note(
        f"field.yml: {len(shared)} of the monolith's {len(monolith_entries)} fields shipped "
        f"({', '.join(shared)}); {len(deferred)} deferred ({', '.join(deferred)})"
    )
    geometry = {"mid", "radius", "height", "world"}
    invented = sorted({key for entry in shipped_entries.values() for key in entry} & geometry)
    findings.note(
        f"field.yml: {', '.join(invented)} have no monolith counterpart -- the monolith read them "
        f"from the Wada world-objects registry, and the registry itself is only ever a list of "
        f"ids (see the bounding-boxes rows in the checklist below)"
    )


def check_stats(stats: dict[str, Any], declared: dict[str, dict[str, Any]], findings: Findings) -> None:
    """The catalogue must cover the monolith's names and every name the game composes."""
    for name in sorted(set(stats) - set(declared)):
        findings.fail(
            f"simulator.stat does not declare {name!r}, which the monolith's stats.yml declares. "
            f"A quest, booster or aura that grants it would be dropped silently."
        )
    for name in required_stat_names():
        findings.require(
            name in declared,
            f"simulator.stat does not declare {name!r}, which BeeStatNames.allRequired() composes. "
            f"BeeSwarmSimulatorPlugin.init() calls StatRegistry.register unconditionally, so this "
            f"throws at boot.",
        )
    # A max the monolith enforced is a cap to enforce; a divergence is a balance decision
    # somebody made, so it is reported rather than failed.
    for name, record in sorted(stats.items()):
        entry = declared.get(name)
        if entry is None or record["max"] is None:
            continue
        if entry.get("maxValue") is not None and float(entry["maxValue"]) != float(record["max"]):
            findings.note(
                f"simulator.stat: {name} caps at {entry.get('maxValue')!r}, the monolith's max-values "
                f"says {record['max']!r}"
            )
    findings.note(
        f"simulator.stat declares {len(declared)} names: {len(set(stats) & set(declared))} of the "
        f"monolith's {len(stats)}, plus {len(set(declared) - set(stats))} this platform composes "
        f"and the monolith never declared"
    )


#: A UUID in canonical 8-4-4-4-12 form. The monolith's five player identities live in
#: ``sprukkit.core.permission.groupMembers``, where the UUID is the mapping KEY and the
#: permission group is the value. So the key is the secret, which is the one shape an
#: otherwise-sound value-only scan cannot see.
#:
#: ``search`` rather than ``fullmatch``, and that matters for two of the three places a
#: leaked UUID turns up: a key like ``owner_b05e4b16-...`` and a value pasted mid-sentence
#: into the README. Matching the whole string would find neither.
UUID_PATTERN = re.compile(
    r"[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"
)


def identifying_values(node: Any, minimum: int = 8) -> set[str]:
    """Every distinctive *value* in a subtree, plus any UUID in a key or a value.

    Three exclusions, and one deliberate exception to the biggest of them.

    **Short scalars** are excluded: a bare ``0`` or ``true`` says nothing about where a
    value came from.

    **Keys** are excluded as structure rather than content -- the monolith's mongo block and
    ours both have a ``database`` key, and matching on that would flag every correctly-shaped
    seed as a leak. **Except** a UUID, wherever in the key it appears. That exclusion was
    written before anyone checked where the monolith's player identities actually sit, and
    they sit in keys: a value-only scan sees none of them. The exception is narrow by
    construction -- a UUID cannot be a structural key that two independently-authored configs
    would both use, so it does not re-open the ``database`` case.

    A UUID is also lifted out of a longer string rather than only matched whole, because a
    value pasted into a README sentence is as leaked as one pasted into a field. The
    containing string is still added whole as well, so nothing is lost by doing so.
    """
    found: set[str] = set()
    if isinstance(node, dict):
        for key, value in node.items():
            found |= {match.group(0) for match in UUID_PATTERN.finditer(str(key))}
            found |= identifying_values(value, minimum)
    elif isinstance(node, list):
        for value in node:
            found |= identifying_values(value, minimum)
    elif isinstance(node, str):
        if len(node) >= minimum:
            found.add(node)
        found |= {match.group(0) for match in UUID_PATTERN.finditer(node)}
    return found


def check_superseded(records: list[Record], monolith: dict[str, Any], shipped: dict[str, Any],
                     findings: Findings) -> None:
    """No value from a superseded prefix may have leaked into a shipped file.

    The assertion is value-level rather than shape-level, because two of these prefixes are
    *supposed* to hold content: Task 2 seeded ``simulator.database.mongo`` and
    ``simulator.resourcePack`` so the server can boot, and the README's four-row table
    records that they are load-bearing. What must not happen is the monolith's own content
    turning up under them, and only a value comparison can tell the two apart.

    **Scope is ``status == "dropped"``, not the target set.** Keying off
    ``PLATFORM_SUPERSEDED`` meant that re-targeting a rule -- pointing ``resource-pack`` at
    some other prefix, say -- silently disabled the guard for that file, which is the exact
    shape of change a reviewer would make and not think to re-test the guard for. Status is
    the decision, and the decision is what must be enforced.

    ``shipped`` must be the tree **as this run will leave it**: the merged files on disk plus
    the artifacts about to be written. Checking the pre-write tree would mean a leak this
    run introduces is only caught by the *next* ``--check``, and callers do not always run
    one.
    """
    shipped_values = identifying_values(shipped)
    for record in records:
        if record.status != "dropped":
            continue
        # `monolith` holds raw file text, so parse before comparing: comparing a whole
        # file against a value list would silently never match, which reads as "clean".
        monolith_values = identifying_values(parse_yaml(monolith[record.source], record.source))
        for value in sorted(monolith_values & shipped_values):
            findings.fail(
                f"{value!r} is the monolith's, from {record.source}, and it also appears in this "
                f"project's config tree. {record.source} is dropped"
                + (f" onto the platform-superseded prefix {record.target}" if record.target != "—"
                   else " because it has no analogue here")
                + ", so the monolith's value must not have been migrated under a new name."
            )
    dropped = sorted(record.target for record in records if record.status == "dropped")
    findings.note(
        f"{len(dropped)} monolith files dropped: {len([r for r in dropped if r != '—'])} on "
        f"platform-superseded prefixes "
        f"({', '.join(sorted({r for r in dropped if r != '—'}))}) and "
        f"{len([r for r in dropped if r == '—'])} with no analogue here (Spring Boot's own server "
        f"configuration)"
    )


def check_world(monolith_document: Any, shipped_document: Any, findings: Findings) -> None:
    """``startingWorldId`` must still resolve, and the map names are reported."""
    world = shipped_document.get("simulator", {}).get("world", {})
    ids = [str(entry.get("id")) for entry in world.get("worlds") or []]
    starting = world.get("startingWorldId")
    findings.require(
        starting in ids,
        f"world.yml: startingWorldId {starting!r} is not one of the declared worlds {ids}",
    )
    monolith_worlds = (monolith_document.get("beeswarm", {}).get("world", {}).get("worlds") or [])
    monolith_maps = [str(entry.get("mapName")) for entry in monolith_worlds]
    shipped_maps = [str((entry.get("map") or {}).get("name")) for entry in world.get("worlds") or []]
    findings.note(
        f"world.yml: 1 of the monolith's {len(monolith_worlds)} worlds shipped; its maps are "
        f"{', '.join(monolith_maps)} against this project's {', '.join(shipped_maps)}. The "
        f"monolith's gates are `beesRequired` thresholds, so they belong to the wave that adds "
        f"the maps rather than to this one."
    )


#: ``RealmConfig``'s fields. The monolith's realm block also carried ``id`` (a Spring
#: ``RealmId`` pair) and ``status``, neither of which is a field here: the platform derives
#: both. Anything outside this set is reported as having no analogue, not as a divergence.
REALM_FIELDS = ("readableName", "maxPlayers", "groupName", "extraSlots")


def check_realm(monolith_document: Any, shipped_document: Any, findings: Findings) -> None:
    """The realm differences are deliberate; record them so nobody re-discovers them."""
    monolith_realm = (monolith_document.get("sprukkit", {}).get("core", {}).get("realm") or {})
    realm = shipped_document.get("core", {}).get("realm", {})
    for key in REALM_FIELDS:
        if key in monolith_realm and monolith_realm.get(key) != realm.get(key):
            findings.note(
                f"core.yml: realm {key} is {realm.get(key)!r}, the monolith had "
                f"{monolith_realm.get(key)!r}"
            )
    without_analogue = sorted(set(monolith_realm) - set(REALM_FIELDS) - {"id"})
    if without_analogue:
        findings.note(
            f"core.yml: the monolith's realm keys {', '.join(without_analogue)} have no counterpart "
            f"on this platform; `RealmInitializer` derives them. Its `id` was a Spring "
            f"`${{REALM_TYPE}}`/`${{REALM_ID}}` pair, which this platform does not read -- and "
            f"note the monolith's `readableName` was `\"BeeSwarm #$realmId\"`, a SpEL placeholder "
            f"Spring never resolved, whereas `%REALM_ID%` here is substituted by "
            f"`RealmInitializer.ID_PLACEHOLDER`."
        )


#: Monolith key paths that more than one file contributes to, with the noun they hold.
#: These are the places where the file tree lies about size: ``ability/bearMorph.yml``
#: declares five abilities, one per bear, and the eleven files under
#: ``sprukkit/wada/npc/`` all land on one key.
SHARED_KEYS = (
    ("hive.bee.abilities", "ability"),
    ("beeswarm.amulet.amulets", "amulet"),
    ("sprout.type", "sprout type"),
    ("shop.list", "shop"),
    ("beeswarm.quest.giver", "quest"),
    ("mob.enemy", "mob"),
    ("sprukkit.wada.npc", "npc"),
    ("item.shopItem", "shop item"),
    ("item.base", "item"),
    ("item.special", "special item"),
)


def check_entry_counts(monolith: dict[str, Any], findings: Findings) -> None:
    """Report how many entries a shared key actually holds, and from how many files.

    A reader who assumed one file per entry would be wrong by a factor of five on the
    ability tree, and would not find it out from the file names.
    """
    for key, label in SHARED_KEYS:
        total = 0
        files: list[str] = []
        for source, text in sorted(monolith.items()):
            node: Any = parse_yaml(text, source)
            for part in key.split("."):
                node = node.get(part) if isinstance(node, dict) else None
                if node is None:
                    break
            if isinstance(node, (dict, list)) and node:
                total += len(node)
                files.append(source)
        findings.note(
            f"`{key}` holds {total} {label} entries across {len(files)} files, so the file tree "
            f"understates it"
        )


# --------------------------------------------------------------------------------------
# Rendering
# --------------------------------------------------------------------------------------


def render_checklist(records: list[Record], findings: Findings, stats: dict[str, Any]) -> str:
    """The generated README region: one row per monolith config file."""
    counts: dict[tuple[str, str], int] = {}
    for record in records:
        counts[(record.status, record.wave)] = counts.get((record.status, record.wave), 0) + 1
    # Computed rather than written down, because a hard-coded count here is a claim that
    # rots the moment the monolith is re-read.
    roots = sorted({record.monolith_key.split(" ")[0].split(".")[0] for record in records})

    lines: list[str] = [GENERATED_BEGIN, ""]
    lines.append(f"## Monolith parity checklist ({len(records)} files, from `{MONOLITH_REF}`)")
    lines.append("")
    lines.append(
        "Every file in the monolith's `configs/` tree, its key path in that tree, the prefix it "
        f"belongs to here, and what this task did about it. Keys are paths inside a merged tree, so "
        f"the key column is the file's real identity: the tree rooted at **{len(roots)} different "
        f"top-level keys** — {', '.join('`' + root + '`' for root in roots)} — and not one of them "
        f"is its directory name. Generated by `tools/migrate-configs/migrate_configs.py`; regenerate "
        f"with `python3 tools/migrate-configs/migrate_configs.py`."
    )
    lines.append("")
    lines.append("| Status | Wave | Files |")
    lines.append("|---|---|---|")
    for (status, wave), count in sorted(counts.items(), key=lambda item: (item[0][0], item[0][1])):
        lines.append(f"| {status} | {wave} | {count} |")
    lines.append("")
    lines.append(
        f"`migrated` and `reconciled` rows are values in this project's tree today. `partial` "
        f"rows are values with a known gap. `deferred` rows are structure only: the key and the "
        f"owning wave, with the values left for that wave, because a prefix with no subsystem "
        "behind it would be config for fiction. `dropped` rows are the prefixes the platform "
        "genuinely supersedes."
    )
    lines.append("")
    # Generated rather than hand-written, because it sits inside the region this function owns:
    # an added paragraph in configs/README.md itself is overwritten by the next regeneration, which
    # is how a note like this one silently disappears. It lives here so `--check` fails when the
    # tool and the file disagree about it.
    #
    # The wording names no value from either prefix -- `migrate_configs.py` and this region's
    # README are both inside `leak_scanned_tree`, so a UUID or a pinned URL quoted here would fail
    # `--check` and would have been committed on the way.
    lines.append(
        "**Two of the `migrated` rows are not a subsystem port.** `sprukkit/core/permission.yml` "
        "and `sprukkit/wada/chat.yml` were restored verbatim by owner order against this tool's "
        "own recommendation, and they are inert: the platform's `PermissionConfig` binds only "
        "`permissions: Map<UUID, Set<String>>`, so the monolith's `groups` and `groupMembers` are "
        "ignored unknown properties, and `simulator.chat` is not a registered prefix at all. They "
        "are a faithful record of the monolith carrying five real player UUIDs, and they sit "
        "outside `check_superseded`'s scope because that guard scans on `status == \"dropped\"`. "
        "The section near the top of this file has the full accounting."
    )
    lines.append("")
    lines.append("| Monolith file | Monolith key | Target prefix | Status | Wave | Note |")
    lines.append("|---|---|---|---|---|---|")
    for record in records:
        note = record.note.format(stat_count=len(stats)) if "{stat_count}" in record.note \
            else record.note
        note = note or "—"
        lines.append(
            f"| `{record.source}` | `{record.monolith_key}` | `{record.target}` | {record.status} "
            f"| {record.wave} | {note} |"
        )
    lines.append("")
    lines.append("### Spring profiles and `${}` references")
    lines.append("")
    lines.append(
        "Only the files that have either. Spring's `spring.config.activate.on-profile` becomes a "
        "`profiles:` block here, because `ConfigurationService.setProfiles` reads `PROFILE` from "
        "the environment and merges only the matching blocks — so a monolith file gated on "
        "`dev,test,prod` becomes three blocks, or one block plus the `PROFILE`-conditional half of "
        "a shared file. The `${}` column is `JsonMerger.ENV_PATTERN`: a name is either an "
        "environment variable or a dotted path into the merged tree, and **a bare `${NAME}` throws "
        "when unset**, which is why every migrated placeholder needs a `:fallback`."
    )
    lines.append("")
    lines.append("| Monolith file | Spring profiles | `${}` references |")
    lines.append("|---|---|---|")
    referenced = [record for record in records if record.profiles or record.placeholders]
    for record in referenced:
        profiles = ", ".join(record.profiles) or "—"
        refs = ", ".join(f"`${{{name}}}`" for name in record.placeholders) or "—"
        lines.append(f"| `{record.source}` | {profiles} | {len(record.placeholders) and refs or '—'} |")
    lines.append("")
    lines.append(
        "**No value from a dropped or superseded prefix reaches a generated file.** The "
        "monolith's `beeswarm/discord.yml` holds a bot token and `sprukkit/core/permission.yml` "
        "holds five player UUIDs, the latter as *mapping keys* under `groupMembers`; this tool "
        "reads key paths, type discriminators and placeholder *names*, so neither can appear "
        "here, and `check_superseded` asserts it over the whole tree it produces, "
        "`configs/README.md` and this file's own source included.\n"
        "\n"
        "The narrower claim is the one that is true of the rest of this region: values from "
        "`reconciled` and `partial` prefixes *are* quoted, because a divergence is the finding. "
        "There are exactly two such sites, and neither prefix is one that holds a secret — "
        "`check_realm` (readableName, maxPlayers, groupName, extraSlots) and `check_world` (the "
        "map ids). `partial` rows quote no values at all, only counts."
    )
    lines.append("")
    lines.append("### Findings the checklist cannot hold")
    lines.append("")
    for note in findings.notes:
        lines.append(f"* {note}")
    lines.append("")
    lines.append(
        "### Dynamic stat names, and the gaps in them\n"
        "\n"
        "The monolith composed three stat names per pollen colour at runtime, so its YAML holds "
        "only the literals it happened to reach. Composed over all eight `PollenColor` values that "
        "is 8 + 8 + 8 = **24** names, and the monolith declared **8 / 6 / 3** of them. Every name "
        "below is declared here, and the ones the monolith left out are marked as gaps rather than "
        "filled with an invented number:\n"
    )
    lines.append("")
    lines.append("| Composed name | In the monolith | In `simulator.stat` | Monolith value |")
    lines.append("|---|---|---|---|")
    for color in POLLEN_COLORS:
        for template in ("{color}_POLLEN", "INSTANT_{color}_CONVERSION", "{color}_FIELD_CAPACITY"):
            name = template.format(color=color)
            record = stats.get(name)
            lines.append(
                f"| `{name}` | {'yes' if record else '**no — a gap**'} | yes | "
                f"{('default ' + str(record['default']) + ', max ' + str(record['max'])) if record else '—'} |"
            )
    lines.append("")
    composed = composed_names()
    present = [name for name in composed if name in stats]
    by_family = {
        "<COLOR>_POLLEN": [n for n in composed if n.endswith("_POLLEN")],
        "INSTANT_<COLOR>_CONVERSION": [n for n in composed if n.startswith("INSTANT_")],
        "<COLOR>_FIELD_CAPACITY": [n for n in composed if n.endswith("_FIELD_CAPACITY")],
    }
    lines.append(
        f"So the gaps are **{len(composed) - len(present)}** of the {len(composed)} composed names"
        f" -- {len(POLLEN_COLORS)} colours x 3 templates -- and all of them fall in "
        + " and ".join(
            f"`{family}` ({len(found)} of {len(names)} present)"
            for family, names in by_family.items() if len(found := [n for n in names if n in stats])
                     < len(names)
        )
        + f". All {len(by_family['<COLOR>_POLLEN'])} `<COLOR>_POLLEN` names are present; the "
        f"missing ones are exactly the {len(composed) - len(present)} the monolith never reached. "
        "A name no wave reads costs nothing to declare -- `PollenColor`'s own javadoc says so -- "
        f"which is why the catalogue declares all {len(composed)} rather than the "
        f"{len(present)} the monolith has. Every gap is declared with this platform's "
        "placeholder `defaultValue`/`maxValue`, not a monolith number, because there is no "
        "monolith number to migrate."
    )
    lines.append("")
    lines.append(GENERATED_END)
    return "\n".join(lines)


def replace_generated_region(readme: str, region: str) -> str:
    """Swap the tool-owned region of a hand-written file, or append it.

    The region must carry its own markers, which is also what makes the splice idempotent:
    an unmarked region would be appended again on every run.
    """
    if GENERATED_BEGIN not in region or GENERATED_END not in region:
        raise MigrationError(
            f"The generated region must contain {GENERATED_BEGIN!r} and {GENERATED_END!r}. "
            f"Without them a second run would append the region again instead of replacing it."
        )
    if GENERATED_BEGIN in readme or GENERATED_END in readme:
        if GENERATED_BEGIN not in readme or GENERATED_END not in readme:
            raise MigrationError("configs/README.md has only one of the generated-region markers")
        head, _, rest = readme.partition(GENERATED_BEGIN)
        _, _, tail = rest.partition(GENERATED_END)
        return head + region + tail
    return readme.rstrip("\n") + "\n\n" + region + "\n"


# --------------------------------------------------------------------------------------
# Entry point
# --------------------------------------------------------------------------------------


def main(argv: Sequence[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=SUMMARY)
    parser.add_argument("--check", action="store_true",
                        help="verify instead of write; exits 1 on drift or a failed assertion")
    parser.add_argument("--monolith-ref", default=MONOLITH_REF, help=f"monolith commit (default {MONOLITH_REF})")
    parser.add_argument("--monolith-dir", type=Path, default=None,
                        help="read the monolith tree from this directory instead of git")
    args = parser.parse_args(argv)

    root = repo_root()
    configs = root / CONFIGS_DIR
    findings = Findings()

    if args.monolith_dir is not None:
        base = args.monolith_dir
        discovered = {str(path.relative_to(base)): path.read_text(encoding="utf-8")
                      for path in base.rglob("*.yml")}
    else:
        with tempfile.TemporaryDirectory() as directory:
            # `cwd=root` rather than letting load_monolith resolve it: main has already
            # resolved the root, and passing it keeps the two invocations identical.
            discovered = load_monolith(args.monolith_ref, MONOLITH_PREFIX, Path(directory), root)
    # Sort here rather than trusting either source's order. A generated artifact whose row
    # order depends on how the tree was discovered is not reproducible, and --check has to
    # be able to say "identical" without knowing how the caller found the files.
    monolith = dict(sorted(discovered.items()))

    records = [classify(source, text) for source, text in monolith.items()]

    shipped: dict[str, Any] = {}
    for path in sorted(configs.glob("*.yml")):
        shipped[path.name] = parse_yaml(path.read_text(encoding="utf-8"), path.name)

    stats = monolith_stats(parse_yaml(monolith["beeswarm/stats.yml"], "beeswarm/stats.yml"),
                           "beeswarm/stats.yml")
    # `stat.yml` is the authority on the names it declares; this tool's generated file only
    # adds the rest. Comparing the migration against `stat.yml` (and not against the union of
    # both files) is what makes the write idempotent.
    shipped_stat_names = platform_stats(shipped["stat.yml"])
    migrated = migrate_stats(stats, shipped_stat_names)
    for name, entry in migrated_stat_names(shipped, findings).items():
        findings.require(
            name not in shipped_stat_names,
            f"stat-monolith.yml re-declares {name!r}, which stat.yml already declares. Both bind, "
            f"and which one a reader sees is not something the files tell you.",
        )

    # Assert against the state the tool is about to leave behind, not the state it found:
    # on a first run the missing names are exactly what it is here to add.
    declared = dict(shipped_stat_names)
    declared.update(platform_stats(migrated))

    migrated_names = sorted(set(stats) - set(shipped_stat_names))
    generated = {
        CONFIGS_DIR / "stat-monolith.yml": dump_yaml(migrated, stat_header(stats, migrated_names)),
    }
    readme_path = configs / "README.md"
    region = render_checklist(records, findings, stats)
    readme = readme_path.read_text(encoding="utf-8")
    updated_readme = replace_generated_region(readme, region)

    check_fields(parse_yaml(monolith["beeswarm/world/field.yml"], "beeswarm/world/field.yml"),
                 shipped["field.yml"], findings)
    check_stats(stats, declared, findings)
    check_superseded(records, monolith, leak_scanned_tree(shipped, generated, updated_readme),
                     findings)
    check_world(parse_yaml(monolith["beeswarm/world.yml"], "beeswarm/world.yml"),
                shipped["world.yml"], findings)
    check_realm(parse_yaml(monolith["sprukkit/core/realm.yml"], "sprukkit/core/realm.yml"),
                shipped["core.yml"], findings)
    check_entry_counts(monolith, findings)

    for failure in findings.failures:
        print(f"FAIL  {failure}", file=sys.stderr)
    for note in findings.notes:
        print(f"note  {note}")

    drift: list[str] = []
    for relative, content in generated.items():
        target = root / relative
        current = target.read_text(encoding="utf-8") if target.is_file() else None
        if current == content:
            continue
        drift.append(str(relative))
        if args.check:
            print(f"FAIL  {relative} is not what the tool would write", file=sys.stderr)
        else:
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text(content, encoding="utf-8")
            print(f"wrote {relative}")
    if updated_readme != readme:
        drift.append("configs/README.md")
        if args.check:
            print("FAIL  configs/README.md's generated region is stale", file=sys.stderr)
        else:
            readme_path.write_text(updated_readme, encoding="utf-8")
            print("wrote configs/README.md (generated region)")
    else:
        print("configs/README.md's generated region is up to date")

    if args.check and (drift or findings.failures):
        return 1
    print(f"OK    {len(records)} monolith files classified, {len(generated) + 1} artifacts consistent")
    return 0


def _merge_shipped(shipped: dict[str, Any]) -> dict[str, Any]:
    """A shallow deep-merge of the shipped documents, enough for prefix lookups."""
    merged: dict[str, Any] = {}
    for document in shipped.values():
        _deep_merge(merged, document)
    return merged


def leak_scanned_tree(shipped: dict[str, Any], generated: dict[Path, str],
                      readme: str) -> dict[str, Any]:
    """Everything ``check_superseded`` scans: the parsed YAML, the writes, and the prose.

    Four things wider than the obvious one, each a hole I would rather close than document.

    **The writes.** ``generated`` and ``readme`` are what this run is *about* to put on
    disk. Scanning only what is already there means a leak introduced by this run is caught
    by the next ``--check``, and not every caller runs one -- a plain write-and-exit run would
    report success.

    **The README.** ``configs.glob("*.yml")`` skips it, and it is the largest artifact the
    tool writes. Prose is exactly where a copy-pasted value ends up, so it is scanned as
    text.

    **The tool's own source and its README.** Both are files this change set writes, and
    both are places a comment or a doc example would quote a value verbatim. The
    *test suite* is deliberately excluded: it has to hold the real UUIDs and a real leaked
    URL as fixtures, so including it would make the guard permanently red.

    Each generated artifact contributes both its parsed document and its raw text, because
    the parser drops comments and a value pasted into a comment is as leaked as one pasted
    into a field.
    """
    merged = _merge_shipped(shipped)
    for relative, content in generated.items():
        # Both the parsed document and the raw text, keyed by path so two artifacts with the
        # same top-level keys do not shadow one another before the merge.
        _deep_merge(merged, {f"{relative} (parsed)": parse_yaml(content, str(relative))})
        _deep_merge(merged, {f"{relative} (raw)": content})
    _deep_merge(merged, {"<configs/README.md>": readme})
    for source in TOOL_PROSE:
        path = source.resolve()
        if path.is_file():
            _deep_merge(merged, {str(path): path.read_text(encoding="utf-8")})
    return merged


def _deep_merge(target: dict[str, Any], source: Any) -> None:
    if not isinstance(source, dict):
        return
    for key, value in source.items():
        if isinstance(value, dict) and isinstance(target.get(key), dict):
            _deep_merge(target[key], value)
        else:
            target[key] = value


if __name__ == "__main__":
    try:
        sys.exit(main())
    except MigrationError as error:
        print(f"MIGRATION ERROR  {error}", file=sys.stderr)
        sys.exit(2)
