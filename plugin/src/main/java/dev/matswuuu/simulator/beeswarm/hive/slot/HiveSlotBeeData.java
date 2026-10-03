package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.simulator.beeswarm.bee.ServerBee;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * The bee half of a hive slot's view: what one slot holds. The monolith's
 * {@code dev.matswuuu.beeswarm.data.entity.bee.BeeData}, which was a Lombok {@code @Value} built
 * through a builder by {@code HiveSlotMenu.open} and by {@code BeeFeedRequestLoadPayloadListener}.
 *
 * <p>Ported as a record because that is what a Jackson payload component is on this platform — see
 * {@link TokensRemovePayload} for the same argument — and because the two call sites build it
 * identically, so the builder was a second way to say the same thing.
 *
 * <h2>{@code level} and {@code bond} are both read through {@link ServerBee}, and that is the point</h2>
 *
 * <p>The monolith read {@code bee.getLevel()} and {@code bee.getBond()} off its own {@code Bee}. Here
 * {@link BeeSwarmPlayer.BeeEntry} is a document element holding a stored {@code level} and a stored
 * {@code bond}, and the derived read lives on {@link ServerBee}: {@code getLevel()} is
 * {@code BeeUtil.getBeeLevel(getBond())} and {@code getBond()} clamps a negative field to
 * {@link Long#MAX_VALUE}. <b>Reading {@code entry.getLevel()} directly would answer the snapshot
 * rather than the truth</b>, and the monolith answered the truth because its {@code Bee} had only a
 * bond to derive from. Every field here goes through the adapter for that reason.
 *
 * <h2>{@code gifted} is a constant {@code false}, and that is {@link ServerBee}'s gap</h2>
 *
 * <p>{@link BeeSwarmPlayer.BeeEntry} is a frozen document element with no {@code gifted} field, so
 * {@link ServerBee#isGifted()} answers {@code false} for every bee on this platform. The field is
 * carried rather than dropped because the wire shape is frozen and a client will read it; the value
 * is a real read of a real method, and the method's own javadoc says why it is constant. The wave
 * that adds the flag changes nothing here.
 */
public record HiveSlotBeeData(String name, int level, long bond, boolean gifted) {

    /**
     * The view of {@code entry}, or empty for a slot nothing occupies.
     *
     * @param entry the roster entry, which is {@code null} for an empty slot — see
     *              {@link dev.matswuuu.simulator.beeswarm.bee.ServerBeeEntityController}, which
     *              keeps a null roster entry as a null element rather than dropping it so that every
     *              later bee's slot index survives
     */
    public static HiveSlotBeeData of(BeeSwarmPlayer.BeeEntry entry) {
        if (entry == null) {
            return null;
        }
        ServerBee bee = new ServerBee(entry);
        return new HiveSlotBeeData(entry.getType(), bee.getLevel(), bee.getBond(), bee.isGifted());
    }

}
