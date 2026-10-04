"""Tests for the config migration tool.

``python3 -m unittest discover -s tools/migrate-configs`` — no third-party
dependencies, so this runs anywhere the tool does.

The interesting cases are the ones where being wrong is silent: a YAML subset parser
that mis-reads a value, a classification rule that quietly stops matching, and a
migration that is not additive. Those are what these cover.
"""

import contextlib
import functools
import io
import os
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import migrate_configs as m  # noqa: E402
from migrate_configs import MigrationError  # noqa: E402

CONFIGS = m.repo_root() / m.CONFIGS_DIR
REPO = m.repo_root()
TOOL_DIR = Path(__file__).resolve().parent


def configs(name: str) -> str:
    return (CONFIGS / name).read_text(encoding="utf-8")


@functools.lru_cache(maxsize=1)
def monolith() -> dict[str, str]:
    """The monolith's config tree, from git. Loaded once: 136 `git archive` reads per
    test method would dominate the run."""
    with tempfile.TemporaryDirectory() as directory:
        return m.load_monolith(m.MONOLITH_REF, m.MONOLITH_PREFIX, Path(directory))


def monolith_from(cwd: Path) -> dict[str, str]:
    """``monolith()``, but with the process's working directory pinned to ``cwd``.

    A test that shells out to ``cd`` proves nothing about the test suite, so the directory
    change is done with ``os.chdir`` and undone in a ``finally``. What it is really for is
    the *subprocess* environment: ``git ls-tree <commit> <pathspec>`` resolves the pathspec
    relative to the current directory, so a tool that inherited the caller's ``$PWD``
    returned 136 files from the repo root and zero from ``tools/migrate-configs/``.
    """
    previous = Path.cwd()
    os.chdir(cwd)
    try:
        with tempfile.TemporaryDirectory() as directory:
            return m.load_monolith(m.MONOLITH_REF, m.MONOLITH_PREFIX, Path(directory))
    finally:
        os.chdir(previous)


def records() -> list[m.Record]:
    return [m.classify(source, text) for source, text in monolith().items()]


def by_source() -> dict[str, m.Record]:
    return {record.source: record for record in records()}


def dropped_permission_record() -> list[m.Record]:
    """``sprukkit/core/permission.yml`` stated as `dropped`, whatever the rules table says.

    Task 43 moved that rule to `migrated` on owner order, and the guard's tests must keep testing
    the guard: `check_superseded` scopes on `status == "dropped"`, so a test that reads the status
    off the live table stops proving anything the moment the status is the thing under discussion.
    """
    record = by_source()["sprukkit/core/permission.yml"]
    return [m.Record(**{**record.__dict__, "status": "dropped"})]


class YamlSubsetTest(unittest.TestCase):
    """The reader. It must understand the subset the two trees use and refuse the rest."""

    def test_block_mapping_and_scalars(self):
        self.assertEqual(
            m.parse_yaml("a: 1\nb: two\nc: true\nd: null\ne: 1.5\nf:\n", "t"),
            {"a": 1, "b": "two", "c": True, "d": None, "e": 1.5, "f": None},
        )

    def test_quoted_keys_and_values(self):
        parsed = m.parse_yaml("'a b': \"x: y\"\n\"c\": 'it''s'\n", "t")
        self.assertEqual(parsed, {"a b": "x: y", "c": "it's"})

    def test_nested_block_mapping(self):
        self.assertEqual(m.parse_yaml("a:\n  b:\n    c: 1\n", "t"), {"a": {"b": {"c": 1}}})

    def test_block_sequence_of_scalars(self):
        self.assertEqual(m.parse_yaml("a:\n  - 1\n  - 2\n", "t"), {"a": [1, 2]})

    def test_block_sequence_of_mappings(self):
        # The shape every stat definition and every field entry uses.
        parsed = m.parse_yaml(
            "fields:\n  - name: sunflower\n    value: 0\n  - name: ant\n    value: 1\n", "t"
        )
        self.assertEqual(
            parsed, {"fields": [{"name": "sunflower", "value": 0}, {"name": "ant", "value": 1}]}
        )

    def test_flow_collections(self):
        # `simulator.permission: {}` on our side, `boundingBox: [0, 0, 0, 1, 2.45, 1]` on the
        # monolith's. Both are single-line, and neither is optional.
        self.assertEqual(
            m.parse_yaml("a: {}\nb: [1, 2, 3]\nc: {k: v}\n", "t"),
            {"a": {}, "b": [1, 2, 3], "c": {"k": "v"}},
        )

    def test_flow_collection_with_spaces_and_quotes(self):
        self.assertEqual(
            m.parse_yaml("a: [ 0, 0, 0, 1, 2.45, 1 ]\nb: ['x, y', z]\n", "t"),
            {"a": [0, 0, 0, 1, 2.45, 1], "b": ["x, y", "z"]},
        )

    def test_comments_are_dropped_but_a_glued_hash_is_not(self):
        parsed = m.parse_yaml("a: 80 # beeLevel * size\nb: 'x # y'\nc: http://h/p#frag\n", "t")
        self.assertEqual(parsed, {"a": 80, "b": "x # y", "c": "http://h/p#frag"})

    def test_block_scalar_is_folded_into_one_scalar(self):
        parsed = m.parse_yaml(
            "menu:\n  text: >\n    $i18n(a.b.c)\n    second line\n  other: 1\n", "t"
        )
        # Folding is lossy on purpose (this reader inventories, it never writes a parsed
        # document back out), but the *text* must survive and must not swallow `other`.
        self.assertEqual(parsed["menu"]["text"], "$i18n(a.b.c) second line")
        self.assertEqual(parsed["menu"]["other"], 1)

    def test_refuses_tab_indentation(self):
        with self.assertRaises(m.MigrationError):
            m.parse_yaml("a:\n\tb: 1\n", "t")

    def test_refuses_a_multi_document_stream(self):
        with self.assertRaises(m.MigrationError):
            m.parse_yaml("---\na: 1\n", "t")

    def test_refuses_anchors_aliases_and_tags(self):
        # None are in the two trees today. If one appears, the tool must stop rather than
        # read `*ref` as the string "*ref" and carry it into a generated file.
        for text in ("a: &anchor 1\n", "a: *anchor\n", "a: !!str 1\n"):
            with self.subTest(text=text), self.assertRaises(m.MigrationError):
                m.parse_yaml(text, "t")

    def test_refuses_a_duplicate_key(self):
        # YAML would silently keep the last one; a migration built on that is a coin flip.
        with self.assertRaises(m.MigrationError):
            m.parse_yaml("a: 1\na: 2\n", "t")

    def test_refuses_unbalanced_flow(self):
        with self.assertRaises(m.MigrationError):
            m.parse_yaml("a: [1, 2\n", "t")

    def test_empty_document(self):
        self.assertIsNone(m.parse_yaml("# only a comment\n\n", "t"))


class YamlWriterTest(unittest.TestCase):
    """The writer round-trips through the reader, which is the property that matters."""

    def test_round_trip(self):
        document = {
            "simulator": {
                "stat": {
                    "stats": [
                        {
                            "type": "flat",
                            "name": "GOO",
                            "displayName": "§2Гу",
                            "description": "§7Сколько гу осталось",
                            "textureDisplay": {"path": "simulator:textures/stat/goo.png"},
                            "defaultValue": 1.4,
                            "minValue": 0.0,
                            "maxValue": 1000.0,
                        },
                        {
                            "type": "percent",
                            "name": "X",
                            "displayName": "§a: b",
                            "description": "",
                            "textureDisplay": {"path": "p"},
                            "defaultValue": 0.0,
                            "minValue": 0.0,
                            "maxValue": 10.0,
                        },
                    ]
                }
            }
        }
        self.assertEqual(m.parse_yaml(m.dump_yaml(document), "t"), document)

    def test_quotes_the_values_that_would_otherwise_change_type(self):
        rendered = m.dump_yaml({"a": "1", "b": "true", "c": "null", "d": "x: y", "e": ""})
        self.assertEqual(
            m.parse_yaml(rendered, "t"),
            {"a": "1", "b": "true", "c": "null", "d": "x: y", "e": ""},
        )


