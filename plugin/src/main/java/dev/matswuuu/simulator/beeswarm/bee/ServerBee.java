package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.bee.controller.EntityBee;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.V3;

import java.util.Objects;

/**
 * One bee, in flight. The runtime half of what the monolith kept in a single class: the persisted
 * {@link BeeSwarmPlayer.BeeEntry} is the bee's identity and its progress, and this holds the state
 * the AI mutates every tick.
 *
 * <h2>Why it exists at all</h2>
 *
 * <p>The monolith's {@code Bee} was one {@code @Document} holding both, so a bee's position was
 * written to Mongo and restored on the next login. {@link BeeSwarmPlayer.BeeEntry} here is frozen at
 * three fields ({@code type}, {@code level}, {@code bond}) and is a Jackson document element, so
 * there is nowhere to put a {@link V3} and nothing to gain by putting one: a bee is somewhere else
 * on every reload, and the tick loop already handles that by seeding a fresh position from the
 * player. Splitting them also means the AI's per-tick state cannot reach persistence by accident,
 * which is a class of bug the monolith's shape made possible and this one does not.
 *
 * <h2>{@link EntityBee#getLevel()} reads bond and ignores the stored level</h2>
 *
 * <p>{@code BeeEntry} persists both a {@code level} and a {@code bond}, and the level is
 * <em>derived</em> from the bond by the curve. The monolith's {@code Bee.getLevel()} was
 * {@code BeeUtil.getBeeLevel(bond)} — it never read its own stored {@code level} field either. So
 * this does the same, and for the same reason: the stored level is a snapshot for the player's
 * benefit, and the authoritative value is the one the curve computes. A wave that changes the curve
 * therefore re-levels existing bees on the next tick, which is the same behaviour the monolith had.
 *
 * <p>It is inherited rather than declared, and the only thing this class contributes is
 * {@link #getBond()} — the clamping read below. {@link EntityBee}'s {@code default} asks for
 * {@code getBond()}, so the clamp reaches the curve and nothing else has to know about it.
 *
 * <h2>{@link #isGifted()} is a constant, and that is a gap rather than a decision</h2>
 *
 * <p>The monolith's {@code Bee} had a {@code boolean gifted}, and gifting is worth a faster bee
 * ({@code level / 700} instead of {@code level / 900}, about 2.5% of step) and a set of larger
 * {@code getAmount} multipliers. {@code BeeEntry} has no such field and is frozen, so this reports
 * {@code false} and every bee flies at the non-gifted speed.
 *
 * <p><b>No income is being lost to this today</b>, which is why it is a constant here rather than
 * a seam: gifting is granted by the {@code inspire} ability and by the bee-type config, and
 * neither is ported, so no bee can be gifted and there is nothing to be faster. Unlike
 * {@link dev.matswuuu.simulator.beeswarm.util.BeeUtil} — which was absent for long enough to cost
 * every bee 8-11% of its step and is now ported and live — this costs nothing until the feature
 * that sets the flag exists. The wave that ports gifting adds the field to the document and reads
 * it here.
 *
 * <h2>{@link #getBond()} clamps without mutating</h2>
 *
 * <p>The monolith's {@code Bee.getBond()} wrote the clamp back into the field. {@code BeeEntry} is
 * frozen and is shared with the persistence layer, so this clamps on read instead: the value the
 * player sees is unchanged, and a negative bond is not laundered into a permanent
 * {@link Long#MAX_VALUE} on the way to the database.
 *
 * <h2>The accessors hand back the live {@link V3}</h2>
 *
 * <p>No defensive copies, per {@link EntityBee}'s contract. The chain copies before mutating.
 */
public class ServerBee implements EntityBee {

    private final BeeSwarmPlayer.BeeEntry entry;

    private V3 prevPosition;
    private V3 position;
    private V3 target;
    private float yaw;
    private float pitch;

    public ServerBee(BeeSwarmPlayer.BeeEntry entry) {
        this.entry = Objects.requireNonNull(entry, "entry");
    }

    /** The persisted identity and progress this bee's flight belongs to. */
    public BeeSwarmPlayer.BeeEntry getEntry() {
        return entry;
    }

    /**
     * Whether this bee is still the one behind {@code other}.
     *
     * <p><b>Identity, not {@code equals}.</b> {@code BeeEntry} is a Lombok {@code @Data}, so two
     * bees of the same type, level and bond are {@code equal} — and they are two different bees
     * that must not share a position. The tick loop uses this to keep a surviving bee's flight
     * across a roster change and to start a replaced one from scratch.
     */
    public boolean isBoundTo(BeeSwarmPlayer.BeeEntry other) {
        return this.entry == other;
    }

    @Override
    public long getBond() {
        long bond = entry.getBond();
        return bond < 0 ? Long.MAX_VALUE : bond;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Always {@code false}: see the class comment. No bee can be gifted until the config and the
     * ability that grant it are ported, so there is no value to lose by saying so.
     */
    @Override
    public boolean isGifted() {
        return false;
    }

    @Override
    public V3 getTarget() {
        return target;
    }

    @Override
    public void setTarget(V3 target) {
        this.target = target;
    }

    @Override
    public V3 getPosition() {
        return position;
    }

    @Override
    public void setPosition(V3 position) {
        this.position = position;
    }

    @Override
    public V3 getPrevPosition() {
        return prevPosition;
    }

    @Override
    public void setPrevPosition(V3 prevPosition) {
        this.prevPosition = prevPosition;
    }

    @Override
    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    @Override
    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    /** The spin angle, written by {@code BeeHiveHandler} and read by nothing in Wave 1. */
    public float getYaw() {
        return yaw;
    }

    /** The bob angle, written by {@code BeeGatherHandler} and read by nothing in Wave 1. */
    public float getPitch() {
        return pitch;
    }

}
