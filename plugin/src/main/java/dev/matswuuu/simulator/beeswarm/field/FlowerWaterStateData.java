package dev.matswuuu.simulator.beeswarm.field;

/**
 * A flower that has just been watered: {@link FlowerStateKey#WET}, and the state whose only
 * effect is to shorten the wait until the next regrowth step. The monolith's
 * {@code dev.matswuuu.beeswarm.field.flower.data.WaterStateData}, and the first of the three
 * {@code FlowerStateData} subclasses this project has - {@link FlowerStateKey} carries all three
 * keys and this is the one whose producer arrived with the sprinkler.
 *
 * <h2>{@link #INCREASE_BOOST} is the whole of the behaviour, and it is read by
 * {@link FlowerBlock#getNextIncrease()}</h2>
 *
 * <p>The monolith's {@code getNextIncrease()} subtracted this constant from
 * {@code INCREASE_PERIOD} whenever the flower carried a WET state, and that subtraction is the
 * entire observable effect a sprinkler has on a flower beyond the {@code increase()} it also
 * calls. 10 000 ms becomes 7 000 ms, and a flower the sprinkler has visited regrows 43% sooner.
 *
 * <p><b>And then it stops.</b> The state carries a deadline, {@link FlowerStateData#isExpired(long)}
 * judges it, and {@link FieldService#removeExpiredStates(long)} acts on that — the monolith's
 * {@code FlowerStateUpdateScheduled}, which this port had been missing. Without it a flower that had
 * <em>ever</em> been watered kept the shorter period for the rest of its life, which made the boost
 * permanent rather than a two-second effect.
 *
 * <p><b>There was briefly a second producer, with a different deadline, and there is not one
 * now.</b> The rain phenomenon wrote this state on every flower for its whole declared duration
 * while it lasted, and the sweep read each state's own deadline rather than a shared one, so the two
 * could not shorten each other. The phenomenon system has since been removed outright, which leaves
 * {@link dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService} as the only writer — the
 * state this class's javadoc and {@link FlowerStateKey}'s have always described. The sweep's
 * judgement is unchanged by that and is still what makes the boost temporary.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li>{@code BlockStateData}, {@link #MATERIAL} ({@code Material.WOOL}) and {@link #DATA}
 *       ({@code 3}). The monolith implemented {@code BlockStateData} so that wetting a flower
 *       swapped the block <em>underneath</em> it for coloured wool, and {@code WaterStateData}
 *       carried a stack of those so a re-wet could restore the previous block. Nothing here
 *       writes to a block at all — see {@link FlowerBlock}'s "What is not here", which is the
 *       same answer for the flower itself, and which names the reason: the torchflower
 *       ({@code 3154}) has no {@code org.bukkit.Material} on this platform. The visual layer
 *       owns it.</li>
 *   <li>{@code isExpired()}. {@link FlowerStateData#getRemoveTime()} carries the deadline and
 *       {@link FlowerStateData#isExpired(long)} judges it — with the clock as a parameter, where the
 *       monolith read the wall clock — and
 *       {@link FieldService#removeExpiredStates(long)} is the sweep that acts on the answer, at the
 *       monolith's one-second period.</li>
 * </ul>
 *
 * @see FlowerStateKey#WET
 * @see FlowerBlock#getNextIncrease()
 */
public class FlowerWaterStateData extends FlowerStateData {

    /**
     * Milliseconds taken off {@link FlowerBlock#INCREASE_PERIOD} while a flower is wet, verbatim
     * from the monolith's {@code WaterStateData.INCREASE_BOOST}.
     *
     * <p>Not a tuning value to be raised: it is what makes a watered flower regrow faster, and the
     * sprinkler's whole value proposition is the sum of that and the extra {@code increase()} it
     * applies per tick.
     */
    public static final long INCREASE_BOOST = 3_000L;

    /**
     * @param removeTime a {@code TimeUtil.millis()}-style stamp, after which the state is spent.
     *                   The sprinkler passes {@code now + 2_000} — the monolith's
     *                   {@code waterStateService.water(flowerBlock, 2_000)} literal
     */
    public FlowerWaterStateData(long removeTime) {
        super(removeTime);
    }

    @Override
    public FlowerStateKey getStateKey() {
        return FlowerStateKey.WET;
    }

}