class ClassificationTest(unittest.TestCase):
    """Every rule, and the failure mode the table exists to prevent."""

    def test_every_monolith_file_is_classified(self):
        self.assertEqual(len(monolith()), 136)
        for source, text in monolith().items():
            record = m.classify(source, text)
            with self.subTest(source=source):
                self.assertIn(
                    record.status, ("migrated", "partial", "reconciled", "deferred", "dropped")
                )
                self.assertTrue(record.monolith_key)
                if source == "application.yml":
                    # Spring Boot's own server.port and actuator endpoints. Recorded as
                    # dropped with no target, which is a decision, not a gap.
                    self.assertEqual(record.target, "—")
                else:
                    self.assertNotEqual(record.target, "—", f"{source} matched no target")

    def test_an_unmatched_file_is_an_error_not_a_skip(self):
        # `beeswarm/` has a catch-all rule that derives the target from the key, so the
        # files that can be silently skipped are the ones outside it.
        with self.assertRaises(m.MigrationError) as caught:
            m.classify("sprukkit/something-new.yml", "sprukkit:\n  thing: 1\n")
        self.assertIn("no classification rule matched", str(caught.exception))

    def test_a_new_game_file_is_classified_rather_than_rejected(self):
        # The catch-all's whole job: a monolith file added later still gets a target, and
        # still lands in the checklist as deferred.
        #
        # The PATH, not the content, is what this test got wrong for ten slices. It read
        # `beeswarm/bee/ability/telekinesis.yml`, which no rule claimed when this was
        # written (d2a97599), so it reached the catch-all and its two assertions were the
        # catch-all's own output: `game_target("hive.bee.abilities.telekinesis")` and
        # `deferred`. Task 23 added `Rule("ability", _path_under("beeswarm/bee/ability/"), ...)`
        # (dbb4fbed), which matches that path and precedes the catch-all, so the test silently
        # stopped testing the catch-all and began asserting the catch-all's verdict against the
        # ability rule's - which is why it sat red, byte-identical, through every slice since.
        #
        # `beeswarm/bee/` and not `beeswarm/bee/ability/` is therefore load-bearing, and the
        # content is untouched so the assertion still covers the part worth covering: the `hive`
        # root remapping onto `simulator.beeswarm.ability` with the `bee.abilities.` strip.
        # The pairing is `test_a_new_ability_file_is_claimed_by_the_ability_rule` below, which
        # pins the other half -- and `record.rule` is asserted in both, because a verdict asserted
        # without the rule that produced it is how this test lost its subject in the first place.
        record = m.classify("beeswarm/bee/futureAbility.yml",
                            "hive:\n  bee:\n    abilities:\n      telekinesis:\n        type: POLLEN\n")
        self.assertEqual(record.rule, "game")
        self.assertEqual(record.target, "simulator.beeswarm.ability.telekinesis")
        self.assertEqual(record.status, "deferred")

    def test_a_new_ability_file_is_claimed_by_the_ability_rule(self):
        # The other half of the pair above, and the ordering that was unpinned for ten slices.
        # `ability` has to precede the catch-all, because the catch-all cannot express what
        # happens here: four of the seventeen monolith ability files declare the BARE
        # `hive.bee.abilities` key, and `game_target` collapses all four onto
        # `simulator.beeswarm.ability` (pinned by the game-roots test below) - a prefix no
        # shipped file has, because those four were split four ways. So a new ability file is
        # `migrated` by the ability rule, not `deferred` by the catch-all, and its target is
        # the placeholder rather than a name.
        record = m.classify("beeswarm/bee/ability/telekinesis.yml",
                            "hive:\n  bee:\n    abilities:\n      telekinesis:\n        type: POLLEN\n")
        self.assertEqual(record.rule, "ability")
        self.assertEqual(record.target, "simulator.beeswarm.ability.<kind>")
        self.assertEqual(record.status, "migrated")

    def test_the_kind_placeholder_is_expanded_by_the_shipped_prefixes_and_is_not_one(self):
        # What `<kind>` means, held to the tree it describes. It is a placeholder in angle
        # brackets and cannot be a literal name:
        #
        #   * no monolith ability file declares one - all seventeen `class:` values are FQCNs
        #     (`...ability.vicious.Impale`), so nothing in the source is spelled `<kind>`;
        #   * the file -> kind map is not derivable from the path. mark.yml lands on
        #     `pollen-mark`, not `mark`, and vicious.yml carries TWO kinds (`impale` and
        #     `shooting-spike`) off its two classes, neither of them its file name.
        #
        # Seventeen files, eighteen prefixes, so one rule cannot carry one target per file even
        # in principle: `Rule.target` is a single string. The expansion is recorded in
        # configs/ability.yml, whose group comments name the file each prefix came from, and
        # this is the assertion that keeps the placeholder honest.
        record = by_source()["beeswarm/bee/ability/beamStorm.yml"]
        stem, dot, placeholder = record.target.rpartition(".")
        self.assertEqual(placeholder, "<kind>")
        self.assertEqual(dot, ".")
        self.assertEqual(stem, "simulator.beeswarm.ability")

        shipped = m.parse_yaml(configs("ability.yml"), "ability.yml")
        abilities = shipped["simulator"]["beeswarm"]["ability"]
        self.assertEqual(len(abilities), 18)
        self.assertEqual(sum(len(entry["abilities"]) for entry in abilities.values()), 35)
        paths = {f"{stem}.{prefix}" for prefix in abilities}
        for path in sorted(paths):
            with self.subTest(path=path):
                self.assertTrue(path.startswith(stem + "."))
        # And the placeholder is not itself a shipped prefix, which is the claim that it is a
        # placeholder: a rule whose target string were literal would name one that does not exist.
        self.assertNotIn(record.target, paths)

        # Every ability file the rule claims, so the expansion covers all seventeen. A rule that
        # stopped matching one would drop it to the catch-all, which cannot name its target.
        index = by_source()
        ability_files = [source for source in monolith()
                         if source.startswith("beeswarm/bee/ability/")]
        self.assertEqual(len(ability_files), 17)
        for source in sorted(ability_files):
            with self.subTest(source=source):
                self.assertEqual(index[source].rule, "ability")
                self.assertEqual(index[source].target, record.target)

    def test_a_new_game_file_under_a_new_root_is_rejected(self):
        # GAME_ROOTS is the allow-list for roots. A new one needs a decision, not a guess.
        with self.assertRaises(m.MigrationError) as caught:
            m.classify("beeswarm/whatever.yml", "brandnewroot:\n  a: 1\n")
        self.assertIn("No GAME_ROOTS entry", str(caught.exception))

    def test_a_multi_root_file_needs_its_own_rule(self):
        # `game` derives its target from the key, and a file with two keys has no single
        # target. Better a hard error than a coin flip.
        with self.assertRaises(m.MigrationError) as caught:
            m.classify("beeswarm/anything.yml", "beeswarm:\n  a: 1\nhive:\n  b: 2\n")
        self.assertIn("exactly one key path", str(caught.exception))

    def test_status_totals_add_up(self):
        statuses: dict[str, int] = {}
        for record in records():
            statuses[record.status] = statuses.get(record.status, 0) + 1
        self.assertEqual(sum(statuses.values()), 136)
        # 34 migrated + 2 partial + 2 reconciled + 8 dropped = 46 files decided now.
        #
        # The wave-2 rows are Task 17's tool.yml (1), Task 18's four armour files (4), Task 19's
        # five amulet files (5), Task 20's booster.yml (1), Task 22's two shop files (2), Task 23's
        # sixteen ability files (16), Task 24's badge.yml (1), Task 25's perks.yml (1) and Task
        # 26's battle-pass.yml (1): 1 + 4 + 5 + 1 + 2 + 16 + 1 + 1 + 1 = 32, plus stats.yml from
        # Wave 1, which is `migrated` on wave 1 rather than 2. Each group moved together with its
        # prefix, so `deferred` fell by exactly those 32 across the nine.
        #
        # This assertion was STALE by eighteen before Task 24 and still failed: it expected
        # `migrated == 14`, a number from before Task 17, while the generated table in
        # configs/README.md and `migrate_configs.py`'s own `--check` had both moved on. It is
        # corrected here to the counts the table actually carries, and the wave-2 breakdown is
        # spelled out above so the next slice can see which file has to move rather than only that
        # something did.
        #
        # The 2 are the shop, and the arithmetic moved by exactly them: both files land on
        # `shop.list` - the same key collision the tool/armour/amulet rules resolved - so one rule
        # covering `beeswarm/shop/` moves both at once. `migrated` is a claim about VALUES being in
        # the tree today, and 27 products at the monolith's honey prices are; the other 55 of the
        # monolith's 82 shop entries are omitted for a reason the rule and configs/shop.yml both
        # state, and BssShopTest holds the file to that list.
        # Task 27's five files moved `deferred` -> `migrated` and nothing else did, so the count
        # moved by exactly 5: 34 + 5 = 39. It is the five `item/special/*.yml` files, and the fact
        # that they did NOT collide is the reason this slice is worth a number rather than a shrug -
        # see the special-item rule in migrate_configs.py. `deferred` is derived below, so it fell
        # by the same 5 on its own.
        #
        # Wave 2's egg slice moved TWO more, `deferred | later` -> `migrated | 2`, so the count moved
        # by exactly 2: 39 + 2 = 41. They are `beeswarm/bee/beeType.yml` and
        # `beeswarm/item/egg.yml`, and they are the only two files a slice has ever moved out of the
        # catch-all `game` rule into one of their own - both because each of them retired a THROW
        # rather than filling in a value, which is the only reason to write a rule that specific.
        # `beeswarm/bee/bee.yml` did NOT move at that point and stayed `deferred | later`: it lands on
        # the SAME prefix as beeType.yml, its five keys are all feeding-and-gifting numbers, and no
        # treat existed on this platform. BOTH halves of that sentence stopped being true when the
        # treat slice landed, which is why it is quoted rather than deleted.
        #
        # Wave 2's treat slice moved THREE, and by three different amounts, which is why this is a
        # separate paragraph rather than another line on the list above:
        #
        #   beeswarm/item/treat.yml    deferred -> migrated   +1 migrated
        #   beeswarm/item/jelly.yml    deferred -> migrated   +1 migrated
        #   beeswarm/bee/bee.yml       deferred -> partial    +1 partial
        #
        # 41 + 2 = 43 migrated and 2 + 1 = 3 partial. The jelly is a second migrated file because the
        # transform's rarity ladder is portable even though its gifting is not - a slice that ports a
        # subsystem half a family at a time still moves the file, and the note says which half.
        #
        # The third is the interesting one, and it is the first time `partial` has moved for a reason
        # other than a monolith file with placeholders in it. `bee.yml` shares its prefix with
        # `beeType.yml`, which already binds `BssBeeTypeConfig` there, and ConfigurationService binds
        # one class at one prefix - so the single key worth carrying needed a prefix of its own
        # (`simulator.beeswarm.bee.feed`, the only CHILD prefix in the tree) and the file is `partial`
        # rather than `migrated` because one of its five keys is not carried. Three of the other four
        # are named in the `bee-feed` rule: `egg-returnable` is already a Java constant,
        # `favourite-food` was DEAD in the monolith, and `treat-giftable` plus `treat-gift-amount`
        # gate a gifting path that cannot fire.
        #
        # Task 31, the modifier slice, moved TWO more out of `deferred`, and it is the first slice
        # to move a file whose TARGET PREFIX also changed:
        #
        #   beeswarm/item/modifier/stat-modifier.yml        deferred -> migrated   +1 migrated
        #   beeswarm/item/lootbox/modifier-lootbox.yml      deferred -> migrated   +1 migrated
        #
        # 43 + 2 = 45 migrated. Both are the same shape of move, and both are the first time a file
        # has been GENERATED rather than transcribed: each ships its data plus its generator's inputs
        # and the definitions are computed, because the monolith computed them too
        # (ItemModifierConfiguration's @PostConstruct for 320, modifierItemProvider for 40). The
        # second also MOVED PREFIX, off the platform's world-shaped `simulator.lootBox` and onto
        # `simulator.beeswarm.item.lootbox`, which is a stronger claim than a status: it says the
        # platform's crate could not hold this game's crate at all.
        #
        # Task 32, the mob slice, moved NINE and it is the first time `partial` moved by more than
        # one file in a single slice:
        #
        #   beeswarm/mob/{spider,cave-bear,king-beetle,ladybug,mantis,rhino-beetle,
        #                   scorpion,snail,werewolf}.yml     deferred -> partial   +9 partial
        #
        # 2 + 1 + 9 = 12 partial. `migrated` did not move: every one of the nine lands on
        # `simulator.beeswarm.mob` with values in the tree today (all nine enemy definitions, verbatim),
        # but three keys are dropped and three more are carried with no reader, so `partial` is the
        # honest verdict rather than the generous one. It is also the first slice where ONE rule moved
        # NINE files, and the first whose rule is a list of nine explicit paths - because
        # `beeswarm/mob/ant.yml` (the ant family, under `mob.ant`) and
        # `beeswarm/mob/event/rogue-vicious-bee.yml` share the directory and must NOT move, so
        # `_path_under("beeswarm/mob/")` would have taken eleven files and been wrong about two.
        #
        # The decisive half of the decision is not in the counts at all: there is NO SOURCE OF MOBS on
        # this platform. `spawnArea` resolves to nothing (six of the nine name a field that is deferred
        # and three name a Wada box that does not exist here), and the NMS entity that would stand in
        # that area is unported. That is why the nine are `partial` AND why no ServerBeeAttackHandler
        # is registered - see `EnemyMobService`'s class comment in the plugin and the `mob` rule.
        #
        # The totals are the same five assertions this test always made, and this block is STRONGER
        # than the one it replaces rather than merely different, because
        # test_the_modifier_files_are_generated_and_the_crate_left_the_platforms_lootbox below
        # checks those two files BY NAME and the prefix each now targets, and
        # test_the_mob_rule_moves_nine_files_and_not_the_two_that_share_their_directory below does
        # the same for these nine. A bare `45` would have accepted any two rules moving at all, which
        # is exactly the drift these breakdown paragraphs exist to prevent.
        # Task 34, the donate slice, moved ONE out of `deferred` and into `migrated`, and left the
        # other alone:
        #
        #   sprukkit/core/donate.yml            deferred -> migrated   +1 migrated
        #   sprukkit/wada/menu/donate-menu.yml  deferred -> deferred    (re-worded, wave 3)
        #
        # 45 + 1 = 46 migrated, and `deferred` fell by one on its own because it is derived. The
        # menu file staying `deferred` is a decision and not an omission: the platform binds the
        # whole menu, so no wave will port it, and marking it `dropped` would trip the value-leak
        # guard on exactly the product ids and prices the catalogue rule is supposed to carry - the
        # menu reaches them through Spring placeholders. See the `donate-menu` rule.
        #
        # Task 36, the sprinkler slice, moved ONE more, and it is the first `item/equipable/*` move
        # whose target prefix did NOT change:
        #
        #   beeswarm/item/equipable/sprinkler/sprinkler.yml   deferred -> migrated   +1 migrated
        #
        # 46 + 1 = 47 migrated. The target is the string the mechanical derivation already produced,
        # because the monolith's key was the bare `item.shopItem.sprinkler` - so unlike the modifier
        # and lootbox crates this move asserts nothing about the platform being unable to hold the
        # content, only that the content is now here. Its sibling `sprinkler-structure.yml` did NOT
        # move and stays on the deferred `bounding-boxes` rule for wave 4, which is the shape the
        # armour's four-files-one-key and the amulet's five-files-one-key moves had and this does
        # not. The retyping finding is in the rule note: all three stats are `countable` in the
        # monolith and `flat` in simulator.stat, so NO STAT_TYPE_OVERRIDES row was needed - the only
        # family in the port of which that is true.
        # Task 37, the structure slice, moved SIX more, and it is the fourth one-key-many-files
        # move after the armour's four, the amulet's five and this one:
        #
        #   beeswarm/structure/antAccessor.yml      deferred -> migrated
        #   beeswarm/structure/blender.yml          deferred -> migrated
        #   beeswarm/structure/booster.yml          deferred -> migrated
        #   beeswarm/structure/dispenser.yml        deferred -> migrated
        #   beeswarm/structure/instantConverter.yml deferred -> migrated
        #   beeswarm/structure/sprout-summoner.yml  deferred -> migrated
        #
        # 47 + 6 = 53 migrated, and `deferred` fell by six on its own because it is derived. All six
        # declared the bare key `structure`, so this is a live key collision and not a tidy-up:
        # the monolith's own StructureConfiguration walked one `structure` array and built
        # Map<String, Structure> keyed by id, which means of the last file merged only its three
        # instant converters survived. The seventh file, `structure.yml`, did NOT move and stays on
        # the deferred `bounding-boxes` rule - it declares `game.world.uniqueBoundingBoxes`, not a
        # structure entry, and it is the evidence that field geometry was never in config.
        #
        # Task 38, the flame and the bubble, moved TWO more, and neither was a key collision: the
        # two files declare the bare `beeswarm.flame` and `beeswarm.bubble` paths, so the `game`
        # catch-all had already reserved the prefix each rule now claims and the only thing that
        # changed is the verdict.
        #
        #   beeswarm/flame.yml   deferred -> migrated   (9 keys; the one game prefix that grants a
        #                                                    stat, `flame-heat`'s two buffs, which
        #                                                    the monolith shipped COMMENTED OUT and
        #                                                    which came from a Java initialiser
        #                                                    typed `percentage` against a
        #                                                    simulator.stat that declares both
        #                                                    names `flat` - so they are written as
        #                                                    `flat` here, unchanged, or the effect
        #                                                    grants nothing at all)
        #   beeswarm/bubble.yml  deferred -> migrated   (6 keys, none of them a stat)
        #
        # 53 + 2 = 55, and Wave 3 slice 8's phenomenon system is +4 on top of that:
        #
        #   beeswarm/phenomenon/phenomenon.yml  deferred -> migrated  (the picker: four relative
        #                                                          weights and period 15m, none of
        #                                                          them a stat, and TWO of the four
        #                                                          ids have no handler so the
        #                                                          service filters them)
        #   beeswarm/phenomenon/draught.yml     deferred -> migrated  (3 keys; the number that
        #                                                          finally writes FlameService's
        #                                                          lifetime multiplier)
        #   beeswarm/phenomenon/rain.yml        deferred -> migrated  (3 keys; three ported effects
        #                                                          and three missing ones)
        #   beeswarm/phenomenon/snow.yml        deferred -> migrated  (2 keys, registered with NO
        #                                                          consumer - see the rule's note)
        #
        # `goo-slime.yml` stays `deferred` and is the reason the four moved together rather than all
        # five: its numbers are spawn parameters for a subsystem that does not exist, so there is no
        # bean to register and nothing for one to be read by.
        #
        # 55 + 4 = 59.
        #
        # Task 43 then moved TWO rules off `dropped` and onto `migrated`, and this is the only
        # place the count says so:
        #
        #   sprukkit/core/permission.yml  dropped -> migrated  (the 5 personal player UUIDs are
        #                                                        restored, verbatim, BY OWNER ORDER
        #                                                        against this tool's own advice)
        #   sprukkit/wada/chat.yml        dropped -> migrated  (the per-realm chat id likewise)
        #
        # `check_superseded` scans on `status == "dropped"`, which is why the STATUS moved and not
        # the target: with the rules still `dropped`, `--check` fails with 26 findings and exit 1.
        # `partial` did not move even though Task 43 shipped all sixteen fields, because the
        # `field` rule's `partial` is about the geometry (still a Wada-registry placeholder) rather
        # than about how many entries shipped.
        #
        # 59 + 2 = 61.
        #
        # Task 54 moved EIGHT files off `deferred` and onto `migrated`, and they are the whole of
        # `beeswarm/sprout/`: sprout.yml (the weights and the two durations) and the seven kind files,
        # which ALL declared the bare key `sprout` and so collapse onto one prefix. The eighth file in
        # that directory, sprout-structure.yml, declares `game.world.uniqueBoundingBoxes` and stays on
        # the deferred `bounding-boxes` rule - which is why the new rule's matcher names eight files
        # and the directory holds nine.
        #
        # 61 + 8 = 69.
        #
        # Task 56 moved ONE file, `beeswarm/challenge/ant.yml`, off `deferred` and onto `migrated` -
        # the thirteenth and last of the eleven `deferred | later` files to land, and the first whose
        # reserved prefix was a CHILD (`simulator.beeswarm.challenge.ant`, because the monolith's own
        # key was `challenge.ant`). It is the last big gameplay file left unclaimed; what remains in
        # `deferred | later` after this slice is celebration, discord, beeswarm.yml, kit and the
        # fifteen item/inventory documents, none of which has a subsystem on this platform.
        #
        # 69 + 1 = 70.
        #
        # Task 57 moved ONE file onto `partial` rather than onto `migrated`, and the choice is the
        # substance rather than a bookkeeping detail. `beeswarm/item/inventory.yml` declares FOUR
        # `item.base.other` entries and exactly one of them is carried - `ant-pass` - because it is
        # the only one of the four with a reader in this tree. `ticket` is the vending machines'
        # currency and `ShopProductDefinition.price` is a map of resource names; `slime` is
        # amulet-upgrade material with no consumer; `star-essence` was not even an `ItemName` constant
        # in the monolith. Claiming `migrated` for a file that carries a quarter of itself is the same
        # lie the composition root's rule is about, applied to config, and `partial` is the status
        # this tool has for exactly that (it is why `field.yml` and `bee.yml` are partial too).
        #
        #   beeswarm/item/inventory.yml   deferred -> partial   +1 partial
        #
        # So `migrated` did NOT move on this slice and `partial` went 12 -> 13. The prefix is
        # `simulator.beeswarm.item.base.other` - which the tool derives from the file's KEY PATH
        # (`item` -> `base` -> `other`) and not from its name, and its own `document_keys` docstring
        # quotes this file as the example of that rule.
        #
        #   beeswarm/celebration/easter.yml   deferred -> migrated   +1 migrated
        #
        # Task 63 moved ONE file, `beeswarm/celebration/easter.yml`, off the `game` catch-all's
        # `deferred | later` and onto `migrated`, at the tool's OWN already-reserved prefix
        # `simulator.beeswarm.celebration.easter` (the file declared the key path
        # `beeswarm.celebration.easter`, and the tool derives its target from exactly that). It is
        # `migrated` and not `partial` because every value the file declared - a name and two dates -
        # is carried, and the shipped window having CLOSED in May 2025 is the monolith's own state
        # rather than anything this slice left behind.
        #
        # It is worth naming what it is NOT: an arena event. `configs/event.yml` still carries the
        # `placeholder` EventProperties and still should - the celebration is a server-wide seasonal
        # NPC hunt with no arena, no world and no reward band, so it is not an `EventProperties` and
        # replacing the placeholder with it would have been the wrong subsystem entirely.
        #
        # 70 + 1 = 71.
        self.assertEqual(statuses["migrated"], 71)
        self.assertEqual(statuses["partial"], 13)
        self.assertEqual(statuses["reconciled"], 2)
        self.assertEqual(statuses["dropped"], 6)
        # DERIVED, and this is the part Task 25 made stronger rather than merely different. `migrated`
        # and `deferred` move in opposite directions by the same amount on every slice that lands
        # one, so pinning both as literals made a single migration fail twice with two unrelated
        # numbers and a reader who had to work out which one was the real story. Pinning the
        # DECIDED set and deriving the rest means exactly one number can drift, and it is the one
        # the breakdown above is written to explain.
        self.assertEqual(statuses["deferred"], 136 - 71 - 13 - 2 - 6)

    def test_the_structure_rule_moves_six_files_and_not_the_seventh(self):
        # The same shape as the mob rule's, and the same reason: `beeswarm/structure/` holds SEVEN
        # files, and the seventh is not a structure entry at all. `structure.yml` declares
        # `game.world.uniqueBoundingBoxes` - five ids whose geometry came from the Wada registry -
        # so a `_path_under("beeswarm/structure/")` would have taken it and moved 17 bounding-box
        # ids onto a prefix that binds a List<StructureDefinition>, which fails reload() with a
        # validation error naming the wrong file.
        moved = {source: record for source, record in by_source().items()
                 if record.rule == "structure"}
        self.assertEqual(6, len(moved), "the structure rule is a list of six explicit paths")
        for source in ("beeswarm/structure/antAccessor.yml", "beeswarm/structure/blender.yml",
                       "beeswarm/structure/booster.yml", "beeswarm/structure/dispenser.yml",
                       "beeswarm/structure/instantConverter.yml",
                       "beeswarm/structure/sprout-summoner.yml"):
            record = moved.get(source)
            self.assertIsNotNone(record, source + " did not move")
            self.assertEqual("migrated", record.status, source)
            self.assertEqual("simulator.beeswarm.structure", record.target, source)
            self.assertEqual("structure", record.monolith_key,
                             source + " declared the bare `structure` key, and all six did - which "
                                       "is the collision the rule note claims")

        seventh = by_source()["beeswarm/structure/structure.yml"]
        self.assertEqual("bounding-boxes", seventh.rule,
                         "the bounding-box file stays on the deferred rule for wave 4")
        self.assertEqual("deferred", seventh.status)
        self.assertEqual("simulator.beeswarm.world.boxes", seventh.target)

    def test_the_structure_rule_note_names_every_dropped_key(self):
        # The re-keying is the substance of the rule and it lives only in the note, so a rule that
        # still says "migrated" while the note stops naming what was dropped would let a future
        # reader believe `name:` was carried. Each of these is a claim the shipped
        # configs/structure.yml has to agree with.
        note = next(rule for rule in m.RULES if rule.rule_id == "structure").note
        for needle, why in (
                ("class: becomes an enum type:",
                 "Class.forName became an enum, so a typo is a binding failure not a boot throw"),
                ("name: and answer: are dropped",
                 "name: was already dead in the monolith and answer: had no reader without a "
                 "dialog; both are gone from structure.yml"),
                ("location: becomes point:",
                 "the value was always a map point NAME, and the rename is what keeps the config "
                 "free of Bukkit"),
                ("no default cooldown",
                 "the dispenser is the one kind whose only cooldown came from its own config entry"),
                ("FlatStat",
                 "the booster's buff is built in Java against a flat POLLEN"),
                ("NOT adjusted",
                 "the value keeps the monolith's 1.0 and is NOT booster.yml's minus 1.0, because "
                 "the +1 is at the read site in fieldBoost's consumer"),
                ("RULE_NOT_PORTED",
                 "five of the six kinds refuse by name rather than silently doing nothing")):
            self.assertIn(needle, note, "the structure rule note must still say: " + why)

    def test_the_structure_rule_notes_the_one_retyped_buff_and_adds_no_override_row(self):
        # The booster's buff is the one `percentage`-against-`flat` mismatch in the family, and it
        # is NOT in this file - it is built in Java by BoosterStructure.toFieldEffect. So no
        # STAT_TYPE_OVERRIDES row exists for POLLEN, and POLLEN was already required before this
        # slice (which is why the required-names count is still 50 and not 51).
        self.assertNotIn("POLLEN", m.STAT_TYPE_OVERRIDES)
        self.assertIn("POLLEN", m.required_stat_names())
        self.assertEqual(50, len(m.required_stat_names()))

    def test_the_mob_rule_moves_nine_files_and_not_the_two_that_share_their_directory(self):
        # The `mob` rule is a list of NINE explicit paths, and that is a claim worth checking rather
        # than a shape worth assuming: `beeswarm/mob/` also holds `ant.yml` (the ant family, key
        # `mob.ant`) and `event/rogue-vicious-bee.yml` (key `beeswarm.mob.rogue-vicious-bee`), and
        # BOTH configure subsystems with no platform counterpart at all. A `_path_under("beeswarm/
        # mob/")` would have taken eleven files and been wrong about two - and wrong silently, since
        # the generated table would simply show them as partial.
        moved = {source: record for source, record in by_source().items()
                 if record.rule == "mob"}
        self.assertEqual(9, len(moved))
        for source in ("beeswarm/mob/spider.yml", "beeswarm/mob/cave-bear.yml",
                       "beeswarm/mob/king-beetle.yml", "beeswarm/mob/ladybug.yml",
                       "beeswarm/mob/mantis.yml", "beeswarm/mob/rhino-beetle.yml",
                       "beeswarm/mob/scorpion.yml", "beeswarm/mob/snail.yml",
                       "beeswarm/mob/werewolf.yml"):
            record = moved.get(source)
            self.assertIsNotNone(record, source + " did not move")
            self.assertEqual("partial", record.status, source)
            self.assertEqual("3", record.wave, source)
            self.assertEqual("simulator.beeswarm.mob", record.target, source)

        # And the two that must NOT have moved, named.
        for source in ("beeswarm/mob/ant.yml", "beeswarm/mob/event/rogue-vicious-bee.yml"):
            record = by_source()[source]
            self.assertNotEqual("mob", record.rule,
                                source + " is an unported subsystem and must stay on the catch-all")
            self.assertEqual("deferred", record.status, source)

    def test_the_modifier_files_are_generated_and_the_crate_left_the_platforms_lootbox(self):
        # The two rules Task 31 added, checked for the two facts that are easy to lose and
        # expensive to lose quietly: that each file is GENERATED rather than transcribed, and
        # that the crate moved OFF the platform's own lootbox prefix.
        #
        # The prefix assertion is the strong one. Moving the crate back onto `simulator.lootBox`
        # would look harmless in the generated table - the platform binds it and it is the
        # obvious home - and it is a boot failure: LootBoxService.initializeLootBox resolves a
        # WorldPoint baked into a world map and requires a Wada WorldText, neither of which this
        # repository can declare, and one missing point throws inside SimulatorModule.preInit().
        # The monolith's crate was an inventory item.
        by_source = {record.source: record for record in records()}
        self.assertIn("beeswarm/item/modifier/stat-modifier.yml", by_source)
        modifier = by_source["beeswarm/item/modifier/stat-modifier.yml"]
        self.assertEqual("migrated", modifier.status)
        self.assertEqual("simulator.beeswarm.item.modifier", modifier.target)

        self.assertIn("beeswarm/item/lootbox/modifier-lootbox.yml", by_source)
        crate = by_source["beeswarm/item/lootbox/modifier-lootbox.yml"]
        self.assertEqual("migrated", crate.status)
        self.assertEqual("simulator.beeswarm.item.lootbox", crate.target)

        # And both notes have to SAY the two things a reader would otherwise have to derive from a
        # diff: that the definitions are generated rather than transcribed, and - for the crate -
        # that simulator.lootBox keeps its placeholder rather than being replaced.
        self.assertIn("GENERATED", modifier.note.upper())
        self.assertIn("simulator.lootBox", crate.note)

    def test_the_four_armour_files_share_one_prefix_and_it_is_not_bag(self):
        # The collision, pinned. All four of the monolith's armour files declared the SAME key path
        # (`item.shopItem.armor.bag.list`), so the merged tree kept whichever bound last and three
        # of the four families were unreachable. The migration tool was faithful to that bug; Task
        # 18 resolved it, and the shape of the fix is that all four now point at one prefix with
        # no `bag` segment in it. A future rule that re-adds `bag`, or that splits them onto four
        # prefixes the platform does not register, fails here rather than in a boot log.
        armour = [
            record for record in records()
            if record.source.startswith("beeswarm/item/equipable/armor/")
        ]
        self.assertEqual(4, len(armour))
        for record in armour:
            with self.subTest(source=record.source):
                self.assertEqual("simulator.beeswarm.item.shopItem.armor", record.target)
                self.assertNotIn("bag", record.target)
                self.assertEqual("migrated", record.status)
                # The monolith's own key is still recorded verbatim, collision and all: the table
                # documents what the files said, which is how a reader spots the bug.
                self.assertEqual("item.shopItem.armor.bag", record.monolith_key)

    def test_dropped_only_names_platform_superseded_prefixes(self):
        for record in records():
            if record.status == "dropped" and record.target != "—":
                with self.subTest(source=record.source):
                    self.assertIn(record.target, m.PLATFORM_SUPERSEDED)

    def test_simulator_stat_and_world_are_never_dropped(self):
        # The corrected drop-list: these two are this project's own content.
        index = by_source()
        self.assertEqual(index["beeswarm/stats.yml"].status, "migrated")
        self.assertEqual(index["beeswarm/stats.yml"].target, "simulator.stat")
        self.assertEqual(index["beeswarm/world.yml"].target, "simulator.world")
        self.assertNotEqual(index["beeswarm/world.yml"].status, "dropped")

    def test_game_roots_collapse_the_monoliths_redundant_segments(self):
        self.assertEqual(m.game_target("beeswarm.bee.beeTypes"), "simulator.beeswarm.bee.beeTypes")
        self.assertEqual(
            m.game_target("hive.bee.abilities.heart-wave"), "simulator.beeswarm.ability.heart-wave"
        )
        self.assertEqual(m.game_target("hive.bee.abilities"), "simulator.beeswarm.ability")
        self.assertEqual(
            m.game_target("sprout.type.commonsprout"), "simulator.beeswarm.sprout.type.commonsprout"
        )

    def test_an_unmapped_root_is_an_error(self):
        with self.assertRaises(m.MigrationError):
            m.game_target("nosuchroot.thing")

    def test_spring_profiles_come_from_both_places_spring_puts_them(self):
        activate = "spring:\n  config:\n    activate:\n      on-profile: \"dev,test,prod\"\n"
        self.assertEqual(
            m.spring_profiles(m.parse_yaml(activate, "t"), "sprukkit/core/realm.yml"),
            ("dev", "test", "prod"),
        )
        # sprukkit-dev.yml names its profile in the file name instead.
        self.assertEqual(
            m.spring_profiles(m.parse_yaml("a: 1\n", "t"), "sprukkit/sprukkit-test.yml"), ("test",)
        )
        self.assertEqual(m.spring_profiles(m.parse_yaml("a: 1\n", "t"), "sprukkit/world.yml"), ())

    def test_placeholder_names_are_extracted_not_resolved(self):
        found = m.placeholders(
            'a: "${MONGO_HOST:localhost:27017}"\n'
            'b: "${beeswarm.version}"\n'
            'c: "https://h/v${beeswarm.version}/x.png"\n'
        )
        self.assertEqual(found, ("MONGO_HOST", "beeswarm.version"))

    def test_the_monoliths_keys_are_not_its_file_names(self):
        # The premise of the whole exercise, pinned: `ability/bearMorph.yml` is at
        # `hive.bee.abilities` and holds five entries, and `item/inventory.yml` is at
        # `item.base.other`.
        index = by_source()
        self.assertEqual(index["beeswarm/bee/ability/bearMorph.yml"].monolith_key,
                         "hive.bee.abilities")
        self.assertEqual(index["beeswarm/item/inventory.yml"].monolith_key, "item.base.other")
        self.assertEqual(index["beeswarm/structure/structure.yml"].monolith_key, "game.world")
        self.assertEqual(index["sprukkit/core/realm.yml"].monolith_key,
                         "spring.config.activate + sprukkit.core.realm")


