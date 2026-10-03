package dev.matswuuu.simulator.beeswarm.field.sprinkler;

import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.FlowerWaterStateData;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.BssSprinkler;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Placing a sprinkler, and the sweep that waters with the ones already placed. The monolith's
 * {@code dev.matswuuu.beeswarm.item.sprinkler.SprinklerService} plus
 * {@code SprinklerScheduled}, merged, and the place {@code GamePlayerPlaceSprinklerEvent} plus its
 * three listeners flattened into {@link #place}.
 *
 * <h2>Why the event is gone</h2>
 *
 * <p>The monolith published {@code GamePlayerPlaceSprinklerEvent} and let three Spring listeners
 * decide whether to cancel it: one at {@code LOWEST} for "no sprinkler equipped", one for "no field
 * / no flower / an infinitive field", and one for "too close to an existing placement". This
 * platform has no application event bus — the platform's {@code EventService} is a registry of
 * timed <em>world</em> events, not a publish/subscribe mechanism — so there is nothing to publish to
 * and adding one would be a container, which {@code AGENTS.md} forbids.
 *
 * <p>So the three refusals are <b>named values</b> rather than listener order. {@link Outcome}
 * says which rule fired, a caller can render it, and a test can assert it. That is strictly more
 * observable than the monolith, where a listener that threw mid-dispatch left the event's
 * {@code field}/{@code flowerBlock} null and the next statement dereferenced it.
 *
 * <h2>The four refusals, in the order they are checked, and why that order</h2>
 *
 * <ol>
 *   <li>{@link Outcome#NO_SPRINKLER} — the monolith's {@code LOWEST}-priority listener, so this was
 *       genuinely first.</li>
 *   <li>{@link Outcome#NO_FIELD} then {@link Outcome#NO_FLOWER} — one listener and <b>one</b> i18n
 *       key, {@code "beeswarm.field.notification"}, for both: the monolith's test was
 *       {@code if (field == null || flowerBlock == null)} and it sent the same message either way.
 *       They are two constants here because they are two <em>lookups at two different positions</em>
 *       (see {@link #place}), and a caller that renders a message — or a test that asserts a rule —
 *       wants to know which one refused. No behaviour changed; the split is in the reporting.</li>
 *   <li>{@link Outcome#INFINITIVE_FIELD} — the same listener's {@code else if}.</li>
 *   <li>{@link Outcome#TOO_CLOSE} — the distance listener, which was at default priority, so its
 *       order relative to the field listener was registration order and therefore unspecified.
 *       Putting it last is the reading that matches both orderings.</li>
 * </ol>
 *
 * <h2>The distance check measures from the <em>player</em>, and that is the monolith's bug, ported
 * unchanged</h2>
 *
 * <p>{@code GamePlayerPlaceSprinklerConstructionDistanceEventListener} computed
 * {@code isTooClose(sprinkler, playerLocation)} and then compared each existing construction against
 * that <em>player</em> location — never against the flower the new sprinkler was going onto. The new
 * sprinkler is placed on the flower at {@code playerLocation + (1, 0, 1)}, so the point being measured
 * is wrong by about {@code √2} blocks. A player standing just inside the seven-block boundary of
 * their own oldest sprinkler could therefore place one the rule should have refused.
 *
 * <p><b>It is ported as-is</b>, because a faithful-looking port that quietly changes a placement
 * rule is a balance change nobody reviewed, and the divergence is sub-block at a boundary rather
 * than a behaviour the game depends on. {@link SprinklerServiceTest} pins the expression so the
 * next reader sees it is deliberate. Fixing it is a one-line change and a deliberate decision, not a
 * cleanup.
 *
 * <h2>The rate gate is {@code tick % rate}, and a rate of zero disables the sprinkler</h2>
 *
 * <p>The monolith's sweep kept one counter for the whole server and skipped a player unless
 * {@code tick % SPRINKLER_RATE == 0}. {@code SPRINKLER_RATE}'s {@code defaultValue} is {@code 0.0}
 * and it is only non-zero while a sprinkler is equipped — so a player with a sprinkler whose rate
 * buff has not applied gets {@code tick % 0.0}, which is {@code NaN} in IEEE arithmetic (the {@code
 * long} is promoted to {@code double}), and {@code NaN != 0} is true, and the sprinkler therefore
 * <b>never fires</b> rather than throwing {@code ArithmeticException: / by zero}.
 *
 * <p>That is the monolith's behaviour and it is a good one, so it is preserved exactly: the
 * comparison is written as {@code tick % rate != 0} on doubles and
 * {@link SprinklerServiceTest#aSprinklerWithNoRateNeverFiresAndDoesNotDivideByZero()} holds it down.
 * Do not "fix" this to an integer modulus — that turns a silent no-op into a task-killing exception
 * inside {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler}, which is exactly the failure
 * {@code SafeScheduler} exists to prevent and which cannot be prevented, only survived.
 *
 * <h2>Main thread only</h2>
 *
 * <p>{@link #place} takes a Bukkit {@code Location} and {@link #tick()} is scheduled as a Bukkit
 * repeating task, so both run on the main thread — and must be. Nothing here calls the Bukkit API
 * beyond reading what the caller hands it and
 * {@link dev.matswuuu.simulator.beeswarm.field.FlowerBlock#increase(double)}, which touches no server
 * type. The {@code executor} is for I/O and database writes and neither method may be moved onto it.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li><b>{@code BssChannel.PLACE_SPRINKLER} and {@code DESTROY_SPRINKLER}.</b> Both constants
 *       already exist and neither is sent, because their only receivers are
 *       {@code beeswarm-mod-mob}'s {@code SprinklerPlaceMessageListener} and
 *       {@code SprinklerDestroyMessageListener} — client particle code, and this project's
 *       {@code mod} is a twelve-line entrypoint that builds no UI. The two sends are four lines
 *       each and this class is where they go.</li>
 *   <li><b>{@code ConstructionCreatedEvent} / {@code ConstructionRemovedEvent}.</b> Both existed to
 *       drive that client payload and {@code ConstructionRemovedSprinklerListener}, which existed
 *       to drop the construction from whichever of the owner's items held it. Neither has a second
 *       reader here, and {@link SprinklerConstruction}'s javadoc says why the owner is not needed.</li>
 *   <li><b>The equip-swap rule.</b> {@code GamePlayerEquipShopItemSprinklerListener} removed the
 *       previous equipped sprinkler's constructions when a new sprinkler was equipped. On this
 *       platform {@code BssEquipment.equip} has no production caller at all — its one monolith
 *       caller was {@code ChangeEquipmentPayloadListener} on {@code bss:change-equipment}, a client
 *       payload — so there is nothing to attach the rule to, and
 *       {@link #removeAll(BssSprinkler)} is the operation it would call. The state cannot leak in
 *       the meantime: the sweep reads the <em>equipped</em> sprinkler, so an unequipped one's
 *       constructions are inert however many they are.</li>
 * </ul>
 */
@Slf4j
public class SprinklerService {

    /** {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler}'s task name. */
    public static final String TASK_NAME = "sprinkler-sweep";

    /**
     * Twenty ticks — one second, and the monolith's
     * {@code @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)} verbatim. See
     * {@link #tick()} for why a rate of {@code 5} therefore means "every five seconds" and not
     * "every second".
     */
    public static final long PERIOD_TICKS = 20L;

    /**
     * How long a flower stays wet, verbatim from the monolith's
     * {@code waterStateService.water(flowerBlock, 2_000)}. It is written into the state's deadline,
     * and {@link dev.matswuuu.simulator.beeswarm.field.FieldService#removeExpiredStates(long)} is
     * what reads it — so a watered flower is wet for two seconds and then is not. That sweep judges
     * every state on its own deadline rather than on a per-key duration, which is why these two
     * thousand and {@link dev.matswuuu.simulator.beeswarm.item.special.BssGooService}'s four
     * thousand cannot be confused for one another.
     */
    public static final long WATER_DURATION_MILLIS = 2_000L;

    /**
     * The offset the monolith's flower lookup added to the player's location before asking for the
     * flower a sprinkler would stand on: {@code user.getPlayer().getLocation().clone().add(1, 0, 1)}.
     *
     * <p>Not a tuning value — it is the only reason a sprinkler is ever placeable, since it is what
     * moves the lookup off the block the player is standing <em>on</em> and onto a neighbouring
     * flower. Kept as a constant so the test that pins the placement rule can name it.
     */
    public static final double FLOWER_OFFSET_X = 1.0;
    public static final double FLOWER_OFFSET_Z = 1.0;

    private final FieldService fieldService;
    private final Supplier<Collection<BeeSwarmPlayer>> onlinePlayers;
    private final LongSupplier clock;

    /**
     * The monolith's counter, starting at {@code 1} and incremented at the <em>end</em> of every
     * sweep. So a {@code SPRINKLER_RATE} of {@code 5} fires on the fifth sweep and then every fifth
     * one after it, and the very first sweep is skipped by everyone. That off-by-one is the
     * monolith's and it is not corrected here; see {@link #tick()}.
     */
    private long tick = 1L;

    public SprinklerService(FieldService fieldService,
                            Supplier<Collection<BeeSwarmPlayer>> onlinePlayers,
                            LongSupplier clock) {
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        this.onlinePlayers = Objects.requireNonNull(onlinePlayers, "onlinePlayers");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * What {@link #place} refused, or did not.
     *
     * <p>The monolith expressed all four as {@code event.setCancelled(true)} plus a different
     * message and sound from a different listener, so which rule fired was visible only through
     * what the player was told. Naming them is the change.
     */
    public enum Outcome {

        /** A sprinkler was added. */
        PLACED,

        /** No sprinkler is equipped — the monolith's {@code LOWEST}-priority listener. */
        NO_SPRINKLER,

        /** The player is not standing in a field — {@code "beeswarm.field.notification"}. */
        NO_FIELD,

        /** There is no flower at the offset position — {@code "beeswarm.field.notification"}. */
        NO_FLOWER,

        /** The field is {@link FieldColor#INFINITIVE} — {@code "beeswarm.field.notification1"}. */
        INFINITIVE_FIELD,

        /** Within seven blocks of one of this sprinkler's other placements. */
        TOO_CLOSE,

        /**
         * The placement succeeded but the count cap was already met, so the oldest one was evicted.
         *
         * <p>Separate from {@link #PLACED} because it is a different outcome to report and a
         * different thing to test: the monolith fired {@code ConstructionRemovedEvent} on exactly
         * this path and on no other.
         */
        PLACED_AND_EVICTED_OLDEST
    }

    /**
     * The equipped sprinkler, or empty.
     *
     * <p>{@link BeeSwarmPlayer#getInventory()} resolves the name in the equipment map through the
     * live inventory, so this returns the very object the sweep mutates. It reaches no Bukkit type,
     * which is why it is here and not in the caller.
     */
    public Optional<BssSprinkler> equipped(BeeSwarmPlayer player) {
        return player.getInventory().getEquipped(EquipmentSlot.SPRINKLER).map(BssSprinkler.class::cast);
    }

    /**
     * Places a sprinkler on the flower beside the player, subject to the monolith's four refusals
     * and the {@code SPRINKLER_COUNT} cap.
     *
     * <p>The {@code Location} is a parameter rather than something read from the player because
     * {@code SimulatorPlayer.getPlayer()} goes through {@code Bukkit}, which a test cannot call;
     * this way the whole rule is unit-testable and the Bukkit read stays with the caller that has
     * to make it anyway.
     *
     * @return what happened, never {@code null}; see {@link Outcome}
     */
    public Outcome place(BeeSwarmPlayer player, Location playerLocation) {
        Optional<BssSprinkler> equipped = equipped(player);
        if (equipped.isEmpty()) {
            return Outcome.NO_SPRINKLER;
        }
        BssSprinkler sprinkler = equipped.get();

        // The monolith's two lookups, at two DIFFERENT positions, and the second one is easy to
        // get wrong by accident:
        //
        //     var playerLocation = user.getPlayer().getLocation().clone().add(1, 0, 1);
        //     var field = fieldService.getField(user);                        // the PLAYER
        //     var flowerBlock = fieldService.getFlowerBlock(playerLocation);   // the OFFSET
        //
        // so the field is the one the player is standing IN and the flower is the one one step
        // diagonally away. Asking for the field at the offset instead would be a quieter rule - it
        // would refuse a placement standing exactly on a field's outer ring even though a flower is
        // within reach - and it would make NO_FIELD and NO_FLOWER the same check, which they are
        // not: the monolith sent two different messages for one boolean.
        Location flowerAt = playerLocation.clone().add(FLOWER_OFFSET_X, 0, FLOWER_OFFSET_Z);
        Field field = fieldService.getField(playerLocation);
        if (field == null) {
            return Outcome.NO_FIELD;
        }
        FlowerBlock flower = fieldService.getFlowerBlock(flowerAt);
        if (flower == null) {
            return Outcome.NO_FLOWER;
        }
        if (field.getFieldColor() == FieldColor.INFINITIVE) {
            return Outcome.INFINITIVE_FIELD;
        }
        // The monolith's own expression, measuring from the PLAYER rather than from the flower the
        // sprinkler would stand on. See the class javadoc; this is deliberate and it is wrong.
        //
        // The world asked about is `flower.getWorld()` — a `SimulatorWorld` id, the identity a
        // FieldPosition carries — and NOT `flowerAt.getWorld().getName()`, which is what this read
        // and which asked the Bukkit side for a name to compare against an id. It is the same value
        // either way, provably: the flower was found by looking up the very position this line's
        // world names, so the key it came from carries that world. Asking the flower instead of the
        // location also drops a Bukkit read from the placement path and removes the null case —
        // a `flowerAt` with no world cannot have produced a flower, so NO_FLOWER returned above.
        String world = flower.getWorld();
        for (SprinklerConstruction existing : sprinkler.getConstructions()) {
            if (existing.isTooCloseTo(world, playerLocation.getX(), playerLocation.getY(),
                    playerLocation.getZ())) {
                return Outcome.TOO_CLOSE;
            }
        }

        sprinkler.getConstructions().add(new SprinklerConstruction(flower.getPosition()));

        int allowed = (int) player.getStatValue(BeeStatNames.SPRINKLER_COUNT).toDouble();
        if (sprinkler.getConstructions().size() > allowed) {
            // removeFirst, so the OLDEST placement is the one that goes - the monolith's
            // constructions.removeFirst(), and the reason the list's order is load-bearing.
            sprinkler.getConstructions().removeFirst();
            return Outcome.PLACED_AND_EVICTED_OLDEST;
        }
        return Outcome.PLACED;
    }

    /**
     * Removes every placement from {@code sprinkler}, the monolith's
     * {@code SprinklerService.removeAll}.
     *
     * <p>Iterates a copy because the monolith did
     * ({@code List.copyOf(sprinkler.getConstructions())}) and the list is live — removing from it
     * while iterating it would be a {@code ConcurrentModificationException} on the second removal.
     *
     * @return how many were removed, so a caller can tell an empty sprinkler from a full one
     */
    public int removeAll(BssSprinkler sprinkler) {
        List<SprinklerConstruction> placed = List.copyOf(sprinkler.getConstructions());
        sprinkler.getConstructions().clear();
        return placed.size();
    }

    /**
     * One watering sweep, and the body of the monolith's {@code SprinklerScheduled.tick()}.
     *
     * <p>For every online player wearing a sprinkler whose {@code SPRINKLER_RATE} divides the
     * global counter, every flower within {@code SPRINKLER_RADIUS} blocks of each of its placements
     * grows one step and is marked wet.
     *
     * <p><b>The counter is global and the modulus is a {@code double},</b> which is the monolith's
     * design and the reason {@link #tick} starts at 1 and is bumped here. Both are load-bearing and
     * neither is cosmetic:
     *
     * <ul>
     *   <li>a player's rate of {@code 5} fires on every fifth <em>sweep</em> of every player, not on
     *       their own fifth second;</li>
     *   <li>a rate of {@code 0} — which is {@code SPRINKLER_RATE}'s {@code defaultValue} — makes
     *       {@code tick % 0.0} {@code NaN}, and {@code NaN != 0} is true, so the sprinkler silently
     *       never fires instead of dividing by zero.</li>
     * </ul>
     *
     * @return how many flowers were watered, which is what {@code SprinklerServiceTest} asserts and
     *         what makes the mutation guards non-vacuous
     */
    public int tick() {
        int watered = 0;
        for (BeeSwarmPlayer player : onlinePlayers.get()) {
            Optional<BssSprinkler> equipped = equipped(player);
            if (equipped.isEmpty()) {
                continue;
            }
            BssSprinkler sprinkler = equipped.get();
            double rate = player.getStatValue(BeeStatNames.SPRINKLER_RATE).toDouble();
            if (tick % rate != 0) {
                continue;
            }
            int radius = (int) player.getStatValue(BeeStatNames.SPRINKLER_RADIUS).toDouble();
            for (SprinklerConstruction construction : sprinkler.getConstructions()) {
                watered += spray(construction, radius);
            }
        }
        tick++;
        return watered;
    }

    /**
     * Waters every flower in the disc around one construction.
     *
     * <p><b>The disc is flat.</b> The monolith iterated {@code BlockUtils.getVolume(mid, radius)},
     * whose source is in the {@code sprukkit} library and <b>not in the beeswarm repository at
     * {@code e08774ee}</b>, so its inclusion test cannot be read from the tree this port is written
     * against. What is observable is that its five callers all hand the result straight to
     * {@code FieldService.getFlowerBlock(Location)} — so the sub-block precision of its centre
     * cannot matter — and that the sibling method in the same library,
     * {@code beeswarm-mod-mob}'s {@code BlockUtils.getCylVolume}, tests
     * {@code mid.squaredDistance(b) <= radius * radius} over <em>integer</em> offsets. With a
     * sprinkler there is no vertical component to it, so the shape here is
     * {@code dx² + dz² <= radius²} at the construction's own {@code y}.
     *
     * <p>The monolith's centre was {@code flowerLocation - (0.5, 0, 0.5)}, which floors back to the
     * same block, so the disc is centred on {@link SprinklerConstruction#getPosition()} exactly as
     * it was there.
     *
     * <p><b>Cost, and it is the monolith's.</b> A radius of {@code 14} is 615 blocks; the shipped
     * {@code SPRINKLER_RADIUS} max is 1000, which is about 3.1 million map lookups per placement
     * per firing. There is no clamp, because {@code FieldArea.positions()} has the same exposure
     * for the same reason and adding one here alone would make the two disagree. It is a balance
     * question — what a sprinkler can be pushed to by a booster — not a correctness one.
     */
    private int spray(SprinklerConstruction construction, int radius) {
        if (radius < 0) {
            // A negative radius is reachable only from a negative SPRINKLER_RADIUS, which stat.yml
            // forbids (minValue 0.0) — and the loops below would simply not execute. Named so that
            // it is the loops' behaviour rather than an accident nobody checked.
            return 0;
        }
        FieldPosition centre = construction.getPosition();
        int watered = 0;
        double squaredRadius = (double) radius * radius;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if ((double) dx * dx + (double) dz * dz > squaredRadius) {
                    continue;
                }
                FlowerBlock flower = fieldService.getFlowerBlock(
                        new FieldPosition(centre.world(), centre.x() + dx, centre.y(),
                                centre.z() + dz));
                if (flower == null) {
                    continue;
                }
                // Both halves of what a sprinkler does to a flower, in the monolith's order:
                // grow it one step, then mark it wet. The second is what shortens its regrowth
                // period - see FlowerBlock.getNextIncrease.
                flower.increase();
                flower.setState(new FlowerWaterStateData(clock.getAsLong() + WATER_DURATION_MILLIS));
                watered++;
            }
        }
        return watered;
    }

}