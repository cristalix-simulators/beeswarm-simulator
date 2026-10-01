package dev.matswuuu.simulator.beeswarm.entity.mob;

import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.BssEnemyMobDefinition;
import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.EnemyMobConfiguration;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shipped {@code simulator.beeswarm.mob} catalogue, bound through the same recipe every other
 * prefix uses.
 *
 * <p>Its job is to catch the two failure modes a hand-transcribed nine-entry YAML has and that a
 * green build cannot see: a number typed differently from the monolith's, and a definition that
 * binds but produces a mob nobody could fight. Every expected value below was read out of
 * {@code e08774ee:beeswarm-plugin/src/main/resources/configs/beeswarm/mob/*.yml}.
 *
 * <p>{@link ConfigResourcesTest#everyRegisteredConfigPrefixValidates()} already proves the prefix
 * binds and passes its bean constraints; what it cannot see is whether the <em>values</em> are the
 * monolith's.
 */
class EnemyMobConfigTest {

    /**
     * The nine stored names, in file order.
     *
     * <p>The {@code %1} suffixes are in this list because they are the point: the map's
     * {@code enemy-mob/<name>} point is declared under the suffixed name, so a catalogue that
     * stripped them would describe nine mobs no map has ever heard of.
     */
    private static final List<String> NAMES = List.of(
            "spider%1",
            "cavebear",
            "kingbeetle",
            "ladybug%1",
            "mantis%1",
            "rhino_beetle%1",
            "scorpion%1",
            "stumpsnail",
            "werewolf%1");

    private static EnemyMobConfiguration config;

    @BeforeAll
    static void bind() {
        config = BssTestConfigs.enemyMobConfig().get();
    }

    @Test
    void allNineArePresentInOrder() {
        assertEquals(9, config.getMobs().size(), "the whole of the monolith's mob.enemy");
        assertEquals(NAMES, config.getMobs().stream().map(BssEnemyMobDefinition::getName).toList(),
                "and the order is configs/mob.yml's, which is the monolith's file order collapsed "
                        + "into one file: spider, cave-bear, king-beetle, ladybug, mantis, "
                        + "rhino-beetle, scorpion, snail, werewolf");
    }

    /**
     * Six carry a format suffix and three do not, and the three that do not are the three bosses.
     *
     * <p>That is a correlation worth pinning rather than a coincidence: a boss's name is what a
     * client renders above its health bar and a mob's name is what a spawn point is keyed by, and
     * the monolith's authors used the suffix to mark the ones that take damage. If a future
     * definition arrives without one, {@link EnemyMobService} will still look it up — the lookup is
     * by stored name — but a reader counting the suffixes will know something changed.
     */
    @Test
    void sixNamesCarryTheFormatSuffixAndTheThreeThatDoNotAreTheBosses() {
        List<String> suffixed = NAMES.stream().filter(name -> name.contains("%")).toList();
        assertEquals(6, suffixed.size());
        assertEquals(3, config.countBosses());

        for (BssEnemyMobDefinition mob : config.getMobs()) {
            boolean boss = mob.getType() == MobType.BOSS;
            assertEquals(!boss, mob.getName().contains("%"),
                    mob.getName() + ": the three bosses carry no suffix and the six enemies do");
        }
    }

    /**
     * The two entries that declare an {@code entityTypeId} are exactly the two that render by
     * texture, and the seven that do not are exactly the ones that render by Bedrock model.
     *
     * <p>That identity is the monolith's design and it is why the default is
     * {@link AbstractMob#ARMOR_STAND_ENTITY_TYPE_ID}: a mob with no id is an armour stand carrying a
     * Bedrock model, and a mob with one is a real entity wearing a resource-pack texture.
     * {@code BssEnemyMobDefinition.isBedrockModelled()} is the portable half of the same rule.
     */
    @Test
    void entityTypeIdIsDeclaredExactlyForTheThreeTexturedMobs() {
        List<String> textured = new ArrayList<>();
        List<String> bedrock = new ArrayList<>();
        for (BssEnemyMobDefinition mob : config.getMobs()) {
            if (mob.getTexturePath() != null) {
                textured.add(mob.getName());
                assertTrue(mob.getEntityTypeId() != ARMOR_STAND,
                        mob.getName() + " renders by texture and declares its own entity id");
            } else {
                bedrock.add(mob.getName());
                assertEquals(ARMOR_STAND, mob.getEntityTypeId(),
                        mob.getName() + " renders as a Bedrock model on an armour stand");
                assertTrue(mob.isBedrockModelled());
            }
        }
        assertEquals(List.of("spider%1", "cavebear", "werewolf%1"), textured,
                "three, and their ids are 52, 102 and 54 respectively - asserted below");
        assertEquals(6, bedrock.size());
    }

    /**
     * The armour-stand id as a literal, and not as {@link AbstractMob#ARMOR_STAND_ENTITY_TYPE_ID}.
     *
     * <p>A mutation run earned this: with the comparison written against the constant, changing the
     * constant from 30 to 31 failed only {@link EnemyMobTest} and passed every assertion in this
     * class — a test that compares a value to itself cannot catch the value moving. The number is
     * {@code EntityType.ARMOR_STAND.typeId} on this platform, verified with {@code javap -c} on the
     * resolved {@code gg.cristalix:diamondpaper} jar, where {@code EntityType}'s static initialiser
     * builds {@code ARMOR_STAND} with {@code bipush 30}.
     */
    private static final int ARMOR_STAND = 30;

    /** The three ids, by number, because they are opaque NMS values nobody would re-derive. */
    @Test
    void theThreeEntityTypeIdsAreTheMonoliths() {
        assertEquals(52, config.requireByName("spider%1").getEntityTypeId());
        assertEquals(102, config.requireByName("cavebear").getEntityTypeId());
        assertEquals(54, config.requireByName("werewolf%1").getEntityTypeId());
    }

    /**
     * The five scale declarations and the four that default to 1.
     *
     * <p>{@code stumpsnail}'s 5 is the one that matters: its bounding box is 4.4 blocks tall against
     * a height attribute of 2.3, so the model has to be scaled or the client would draw a snail the
     * size of a ladybug in a box twice its height.
     */
    @Test
    void scaleIsOneUnlessDeclared() {
        assertEquals(1.4, config.requireByName("kingbeetle").getScale(), 0.0);
        assertEquals(1.5, config.requireByName("ladybug%1").getScale(), 0.0);
        assertEquals(1.5, config.requireByName("mantis%1").getScale(), 0.0);
        assertEquals(1.5, config.requireByName("rhino_beetle%1").getScale(), 0.0);
        assertEquals(1.5, config.requireByName("scorpion%1").getScale(), 0.0);
        assertEquals(5.0, config.requireByName("stumpsnail").getScale(), 0.0);

        for (String undeclared : List.of("spider%1", "cavebear", "werewolf%1")) {
            assertEquals(1.0, config.requireByName(undeclared).getScale(), 0.0);
        }
    }

    /**
     * {@code saveHealth} belongs to {@code stumpsnail} alone, and the whole catalogue's health
     * curve, by name.
     *
     * <p>The curve is asserted here as well as in {@link EnemyMobTest} because this is the test that
     * reads the <em>shipped</em> numbers: a typo in {@code configs/mob.yml} and a wrong constant in
     * {@link EnemyMob} produce the same failure message otherwise, and only one of them is a config
     * defect.
     */
    @Test
    void theHealthCurveOverTheShippedCatalogue() {
        assertEquals(144, EnemyMob.from(config.requireByName("spider%1")).getMaxHealth());
        assertEquals(12959, EnemyMob.from(config.requireByName("cavebear")).getMaxHealth(),
                "not 12960 - see EnemyMobTest.healthIsTheTruncatedLevelScaledValue");
        assertEquals(3600, EnemyMob.from(config.requireByName("kingbeetle")).getMaxHealth());
        assertEquals(35, EnemyMob.from(config.requireByName("ladybug%1")).getMaxHealth());
        assertEquals(396, EnemyMob.from(config.requireByName("mantis%1")).getMaxHealth());
        assertEquals(35, EnemyMob.from(config.requireByName("rhino_beetle%1")).getMaxHealth());
        assertEquals(660, EnemyMob.from(config.requireByName("scorpion%1")).getMaxHealth());
        assertEquals(Integer.MAX_VALUE,
                EnemyMob.from(config.requireByName("stumpsnail")).getMaxHealth());
        assertEquals(630, EnemyMob.from(config.requireByName("werewolf%1")).getMaxHealth());

        assertTrue(config.requireByName("stumpsnail").isSaveHealth(),
                "and the one mob whose fight is long enough to need it");
        for (String other : NAMES) {
            if (!other.equals("stumpsnail")) {
                assertFalse(config.requireByName(other).isSaveHealth(), other);
            }
        }
    }

    /**
     * Every mob can be fought: its level is at least 1 and its damage is non-zero.
     *
     * <p>{@link BssEnemyMobDefinition} bounds the three numbers with {@code @NotNull} and
     * {@code @PositiveOrZero}, which permits a {@code damage: 0} and a {@code level: 0} — and both
     * are mobs the game could not run: a level-0 mob is beatable by every bee including a level-1
     * one, and a zero-damage mob is a decoration. The bean constraints catch an <em>absent</em>
     * key; this catches a present-and-wrong one, which is the failure a hand-edited YAML actually
     * produces.
     */
    @Test
    void everyMobIsAtLeastLevelOneAndCanDealDamage() {
        for (BssEnemyMobDefinition mob : config.getMobs()) {
            assertTrue(mob.getLevel() >= 1,
                    mob.getName() + " is level " + mob.getLevel() + "; a level-0 mob is beatable by "
                            + "every bee including a level-1 one");
            assertTrue(mob.getDamage() > 0,
                    mob.getName() + " deals " + mob.getDamage() + " damage; a zero-damage mob is a "
                            + "decoration the player cannot fight back from");
            assertTrue(mob.getRespawnCooldown() > 0,
                    mob.getName() + " respawns instantly, which is not what any of the nine declares");
            assertNotNull(mob.getSpawnArea(),
                    mob.getName() + " declares no spawnArea, and nothing on this platform resolves "
                            + "one anyway - but the monolith's nine all name one");
            assertEquals(6, mob.getBoundingBox().length,
                    mob.getName() + "'s box is [minX, minY, minZ, maxX, maxY, maxZ]");
            assertTrue(mob.getWidth() > 0 && mob.getHeight() > 0);
        }
    }

    /**
     * The three dropped keys are absent from the shipped file as well as from the bean, which is the
     * half of the drop that matters.
     *
     * <p>{@code BssEnemyMobDefinition} has no {@code class}, {@code reward} or {@code honeyReward}
     * property, and Jackson 3 <b>ignores unknown properties by default</b>. Had {@code configs/mob.yml}
     * kept them, the file would have bound perfectly and the ~900 lines of reward table would have been
     * silently discarded with no error anywhere — the exact shape of the silent-drop class this
     * project has been bitten by repeatedly. So the absence is asserted against the resource text.
     */
    @Test
    void theThreeDroppedKeysAreAbsentFromTheShippedFileToo() {
        // The BODY, not the file: the header explains each drop and so names all three keys, and an
        // assertion over the whole resource would fail on the explanation - which is the mistake
        // BssAbilityWiringTest.theCompositionRootRegistersNoAbilityHandler already records.
        String yaml = readResource("configs/mob.yml");

        for (String dropped : List.of("class:", "reward:", "honeyReward:")) {
            assertFalse(yaml.contains(dropped),
                    "configs/mob.yml declares '" + dropped + "' and EnemyMobConfiguration has no "
                            + "property for it, so Jackson 3 would ignore it silently. The key was "
                            + "dropped on purpose - see the file's header and "
                            + "BssEnemyMobDefinition's drop list - and the file must not carry it "
                            + "either");
        }
        // The nine entries are present, so the three assertions above are not passing on an empty
        // body.
        assertEquals(9, yaml.split("- name: '", -1).length - 1, "nine entries in the resource body");
    }

    /**
     * {@link EnemyMobConfiguration#validate()} accepts the shipped catalogue and rejects both of the
     * two ways it can be wrong.
     *
     * <p>It is called from nowhere in production — see its own javadoc, which records that — so this
     * is the only place it runs at all, and a test that only ever exercised the happy path would let
     * a broken check ship.
     */
    @Test
    void validateAcceptsTheShippedCatalogueAndRejectsBothDefects() {
        config.validate();

        // Duplicate names: the monolith's HashMap.put dropped the second without an error, and the two
        // would then share the map's `enemy-mob/<name>` point.
        EnemyMobConfiguration duplicate = new EnemyMobConfiguration();
        BssEnemyMobDefinition spider = copyOf(config.requireByName("spider%1"));
        duplicate.setMobs(List.of(spider, copyOf(config.requireByName("spider%1"))));
        assertTrue(assertThrows(IllegalStateException.class, duplicate::validate)
                .getMessage().contains("spider%1"));

        // Both render sources, which the monolith's `class:` made mutually exclusive.
        EnemyMobConfiguration both = new EnemyMobConfiguration();
        BssEnemyMobDefinition twoPaths = copyOf(config.requireByName("spider%1"));
        twoPaths.setModelPath("bedrock/entity/spider.zip");
        both.setMobs(List.of(twoPaths));
        assertTrue(assertThrows(IllegalStateException.class, both::validate)
                .getMessage().contains("both a modelPath and a texturePath"));

        // Neither render source.
        EnemyMobConfiguration neither = new EnemyMobConfiguration();
        BssEnemyMobDefinition noPath = copyOf(config.requireByName("spider%1"));
        noPath.setTexturePath(null);
        neither.setMobs(List.of(noPath));
        assertTrue(assertThrows(IllegalStateException.class, neither::validate)
                .getMessage().contains("neither a modelPath nor a texturePath"));
    }

    @Test
    void anUnknownNameIsRejectedWithTheCountRatherThanAnsweredNull() {
        IllegalStateException failure =
                assertThrows(IllegalStateException.class, () -> config.requireByName("wasp"));
        assertTrue(failure.getMessage().contains("wasp"));
        assertTrue(failure.getMessage().contains("9 mobs"),
                "the message says how many there are, so a reader can tell a typo from a short file: "
                        + failure.getMessage());
        assertNull(config.getMobsByName().get("wasp"));
    }

    /**
     * {@link EnemyMobConfiguration#newRoster()} builds all nine, each with its own identity.
     *
     * <p>It is the seam the per-player mob roster will use, and it is exercised here so that
     * {@link EnemyMob#from} is reached from the shipped catalogue rather than only from
     * hand-built definitions.
     */
    @Test
    void newRosterBuildsEveryMobAndEachIsDistinct() {
        List<EnemyMob> roster = config.newRoster();

        assertEquals(9, roster.size());
        assertEquals(NAMES, roster.stream().map(EnemyMob::getOriginalName).toList());
        assertEquals(9, roster.stream().map(EnemyMob::getUuid).distinct().count(),
                "each mob's uuid is its own; a shared one would be one entity nine times");
        assertFalse(roster.get(0).isAlive(), "and a fresh mob has never been spawned");
        assertEquals(0L, roster.get(0).getDeathTime());
    }

    /**
     * A mutable copy of a bound definition, because {@link BssEnemyMobDefinition} is a Lombok
     * {@code @Data} and {@code validate()} mutates nothing — the copies exist so a test can break one
     * field without breaking the shared bound catalogue for the rest of the class.
     *
     * <p>Copied field by field rather than through Jackson: a round trip would go through the very
     * binder under test and would silently stop copying a field the moment one was added, which is
     * the vacuity this project keeps meeting.
     */
    private static BssEnemyMobDefinition copyOf(BssEnemyMobDefinition source) {
        BssEnemyMobDefinition copy = new BssEnemyMobDefinition();
        copy.setName(source.getName());
        copy.setType(source.getType());
        copy.setEntityTypeId(source.getEntityTypeId());
        copy.setLevel(source.getLevel());
        copy.setMaxHealth(source.getMaxHealth());
        copy.setDamage(source.getDamage());
        copy.setSpeed(source.getSpeed());
        copy.setWidth(source.getWidth());
        copy.setHeight(source.getHeight());
        copy.setScale(source.getScale());
        copy.setRespawnCooldown(source.getRespawnCooldown());
        copy.setSaveHealth(source.isSaveHealth());
        copy.setModelPath(source.getModelPath());
        copy.setTexturePath(source.getTexturePath());
        copy.setBoundingBox(source.getBoundingBox() == null
                ? null : Arrays.copyOf(source.getBoundingBox(), source.getBoundingBox().length));
        copy.setSpawnArea(source.getSpawnArea());
        return copy;
    }

    private static String readResource(String resource) {
        return stripComments(readResourceBody(resource));
    }

    /**
     * The resource with every whole-line {@code #} comment removed.
     *
     * <p>Whole-line only, not trailing-comment stripping: none of the nine entries has a trailing
     * comment, so a trailing strip would remove nothing and only add a way to be wrong.
     */
    private static String stripComments(String body) {
        StringBuilder kept = new StringBuilder();
        for (String line : body.split("\n", -1)) {
            if (!line.stripLeading().startsWith("#")) {
                kept.append(line).append('\n');
            }
        }
        return kept.toString();
    }

    private static String readResourceBody(String resource) {
        for (String root : List.of("src/main/resources/", "plugin/src/main/resources/")) {
            java.nio.file.Path path = java.nio.file.Path.of(root, resource);
            if (java.nio.file.Files.isRegularFile(path)) {
                try {
                    return java.nio.file.Files.readString(path);
                } catch (java.io.IOException e) {
                    throw new IllegalStateException("Cannot read " + path, e);
                }
            }
        }
        throw new IllegalStateException("Cannot find " + resource + " under "
                + java.nio.file.Path.of("").toAbsolutePath()
                + " - if the module was moved, fix the path here rather than skipping the assertion");
    }

}