class StatMigrationTest(unittest.TestCase):
    """The additive part, and the review table behind it."""

    def setUp(self):
        self.stats = m.monolith_stats(
            m.parse_yaml(monolith()["beeswarm/stats.yml"], "beeswarm/stats.yml"), "beeswarm/stats.yml"
        )
        self.shipped = m.platform_stats(m.parse_yaml(configs("stat.yml"), "stat.yml"))
        self.migrated = m.migrate_stats(self.stats, self.shipped)
        self.entries = {e["name"]: e for e in self.migrated["simulator"]["stat"]["stats"]}
        self.merged = dict(self.shipped)
        self.merged.update(m.platform_stats(self.migrated))

    def test_the_monolith_declares_48_names(self):
        # A count worth pinning: the README's earlier "47" was an off-by-one, and a
        # migration that quietly lost a name would not notice.
        self.assertEqual(len(self.stats), 48)

    def test_migration_adds_exactly_what_is_missing(self):
        self.assertEqual(sorted(self.entries), sorted(set(self.stats) - set(self.shipped)))
        self.assertEqual(len(self.entries), 16)
        self.assertEqual(set(self.entries) & set(self.shipped), set())

    def test_migration_is_idempotent(self):
        # The property the whole design rests on: run it again and it has nothing to add.
        self.assertEqual(m.migrate_stats(self.stats, self.merged)["simulator"]["stat"]["stats"], [])

    def test_every_migrated_entry_is_complete(self):
        # StatDefinition: name/displayName/description are @NotBlank, textureDisplay @NotNull.
        for name, entry in self.entries.items():
            with self.subTest(name=name):
                self.assertIn(entry["type"], ("flat", "percent"))
                for key in ("name", "displayName", "description"):
                    self.assertTrue(entry[key].strip())
                self.assertTrue(entry["textureDisplay"]["path"].endswith(".png"))
                self.assertLessEqual(entry["minValue"], entry["defaultValue"])
                self.assertLessEqual(entry["defaultValue"], entry["maxValue"])

    def test_the_monoliths_own_numbers_survive(self):
        self.assertEqual(self.entries["PATCHES_COLLECT"]["maxValue"], 50.0)   # max-values
        self.assertEqual(self.entries["DEFENSE"]["maxValue"], 0.9)            # max-values
        self.assertEqual(self.entries["SOUL_COUNT"]["defaultValue"], 50.0)    # default-values
        self.assertEqual(self.entries["BOND_TREATS"]["defaultValue"], 1.0)    # default-values

    def test_a_percent_cap_is_not_an_amount_cap(self):
        # The monolith capped 2 of the 16; the rest fall back by type, and a 1000 cap on a
        # fraction would read as 100000% on a stat screen.
        uncapped = {"MOB_RESPAWN_TIME", "BOND_TREATS", "BEE_COLORLESS_ATTACK", "BEE_RED_ATTACK",
                    "BEE_BLUE_ATTACK", "JUMP_POWER", "LOOT_LUCK", "BEE_ABILITY_RATE",
                    "QUEST_PROGRESS", "TOOL_SPEED", "SOUL_COUNT", "SPRINKLER_COUNT",
                    "SPRINKLER_RADIUS", "SPRINKLER_RATE"}
        self.assertEqual(set(self.entries), uncapped | {"PATCHES_COLLECT", "DEFENSE"})
        for name, entry in self.entries.items():
            with self.subTest(name=name):
                self.assertLessEqual(entry["maxValue"], m.DEFAULT_MAX_BY_TYPE[entry["type"]])
                if name in uncapped:
                    self.assertEqual(entry["maxValue"], m.DEFAULT_MAX_BY_TYPE[entry["type"]])

    def test_the_type_table_overrides_the_mechanical_mapping(self):
        # BEE_ATTACK is `flat` in stat.yml, so its three colour siblings must be too:
        # Stat.canMerge compares getClass(), so a different type drops the bonus silently.
        for name in ("BEE_COLORLESS_ATTACK", "BEE_RED_ATTACK", "BEE_BLUE_ATTACK"):
            with self.subTest(name=name):
                self.assertEqual(m.platform_type(name, "percentage"), "flat")
        # The monolith's `progressive` has no platform counterpart, so DEFENSE is a review.
        self.assertEqual(m.platform_type("DEFENSE", "progressive"), "percent")
        # And the mechanical cases still are mechanical.
        self.assertEqual(m.platform_type("LOOT_LUCK", "percentage"), "percent")
        self.assertEqual(m.platform_type("TOOL_SPEED", "countable"), "flat")

    def test_an_unmapped_type_is_an_error_not_a_guess(self):
        # `progressive` is *mapped* to None, which is a decision that needs an override.
        # A type the table has never heard of is a different failure, and a
        # `.get(monolith_type, "flat")` default turned it into a silent `flat` -- the one
        # mistake this file must not make, because a wrong type is a stat that quietly
        # does nothing rather than an error.
        for monolith_type in ("progressive", "compound", "Ratio", ""):
            with self.subTest(monolith_type=monolith_type):
                with self.assertRaises(MigrationError) as caught:
                    m.platform_type("SOME_NEW_NAME", monolith_type)
                self.assertIn("SOME_NEW_NAME", str(caught.exception))

    def test_every_review_table_entry_is_used(self):
        # A stale row is a row nobody looked at, and a name with no display text cannot be
        # written at all, so keep the two tables exactly as wide as the migration.
        self.assertEqual(set(m.STAT_TYPE_OVERRIDES) - set(self.entries), set())
        self.assertEqual(set(m.STAT_DISPLAY) - set(self.entries), set())

    def test_the_composed_name_set_is_24_not_72(self):
        # The prose in the generated region has to state a denominator that is true, and
        # this is the number it derives. An earlier draft said "24 composed names" and then
        # "all 24 <COLOR>_POLLEN", which cannot both be right -- there are 8 pollen names,
        # 8 instant-conversion names and 8 field-capacity names.
        composed = m.composed_names()
        self.assertEqual(len(composed), 24)
        self.assertEqual(len(set(composed)), 24)
        self.assertEqual(len(m.POLLEN_COLORS), 8)
        for suffix, count in (("_POLLEN", 8), ("INSTANT", 8), ("_FIELD_CAPACITY", 8)):
            with self.subTest(family=suffix):
                self.assertEqual(len([n for n in composed if suffix in n]), count)
        # And every required name is a subset of what the catalogue declares.
        self.assertLessEqual(set(m.required_stat_names()), set(composed) | set(m.BEE_STAT_CONSTANTS))

    def test_required_names_match_the_java_side(self):
        # A re-derivation of BeeStatNames.allRequired(). The JVM enforces the real one
        # (ConfigResourcesTest.everyRequiredStatNameIsDeclaredInSimulatorStat); this is the
        # copy that lets --check report a missing name without starting a JVM.
        # 27 constants + 24 composed = 51, less the one collision (BEE_POLLEN is both a constant
        # and pollen(PollenColor.BEE)) = 50. Task 17 added the three tool stats, Task 18 the three
        # armour-only ones, Task 19 the one amulet-only one, Task 32 MOB_RESPAWN_TIME and Task 36 the
        # three sprinkler stats, so this was 39 before any of the five and the two sides have to move
        # together.
        #
        # The sprinkler three are the WORST of the five to lose, and the reason is in their rule-note
        # entry: SPRINKLER_RATE is the divisor of `tick % rate` in the once-per-second sweep, so a
        # regeneration that dropped it would leave a green build and a server where getStatValue
        # throws from inside the task SafeScheduler guards - which means every placed sprinkler in
        # the game stops watering and the log shows one line about one task.
        names = m.required_stat_names()
        self.assertEqual(len(names), 50)
        self.assertEqual(len(set(names)), 50, "BEE_POLLEN is both a constant and a composed name")
        # Task 32's one, named rather than only counted, for the reason BOND_TREATS is: it is read
        # by EnemyMobService.respawnCooldown from inside the bee tick, so losing it is a server that
        # throws where SafeScheduler.guard swallows it. It was declared in simulator.stat before the
        # mob slice and not *required*, which is the state that lets the generated file lose a name.
        self.assertIn("MOB_RESPAWN_TIME", names)
        # Task 19's one, named rather than only counted, so losing it is a named failure. It is the
        # ONLY genuinely amulet-only name: the shell amulet's other new buff, TOOL_POLLEN, was
        # already required as pollen(PollenColor.TOOL), because PollenColor has a TOOL colour -
        # which is why it is asserted below through the composed set rather than added as a
        # constant that would collide with it.
        self.assertIn("BOND_TREATS", names)
        self.assertIn("TOOL_POLLEN", m.composed_names())
        self.assertNotIn("TOOL_POLLEN", m.BEE_STAT_CONSTANTS,
                         "a constant here would be a second source for a name allRequired() "
                         "already composes, which is how BEE_POLLEN ended up in both")
        for name in names:
            with self.subTest(name=name):
                self.assertIn(name, self.merged)

    def test_the_catalogue_covers_every_monolith_name(self):
        self.assertEqual(len(self.merged), 56)
        self.assertEqual(set(self.stats) - set(self.merged), set())

    def test_the_shipped_generated_file_is_what_the_tool_would_write(self):
        # The idempotency check, from the test side: stat.yml + the shipped
        # stat-monolith.yml must already be closed under the migration.
        shipped_generated = m.platform_stats(m.parse_yaml(configs("stat-monolith.yml"),
                                                          "stat-monolith.yml"))
        self.assertEqual(m.migrate_stats(self.stats, {**self.shipped, **shipped_generated})
                         ["simulator"]["stat"]["stats"], [])
        self.assertEqual(shipped_generated, {k: v for k, v in self.merged.items()
                                             if k not in self.shipped})


