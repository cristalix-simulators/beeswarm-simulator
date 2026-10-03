package dev.matswuuu.simulator.beeswarm.structure.booster;

import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.effect.BssEffectService;
import dev.matswuuu.simulator.beeswarm.effect.BssFieldEffect;
import dev.matswuuu.simulator.beeswarm.effect.BssFieldEffectContainer;
import dev.matswuuu.simulator.beeswarm.effect.BssFieldEffectService;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.structure.Structure;
import dev.matswuuu.simulator.beeswarm.structure.StructureService;
import dev.matswuuu.simulator.beeswarm.structure.StructureType;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link BoosterStructureService} — the one ported press rule in the structure family — and the
 * proof that a press puts a real container in a real player's effect map.
 *
 * <h2>This is the observable thing</h2>
 *
 * <p>The monolith's {@code PlayerPressBoosterListener} was three lines: read the bee count, draw a
 * field of the structure's colour, {@code fieldEffectManager.execute(user, List.of(field), structure)}.
 * All three run here, and the assertion is on the result rather than on a call count: the container
 * is in {@link BeeSwarmPlayer#getEffects()}, under the monolith's per-colour effect id, textured
 * after its field, lasting fifteen minutes, carrying {@code POLLEN +1} in {@code fieldBuffs} — and
 * {@link dev.matswuuu.simulator.beeswarm.effect.BssEffectMap#fieldBoost} answers the number
 * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} would multiply by {@code 1 +}.
 *
 * <p>It is also the slice's <b>first production caller</b> of
 * {@link BssFieldEffectService}. That service's own javadoc says nothing reads it in this repository
 * and names two of the monolith's three callers — both item families this project has not ported.
 * The third was this file.
 *
 * <h2>The stat retyping, asserted from the class the container actually holds</h2>
 *
 * <p>The monolith's buff was {@code new PercentageStat(StatName.POLLEN, 1)} and
 * {@code simulator.stat} declares {@code POLLEN} {@code flat}. Two separate things are asserted:
 * that the class is {@link FlatStat} and not {@link PercentStat}, and that the value is still
 * <b>1.0</b> and has <b>not</b> been reduced by one — because {@code booster.yml}'s migrated stat
 * boosters carry {@code monolith value - 1.0} and applying that rule here would halve the booster
 * from 2× to 1×. {@link BssEffectMap#fieldBoost} sums {@code getValue()} raw and
 * {@code PollenManager} multiplies by {@code 1 + fieldBoost}, so the multiplier is explicit at the
 * read site and the value is the monolith's.
 */
class BoosterStructureServiceTest {

    private static final UUID PLAYER_ID = new UUID(41, 3);
    private static final double EPSILON = 1e-9;
    private static final long T0 = 1_700_000_000_000L;
    private static final String WORLD = "world";

    /** The monolith's four {@code fieldColor: BLUE} fields, which the shipped {@code field.yml} now has. */
    private static final Set<String> BLUE_SHIPPED_FIELDS =
            Set.of("blueflower", "bamboo", "stump", "pinetree");

    private final AtomicLong clock = new AtomicLong(T0);

    private FieldService fieldService;
    private BssEffectService effectService;
    private BeeSwarmPlayer player;
    private BoosterStructure red;
    private BoosterStructure blue;
    private BoosterStructureService service;

    @BeforeEach
    void wire() {
        fieldService = new FieldService(TestWorldIds.NAMED, List.of(
                field("sunflower", FieldColor.WHITE, 0),
                field("dandelion", FieldColor.WHITE, 0),
                field("strawberry", FieldColor.RED, 5),
                // No BLUE field, on purpose. The shipped configs/field.yml has four, so this
                // hand-wired catalogue is what makes the empty-candidate refusal below reachable
                // rather than theoretical - and what keeps it reachable now that booster-blue works
                // against the real config, which boosterBlueActivatesOnARealBlueFieldFromTheShippedCatalogue
                // covers from the other side.
                field("ant", FieldColor.INFINITIVE, 20)), new Random(7));
        player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        effectService = new BssEffectService(BssTestConfigs.statService(), clock::get,
                () -> List.of(player));
        service = new BoosterStructureService(fieldService,
                new BssFieldEffectService(effectService));
        red = new BoosterStructure(StructureType.BOOSTER, "booster-red", "booster-red",
                3_600_000L, FieldColor.RED);
        blue = new BoosterStructure(StructureType.BOOSTER, "booster-blue", "booster-blue",
                3_600_000L, FieldColor.BLUE);
    }

    private static Field field(String name, FieldColor color, int beesRequired) {
        return new Field(name, beesRequired, 1, color,
                Map.of(PollenColor.RED, 100.0),
                new FieldArea(WORLD, new V3(0, 64, 0), 2, 0));
    }

    private void giveBees(int amount) {
        for (int i = 0; i < amount; i++) {
            player.getBees().add(new BeeSwarmPlayer.BeeEntry("sunny", 1, 0));
        }
    }

    private BssFieldEffectContainer onlyContainer() {
        List<BssFieldEffectContainer> containers =
                player.getEffects().ofType(BssFieldEffectContainer.class);
        assertEquals(1, containers.size(),
                "a booster press is exactly one field and exactly one container");
        return containers.getFirst();
    }

    // ---------------------------------------------------------------- the shipped catalogue

    /**
     * {@code booster-blue} against the config the server actually loads, which is the coverage the
     * hand-wired service above cannot provide.
     *
     * <p>That service omits BLUE on purpose, so {@link #aColourWithNoFieldIsARefusalAndNotAnIndexOutOfBounds()}
     * keeps proving the refusal path — but it means nothing here could say whether
     * {@code configs/field.yml} carries a blue field at all. Until the sixteen-field port it carried
     * none, so this press was {@code NO_FIELD} for every player at every bee count and nothing said
     * so. The monolith had four: {@code blueflower} (gate 0), {@code bamboo} (5), {@code stump} (10)
     * and {@code pinetree} (15).
     *
     * <p>The player below owns <b>no bees at all</b>, which is the sharper half: blueflower's gate
     * is 0, so the draw has a candidate at every bee count rather than only above five.
     */
    @Test
    void boosterBlueActivatesOnARealBlueFieldFromTheShippedCatalogue() {
        FieldService shipped = new FieldService(TestWorldIds.NAMED, BssTestConfigs.fieldConfig());
        BoosterStructureService shippedService =
                new BoosterStructureService(shipped, new BssFieldEffectService(effectService));

        assertEquals(0, player.getBees().size(), "no bees: the gate claim below is about gate 0");
        assertEquals(StructureService.Outcome.ACTIVATED, shippedService.apply(player, blue),
                "booster-blue against the shipped field.yml. The monolith's four BLUE fields ship, so "
                        + "getRandomField(BLUE, 0) has a candidate and this is ACTIVATED with a "
                        + "container started, not the NO_FIELD the four-field catalogue gave");

        BssFieldEffectContainer container = onlyContainer();
        assertEquals("structure-booster-BLUE", container.getEffectId(),
                "the monolith's \"structure-booster-%s\".formatted(color), so a blue boost is its "
                        + "own effect id and does not replace a running red one");
        Field boosted = shipped.getField(container.getField());
        assertEquals(FieldColor.BLUE, boosted.getFieldColor(), "the drawn field is a BLUE field");
        assertTrue(BLUE_SHIPPED_FIELDS.contains(boosted.getName()),
                "and it is one of the monolith's four by name, not a field whose colour merely "
                        + "reads BLUE: " + boosted.getName());
        assertEquals(boosted.getName() + "_field", container.getTexture(),
                "the monolith's field + \"_field\"");
    }

    /**
     * All four of them are candidates, which is what makes the press above work for <em>every</em>
     * bee count rather than by luck.
     *
     * <p>blueflower's gate is 0, so all four are open at 50 bees; drawing 300 times and collecting
     * the winners is the property, and it fails if a gate is raised above the player's bee count or
     * if a colour is dropped. A single press cannot tell those apart from one draw landing well.
     */
    @Test
    void everyShippedBlueFieldIsAboosterBlueCandidate() {
        FieldService shipped = new FieldService(TestWorldIds.NAMED, BssTestConfigs.fieldConfig());
        giveBees(50);

        Set<String> drawn = new LinkedHashSet<>();
        for (int press = 0; press < 300; press++) {
            Field field = shipped.getRandomField(FieldColor.BLUE, player.getBees().size());
            assertNotNull(field, "at 50 bees all four BLUE fields are open");
            drawn.add(field.getName());
        }

        assertEquals(BLUE_SHIPPED_FIELDS, drawn,
                "the monolith's four BLUE fields and no other field: getRandomField skips INFINITIVE "
                        + "and then applies the gate, so 'ant' is not among them");
    }

    // ---------------------------------------------------------------- the effect exists

    @Test
    void aPressBoostsOneFieldOfTheStructuresColourForFifteenMinutes() {
        giveBees(5);
        assertEquals(StructureService.Outcome.ACTIVATED, service.apply(player, red));

        BssFieldEffectContainer container = onlyContainer();
        assertEquals("structure-booster-RED", container.getEffectId(),
                "the monolith's \"structure-booster-%s\".formatted(color)");
        assertEquals(FieldColor.RED, fieldService.getField(container.getField()).getFieldColor(),
                "the drawn field must be of the structure's colour");
        assertEquals("strawberry_field", container.getTexture(),
                "the monolith's field + \"_field\"");
        assertEquals(T0 + 900_000L, container.getEnd(),
                "Booster.duration was Duration.ofMinutes(15).toSeconds() and the container counts "
                        + "in milliseconds");
    }

    @Test
    void theBuffIsAFlatStatAndItsValueIsStillOnePointZero() {
        giveBees(5);
        service.apply(player, red);

        Stat buff = onlyContainer().getFieldBuffs().get(BeeStatNames.POLLEN);
        assertNotNull(buff, "the booster's one buff is POLLEN");
        assertInstanceOf(FlatStat.class, buff,
                "simulator.stat declares POLLEN flat and the monolith's PercentageStat would be "
                        + "dropped by Stat.canMerge anywhere that check runs, and would round-trip "
                        + "out of Mongo as a PercentStat displaying +100% for a stat the catalogue "
                        + "calls an amount");
        assertEquals(1.0, buff.getValue(), EPSILON,
                "NOT 0.0. booster.yml's migrated stat boosters carry monolith value - 1.0 because "
                        + "there the monolith multiplied; here the 1 + lives in PollenManager's "
                        + "`1 + fieldBoost`, so subtracting would halve the booster from 2x to 1x");
    }

    @Test
    void theBoostIsReachableThroughTheSeamTheFrozenLineWouldUse() {
        // PollenManager is frozen and its "What is not here" section names the missing line, so the
        // value a collection would read is asserted here rather than left to be assumed.
        giveBees(5);
        service.apply(player, red);

        String boosted = onlyContainer().getField();
        assertEquals(1.0, player.getEffects().fieldBoost(boosted, BeeStatNames.POLLEN), EPSILON);
        assertEquals(2.0, 1.0 + player.getEffects().fieldBoost(boosted, BeeStatNames.POLLEN),
                EPSILON, "which is the multiplier PollenManager would apply to the base pollen");

        for (Field other : fieldService.getFields()) {
            if (other.getName().equals(boosted)) {
                continue;
            }
            assertEquals(0.0, player.getEffects().fieldBoost(other.getName(), BeeStatNames.POLLEN),
                    EPSILON, "a booster is scoped to the one field it drew");
        }
    }

    @Test
    void aFieldEffectContributesNothingToThePlayersOwnStatValue() {
        // The negative that makes a field effect a field effect, asserted here because this is the
        // only production producer of one: a booster on the clover must not double pollen everywhere.
        double before = player.getStatValue(BeeStatNames.POLLEN).toDouble();
        giveBees(5);
        service.apply(player, red);
        assertEquals(before, player.getStatValue(BeeStatNames.POLLEN).toDouble(), EPSILON,
                "BssFieldEffect.toContainer leaves buffs empty on purpose");
        assertTrue(onlyContainer().getBuffs().isEmpty());
    }

    // ------------------------------------------------------------------ one field, one press

    @Test
    void onePressBoostsExactlyOneFieldAndNotAllOfThatColour() {
        giveBees(5);
        service.apply(player, red);

        assertEquals(1, player.getEffects().ofType(BssFieldEffectContainer.class).size(),
                "the monolith's List.of(field) is one field, however many bees the player has");
    }

    @Test
    void anInfinitiveFieldIsNeverDrawnEvenByAPlayerWhoCouldOpenIt() {
        // `ant` is INFINITIVE and gated at twenty bees. The monolith skipped it unconditionally and
        // BEFORE the gate, so a player with fifty bees and ANY asked for still cannot be boosted
        // onto it. A port that moved the INFINITIVE check below the gate would pass a test with a
        // player under twenty bees and fail this one.
        giveBees(50);
        Set<String> drawn = new LinkedHashSet<>();
        for (int press = 0; press < 500; press++) {
            Field field = fieldService.getRandomField(FieldColor.ANY, player.getBees().size());
            if (field != null) {
                drawn.add(field.getName());
            }
        }
        assertTrue(drawn.contains("strawberry") && drawn.contains("sunflower"),
                "ANY really does reach the gated field with 50 bees: " + drawn);
        assertTrue(drawn.stream().noneMatch("ant"::equals),
                "the INFINITIVE field must never be a candidate: " + drawn);
        assertEquals(3, drawn.size(), "sunflower, dandelion and strawberry, and nothing else: " + drawn);
    }

    // ------------------------------------------------------------------ the two refusals

    @Test
    void aColourWithNoFieldIsARefusalAndNotAnIndexOutOfBounds() {
        // The monolith's RandomUtil.getRandomElement was `list.get(RANDOM.nextInt(list.size()))`,
        // and on an empty list nextInt(0) returns 0 and get(0) throws - out of a Bukkit right-click
        // handler. This class's hand-wired fieldService has no BLUE field, so booster-blue hits it
        // here. The shipped field.yml has four, so the path is no longer reachable in production;
        // it stays covered because one config edit puts it back.
        giveBees(50);
        assertEquals(StructureService.Outcome.NO_FIELD, service.apply(player, blue));
        assertTrue(player.getEffects().isEmpty(), "a refusal starts nothing");
    }

    @Test
    void aFieldThePlayerCannotOpenIsARefusalRatherThanTheGatedOne() {
        // `strawberry` is the only RED field and it is gated at five bees. The gate is a gate, not a
        // preference: a player under it gets the refusal, not the field.
        giveBees(4);
        assertEquals(StructureService.Outcome.NO_FIELD, service.apply(player, red));
        assertTrue(player.getEffects().isEmpty());

        giveBees(1);
        assertEquals(StructureService.Outcome.ACTIVATED, service.apply(player, red),
                "five bees opens the only red field");
    }

    // ------------------------------------------------------------------ the replacement

    @Test
    void aSecondPressOfTheSameColourReplacesTheFirstRatherThanStackingIt() {
        giveBees(5);
        service.apply(player, red);
        String first = onlyContainer().getField();

        clock.addAndGet(3_600_000L);
        service.apply(player, red);

        assertEquals(1, player.getEffects().ofType(BssFieldEffectContainer.class).size(),
                "one effect id, and BssFieldEffectService stopped every container of it first");
        assertEquals(T0 + 3_600_000L + 900_000L, onlyContainer().getEnd(),
                "the surviving container is the second press's, not the first's extended");
        assertEquals("structure-booster-RED", onlyContainer().getEffectId());
        // `first` is here so the assertion above is not read as "the second press happened to draw
        // the same field"; the container count is the real claim.
        assertNotNull(first);
    }

    @Test
    void eachColourIsItsOwnEffectIdSoTheThreeBoostersDoNotCancelEachOther() {
        giveBees(5);
        service.apply(player, red);
        assertEquals("structure-booster-RED", red.getEffectId());
        assertEquals("structure-booster-BLUE", blue.getEffectId());
        assertEquals("structure-booster-WHITE",
                new BoosterStructure(StructureType.BOOSTER, "booster-white", "booster-white",
                        3_600_000L, FieldColor.WHITE).getEffectId(),
                "the monolith formatted the colour into the id, so a white boost does not stop a "
                        + "red one");
    }

    @Test
    void aFreshEffectIsBuiltPerPressSoNoContainerSharesAnotherPlayersBuffs() {
        // BssEffect.toContainer copies the buffs precisely so the running container owns them, and
        // BssEffectService enriches them there. A shared BssFieldEffect field would be handed to
        // every player who pressed, which is the copy's whole purpose defeated.
        BssFieldEffect first = red.toFieldEffect();
        BssFieldEffect second = red.toFieldEffect();
        assertNotNull(first);
        assertSame(first, first);
        assertEquals(first.getEffectId(), second.getEffectId());
        assertTrue(first != second, "toFieldEffect must return a new instance each call");
        assertTrue(first.getBuffs().values().stream().findFirst().orElseThrow()
                        != second.getBuffs().values().stream().findFirst().orElseThrow(),
                "and a new FlatStat within it");
    }

    @Test
    void theEffectIsAShapedFieldEffectAndNotAFieldEffectSubclassOfSomethingElse() {
        BssFieldEffect effect = red.toFieldEffect();
        assertEquals(900.0, effect.getDurationSeconds(), EPSILON);
        assertEquals(900_000L, effect.durationMillis());
        assertEquals(dev.matswuuu.simulator.beeswarm.effect.BssEffect.UNBOUNDED, effect.getMaxAmount(),
                "FieldEffect.getMaxAmount() returned -1, so a booster never hits a stack cap");
        assertEquals("structure-booster-RED", effect.getEffectId());
        assertEquals("strawberry_field", effect.textureFor("strawberry"));
    }

    @Test
    void aNonBoosterStructureReachingTheBoosterRuleIsRefusedRatherThanClassCastFailed() {
        // Unreachable through StructureService, which dispatches on getType(). Stated because a
        // ClassCastException out of a right-click handler is the failure this slice exists to
        // not have.
        Structure dispenser = new Structure(StructureType.DISPENSER, "ant-pass-dispenser",
                "ant-pass-disp", 7_200_000L);
        assertEquals(StructureService.Outcome.RULE_NOT_PORTED, service.apply(player, dispenser));
        assertTrue(player.getEffects().isEmpty());
    }

    @Test
    void theBeeCountThatOpensAFieldIsTheNumberOfBeesAndNotTheBeesAmountStat() {
        // The monolith's BeeList.getAmount() was how many bees a player owns; PollenManager applies
        // the identical Field.getBeesRequired() gate with getBees().size(). BEES_AMOUNT is "how many
        // fly out at once" and is a different number.
        giveBees(4);
        assertEquals(StructureService.Outcome.NO_FIELD, service.apply(player, red));
        player.getBees().clear();
        giveBees(5);
        assertEquals(StructureService.Outcome.ACTIVATED, service.apply(player, red));
    }
}