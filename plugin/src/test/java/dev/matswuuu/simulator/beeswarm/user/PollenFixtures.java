package dev.matswuuu.simulator.beeswarm.user;

import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.FlowerStateData;
import dev.matswuuu.simulator.beeswarm.field.FlowerStateKey;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * The one field, one flower and one player that both {@code PollenManager} test classes collect
 * from.
 *
 * <p>Not a {@code StatHolder} stub. Every test runs against a real {@link BeeSwarmPlayer} with real
 * {@link FlatStat} and {@link PercentStat} registrations, because the stat cache inside
 * {@code SimulatorPlayer.getStatValue} is one of the things under test — a name-to-value
 * {@code StatHolder} double would hand back a fresh {@code BigNumber} on every read and the "never
 * multiply a returned stat in place" hazard would be untestable by construction.
 *
 * <p>No {@code dev.matswuuu.config} and no live server: the field is assembled in code, exactly as
 * {@code FieldServiceTest} does it. The only Bukkit type that appears is {@code Location}, over a
 * mocked {@code World}, and only in the one test that exercises the location overload.
 *
 * <h2>Public since the flame/bubble slice, and for the reason {@code TestBees} is</h2>
 *
 * <p>It was package-private, which was correct while every user was in
 * {@code dev.matswuuu.simulator.beeswarm.user}. The flame and the bubble tests live in
 * {@code dev.matswuuu.simulator.beeswarm.flame} and {@code ...bubble} and need the same three
 * things this file builds — a {@link PollenManager} over a real {@link FieldService}, a
 * {@link FieldService} over an in-code field, and a {@link BeeSwarmPlayer} with the collection path's
 * stats registered — because a flame and a bubble both pay through
 * {@link PollenManager#collectPollen} and asserting their payout against a stubbed funnel would
 * assert nothing about the funnel. A copy of these three recipes inside the flame package would be
 * the same class of duplication this repository has refused eight times.
 *
 * <p>So the class and its fixtures are public and the members are public with them. There is no
 * state and no mutable static in it, so widening costs nothing that a second copy would not.
 *
 * <h2>The field is capped at stage 0 so every flower has the same value</h2>
 *
 * <p>A field whose {@code value} is {@code 0} draws only stage 0, and
 * {@link FlowerBlock#valueForStage(int)} then gives every one of its flowers exactly
 * {@code MAX_VALUE / STAGES}. Without that the weighted stage picker would hand out a third, two
 * thirds or a whole flower at random and every absolute assertion in both test classes would be a
 * coin flip.
 */
public final class PollenFixtures {

    public static final String WORLD = "pollen-test-world";
    public static final String FIELD = "sunflower";
    public static final UUID PLAYER_ID = new UUID(11, 12);

    /**
     * The capacity a player gets unless a test asks for another one.
     *
     * <p>Deliberately enormous rather than zero. The second capacity clamp rejects any collection
     * that would leave the player over capacity, so a player with the default {@code CAPACITY} of
     * {@code 0.0} would have <em>every</em> collection rejected after the first pollen, and no
     * chain assertion could be about the chain. The clamps are the subject of
     * {@code PollenManagerTest}, which asks for the capacity it needs.
     */
    public static final double DEFAULT_CAPACITY = 1e9;

    /**
     * What the two base multipliers default to, which is the value that means "no bonus".
     *
     * <p>They have to be 1 rather than 0: the collection is {@code collected * POLLEN *
     * <COLOUR>_POLLEN}, so a zero makes every trip worth nothing and every assertion in both test
     * classes would be about a collection that cannot pay. The shipped {@code stat.yml} gives both
     * a {@code defaultValue: 1.0}, so this is the config's own reading, pinned rather than assumed.
     */
    public static final double DEFAULT_MULTIPLIER = 1.0;

    /**
     * The colour a test field is grown entirely in.
     *
     * <p>One colour, at the only weight {@link FieldService} will draw, rather than a mix. The
     * weighted picker is a genuine dice roll, so a mixed field is occasionally all one colour — a
     * radius-1 disc of five blocks with 50/50 weights has a 1-in-32 chance of growing no white
     * flower at all, which turns a chain assertion into an intermittent failure. A single colour
     * makes the block a test asks for the block it gets.
     */

    /**
     * The stats the collection path reads as {@code type: flat} in the shipped {@code stat.yml}.
     * Every one of them is a bare multiplier or an amount; see {@link BeeStatNames}.
     *
     * <p><b>{@code HONEY_PER_POLLEN} is here and is an AMOUNT, not a rate.</b> It used to sit in
     * {@link #PERCENT_NAMES}, which is a claim about {@code stat.yml} that was simply false: the
     * shipped file declares it {@code type: flat}, {@code defaultValue: 1.0},
     * {@code maxValue: 10.0}, "сколько мёда выплачивается за одну пыльцу" - honey per one pollen,
     * scaled by nothing. It is the single stat in this project that slice 3 already found a draft
     * mis-typing, and a fixture that calls it a percentage is the same mis-typing in the one file
     * every chain assertion is built on.
     *
     * <p>The change is <b>behaviourally inert</b> and deliberately so: {@code FlatStat} and
     * {@code PercentStat} each hold a bare {@code double value} and {@code getValue()} returns it
     * unchanged, and {@code SimulatorPlayer.getStatValue} reduces a stat to
     * {@code new BigNumber(stat.getValue())} whatever its class. Nothing about a chain number moves.
     * What moves is the sentence a reader takes away.
     */
    private static final List<String> FLAT_NAMES = List.of(
            BeeStatNames.POLLEN,
            BeeStatNames.pollen(PollenColor.WHITE),
            BeeStatNames.pollen(PollenColor.RED),
            // Added by the flame/bubble slice. `FLAME_POLLEN` and `BUBBLE_POLLEN` are `flat` here -
            // stat.yml lines 395 and 425 - and both subsystems multiply by them through
            // `StatHolder.calculate`, exactly as they multiply POLLEN and the colour's own stat.
            // They belong in this list rather than being registered by each flame/bubble test
            // because a name registered as the wrong class is the trap this fixture exists to
            // avoid: `Stat.canMerge` compares getClass(), so a PercentStat here would make every
            // flame payout read the default instead of the granted value, silently.
            BeeStatNames.pollen(PollenColor.FLAME),
            BeeStatNames.pollen(PollenColor.BUBBLE),
            // BEE_ATTACK, because it is the SECOND stat the flame-heat effect grants (RED_POLLEN
            // being the first, and it was already here). Its effect assertion reads
            // `getStatValue(BEE_ATTACK)`, and an unregistered name throws out of the effect
            // machinery rather than reading zero.
            BeeStatNames.BEE_ATTACK,
            BeeStatNames.GOO,
            BeeStatNames.CAPACITY,
            BeeStatNames.HONEY_PER_POLLEN,
            BeeStatNames.CRITICAL_POWER,
            BeeStatNames.SUPER_CRITICAL_POWER);

    /**
     * The stats it reads as {@code type: percent}. The split matters only in that it is the
     * config's, not in how they are read: all of them are read bare.
     */
    private static final List<String> PERCENT_NAMES = List.of(
            BeeStatNames.CONVERT_RATE,
            BeeStatNames.INSTANT_CONVERSION,
            BeeStatNames.GOO_CONVERSION,
            BeeStatNames.instantConversion(PollenColor.WHITE),
            BeeStatNames.instantConversion(PollenColor.RED),
            // And the two per-call instant stats a flame and a bubble pass through
            // `PollenCalculation.withInstantStats`. `PollenManager`'s own class comment already
            // named INSTANT_FLAME_CONVERSION and INSTANT_BUBBLE_CONVERSION as the two its future
            // callers would use, and both are `percent` in stat.yml (lines 405 and 435).
            BeeStatNames.instantConversion(PollenColor.FLAME),
            BeeStatNames.instantConversion(PollenColor.BUBBLE),
            BeeStatNames.CAPACITY_MULTIPLIER,
            BeeStatNames.MOVE_SPEED,
            BeeStatNames.CRITICAL_CHANCE,
            BeeStatNames.SUPER_CRITICAL_CHANCE);

    private PollenFixtures() {
    }

    /**
     * A {@code Random} that always rolls {@code 0.5}.
     *
     * <p>{@code CalculationUtil.crit} skips a crit when {@code roll > chance}, so this roll never
     * crits against a chance of {@code 0} and <b>always</b> crits against a chance of {@code 0.5}
     * or more. Both ends of that are what the tests need, and neither is a dice result: a crit is
     * a coin flip in production and a fixed number here.
     *
     * <p>Every manager built by {@link #managerOver(FieldService)} rolls this. A test that wants a
     * crit sets the chance to {@code 1.0} and gets one on every collection, which is what makes
     * {@code PollenManagerTest.theCritsAreRolledOnThePollenBeforeTheChain} possible at all.
     */
    public static final class FixedRoll extends Random {

        @Override
        public double nextDouble() {
            return 0.5;
        }

    }

    /**
     * A stand-in for the goo state. {@code FlowerStateKey.GOO} is real and {@code PollenManager}
     * reads it, but the effect that writes it is a later wave's item — exactly as in
     * {@code FlowerBlockStateTest}.
     */
    public static final class GooState extends FlowerStateData {

        GooState(long removeTime) {
            super(removeTime);
        }

        @Override
        public FlowerStateKey getStateKey() {
            return FlowerStateKey.GOO;
        }

    }

    /** A manager over this field whose crit rolls are fixed rather than random. See {@link FixedRoll}. */
    public static PollenManager managerOver(FieldService service) {
        return new PollenManager(service, new FixedRoll(), TestBridges.recording());
    }

    public static PollenManager managerOver(int beesRequired, FieldColor fieldColor) {
        return managerOver(fieldService(beesRequired, fieldColor));
    }

    public static FieldService fieldService(int beesRequired, FieldColor fieldColor) {
        return fieldService(beesRequired, fieldColor, PollenColor.WHITE);
    }

    public static FieldService fieldService(int beesRequired,
                                     FieldColor fieldColor,
                                     PollenColor pollenColor) {
        return new FieldService(TestWorldIds.NAMED, List.of(field(beesRequired, fieldColor, pollenColor)));
    }

    public static Field field(int beesRequired, FieldColor fieldColor, PollenColor pollenColor) {
        return new Field(FIELD, beesRequired, 0, fieldColor, Map.of(pollenColor, 100.0),
                new FieldArea(WORLD, new V3(0, 64, 0), 1, 0));
    }

    /**
     * One flower of the field, as expanded by {@link #fieldService}.
     *
     * <p>Taken from the field's own flower list rather than through
     * {@code FieldService.getFlowerBlock}, because a block only resolves to a field by the field
     * name the service gave it, and because the position lookup needs a {@code Location}.
     *
     * <p>Which colour it is depends on the field the test asked for — see
     * {@link #fieldService(int, FieldColor, PollenColor)} — so a test that is about the colour step
     * of the chain says which colour it wants when it builds the field.
     */
    public static FlowerBlock flower(FieldService service) {
        return service.getField(FIELD).getFlowers().get(0);
    }

    /** The same flower carrying the goo state, which is what the two GOO steps of the chain need. */
    public static FlowerBlock gooFlower(FieldService service) {
        return gooFlower(flower(service));
    }

    public static FlowerBlock gooFlower(FlowerBlock flower) {
        flower.setState(new GooState(0L));
        return flower;
    }

    /**
     * A player whose every stat the collection path reads is registered at exactly the given value.
     *
     * <p>A name the caller did not give is registered as {@code 0.0}: for a chain rate that means
     * "convert none", for a multiplier "no bonus", for {@code CAPACITY} — which does get a default,
     * see {@link #DEFAULT_CAPACITY} — a player who can hold nothing. Nothing here is left to a
     * config default, so none of these tests can be moved by a balance edit to {@code stat.yml}.
     *
     * <p>A name that is in neither {@link #FLAT_NAMES} nor {@link #PERCENT_NAMES} — a per-call
     * instant stat the test made up, for instance — is registered as {@code percent} at the value
     * given. {@code SimulatorPlayer.getStatValue} throws for a name nothing registered, so an
     * unlisted name has to be registered for {@code collectPollen} to reach the end of the chain.
     *
     * <h2>The crit chances are defaulted, not overridden</h2>
     *
     * <p>Both crit chances default to {@code 0.0} like every other missing name, and a caller
     * <em>may</em> set them. This used to be the other way round: the two chances were forced to
     * zero whatever the map said, so that no absolute assertion could depend on a roll. That was
     * defensible as a default and indefensible as an override, because it meant <b>no test could
     * make a crit happen through {@code collectPollen} at all</b> — and the crits are live, since
     * {@code stat.yml} ships {@code SUPER_CRITICAL_CHANCE} at {@code 0.01}. A mutation run
     * confirmed the gap: replacing the crit call with just its floor failed nothing.
     *
     * <p>So the default is a default, and {@link #AlwaysCrits} plus a chance of {@code 1.0} is how
     * a test asks for a crit. Every other test is unaffected, because none of them sets either
     * name and the default is still zero.
     */
    public static BeeSwarmPlayer player(Map<String, Double> stats) {
        // withBalance(0.0), and it is load-bearing: honey is a GameResource since the shop landed,
        // so a bare player holds none, getHoney() reads 0.0 and setHoney writes nothing. Every
        // honey assertion in PollenManagerTest, PollenConversionServiceTest and
        // CoreLoopIntegrationTest is built on this fixture, and all of them would then be asserting
        // that a collection paid nothing.
        BeeSwarmPlayer player = BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
        Map<String, Double> values = new HashMap<>(stats);
        values.putIfAbsent(BeeStatNames.CAPACITY, DEFAULT_CAPACITY);
        values.putIfAbsent(BeeStatNames.POLLEN, DEFAULT_MULTIPLIER);
        values.putIfAbsent(BeeStatNames.pollen(PollenColor.WHITE), DEFAULT_MULTIPLIER);
        values.putIfAbsent(BeeStatNames.pollen(PollenColor.RED), DEFAULT_MULTIPLIER);
        // Same reasoning as WHITE/RED: a zero here would make every flame and bubble trip worth
        // nothing, which is the shipped stat.yml's own default of 1.0.
        values.putIfAbsent(BeeStatNames.pollen(PollenColor.FLAME), DEFAULT_MULTIPLIER);
        values.putIfAbsent(BeeStatNames.pollen(PollenColor.BUBBLE), DEFAULT_MULTIPLIER);
        values.putIfAbsent(BeeStatNames.HONEY_PER_POLLEN, DEFAULT_MULTIPLIER);
        values.putIfAbsent(BeeStatNames.CRITICAL_CHANCE, 0.0);
        values.putIfAbsent(BeeStatNames.SUPER_CRITICAL_CHANCE, 0.0);
        for (String name : FLAT_NAMES) {
            player.registerStat(flat(name, values.getOrDefault(name, 0.0)));
        }
        for (String name : PERCENT_NAMES) {
            player.registerStat(percent(name, values.getOrDefault(name, 0.0)));
        }
        List<String> known = java.util.stream.Stream.concat(FLAT_NAMES.stream(), PERCENT_NAMES.stream())
                .toList();
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            if (!known.contains(entry.getKey())) {
                player.registerStat(percent(entry.getKey(), entry.getValue()));
            }
        }
        return player;
    }

    /** A player with nothing configured: every rate 0, so every collection pays in pollen only. */
    public static BeeSwarmPlayer player() {
        return player(Map.of());
    }

    /** A player holding {@code held} pollen with {@code capacity} capacity and nothing else set. */
    public static BeeSwarmPlayer playerHolding(double held, double capacity) {
        return playerHolding(held, capacity, Map.of());
    }

    /**
     * A player holding {@code held} pollen, with {@code capacity} and any other rate in
     * {@code stats}. A capacity clamp is only reachable on a player whose capacity is a real
     * number, so the two cannot be built independently in the tests that need both.
     */
    public static BeeSwarmPlayer playerHolding(double held,
                                        double capacity,
                                        Map<String, Double> stats) {
        Map<String, Double> values = new HashMap<>(stats);
        values.put(BeeStatNames.CAPACITY, capacity);
        BeeSwarmPlayer player = player(values);
        player.setPollen(held);
        return player;
    }

    public static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    public static PercentStat percent(String name, double value) {
        PercentStat stat = new PercentStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

}