class GeneratedRegionTest(unittest.TestCase):
    """The README region is a tool-owned region of a hand-written file, so the splice has
    to be exact or a prose edit gets eaten."""

    def test_appends_when_absent(self):
        region = m.GENERATED_BEGIN + "\nbody\n" + m.GENERATED_END
        self.assertEqual(m.replace_generated_region("prose\n", region), "prose\n\n" + region + "\n")

    def test_replaces_in_place_and_leaves_the_prose_alone(self):
        old = m.GENERATED_BEGIN + "\nold\n" + m.GENERATED_END
        new = m.GENERATED_BEGIN + "\nnew\n" + m.GENERATED_END
        text = f"before\n\n{old}\n\nafter\n"
        self.assertEqual(m.replace_generated_region(text, new), f"before\n\n{new}\n\nafter\n")

    def test_is_idempotent(self):
        region = m.GENERATED_BEGIN + "\nbody\n" + m.GENERATED_END
        once = m.replace_generated_region("before\n", region)
        self.assertEqual(m.replace_generated_region(once, region), once)

    def test_a_region_without_markers_is_an_error(self):
        # Otherwise every run would append another copy, and the README would grow a
        # checklist nobody can regenerate.
        with self.assertRaises(m.MigrationError):
            m.replace_generated_region("prose\n", "REGION")

    def test_a_half_removed_marker_is_an_error(self):
        with self.assertRaises(m.MigrationError):
            m.replace_generated_region("prose\n" + m.GENERATED_BEGIN + "\nold\n",
                                       m.GENERATED_BEGIN + "\nn\n" + m.GENERATED_END)

    def test_the_checklist_states_the_root_count_it_computed(self):
        # A hard-coded "fourteen" would rot the moment the monolith is re-read, and it was
        # only right by luck; this pins that the number is derived.
        findings = m.Findings()
        m.check_entry_counts(monolith(), findings)
        rendered = m.render_checklist(records(), findings, m.monolith_stats(
            m.parse_yaml(monolith()["beeswarm/stats.yml"], "s"), "s"))
        roots = sorted({r.monolith_key.split(" ")[0].split(".")[0] for r in records()})
        self.assertIn(f"**{len(roots)} different top-level keys**", rendered)
        self.assertEqual(len(roots), 14)
        # `hive` is the abilities tree, `spring` is Spring Boot's, and neither is a directory
        # name anywhere in the monolith.
        self.assertIn("`hive`", rendered)
        self.assertIn("`spring`", rendered)

    def test_a_table_row_has_as_many_cells_as_its_header(self):
        # `application.yml` holds four key paths and lands in a markdown table; a pipe
        # inside that cell would end it and shift every column after it.
        findings = m.Findings()
        m.check_entry_counts(monolith(), findings)
        rendered = m.render_checklist(records(), findings, m.monolith_stats(
            m.parse_yaml(monolith()["beeswarm/stats.yml"], "s"), "s"))
        header_width = 0
        for line in rendered.splitlines():
            if not line.startswith("|"):
                header_width = 0
                continue
            width = line.count("|")
            if not header_width:
                header_width = width
            self.assertEqual(width, header_width, line)


