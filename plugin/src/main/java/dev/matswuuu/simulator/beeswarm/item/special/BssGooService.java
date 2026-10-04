package dev.matswuuu.simulator.beeswarm.item.special;

import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.FlowerStateKey;
import lombok.Getter;

import java.util.Objects;

/**
 * The goo a gumdrop leaves on a flower, and the two operations the monolith's
 * {@code GooService} performed on it.
 *
 * <p>Ported from {@code e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/field/
 * flower/state/GooService.java} and its {@code GooStateData}, minus the three parts this platform
 * has no counterpart for. Those are listed under "What is not here" and each says which subsystem
 * owes it, because the goo is the one thing in this slice that a later wave genuinely needs.
 *
 * <h2>Why this class exists at all: it is the only writer of a state the funnel reads</h2>
 *
 * <p>{@link FlowerStateKey#GOO} has existed since Wave 1 with <b>nothing that can put it in the
 * map</b> — the key set was ported and the three {@code FlowerStateData} subclasses were not, and
 * {@link FlowerStateKey}'s own javadoc says so: <i>"Do not add a key here without the data class
 * that writes it — a key nothing can ever put in the map is a constant that reads as a feature and
 * is not one."</i> {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} has read
 * {@code containsState(GOO)} since Wave 1 and paid {@code GOO} and {@code GOO_CONVERSION} on it,
 * and that branch has been unreachable: nothing in the tree could set the state it tests for.
 *
 * <p>So this is the class that makes that branch live. The monolith reached the same branch from
 * two directions: {@code GooService} wrote the state, and
 * {@code GamePlayerCollectPollenEventListener} fired
 * {@code UserCompleteTaskEvent(COLLECT_GOO, pollen)} from inside
 * {@code if (flowerBlock.containsState(FlowerStateKey.GOO))} — so the goo counted <b>pollen
 * collected from a goo flower</b>, a delta rather than a balance and rather than a count of
 * gumdrops. Only the writer half is here; the second half lived in the badge catalogue, which is
 * gone. What survives it is the branch: {@code PollenManager} pays {@code GOO} and
 * {@code GOO_CONVERSION} on a state something can finally set. See
 * {@link BssSpecialItemHandler#useGumdrops} for the second producer's arithmetic.
 *
 * <h2>Every rate the goo pays is read bare, and that is the monolith's own arithmetic</h2>
 *
 * <p>{@link #honey} is {@code pollen * GOO} and then {@code remaining * GOO_CONVERSION}, added, both
 * <b>read raw</b>. See {@link dev.matswuuu.simulator.beeswarm.stat.BeeStatNames} at length: this
 * platform's {@code percent} convention is {@code 1 + value} and the monolith's was a bare
 * multiplier, so applying {@code 1 + value} here would pay {@code 2.4} where the monolith paid
 * {@code 1.4}. The helper is a named method rather than an inline read so the bare read is visible
 * at the one place it is decided.
 *
 * <h2>The expiry is honoured now, by the state-removal sweep</h2>
 *
 * <p>{@link FlowerStateData} keeps {@code removeTime} and this class fills it with the monolith's
 * {@code 4_000} ms. It sat unread for as long as the port had no removal sweep, so a goo flower was
 * goo permanently; {@link dev.matswuuu.simulator.beeswarm.field.FieldService#removeExpiredStates(long)}
 * is that sweep, and it judges every state on its own deadline. So a goo flower stops being goo after
 * four seconds — and because the sweep reads the deadline rather than a per-key duration, those four
 * seconds are <b>not</b> the sprinkler's {@link
 * dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService#WATER_DURATION_MILLIS} two, which
 * is the mistake a shared duration table would have made here.
 *
 * <p>The private constructor is what makes that guarantee possible: it is the only way to make a
 * {@link BssGooState}, so every goo state in the tree carries {@link #GOO_DURATION_MILLIS} and the
 * sweep has nothing to guess.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>It writes {@link FlowerBlock}'s state map, which the collection funnel reads from
 * {@code PollenManager} on the main thread. The use path is a payload listener, which is main thread;
 * nothing here touches the injected {@code executor}, which {@code AGENTS.md} reserves for I/O.
 */
public final class BssGooService {

    /**
     * The monolith's {@code GooService.gumdrop(..., 4_000, ...)}: how long a goo flower stays goo,
     * in milliseconds.
     *
     * <p>Enforced since the state-removal sweep landed — the state is written with this deadline and
     * {@link dev.matswuuu.simulator.beeswarm.field.FieldService#removeExpiredStates(long)} honours it.
     * It is a constant rather than a config value because the monolith's {@code GooService} passed it
     * as a literal at three call sites and its file holds no number at all.
     */
    public static final long GOO_DURATION_MILLIS = 4_000L;

