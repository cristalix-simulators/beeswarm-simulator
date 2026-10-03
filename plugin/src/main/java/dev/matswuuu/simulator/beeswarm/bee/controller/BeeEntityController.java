package dev.matswuuu.simulator.beeswarm.bee.controller;

import dev.matswuuu.simulator.beeswarm.util.TimeRandomUtils;
import dev.matswuuu.simulator.beeswarm.util.V3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * The bee AI: a priority-sorted chain of {@link BeeHandler}s, plus the movement that carries a bee
 * to whatever the chain decided. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.controller.bee.BeeEntityController}.
 *
 * <h2>Abstract because the world is not this class's business</h2>
 *
 * <p>Exactly two things come from outside: where a player is, and whether a block is a pollen
 * block. Everything else — the swarm formation, the step, the interpolation — is arithmetic and is
 * unit-tested without a server. That is deliberate, and it is the reason {@link #isPollen} is
 * boolean rather than a numeric block id (see {@link #POLLEN_ID}).
 *
 * <h2>Handlers register themselves</h2>
 *
 * <p>Nothing here constructs a handler, and nothing should. Each handler's constructor calls
 * {@link #registerHandler(BeeHandler)} on the controller it was handed, so wiring a new behaviour
 * in means writing one {@code new} line where the controller is built and touching no shared code.
 * Task 12's tick loop depends on this: the chain is populated as a side effect of construction, and
 * a handler that forgot to register would be silently absent rather than loudly missing.
 *
 * <h2>The chain is sorted ascending and Hive outranks Gather</h2>
 *
 * <p>See {@link BeeHandler}. Hive conversion is {@code Integer.MAX_VALUE - 2} and gathering is
 * {@code Integer.MAX_VALUE}, so the hive is evaluated first. Verbatim from the monolith; not a bug
 * to fix.
 */
public abstract class BeeEntityController {

    private static final double SPEED_MULTIPLIER = 0.5;

    /**
     * The two pollen blocks, as the numeric block ids this platform actually reports.
     *
     * <p>Both entries are live and neither is a lilac:
     * <ul>
     *   <li><b>38</b> is {@code Material.RED_ROSE}. Verified by running the resolved platform jars
     *       (JDK 25, {@code gg.cristalix:diamondpaper:1.4.16} +
     *       {@code ru.cristalix.core:bukkit-api:1.17.0}): {@code Material.RED_ROSE.getId() == 38}
     *       and {@code Material.getMaterial(38) == RED_ROSE}. {@code RED_ROSE} is the 1.12.2 name;
     *       1.13 renamed it to {@code POPPY}, which does <b>not</b> exist on this platform.</li>
     *   <li><b>3154</b> is <b>not</b> a lilac and has no {@code Material} at all. It is a Cristalix
     *       custom block: {@code javap -c} on {@code gg.cristalix.core.addon.DBlocks} gives
     *       {@code sipush 3154 / ldc "torchflower" / new PlantBlock} — a torchflower backported
     *       into the 3xxx custom-id range. {@code Material.getMaterial(3154) == null}, and
     *       {@code getMaterial("TORCHFLOWER") == null} too.</li>
     * </ul>
     *
     * @see #isPollenBlock(int) for why the id is the only identifier that covers both
     */
    public static final Collection<Integer> POLLEN_ID = List.of(38, 3154);

    /**
     * The swarm cells, in the order {@link #move} hands them out.
     *
     * <p>{@code (int) Math.sqrt(50 / 2D)} is exactly {@code 5}, and {@link #getArea(int)} then runs
     * {@code -5..4} on both axes, so this holds 100 cells, not 50.
     *
     * <p>{@code move} mutates a <em>copy</em> of the cell it picks. This list is built once per
     * controller and is never written to after the constructor.
     */
    protected final List<V3> positions;

    /**
     * Ascending by priority. {@code protected} so a subclass can inspect the chain; the only
     * supported way to add to it is {@link #registerHandler(BeeHandler)}, which also re-sorts.
     */
    protected final List<BeeHandler> handlers = new ArrayList<>();

    public BeeEntityController() {
        this.positions = getArea((int) Math.sqrt(50 / 2D));
    }

    /**
     * The {@code (2 * radius) * (2 * radius)} cells a bee orbits in — {@code -radius} to
     * {@code radius - 1} on each axis — as a fresh list of fresh vectors.
     *
     * <p><b>The sort is an explicit x-then-z, and that is a deliberate change from the monolith,
     * which sorted by {@code V3::hashCode}.</b> {@code V3} has no {@code equals}/{@code hashCode}
     * — see its class comment — so that comparator was an <em>identity</em> hash sort: scattered,
     * and different on every JVM run. {@code BeeEntityControllerAreaTest.areaIsDeterministicAcrossCalls}
     * fails on the monolith's comparator, which is the direct evidence for that claim. Nothing in
     * Wave 1 reads these cells on the client, so there is no longer anything to desynchronise, and
     * an order that at least reproduces beats one that does not. The same test pins the sequence.
     */
    public static List<V3> getArea(int radius) {
        List<V3> area = new ArrayList<>();
        for (int x = -radius; x < radius; x++) {
            for (int z = -radius; z < radius; z++) {
                area.add(new V3(x, 0, z));
            }
        }
        area.sort(Comparator.comparingDouble(V3::getX).thenComparingDouble(V3::getZ));
        return area;
    }

    /** Where a player is, in world coordinates. */
    public abstract V3 getPlayerPosition(UUID playerId);

    /**
     * Whether the block at these world coordinates is a pollen block. Replaces the monolith's
     * {@code int getBlockId}, and asks the world directly instead of routing through an id.
     *
     * <p>Implement it with {@link #isPollenBlock(int)} against
     * {@code block.getTypeId()}. <b>Not</b> {@code block.getType()} — see
     * {@link #isPollenBlock(int)}. The monolith's answer for an unloaded chunk was {@code -1},
     * which is not in {@link #POLLEN_ID} and so meant "not pollen"; returning {@code false} for
     * an unloaded chunk preserves that exactly.
     *
     * <h2>The trap: {@code getTypeId()} throws where the monolith got {@code -1}</h2>
     *
     * <p>Returning {@code false} for an unloaded chunk is a <em>requirement</em> here, and on this
     * platform it cannot be met by catching anything. {@code javap -c} on the resolved
     * {@code gg.cristalix:diamondpaper:1.4.16}
     * ({@code org.bukkit.craftbukkit.v1_12_R1.block.CraftBlock}) shows {@code getTypeId()} as
     * {@code getfield chunk} immediately followed by {@code CraftChunk.getHandle()} with no null
     * check between them, so a block whose chunk field is null throws {@code NullPointerException}
     * there. An implementation that reads the id first and guards afterwards has already crashed,
     * and one that wraps the read in a {@code catch} converts a per-block guard into a thrown
     * exception on a hot path the gather handler runs dozens of times a tick.
     *
     * <p>{@code Block.getChunk()} is the plain field read and answers {@code null} without
     * throwing, so <b>the chunk check has to come before the id read</b>, not merely be present.
     * {@link dev.matswuuu.simulator.beeswarm.field.PollenBlocks#isPollen(org.bukkit.block.Block)} is
     * the shipped implementation and the whole of the answer, and the two assertions in
     * {@code PollenBlocksTest} that pin it are {@code verify(block, never()).getTypeId()} rather
     * than an {@code assertFalse} — a {@code false} alone is also what a caught
     * {@code NullPointerException} would produce, so only the verification distinguishes the guard
     * from the crash it replaced.
     */
    public abstract boolean isPollen(UUID playerId, int x, int y, int z);

    /**
     * The overload {@link BeeGatherHandler} calls, since the cell it searches is a {@code V3} of
     * doubles. Narrows by {@code (int)} cast, truncating toward zero — the monolith's
     * {@code getBlockId(UUID, double, double, double)} did the same, and switching to
     * {@code Math.floor} would shift every target block on a negative axis by one.
     */
    public final boolean isPollen(UUID playerId, double x, double y, double z) {
        return isPollen(playerId, (int) x, (int) y, (int) z);
    }

    /**
     * Whether a numeric block id is one of the pollen blocks. The only identifier that works for
     * both of them.
     *
     * <p><b>Do not route this through {@code Material}.</b> On this platform
     * {@code CraftBlock.getType()} is {@code Material.getMaterial(getTypeId())}, and
     * {@code Material.getMaterial(3154)} is {@code null} — the torchflower is a custom block with
     * no {@code Material} constant. So {@code block.getType().name()} throws a
     * {@code NullPointerException} on half the flower set, and a material-name predicate can only
     * ever match {@code RED_ROSE}. {@code block.getTypeId()} goes straight to the NMS block id and
     * answers for both; it is an {@code org.bukkit.block.Block} method, so the caller needs no
     * NMS import.
     *
     * <p>Kept free of Bukkit types so it is unit-testable: {@code :plugin}'s test classpath must not
     * gain {@code ru.cristalix.core:bukkit-api}, which breaks the Jackson tests with a
     * {@code NoClassFieldError}.
     */
    public static boolean isPollenBlock(int blockTypeId) {
        return POLLEN_ID.contains(blockTypeId);
    }

    /** Adds a handler and re-sorts the chain. Called from each handler's constructor. */
    public void registerHandler(BeeHandler handler) {
        handlers.add(handler);
        handlers.sort(Comparator.comparingInt(BeeHandler::getPriority));
    }

    /**
     * The first registered handler assignable to {@code type}, or {@code null}.
     *
     * <p>"First" means highest priority, because the chain is sorted. Callers that dereference the
     * result must register the handler first — {@code HiveManager} calls
     * {@code getHandler(BeeHiveHandler.class)} and uses it immediately.
     */
    @SuppressWarnings("unchecked")
    public <T extends BeeHandler> T getHandler(Class<T> type) {
        for (BeeHandler handler : handlers) {
            if (type.isAssignableFrom(handler.getClass())) {
                return (T) handler;
            }
        }
        return null;
    }

    /**
     * Whether the bee has arrived, as a squared distance of at most 0.01 — that is, within 0.1
     * blocks. {@code false} when either side is unset, so a bee that has never been given a target
     * never "arrives" and no handler is gated shut by an unset state.
     */
    public boolean isTargetReached(EntityBee bee) {
        V3 position = bee.getPosition();
        V3 target = bee.getTarget();
        if (position == null || target == null) {
            return false;
        }
        return position.squaredDistance(target) <= 0.01;
    }

    private V3 interpolate(V3 current, V3 last, float partialTicks) {
        return current.copy().subtract(last).multiply(partialTicks).add(last);
    }

    /**
     * One movement step toward {@code target}: a normalised delta scaled by
     * {@code speed + 0.5}.
     *
     * <p>Because {@link V3#length()} returns {@code sqrt(...) + 1} rather than {@code sqrt(...)},
     * this always travels <em>less</em> than the remaining distance — a bee converges
     * asymptotically and can never overshoot its target. Do not "fix" that here; it is in the
     * frozen {@code V3} and the movement is calibrated against it.
     *
     * <p>Task 12 compensates for the tick rate change (40 Hz to 20 Hz) at the call site, by
     * passing a different {@code partialTicks}. Do not raise {@code SPEED_MULTIPLIER} to do it:
     * that constant is shared with the client, which runs the same chain to draw its cosmetic
     * bees.
     */
    public V3 getPosition(EntityBee bee, V3 target) {
        V3 currentPosition = bee.getPosition();
        double speed = bee.getSpeed() + SPEED_MULTIPLIER;
        V3 direction = target.copy()
                .subtract(currentPosition)
                .normalize()
                .multiply(speed);
        return currentPosition.copy().add(direction);
    }

    /**
     * One AI step for one bee: ask the chain, move toward whatever it decided, and fall back to the
     * swarm formation if nothing claimed the bee.
     *
     * <p>The first handler that returns a target wins and the rest are not consulted. If none does,
     * the bee takes its {@link #positions} cell, offset by the player, and levels its pitch back
     * to zero — the idle state after a lean.
     *
     * @param partialTicks how far between the previous and the new position to render, in
     *                     {@code [0, 1]}. The server passes a constant; the client passed a live
     *                     render sawtooth.
     */
    public void move(UUID playerId, int beeIndex, EntityBee bee, float partialTicks) {
        V3 target = null;
        for (BeeHandler handler : handlers) {
            target = handler.handle(playerId, beeIndex, bee);
            if (target != null) {
                bee.setTarget(target);
                break;
            }
        }

        if (target == null) {
            V3 beePosition = TimeRandomUtils.getElement(positions, beeIndex).copy();
            beePosition.add(getPlayerPosition(playerId));
            target = beePosition;
            bee.setPitch(0);
        }

        bee.setPrevPosition(bee.getPosition().copy());
        V3 stepped = getPosition(bee, target);
        bee.setPosition(interpolate(stepped, bee.getPrevPosition(), partialTicks));
    }

}