class EndToEndTest(unittest.TestCase):
    """`main` end to end, because the pieces are only worth anything together."""

    def test_the_shipped_artifacts_are_what_the_tool_would_write(self):
        # main() reports every finding on stdout; a test run should be readable.
        with contextlib.redirect_stdout(io.StringIO()) as output:
            exit_code = m.main(["--check"])
        self.assertEqual(
            exit_code, 0,
            "configs/stat-monolith.yml or the README region is stale; run "
            f"{m.repo_root() / 'tools/migrate-configs/migrate_configs.py'}. Tool said:\n{output.getvalue()}",
        )

    def test_both_discovery_modes_see_the_same_tree_in_the_same_order(self):
        # A generated artifact whose row order depends on how the tree was found is not
        # reproducible, and --check could not say "identical" without knowing that. `main`
        # sorts after loading; this is the same guarantee on the inputs.
        with tempfile.TemporaryDirectory() as directory:
            base = Path(directory) / "configs"
            for source, text in monolith().items():
                target = base / source
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_text(text, encoding="utf-8")
            from_dir = dict(sorted(
                (str(path.relative_to(base)), path.read_text(encoding="utf-8"))
                for path in base.rglob("*.yml")
            ))
        self.assertEqual(from_dir, dict(sorted(monolith().items())))

    def test_monolith_dir_agrees_with_git_through_main(self):
        """The one that would catch a deleted sort in ``main``.

        The dict-comparison above is about the *inputs*; it cannot see a regression in
        ``main``'s own ordering, because it never calls ``main``. This one does: extract the
        monolith to a directory, run the real entry point against it, and require the same
        verdict. ``Path.rglob`` and ``git archive`` do not sort alike, so an unsorted
        ``main`` reorders a checklist row and this fails.
        """
        with tempfile.TemporaryDirectory() as directory:
            base = Path(directory) / "configs"
            for source, text in monolith().items():
                target = base / source
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_text(text, encoding="utf-8")
            with contextlib.redirect_stdout(io.StringIO()) as output:
                exit_code = m.main(["--check", "--monolith-dir", str(base)])
        self.assertEqual(exit_code, 0, output.getvalue())