    /**
     * The three wool block-data ids the monolith's {@code GooStateData.IDS} held, verbatim:
     * {@code new byte[]{2, 5, 10}}.
     *
     * <p>These are <b>visual</b> — the wool colour under a flower — and nothing on this platform
     * reads them. They are kept because they are a two-line constant with a stated meaning, and
     * because the Wave 3 visual layer is the thing that will render them: a random id is a fact
     * about how the monolith looked, and reconstructing it later from a screenshot would be worse
     * than carrying it. {@link FlowerBlock} writes no blocks at all, so the id is currently inert
     * by the same mechanism every other block-data field in this port is.
     */
    public static final byte[] IDS = {2, 5, 10};

    private BssGooService() {
    }

    /**
     * Puts goo on a flower for {@link #GOO_DURATION_MILLIS}, verbatim the monolith's
     * {@code setGoo(long, FlowerBlock...)}.
     *
     * <p>The monolith's signature took varargs of {@code Block} and filtered them through
     * {@code fieldService.getFlowerBlock}, so a position with no flower was skipped rather than
     * creating one. Here the argument is already a {@link FlowerBlock}, so the filter happened at
     * the call site and this method cannot skip anything: the difference is one null check moved
     * rather than dropped.
     *
     * @return the state written, so a caller can assert on it without reaching back into the block
     */
    public static BssGooState setGoo(FlowerBlock flower) {
        Objects.requireNonNull(flower, "flower");
        BssGooState state = new BssGooState(System.currentTimeMillis() + GOO_DURATION_MILLIS);
        flower.setState(state);
        return state;
    }

    /**
     * The honey a collection from this flower pays, and the whole of the goo branch of
     * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager}.
     *
     * <p>Given the trip's pollen, the remainder after the non-goo conversions, and the player's
     * two rates, it returns {@code pollen * goo + remaining * gooConversion} — the monolith's
     * {@code honey += pollen * GOO} and {@code converted = remaining * GOO_CONVERSION; honey +=
     * converted}, in that order and with both read bare.
     *
     * <p><b>This is where the goo becomes worth something and it is deliberately not a
     * {@code Stat}.</b> {@code GOO} and {@code GOO_CONVERSION} are {@code flat} in
     * {@code stat.yml} and this platform <b>sums</b> provider stats rather than compounding them, so
     * a {@code PercentStat} granted for either name would be dropped silently by
     * {@code Stat.canMerge}'s {@code getClass()} comparison. The armour and amulet catalogues
     * already grant both as {@code flat} for exactly that reason, and
     * {@code ConfigResourcesTest} covers both prefixes. Nothing new is granted here, and this
     * method is where the value is read.
     *
     * @param goo            the player's {@code GOO} stat, read bare — a multiplier, so {@code 1.4}
     *                       means x1.4 and not +140%
     * @param gooConversion  the player's {@code GOO_CONVERSION} stat, also read bare, and also a
     *                       fraction of the <em>remainder</em> rather than of the trip
     */
    public static double honey(double tripPollen, double remainingPollen,
                               double goo, double gooConversion) {
        double honey = tripPollen * goo;
        return honey + remainingPollen * gooConversion;
    }

    /**
     * Whether a flower currently carries goo — the predicate the collection funnel keys on, named so
     * it does not have to spell the enum constant.
     *
     * <p>It is a one-line delegate and it earns its place: {@link FlowerStateKey#GOO} appears in
     * three files and this is the only one of them that is about goo <em>as goo</em> rather than as
     * a state key. {@code BssSpecialItemWiringTest} asserts that the goo state is producible and
     * that {@code PollenManager}'s branch reads the key this predicate tests.
     */
    public static boolean isGoo(FlowerBlock flower) {
        return flower != null && flower.containsState(FlowerStateKey.GOO);
    }

    /**
     * The goo state itself: the monolith's {@code GooStateData}, reduced to what survives.
     *
     * <p>Kept as its own class rather than an anonymous {@code FlowerStateData} because
     * {@link FlowerStateKey}'s javadoc asks for exactly this — a named data class per key — and
     * because a test asserting "a goo flower is goo" reads better against a type than against a
     * lambda in a map.
     *
     * <p>The constructor is private so the only way to make one is {@link #setGoo(FlowerBlock)},
     * which is what guarantees every state in the tree carries
     * {@link #GOO_DURATION_MILLIS}. A public constructor would let a caller write an expiry that
     * nothing reads and cannot be told apart from the real one.
     */
    @Getter
    public static final class BssGooState extends dev.matswuuu.simulator.beeswarm.field.FlowerStateData {

        private BssGooState(long removeTime) {
            super(removeTime);
        }

        @Override
        public FlowerStateKey getStateKey() {
            return FlowerStateKey.GOO;
        }

    }

}
