package dev.matswuuu.simulator.beeswarm.passive;

import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.FlowerStateData;
import dev.matswuuu.simulator.beeswarm.field.FlowerStateKey;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Freezing a flower so it regrows more slowly: the monolith's
 * {@code dev.matswuuu.beeswarm.field.flower.state.FlowerIceStateService} and its
 * {@code dev.matswuuu.beeswarm.field.flower.data.IceStateData}, as one static holder.
 *
 * <p>It lives beside {@link dev.matswuuu.simulator.beeswarm.passive.WalkingPassiveService}, its only
 * producer, and that is the convention this port already follows for the other two states:
 * {@link dev.matswuuu.simulator.beeswarm.item.special.BssGooService} carries {@code BssGooState}
 * beside {@code setGoo} rather than in {@code field/}, and
 * {@link dev.matswuuu.simulator.beeswarm.field.FlowerWaterStateData} is in {@code field/} only
 * because the sprinkler slice put it there. The data class goes with its writer.
 *
 * <h2>{@link #freeze} is the monolith's, and its off-by-one is reproduced</h2>
 *
 * <pre>{@code
 *   public void freeze(FlowerBlock flowerBlock, long millis) {
 *       if (!enabled) return;
 *       var removeTime = System.currentTimeMillis() + millis;
 *       var state = flowerBlock.<IceStateData>getState(FlowerStateKey.ICE);
 *       if (state == null) {
 *           state = new IceStateData(removeTime);
 *       } else {
 *           state.setRemoveTime(removeTime);
 *           var nextLevel = state.getLevel() + 1;
 *           if (nextLevel < IceStateData.MAX_LEVEL) { state.setLevel(nextLevel); }
 *       }
 *       flowerBlock.setState(state);
 *   }
 * }</pre>
 *
 * <p>statement for statement, including the level guard being {@code < MAX_LEVEL} and not
 * {@code <=}. With {@link #MAX_LEVEL} at 2 that means <b>level 2 is unreachable</b>: the first
 * {@code freeze} writes level 0, the second raises it to 1, and the third and every one after it
 * leave it at 1. So the only two reachable entries of {@link #INCREASE_DEBOOST} are the 1 000 ms
 * and the 3 000 ms, and the third — the monolith's {@code FlowerBlock.INCREASE_PERIOD}, commented
 * {@code No increase} — is carried and unreachable.
 *
 * <p>Reproduced rather than corrected, for the same reason
 * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} reproduces the monolith's honey-paid-
 * before-the-second-clamp asymmetry: a fix would be a balance change wearing a port's clothes, and
 * {@link #INCREASE_DEBOOST} keeps the shape a correction would edit. See {@link #increaseDeboost} for
 * why the {@code -1} "never regrows" sentinel {@link FlowerBlock#getNextIncrease()} returns is not
 * reachable from ICE either — the monolith's comment on that map entry is wrong about its own
 * number.
 *
 * <h2>The {@code enabled} kill switch is dropped, and that is a decision with evidence</h2>
 *
 * <p>The monolith's {@code FlowerIceStateService} carried {@code @Setter boolean enabled = true}.
 * {@code git grep -n 'setEnabled\|FlowerIceStateService' e08774ee} over the whole tree returns no
 * caller for it and no construction of the service other than Spring's own injection — it was a
 * switch nobody in the monolith ever flipped. A mutable global that nothing sets is a control no
 * reader can trust, so it is not carried. {@link #freeze} has no {@code if (!enabled) return;}
 * because there is no {@code enabled}.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li><b>{@code MATERIALS}, {@code getMaterial()} and {@code getData()}.</b> The monolith
 *       implemented {@code BlockStateData} so that freezing a flower replaced the block
 *       <em>underneath</em> it with {@code ICE}, {@code PACKED_ICE} or {@code DMaterial.BLUE_ICE} by
 *       level, and {@code removeState} put the previous block back. {@link FlowerBlock} writes no
 *       blocks at all on this platform — its own javadoc gives the reason, that the torchflower
 *       ({@code 3154}) has no {@code org.bukkit.Material} — so there is nothing for the material to
 *       change. The visual layer owns it. Same answer as {@link
 *       dev.matswuuu.simulator.beeswarm.field.FlowerWaterStateData} and {@link
 *       dev.matswuuu.simulator.beeswarm.item.special.BssGooService}.</li>
 *   <li><b>{@code removeState}.</b> Nothing sweeps an expired state on this platform, so the same
 *       {@code removeTime} is unread here as it is for WET and GOO. {@link FlowerStateData}'s own
 *       javadoc says why {@code isExpired()} was left off the base.</li>
 * </ul>
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>It writes {@link FlowerBlock}'s state map, which {@link
 * dev.matswuuu.simulator.beeswarm.user.PollenManager} and {@link
 * dev.matswuuu.simulator.beeswarm.field.FieldService#regrow(long)} read. The only caller is the
 * walking sweep, which is a Bukkit repeating task.
 */
public final class FrostWalkFreezer {

    /**
     * How long a frost-walk freeze lasts, the monolith's {@code PlayerMoveFrostWalkEventListener}
     * literal {@code iceStateService.freeze(block, 1_500)} — verbatim, and a literal at the call site
     * rather than a config value, so it is a constant here for the same reason
     * {@link dev.matswuuu.simulator.beeswarm.item.special.BssGooService#GOO_DURATION_MILLIS} is.
     *
     * <p><b>Unread today</b>, like every other state's deadline: nothing sweeps an expired
     * {@link FlowerStateData}. A frozen flower therefore stays frozen until the block unloads. That
     * is the same live defect {@link FlowerBlock#getNextIncrease()} documents for WET, not something
     * this class introduces.
     */
    public static final long FROST_DURATION_MILLIS = 1_500L;

    /**
     * The monolith's {@code IceStateData.INCREASE_DEBOOST}: {@code {0: 1_000, 1: 3_000, 2:
     * FlowerBlock.INCREASE_PERIOD}}, verbatim in both numbers and order.
     *
     * <p>The third entry is commented {@code No increase} in the monolith, and it does not do that:
     * {@code getNextIncrease()} <em>adds</em> it, so level 2 would give a period of
     * {@code 10_000 + 10_000} and the {@code -1} sentinel would still be out of reach. The comment
     * is wrong about its own number and the number is kept; see the class comment.
     *
     * <p>An immutable {@link List} rather than the monolith's {@code Map<Integer, Long>}: the keys
     * were an identity {@code level}, which is a list index here, and an immutable collection cannot
     * be mutated by a caller through a {@code public static final} field.
     */
    public static final List<Long> INCREASE_DEBOOST = List.of(
            1_000L, 3_000L, FlowerBlock.INCREASE_PERIOD);

    /**
     * The monolith's {@code IceStateData.MAX_LEVEL}, which was {@code INCREASE_DEBOOST.size() - 1} —
     * so 2, and the last index into {@link #INCREASE_DEBOOST}.
     *
     * <p><b>It is the ceiling the state can hold and not the ceiling it reaches.</b> The monolith's
     * ramp guard is {@code nextLevel < MAX_LEVEL}, so 1 is the highest level {@link #freeze} writes;
     * see the class comment.
     */
    public static final int MAX_LEVEL = INCREASE_DEBOOST.size() - 1;

    private FrostWalkFreezer() {
    }

    /**
     * Puts the ICE state on a flower, or deepens and extends the one already there. The monolith's
     * {@code FlowerIceStateService.freeze}, body for body.
     *
     * @return the state written, so a caller and a test can read the level without reaching back
     * into the block, or {@code null} when {@code flower} is null
     */
    public static IceState freeze(FlowerBlock flower, long millis) {
        if (flower == null) {
            return null;
        }
        long removeTime = System.currentTimeMillis() + millis;
        IceState state = flower.getState(FlowerStateKey.ICE);
        if (state == null) {
            state = new IceState(removeTime);
        } else {
            state.setRemoveTime(removeTime);
            int nextLevel = state.getLevel() + 1;
            if (nextLevel < MAX_LEVEL) {
                state.setLevel(nextLevel);
            }
        }
        flower.setState(state);
        return state;
    }

    /**
     * The milliseconds this flower's freeze adds to {@link FlowerBlock#INCREASE_PERIOD}, and
     * <b>zero for a flower that carries no ICE</b> — the shape the monolith's
     * {@code getNextIncrease()} wants, where the ICE term is inside an
     * {@code if (iceState != null)}.
     *
     * <p>The clamped index is the load-bearing half. A level above {@link #MAX_LEVEL} cannot be
     * written by {@link #freeze}, but {@link IceState#setLevel(int)} is a public setter inherited
     * from Lombok's {@code @Setter} and a state restored by Jackson could in principle carry one;
     * without the clamp that would throw {@link IndexOutOfBoundsException} out of a sweep.
     *
     * <p><b>Nothing calls this yet, and the one line that should is in the frozen {@code field/}
     * package.</b> {@link FlowerBlock#getNextIncrease()} subtracts
     * {@link dev.matswuuu.simulator.beeswarm.field.FlowerWaterStateData#INCREASE_BOOST} for WET and
     * has no ICE term at all, so a frozen flower regrows exactly as an unfrozen one does. The
     * missing term is the monolith's
     * {@code if (iceState != null) period += iceState.getIncreaseDeboost();} — three lines in one
     * method, and a decision about the {@code field/} freeze that this slice is not making.
     */
    public static long increaseDeboost(FlowerBlock flower) {
        IceState state = flower == null ? null : flower.getState(FlowerStateKey.ICE);
        return state == null ? 0L : state.getIncreaseDeboost();
    }

    /**
     * The monolith's {@code IceStateData}: {@link FlowerStateKey#ICE}, a level, and the deadline
     * every {@link FlowerStateData} carries.
     *
     * <p>A nested static class rather than a top-level one, for {@link
     * dev.matswuuu.simulator.beeswarm.item.special.BssGooService.BssGooState}'s reason: the
     * constructor is private so the only way to make one is {@link #freeze}, which is what
     * guarantees every state in the tree carries {@link #FROST_DURATION_MILLIS}'s worth of deadline
     * arithmetic rather than a hand-written expiry.
     */
    @Getter
    @Setter
    public static final class IceState extends FlowerStateData {

        /** How many times this flower has been frozen, capped at {@link #MAX_LEVEL} - 1. */
        private int level;

        private IceState(long removeTime) {
            super(removeTime);
        }

        @Override
        public FlowerStateKey getStateKey() {
            return FlowerStateKey.ICE;
        }

        /**
         * This flower's deboost, clamped into the table's range — see
         * {@link #increaseDeboost(FlowerBlock)} for why the clamp is not decoration.
         *
         * <p>Written {@code max}/{@code min} rather than {@link Math#clamp} because
         * {@link FlowerBlock#setValue(double)} writes the same two operations the same way and says
         * why: matching the surrounding code is worth more here than the shorter form.
         */
        public long getIncreaseDeboost() {
            return INCREASE_DEBOOST.get(Math.max(0, Math.min(MAX_LEVEL, level)));
        }

    }

}