class LocationIndependenceTest(unittest.TestCase):
    """The tool resolves its own repository, not the caller's working directory.

    `git ls-tree <commit> <pathspec>` resolves the pathspec relative to the current
    directory. Before this, `load_monolith` inherited the caller's `$PWD`, so it returned
    136 files from the repo root and **zero** from `tools/migrate-configs/` — and 33 of the
    suite's tests errored with "No .yml files under ... at e08774ee", which reads like a
    missing monolith rather than a wrong directory.
    """

    def test_load_monolith_works_from_the_tool_directory(self):
        self.assertEqual(len(monolith_from(TOOL_DIR)), 136)
        self.assertEqual(monolith_from(TOOL_DIR), dict(sorted(monolith().items())))

    def test_load_monolith_works_from_the_repo_root(self):
        self.assertEqual(len(monolith_from(REPO)), 136)

    def test_load_monolith_works_from_outside_the_repository(self):
        with tempfile.TemporaryDirectory() as outside:
            self.assertEqual(len(monolith_from(Path(outside))), 136)

    def test_the_failure_message_names_the_directory_it_resolved_from(self):
        # The old message was "No .yml files under <prefix> at <ref>", which points at the
        # commit. A reader hitting it has no way to learn the real cause, which was the
        # whole reason this was a latent trap rather than an honest error.
        #
        # A real repository with a prefix that holds nothing, so the empty-listing branch
        # is reached. A non-repository would fail earlier, in git itself, and prove nothing.
        with tempfile.TemporaryDirectory() as workdir:
            with self.assertRaises(MigrationError) as caught:
                m.load_monolith(m.MONOLITH_REF, "no/such/prefix", Path(workdir), REPO)
        message = str(caught.exception)
        self.assertIn("is not its repository", message)
        self.assertIn(str(REPO), message, "the message must name the directory it resolved from")

    def test_main_is_location_independent(self):
        # The whole entry point, not just the loader: `main` resolves the configs directory
        # and reads the tool's own source by path, and both have to be absolute for this to
        # hold. A `--check` that passed from one directory and failed from another would be
        # exactly the trap being closed.
        results = {}
        for label, directory in (("tool", TOOL_DIR), ("root", REPO)):
            previous = Path.cwd()
            os.chdir(directory)
            try:
                with contextlib.redirect_stdout(io.StringIO()) as output:
                    results[label] = m.main(["--check"])
            finally:
                os.chdir(previous)
            self.assertEqual(results[label], 0, f"from {label}: {output.getvalue()}")
        self.assertEqual(results["tool"], results["root"])

    def test_repo_root_is_found_from_the_tool_not_the_process(self):
        # And it is the real repository, found by walking up from __file__.
        self.assertTrue((m.repo_root() / "settings.gradle.kts").is_file())
        self.assertEqual(m.repo_root(), REPO)
        self.assertTrue(m.repo_root().is_absolute())
        # Cached, so a second call cannot be confused by a chdir in between.
        self.assertIs(m.repo_root(), m.repo_root())


