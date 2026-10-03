package dev.matswuuu.simulator.beeswarm.bee.controller;

import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import dev.matswuuu.simulator.beeswarm.util.V3;

/**
 * The one thing the bee AI is allowed to know about a bee. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.data.entity.bee.EntityBee}.
 *
 * <p><b>Lives in {@code :plugin}, not {@code :commons}.</b> In the monolith this interface sat in
 * {@code beeswarm-constants}, which both the plugin and the mod depended on. Here
 * {@code :commons} is that module, but the client half of the chain is not being ported in Wave 1
 * — the {@code mod} module has no bee code at all — and {@code commons} is deliberately narrow:
 * {@code BssChannel} plus the shared math/time types. Adding a bee domain interface there would
 * widen the module that every client bundles, for no consumer. If the client chain is ever revived
 * (it is a recorded Wave 4 candidate), these classes move to {@code :commons} in one move.
 *
 * <h2>The accessors hand back the live {@link V3}</h2>
 *
 * <p>There are no defensive copies, exactly as in the monolith. {@code V3} is mutable, so a caller
 * that mutates what it reads corrupts the bee. The chain already does the right thing — see
 * {@code BeeEntityController.move} and {@code BeeGatherHandler}, both of which {@code copy()}
 * before mutating — and adding copies here would allocate per tick per bee for nothing.
 *
 * @see BeeEntityController
 */
public interface EntityBee {

    /**
     * The base movement speed, in blocks per step. Every bee starts here and grows from it; see
     * {@link dev.matswuuu.simulator.beeswarm.util.BeeUtil#getSpeed(int, boolean)}, which is the
     * monolith's formula and is what {@link #getSpeed()} reads.
     */
    float DEFAULT_SPEED = 0.04F;

    /** Experience towards the next level. Feeds the bond-to-level curve. */
    long getBond();

    boolean isGifted();

    /**
     * The bond-to-level curve, as the monolith had it: a {@code default} over
     * {@link dev.matswuuu.simulator.beeswarm.util.BeeUtil#getBeeLevel(long)} and {@link #getBond()}.
     *
     * <p><b>This was abstract while {@code BeeUtil} was unported, and is not any more.</b>
     * {@code BeeUtil} is ported, in {@code :plugin} beside this interface — it cannot go in
     * {@code :commons}, which compiles at Java 8 and has no bee domain to name — so the delegation
     * the monolith put here is available here, and the reason for the gap ("the level curve arrives
     * with it, and inventing a second bond table would be worse than a gap the compiler can see")
     * has expired. {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee} therefore no longer
     * re-declares it; a client-side bee gets it for free, which is the case it was abstracted for.
     */
    default int getLevel() {
        return BeeUtil.getBeeLevel(getBond());
    }

    /**
     * {@code DEFAULT_SPEED + level / (gifted ? 700 : 900)}, verbatim — see
     * {@link dev.matswuuu.simulator.beeswarm.util.BeeUtil#getSpeed(int, boolean)}. Also a
     * {@code default} in the monolith, for the same reason {@link #getLevel()} is.
     */
    default float getSpeed() {
        return BeeUtil.getSpeed(getLevel(), isGifted());
    }

    /** Where a handler wants this bee to go, or {@code null} if nothing has claimed it. */
    V3 getTarget();

    void setTarget(V3 target);

    V3 getPosition();

    void setPosition(V3 position);

    V3 getPrevPosition();

    void setPrevPosition(V3 prevPosition);

    void setYaw(float yaw);

    void setPitch(float pitch);

}
