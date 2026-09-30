package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.config.StatConfig;
import dev.matswuuu.simulator.stat.config.StatDefinition;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The min/max clamp every stat read goes through, across all fifty-six declared stats — the one
 * test in this repository that puts a real {@link BeeSwarmPlayer} with real registered stats in
 * front of {@code StatService.getNormalizedValue} and checks the answer.
 *
 * <h2>It was written to pin a defect, and the defect is now fixed</h2>
 *
 * <p>Task 20 found that <b>eleven of the fifty-six stats in {@code simulator.stat} read a different
 * number on a fresh player than the one they declare</b>, and it wrote this class to pin all
 * eleven. It was not a booster bug. {@code BigNumber.compareTo} used to be
 *
 * <pre>
 *     if (exponent != other.exponent) return Long.compare(exponent, other.exponent);
 *     return Double.compare(mantissa, other.mantissa);
 * </pre>
 *
 * <p>and {@code normalize()} keeps every non-zero mantissa in [1, 10), so exponent order <em>is</em>
 * magnitude order and that comparison is right for two non-zero numbers. It is wrong against
 * <b>zero</b>, which {@code normalize()} leaves unnormalised at exponent 0 — and both directions
 * of the error fire, because {@code getNormalizedValue} calls {@code setMin} and then
 * {@code setMax}:
 *
 * <ul>
 *   <li>any composed value below 1.0 has a negative exponent, is judged <b>below</b> the declared
 *       {@code minValue: 0.0}, and is wiped. {@code MOVE_SPEED} declares {@code defaultValue: 0.3}
 *       and read {@code 0.0}.</li>
 *   <li>any composed <b>zero</b> is judged <b>above</b> a sub-unit cap and is raised to it. So a
 *       fresh player with no booster and no equipment read {@code INSTANT_CONVERSION 0.9} — and
 *       {@code PollenManager}'s first chain step converts ninety per cent of every gather straight
 *       to honey — plus {@code CRITICAL_CHANCE 0.8}, {@code SUPER_CRITICAL_CHANCE 0.8},
 *       {@code DEFENSE 0.9} and the six per-colour {@code INSTANT_*_CONVERSION} names.</li>
 * </ul>
 *
 * <p><b>simulator-core fixed it</b> mid-session on 2026-09-30. {@code compareTo} now decides a zero
 * operand by the other operand's <em>sign</em>, compares sign before magnitude, and only falls back
 * to the mantissa when the two exponents are equal. The pinned artifact is
 * {@code dev.matswuuu.simulator:commons:1.0.0-SNAPSHOT} at sha1-prefix
 * {@code 12aa799585c7a30ee8bb56e70ae6fa415adaacf7}. All fifty-six now read their declared
 * {@code defaultValue}.
 *
 * <p>So the pin became a guard. {@link #everyDeclaredStatIsReadBackAsTheNumberItDeclares()} no
 * longer has an exception list — it is now a claim that has to hold for every entry, and it is the
 * strongest form this test can take: a new stat with a fractional {@code defaultValue} or a
 * sub-unit {@code maxValue} is covered by the existing sweep rather than needing to be added to
 * anything. {@link #theElevenThatUsedToBeMisreadNowReadTheirDeclaredValue()} names the eleven so
 * the record survives, and so a reversion says which stats moved.
 *
 * <h2>Why 503 green tests never saw it, which is the part worth reading</h2>
 *
 * <p>Every other test in this repository that reads a stat builds its player by hand.
 * {@code PollenFixtures.player} calls {@code registerStat} per name and never calls
 * {@code StatService.registerStats}, so it runs on {@code SimulatorPlayer}'s <em>default</em>
 * normaliser, {@code (stat, _) -> new BigNumber(stat.getValue())}, which does no clamping at all.
 * {@code BeeSwarmPlayerCapacityTest} registers two stats by hand for the same reason. The handful of
 * tests that do call {@code registerStats} — {@code BssTestConfigs.withRealStats}, used by the tool,
 * armour and amulet wiring tests — all read composed values at or above 1.0, where the clamp is a
 * no-op. The min/max path had never been executed by a test in this repo, in either direction, and
 * neither half of the defect had a witness until the booster slice was the first to read a
 * <em>fractional</em> value through the real normaliser.
 */
class StatNormalizerClampTest {

    private static final double EPSILON = 1e-9;

    private static final UUID PLAYER_ID = new UUID(31, 1);

    /**
     * The eleven that read wrong, and what each declared while reading something else.
     *
     * <p>Kept as a named list even though nothing branches on it any more, because a reversion
     * should say <em>which</em> stats moved rather than just "something did" — and because
     * {@code stat.yml}'s header says nine {@code maxValue}s are caps the monolith enforced, so the
     * record of what those caps did to a fresh player belongs next to the catalogue.
     */
    private static final Map<String, double[]> USED_TO_MISREAD = new TreeMap<>();

    static {
        // name -> {defaultValue, what getStatValue used to read instead}
        for (String zeroCappedAtNine : List.of(
                BeeStatNames.INSTANT_CONVERSION,
                BeeStatNames.instantConversion(PollenColor.WHITE),
                BeeStatNames.instantConversion(PollenColor.RED),
                BeeStatNames.instantConversion(PollenColor.BLUE),
                BeeStatNames.instantConversion(PollenColor.BOMB),
                BeeStatNames.instantConversion(PollenColor.FLAME),
                BeeStatNames.instantConversion(PollenColor.BUBBLE),
                BeeStatNames.DEFENSE)) {
            USED_TO_MISREAD.put(zeroCappedAtNine, new double[]{0.0, 0.9});
        }
        USED_TO_MISREAD.put(BeeStatNames.CRITICAL_CHANCE, new double[]{0.0, 0.8});
        USED_TO_MISREAD.put(BeeStatNames.SUPER_CRITICAL_CHANCE, new double[]{0.01, 0.8});
        // And the one that went the other way: the only declared defaultValue that is itself
        // fractional, and the only one the min half could reach on a bare player.
        USED_TO_MISREAD.put(BeeStatNames.MOVE_SPEED, new double[]{0.3, 0.0});
    }

    /**
     * The whole catalogue, every declared stat, on a player that has had
     * {@code StatService.registerStats} run on it — which is what
     * {@code SimulatorPlayerInitializer.initializeData} does, so this player is the one production
     * has.
     *
     * <p>A sample would not do, and the defect's membership was a property of
     * {@code (defaultValue, minValue, maxValue)} per entry rather than of anything a hand-picked
     * list would have covered. The list is gone for the same reason: this is now a claim about all
     * fifty-six, and a fifty-seventh stat is covered the moment it is declared.
     */
    @Test
    void everyDeclaredStatIsReadBackAsTheNumberItDeclares() {
        ConfigSupplier<StatConfig> supplier = BssTestConfigs.statConfig();
        StatConfig config = supplier.get();
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));

        Map<String, String> wrong = new TreeMap<>();
        for (StatDefinition definition : config.getStats()) {
            double read = player.getStatValue(definition.getName()).toDouble();
            if (Math.abs(read - definition.getDefaultValue()) > EPSILON) {
                wrong.put(definition.getName(), "declared defaultValue "
                        + definition.getDefaultValue() + ", minValue " + definition.getMinValue()
                        + ", maxValue " + definition.getMaxValue() + ", read " + read
                        + (USED_TO_MISREAD.containsKey(definition.getName())
                        ? "  <- one of the eleven; the BigNumber.compareTo fix was reverted"
                        : ""));
            }
        }

        assertTrue(wrong.isEmpty(),
                "simulator.stat declares a stat that its own min/max clamp does not read back. Every "
                        + "entry here is either a new victim of BigNumber.compareTo, or a stat whose "
                        + "clamp is clamping something it should not:\n"
                        + String.join("\n", wrong.values()));
    }

    /**
     * The eleven, named, each asserted to read its declared value — and each asserted to have the
     * {@code (defaultValue, maxValue)} shape that used to break it.
     *
     * <p>Two claims in one method on purpose. The first is "these read correctly now"; the second
     * is "they are the ones that were at risk", which is what stops the list decaying into a
     * historical footnote that nobody checks the catalogue against. A stat added here whose numbers
     * do not fit the shape has either been rebalanced — in which case the {@code defaultValue}
     * assertion below names it — or was never one of the eleven, which is a mistake in the record.
     */
    @Test
    void theElevenThatUsedToBeMisreadNowReadTheirDeclaredValue() {
        assertEquals(11, USED_TO_MISREAD.size(),
                "eight zero-based stats capped at 0.9, the two crit chances capped at 0.8, and "
                        + "MOVE_SPEED wiped by the min half");

        List<String> unexplained = new ArrayList<>();
        for (Map.Entry<String, double[]> entry : USED_TO_MISREAD.entrySet()) {
            String name = entry.getKey();
            StatDefinition definition = BssTestConfigs.statService().requireStatDefinition(name);
            assertEquals(entry.getValue()[0], definition.getDefaultValue(), EPSILON,
                    name + ": the declared defaultValue this test was written against. If it moved, "
                            + "the stat was rebalanced and the recorded reading above is stale");
            assertEquals(definition.getDefaultValue(),
                    BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID))
                            .getStatValue(name).toDouble(),
                    EPSILON,
                    name + ": and it reads what it declares");

            // The shape that used to break it: a fractional defaultValue, or a sub-unit maxValue
            // with a defaultValue below 1.0. Both are the preconditions, so a rebalanced stat that
            // no longer has either does not belong on this list.
            boolean atRisk = definition.getDefaultValue() < 1.0
                    || (definition.getMaxValue() < 1.0 && definition.getDefaultValue() < 1.0);
            if (!atRisk) {
                unexplained.add(name + " default " + definition.getDefaultValue()
                        + " max " + definition.getMaxValue());
            }
        }
        assertTrue(unexplained.isEmpty(),
                "entries on the eleven whose (defaultValue, maxValue) no longer has the shape that "
                        + "BigNumber.compareTo used to break, so the record is wrong:\n"
                        + String.join("\n", unexplained));
    }

    /**
     * The clamp does its two jobs and no more, executed rather than described.
     *
     * <p><b>Both halves work on a private {@code new BigNumber(0)}, never on
     * {@code BigNumber.ZERO}.</b> {@code setMin} and {@code setMax} mutate the receiver in place,
     * and {@code BigNumber.ZERO} is a {@code public static final BigNumber} — an instance, not an
     * immutable value. Writing {@code BigNumber.ZERO.setMax(new BigNumber(0.9))}, which is the
     * obvious way to demonstrate the second half, permanently turns the platform's zero constant
     * into 0.9 for the rest of the JVM: every later {@code setMin(BigNumber.ZERO)} in every test
     * class then raises values instead of flooring them, and the suite becomes order-dependent.
     * That is a live hazard in the platform's API rather than a test artefact —
     * {@code ResourcePlayer.addResource} and {@code StatService.getNormalizedValue} are safe only
     * because they happen to mutate the argument and not the constant — and it is why this is a
     * comment and not a stylistic preference.
     */
    @Test
    void setMinKeepsASubUnitValueAndSetMaxLeavesAZeroAlone() {
        BigNumber subUnit = new BigNumber(0.7);
        assertEquals(-1, subUnit.getExponent(),
                "0.7 normalises to mantissa 7.0, exponent -1 - the case the old compareTo got wrong");
        subUnit.setMin(new BigNumber(0));
        assertEquals(0.7, subUnit.toDouble(), EPSILON,
                "and setMin(0) now leaves it alone, which is what a floor of zero is supposed to do");

        BigNumber zero = new BigNumber(0);
        assertEquals(-1, zero.compareTo(new BigNumber(0.9)),
                "a zero is less than 0.9, decided by the other operand's sign");
        zero.setMax(new BigNumber(0.9));
        assertEquals(0.0, zero.toDouble(), EPSILON,
                "so setMax(0.9) leaves it at zero. This is the one that used to give a fresh player "
                        + "90% instant conversion and 80% crit chance.");
    }

    /**
     * That the constant is still a constant, asserted rather than assumed — because the alternative
     * is a suite whose result depends on which class JUnit happened to run first, which is a failure
     * nobody can reproduce.
     */
    @Test
    void thePlatformsZeroConstantIsStillZero() {
        assertEquals(0.0, BigNumber.ZERO.toDouble(), EPSILON,
                "BigNumber.ZERO is a public static final INSTANCE and setMin/setMax mutate in "
                        + "place, so any test that wrote to it would corrupt every later read in the "
                        + "JVM. This file does not; see setMinKeepsASubUnitValueAndSetMaxLeavesAZeroAlone.");
        assertEquals(0, BigNumber.ZERO.getExponent());
    }

    /**
     * The live consequence, stated as the player experiences it: a fresh player with no booster, no
     * equipment and no aura converts none of their pollen immediately.
     *
     * <p>This is the sentence {@code PollenManager}'s first chain step turns on, and it is the
     * reason the two {@code INSTANT_CONVERSION} boosters are worth what they are: they used to be
     * inert <em>and</em> redundant, because the stat was already pinned at the cap they would push
     * towards.
     */
    @Test
    void aFreshPlayerConvertsNothingImmediatelyWithNoBoosterRunning() {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));

        assertEquals(0.0, BssTestConfigs.statService()
                        .requireStatDefinition(BeeStatNames.INSTANT_CONVERSION)
                        .getDefaultValue(), EPSILON,
                "simulator.stat declares zero instant conversion");
        assertEquals(0.0, player.getStatValue(BeeStatNames.INSTANT_CONVERSION).toDouble(), EPSILON,
                "and PollenManager reads 0.0. It used to read 0.9, which converted ninety per cent "
                        + "of every gather with nothing running at all.");
    }
}
