package dev.matswuuu.simulator.beeswarm.bee.controller;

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
     * the monolith's {@code BeeUtil.getSpeed}, which this port does not yet carry because
     * {@code BeeUtil} is a later-wave port.
     */
    float DEFAULT_SPEED = 0.04F;

    /** Experience towards the next level. Feeds the bond-to-level curve. */
    long getBond();

    boolean isGifted();

    /**
     * The monolith's {@code default} here delegated to {@code BeeUtil.getBeeLevel(getBond())}.
     * {@code BeeUtil} is not ported yet, so this is abstract: the level curve arrives with it, and
     * inventing a second, subtly different bond table in the interface would be worse than a gap
     * the compiler can see.
     */
    int getLevel();

    /**
     * Also a {@code default} in the monolith ({@code BeeUtil.getSpeed(this)}). Abstract here for
     * the same reason, and because the brief's interface list calls for it explicitly.
     */
    float getSpeed();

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