class FindingsTest(unittest.TestCase):
    def test_identifying_values_skips_keys_and_short_scalars(self):
        # A key is structure, not content: the monolith's mongo block and ours both have a
        # `database` key, and matching on that would flag a correctly-shaped seed as a leak.
        # The two blocks are told apart by their *values* -- the monolith's bare
        # `${MONGO_DATABASE}` against this project's `${MONGO_DATABASE:beeswarm}`.
        self.assertEqual(m.identifying_values({"a": 0, "b": True, "c": "short"}), set())
        self.assertNotIn("database", m.identifying_values({"database": "whatever"}))
        self.assertEqual(
            m.identifying_values({"database": "${MONGO_DATABASE}"})
            & m.identifying_values({"database": "${MONGO_DATABASE:beeswarm}"}),
            set(),
        )
        self.assertIn("https://storage.c7x.dev/x.zip",
                      m.identifying_values({"url": "https://storage.c7x.dev/x.zip"}))

    def test_identifying_values_walks_lists_and_nested_maps(self):
        self.assertEqual(
            m.identifying_values({"hosts": ["localhost:27017"], "a": {"b": ["xxxxxxxx"]}}),
            {"localhost:27017", "xxxxxxxx"},
        )

    def test_a_uuid_key_is_content_and_is_collected(self):
        # The monolith's five player identities sit in permission.groupMembers, where the
        # UUID is the mapping KEY and the permission group is the value. A value-only scan
        # saw none of them while claiming to catch "a leaked personal UUID".
        members = m.parse_yaml(monolith()["sprukkit/core/permission.yml"], "p")
        group_members = members["sprukkit"]["core"]["permission"]["groupMembers"]
        self.assertEqual(len(group_members), 5)
        for uuid in group_members:
            with self.subTest(uuid=uuid):
                self.assertIn(uuid, m.identifying_values(members))
                self.assertIsNotNone(m.UUID_PATTERN.fullmatch(uuid))

    def test_a_uuid_key_is_collected_wherever_it_nests(self):
        uuid = "b05e4b16-2b9c-11ee-8a22-a620890c036c"
        for node in (
            {uuid: "GAME_DEVELOPER"},
            {"groups": [{uuid: "GAME_DEVELOPER"}]},
            {"a": {"b": {"c": [{uuid: "GAME_DEVELOPER"}]}}},
            [{uuid: "GAME_DEVELOPER"}],
        ):
            with self.subTest(node=node):
                self.assertIn(uuid, m.identifying_values(node))

    def test_a_key_that_is_not_a_uuid_is_still_excluded(self):
        # The narrowness is the point: the exclusion must not re-open, or every correctly
        # shaped `database`/`url` seed reads as a leak again.
        self.assertEqual(
            m.identifying_values({"resource-pack": {"url": "https://example.invalid/a.zip"}}),
            {"https://example.invalid/a.zip"},
        )
        # Truncated, so not a UUID, so still structure.
        self.assertNotIn("b05e4b16-2b9c-11ee-8a22",
                         m.identifying_values({"b05e4b16-2b9c-11ee-8a22": "not a full UUID"}))

    def test_a_uuid_is_lifted_out_of_a_longer_string(self):
        # A value pasted mid-sentence into the README is as leaked as one pasted into a
        # field, and matching the whole string would find neither.
        uuid = "b05e4b16-2b9c-11ee-8a22-a620890c036c"
        for node in (f"owner {uuid} joined", f"owner_{uuid}", [f"see {uuid}"]):
            with self.subTest(node=node):
                self.assertIn(uuid, m.identifying_values(node))

    def test_no_superseded_prefix_carries_a_monolith_value(self):
        # The whole shipped tree, not one file. `configs/simulator.yml` alone used to be the only
        # thing this looked at, which is a narrower claim than the test's name makes and narrower
        # than `--check` itself, which scans every file in `configs/` plus the generated README.
        shipped = {path.name: m.parse_yaml(path.read_text(encoding="utf-8"), path.name)
                   for path in sorted((m.repo_root() / m.CONFIGS_DIR).glob("*.yml"))}
        self.assertGreater(len(shipped), 30, "the shipped tree is smaller than expected")
        findings = m.Findings()
        m.check_superseded(records(), monolith(), shipped, findings)
        self.assertEqual(findings.failures, [])

    def test_a_leaked_player_uuid_is_caught(self):
        """The real shape, not a synthetic value.

        `permission.yml`'s five UUIDs are keys. This is the case the previous test suite
        missed: it proved the guard on a `url` value and then claimed a personal UUID was
        covered.

        The `dropped` record is built here rather than taken from `records()`. Task 43 restored
        those five UUIDs to the shipped tree by owner order, which meant moving the `permission`
        rule from `dropped` to `migrated` -- and a rule that is `migrated` is outside the guard's
        scope by construction. Reading the status off the live table would have quietly turned
        this test into a no-op the day that happened, which is exactly what it did. The subject
        under test is `check_superseded`, not the rules table, so the record is stated here and the
        two can move independently.
        """
        permission = m.parse_yaml(monolith()["sprukkit/core/permission.yml"], "p")
        group_members = permission["sprukkit"]["core"]["permission"]["groupMembers"]
        findings = m.Findings()
        m.check_superseded(dropped_permission_record(), monolith(),
                           {"simulator": {"permission": {"groups": group_members}}}, findings)
        reported = " ".join(findings.failures)
        for uuid in group_members:
            with self.subTest(uuid=uuid):
                self.assertIn(uuid, reported)
                self.assertIn("sprukkit/core/permission.yml", reported)
        # The permission group names travel as the values and are caught too, so the count
        # is the five UUIDs plus however many group names the file holds.
        self.assertGreaterEqual(len(findings.failures), len(group_members))

    def test_a_leaked_uuid_as_a_key_is_caught_even_without_its_value(self):
        # Only the UUID migrates; the group name is dropped. A scan that saw values alone
        # would find nothing here, which is the blind spot in its purest form. The record is
        # explicit for the reason given in `test_a_leaked_player_uuid_is_caught`.
        findings = m.Findings()
        m.check_superseded(dropped_permission_record(), monolith(),
                           {"simulator": {"permission": {"owners": [
                               "b05e4b16-2b9c-11ee-8a22-a620890c036c"]}}}, findings)
        self.assertEqual(len(findings.failures), 1, findings.failures)
        self.assertIn("b05e4b16-2b9c-11ee-8a22-a620890c036c", findings.failures[0])

    def test_the_restored_uuids_are_out_of_the_guard_because_their_rule_is_migrated(self):
        """The scope change Task 43 made, stated as a test rather than left to be inferred.

        `check_superseded` scans on `status == "dropped"`. The owner ordered the monolith's five
        player UUIDs restored to a tracked file, which could only be spelled as `dropped ->
        migrated` (with the rules still `dropped`, `--check` produced 26 findings and exit 1). So
        the shipped tree now holds five real player identities that the guard no longer polices.

        This pins that consequence in both directions at once: the restored tree is clean *because*
        the rule is `migrated`, and flipping the one word back to `dropped` turns the same file
        into 23 findings (26 across the whole tree, `chat.yml` supplying the other three). Anyone
        narrowing the guard further has to delete this test rather than be stopped by it by
        accident.
        """
        restored = m.parse_yaml(configs("permission.yml"), "permission.yml")

        shipped_and_clean = m.Findings()
        m.check_superseded(records(), monolith(), restored, shipped_and_clean)
        self.assertEqual(shipped_and_clean.failures, [],
                         "a `migrated` rule is outside the guard's scope")

        re_dropped = by_source()["sprukkit/core/permission.yml"]
        self.assertEqual(re_dropped.status, "migrated",
                         "the rules table no longer drops permission.yml, which is the whole "
                         "reason the guard is not policing the five UUIDs above")
        findings = m.Findings()
        m.check_superseded([m.Record(**{**re_dropped.__dict__, "status": "dropped"})],
                           monolith(), restored, findings)
        # 23, not 26: `--check` scans the whole shipped tree and finds these 23 from permission.yml
        # plus 3 more from chat.yml (the chat id and its two localisation keys). This call scans
        # permission.yml alone, and the chat rule is `migrated` on both sides of the flip above.
        self.assertEqual(len(findings.failures), 23, findings.failures)
        self.assertEqual(
            sum(1 for failure in findings.failures
                if failure.startswith("'") and "is the monolith's, from sprukkit/core/permission.yml"
                in failure),
            23,
            "every finding names permission.yml as its source")

    def test_a_uuid_restored_into_the_shipped_tree_is_the_real_thing(self):
        """The restored file is the monolith's, not a paraphrase of it.

        Both halves matter and neither implies the other: the guard above needs the *values* to be
        the monolith's, and this needs the identifiers to be real ones rather than placeholders that
        happen to look like UUIDs.
        """
        shipped = m.parse_yaml(configs("permission.yml"), "permission.yml")
        members = shipped["simulator"]["permission"]["groupMembers"]
        monolith_members = (m.parse_yaml(monolith()["sprukkit/core/permission.yml"], "p")
                            ["sprukkit"]["core"]["permission"]["groupMembers"])
        self.assertEqual(monolith_members, members)
        self.assertEqual(5, len(members))
        for uuid in members:
            with self.subTest(uuid=uuid):
                self.assertIsNotNone(m.UUID_PATTERN.fullmatch(uuid))
                self.assertIn(uuid, m.identifying_values(shipped),
                              "the guard would not see this one if identifying_values missed it")

        chat = m.parse_yaml(configs("chat.yml"), "chat.yml")
        self.assertEqual(
            "d5813b28-4d3b-11ed-843e-9abfc2f17b80",
            chat["simulator"]["chat"]["multi-chat"]["global"][0]["chatId"],
            "the monolith's per-realm chat id, verbatim")

    def test_a_leaked_monolith_value_is_caught(self):
        findings = m.Findings()
        records = [m.Record(source="sprukkit/resource-pack.yml", rule="resource-pack",
                            monolith_key="sprukkit.resource-pack", target="simulator.resourcePack",
                            status="dropped", wave="1", note="")]
        m.check_superseded(
            records,
            {"sprukkit/resource-pack.yml":
                "sprukkit:\n  resource-pack:\n    url: https://storage.c7x.dev/leaked.zip\n"},
            {"simulator": {"resourcePack": {"url": "https://storage.c7x.dev/leaked.zip"}}},
            findings,
        )
        self.assertEqual(len(findings.failures), 1)
        self.assertIn("leaked.zip", findings.failures[0])

    def test_the_guard_follows_the_status_not_the_target(self):
        # Re-targeting a rule must not silently disable the guard for that file, which is
        # what keying off PLATFORM_SUPERSEDED did.
        findings = m.Findings()
        records = [m.Record(source="sprukkit/resource-pack.yml", rule="resource-pack",
                            monolith_key="sprukkit.resource-pack",
                            target="simulator.somethingElseEntirely", status="dropped",
                            wave="1", note="")]
        m.check_superseded(
            records,
            {"sprukkit/resource-pack.yml":
                "sprukkit:\n  resource-pack:\n    url: https://storage.c7x.dev/leaked.zip\n"},
            {"simulator": {"resourcePack": {"url": "https://storage.c7x.dev/leaked.zip"}}},
            findings,
        )
        self.assertEqual(len(findings.failures), 1, findings.failures)
        self.assertIn("simulator.somethingElseEntirely", findings.failures[0])

    def test_a_file_that_is_only_deferred_is_not_scanned(self):
        # The mirror of the above: rescoping to `status == "dropped"` must not turn every
        # deferred file into a leak candidate. `sprout.type.commonsprout` is in both trees
        # by coincidence and is not a leak.
        findings = m.Findings()
        m.check_superseded(records(), monolith(),
                           {"simulator": {"beeswarm": {"sprout": {
                               "type": {"commonsprout": {"probability": 0.5}}}}}}, findings)
        self.assertEqual(findings.failures, [])

    def test_the_guard_covers_the_readme_and_the_tools_own_prose(self):
        # `configs.glob("*.yml")` used to skip the 250-line README this tool writes, which
        # is where a copy-pasted value would end up. A comment counts too: the YAML parser
        # drops those, and a value pasted into one is as leaked as one pasted into a field.
        uuid = "b05e4b16-2b9c-11ee-8a22-a620890c036c"
        scanned = m.leak_scanned_tree(
            {"stat.yml": m.parse_yaml(configs("stat.yml"), "stat.yml")},
            {m.CONFIGS_DIR / "stat-monolith.yml": f"# a comment leak: {uuid}\nsimulator: {{}}\n"},
            f"# a prose leak: {uuid}\n",
        )
        self.assertIn(uuid, m.identifying_values(scanned))
        sources = [str(Path(m.__file__).resolve()), str(TOOL_DIR / "README.md")]
        for source in sources:
            with self.subTest(source=source):
                self.assertIn(source, scanned)

    def test_the_test_suite_is_excluded_from_the_guard_on_purpose(self):
        # It has to hold the real UUIDs and a real leaked URL as fixtures, so scanning it
        # would make `--check` permanently red. Stated here so the exclusion is a decision
        # someone can see rather than an accident someone reverses.
        scanned_names = {path.name for path in m.TOOL_PROSE}
        self.assertEqual(scanned_names, {"migrate_configs.py", "README.md"})
        self.assertNotIn(Path(__file__).name, scanned_names)

    def test_the_shipped_field_entries_are_the_monoliths(self):
        findings = m.Findings()
        m.check_fields(
            m.parse_yaml(monolith()["beeswarm/world/field.yml"], "f"),
            m.parse_yaml(configs("field.yml"), "field.yml"),
            findings,
        )
        self.assertEqual(findings.failures, [])

    def test_an_edited_migrated_field_value_is_caught(self):
        findings = m.Findings()
        document = m.parse_yaml(configs("field.yml"), "field.yml")
        document["simulator"]["beeswarm"]["field"]["fields"][0]["colors"]["WHITE"] = 99
        m.check_fields(m.parse_yaml(monolith()["beeswarm/world/field.yml"], "f"), document, findings)
        self.assertEqual(len(findings.failures), 1)
        self.assertIn("colors", findings.failures[0])

    def test_a_field_the_monolith_never_had_is_caught(self):
        findings = m.Findings()
        document = m.parse_yaml(configs("field.yml"), "field.yml")
        document["simulator"]["beeswarm"]["field"]["fields"].append(
            {"name": "moonflower", "beesRequired": 0, "value": 0, "fieldColor": "WHITE",
             "colors": {"WHITE": 100}}
        )
        m.check_fields(m.parse_yaml(monolith()["beeswarm/world/field.yml"], "f"), document, findings)
        self.assertTrue(any("moonflower" in failure for failure in findings.failures))

    def test_a_dangling_starting_world_is_caught(self):
        findings = m.Findings()
        document = m.parse_yaml(configs("world.yml"), "world.yml")
        document["simulator"]["world"]["startingWorldId"] = "nowhere"
        m.check_world(m.parse_yaml(monolith()["beeswarm/world.yml"], "w"), document, findings)
        self.assertEqual(len(findings.failures), 1)

    def test_the_shared_key_counts_are_real(self):
        # 17 ability files hold 35 abilities, so a reader who assumed one entry per file
        # would be wrong by a factor of two on the tree that looks most regular.
        findings = m.Findings()
        m.check_entry_counts(monolith(), findings)
        self.assertTrue(any("35 ability entries across 17 files" in note for note in findings.notes))
        self.assertTrue(any("19 mob entries across 9 files" in note for note in findings.notes))


if __name__ == "__main__":
    unittest.main()
