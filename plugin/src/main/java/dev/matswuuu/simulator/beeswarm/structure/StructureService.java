package dev.matswuuu.simulator.beeswarm.structure;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * The registry of structures and the one rule every kind shares: the cooldown.
 *
 * <p>The monolith's {@code dev.matswuuu.beeswarm.structure.StructureService}, minus the NPC
 * placement (which is {@link StructureNpcPlacer}, because it is the only part that needs Bukkit) and
 * minus the event bus (there is none on this platform).
 *
 * <h2>The event bus is a method call, and that is the shape the sprinkler slice chose first</h2>
 *
 * <p>The monolith published a cancellable {@code UserPressStructureEvent<T extends Structure>} and
 * <b>six</b> listeners typed on it dispatched — one per structure kind, plus a MONITOR handler that
 * set the cooldown. There is no application event bus here; the platform's {@code EventService} is a
 * registry of timed <em>world</em> events, not pub/sub, and adding one would be a container, which
 * {@code AGENTS.md} forbids. So {@link #press} is the publish, {@link StructureRule} is the listener
 * interface, and the per-kind rules are the {@link #register}ed values in a map.
 *
 * <p><b>Three kinds are registered, and the other three are refused by name.</b> A press on a kind with
 * no registered rule returns {@link Outcome#RULE_NOT_PORTED} rather than doing nothing, which is
 * the difference the sprinkler slice's {@code Outcome} already makes: a refusal is a value a caller
 * can log and a test can assert, where a {@code null} return is indistinguishable from success. See
 * {@link #missingRule(StructureType)} for each kind's missing link.
 *
 * <p>The dispenser's rule is registered and its shipped table still pays nothing — see
 * {@link Outcome#NO_REWARD} and
 * {@link dev.matswuuu.simulator.beeswarm.structure.dispenser.DispenserStructureService}. The sprout
 * summoner's rule is registered and its press summons a real sprout — see
 * {@link dev.matswuuu.simulator.beeswarm.structure.sproutsummoner.SproutSummonerStructureService}. A
 * registered rule that refuses is a different statement from an unregistered one, and it is the reason
 * {@link #missingRule(StructureType)} for a ported kind reads as a <em>wiring bug</em> rather than a
 * missing subsystem.
 *
 * <h2>The cooldown is charged even when the rule refuses, and that is the monolith's</h2>
 *
 * <p>The monolith set the deadline in a {@code @GenericEventHandler(priority = MONITOR)} handler
 * that ran <b>after</b> every listener, so it fired for a cancelled event too. A player with no ant
 * pass still spent the ant accessor's minute, and a player with no tickets still spent the instant
 * converter's fifteen. That is preserved: {@link #press} charges the deadline whatever
 * {@link Outcome} came back.
 *
 * <p>It is charged from the same {@code now} the check read rather than a second
 * {@code System.currentTimeMillis()}, which is a difference of microseconds and is named because the
 * monolith's two reads could straddle a millisecond boundary and set a deadline one millisecond
 * short.
 *
 * <h2>The one-second grace is the monolith's, and it is not slack</h2>
 *
 * <pre>{@code
 *     var current = System.currentTimeMillis();
 *     var next = map.get(id);
 *     if (next != null && next - current > 1_000) {
 *         // refuse: "cooldown, N remaining"
 *         return;
 *     }
 * }</pre>
 *
 * <p>The comparison is strictly greater than one second, so a deadline that is 900 ms away still
 * fires. Read as a bug it is one; read as what it is — a player who pressed a fraction of a second
 * early is not told to wait for a second — it is deliberate, and it is kept. The value is
 * {@link #COOLDOWN_GRACE_MILLIS} and {@link StructureServiceTest} asserts both sides of it.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>It writes the player's cooldown map and calls a rule, which reaches the effect service and the
 * field service. The sole production caller is {@link StructureNpcPlacer}'s NPC right-click
 * callback, which is a Bukkit packet handler.
 */
@Slf4j
public class StructureService {

    /**
     * The monolith's {@code > 1_000}, in milliseconds. See the class comment for why it exists.
     *
     * <p>Public because it is the number a test has to sit either side of, and a private constant
     * with a package-private accessor would be the same value with more ceremony.
     */
    public static final long COOLDOWN_GRACE_MILLIS = 1_000L;

    private final Map<String, Structure> structures;
    private final Map<StructureType, StructureRule> rules;
    private final LongSupplier clock;

    /**
     * @param structures the registry, keyed by id — {@code StructureConfig.getStructuresById()}
     * @param clock wall-clock now; injected so the cooldown is assertable, the same seam
     *               {@link dev.matswuuu.simulator.beeswarm.effect.BssEffectService} uses
     */
    public StructureService(Map<String, Structure> structures, LongSupplier clock) {
        this.structures = Collections.unmodifiableMap(new LinkedHashMap<>(structures));
        this.rules = new EnumMap<>(StructureType.class);
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Registers the rule for one kind of structure, replacing any earlier registration.
     *
     * <p>Called from the composition root once per ported kind. A kind with no registration is
     * refused by {@link #press}, which is the honest state for five of the six — see
     * {@link #missingRule(StructureType)}.
     */
    public void register(StructureType type, StructureRule rule) {
        this.rules.put(Objects.requireNonNull(type, "type"), Objects.requireNonNull(rule, "rule"));
    }

    /** One structure by id, or {@code null}. The monolith's {@code getStructure(String)}. */
    public Structure getStructure(String id) {
        return this.structures.get(id);
    }

    /** Every structure, in declaration order. */
    public Collection<Structure> getStructures() {
        return Collections.unmodifiableCollection(this.structures.values());
    }

    /**
     * Whether this player may press this structure right now, and what happened when they did.
     *
     * <p>The monolith's {@code playerPressStructure}, whole, with the event publish replaced by a
     * direct call and the cooldown write moved from a MONITOR listener to the line below it. Returns
     * {@link Outcome#COOLDOWN} without touching the rule when the grace does not cover the remaining
     * time, which is the monolith's early {@code return}.
     *
     * <p><b>The cooldown is charged whatever the outcome.</b> See the class comment.
     *
     * @param player the presser; a null player is {@code Outcome#COOLDOWN}, which is the honest
     *               reading of a right-click on an NPC by a player the platform can no longer
     *               resolve
     * @param structure the structure pressed
     */
    public Outcome press(BeeSwarmPlayer player, Structure structure) {
        if (player == null || structure == null) {
            return Outcome.COOLDOWN;
        }
        long now = this.clock.getAsLong();
        Long deadline = player.getStructureCooldowns().get(structure.getId());
        if (deadline != null && deadline - now > COOLDOWN_GRACE_MILLIS) {
            log.debug("Player {} pressed {} with {} ms of cooldown left.", player.getId(),
                    structure, deadline - now);
            return Outcome.COOLDOWN;
        }

        StructureRule rule = this.rules.get(structure.getType());
        Outcome outcome = rule == null
                ? Outcome.RULE_NOT_PORTED
                : rule.apply(player, structure);
        player.getStructureCooldowns().put(structure.getId(), now + structure.getCooldownMillis());
        if (outcome == Outcome.RULE_NOT_PORTED) {
            log.debug("Player {} pressed {}: {}", player.getId(), structure, missingRule(structure.getType()));
        }
        return outcome;
    }

    /** How long this player must wait before pressing this structure again, in milliseconds. */
    public long remainingCooldownMillis(BeeSwarmPlayer player, Structure structure) {
        if (player == null) {
            return 0L;
        }
        Long deadline = player.getStructureCooldowns().get(structure.getId());
        if (deadline == null) {
            return 0L;
        }
        long remaining = deadline - this.clock.getAsLong();
        return remaining > 0 ? remaining : 0L;
    }

    /**
     * The link each kind with no registered rule is missing, as prose.
     *
     * <p>Logged at debug on every press so the reason is on the record and in the report, rather
     * than a {@code null} return that reads as success. Kept as a method rather than a comment
     * because it is the thing a reader of this slice actually needs, and it is asserted by
     * {@code StructureServiceTest} so it cannot go stale against the code.
     */
    public static String missingRule(StructureType type) {
        return switch (type) {
            case BOOSTER -> "no rule registered, which is a wiring bug rather than a missing "
                    + "subsystem: BoosterStructureService is the one ported rule, and "
                    + "BeeSwarmSimulatorModule.registerBeans() registers it. If this string appears, "
                    + "the composition root stopped registering it.";
            case ANT_ACCESSOR -> "the ITEM, and only the item. The challenge/ant/ subsystem IS on this "
                    + "platform: AntChallengeService runs the rounds, the once-a-second sweep, the "
                    + "pollen progress and the reward band, and AntChallengePollenListener is the "
                    + "fourth listener on PollenManager's composed consumer. What is still missing is "
                    + "the ANT_PASS the rule spent - a monolith item.base.other inventory entry and not "
                    + "a GameObject here, which is why the dispenser's shipped table already refuses "
                    + "for the same reason and why BssShopTest lists it NOT_REGISTERED. What is ALSO "
                    + "missing is this rule itself, and it is the only remaining half: the ant entity "
                    + "family (RegularAnt, FireAnt, FlyingAnt, ArmyAnt, GiantAnt, CollidableAnt, "
                    + "Lawnmower) does not exist, so a round opens with no ants in it and a challenge "
                    + "scores nothing. One line of wiring starts a challenge once the item lands; the "
                    + "mob-entity wave is what makes a round worth playing.";
            case DISPENSER -> "nothing server-side is missing any more, and seeing this string means "
                    + "the composition root stopped registering DispenserStructureService - a wiring "
                    + "bug, not a missing subsystem. The rule hands its table to the PLATFORM's "
                    + "dev.matswuuu.simulator.reward.RewardService, which SimulatorModule builds in "
                    + "preInit() with its own GameObjectRewardHandler. What is still missing is the "
                    + "ITEM: the shipped table names ant-pass, a monolith item.base.other inventory "
                    + "entry, and there is no such GameObject in this build. A press therefore "
                    + "returns Outcome.NO_REWARD, which this method is not consulted for.";
            case INSTANT_CONVERTER -> "a shared home for the instant conversion. It exists and it is "
                    + "correct - PollenConversionService.instantConvert is transcribed inside "
                    + "BssSpecialItemHandler.instantConvert for the micro-converter item - but it is "
                    + "private, and hive/ is frozen, so a second copy of a money-paying path is the "
                    + "one thing this slice refused to write. The ticket check and spend are trivial "
                    + "beside it and are not the missing link.";
            case BLENDER -> "nothing server-side. Its press path was openChoiceScreen/openCraftingScreen, "
                    + "two client payloads on bss:blender-open-choice-screen and bss:blender-open-"
                    + "crafting-menu, reached from bss:blender-craft / -stop / -speed. BssChannel is "
                    + "frozen, the mod module is a twelve-line entrypoint, and this project builds no "
                    + "UI, so there is no trigger and no recipe catalogue with a reader.";
            case SPROUT_SUMMONER -> "nothing server-side. Seeing this string means the composition "
                    + "root stopped registering SproutSummonerStructureService - a wiring bug, not a "
                    + "missing subsystem. Task 37 refused this kind because SproutService did not "
                    + "exist on this platform; both of that refusal's causes are now gone. field/ was "
                    + "unfrozen, SproutService exists with its config, its once-a-second sweep and its "
                    + "payout, and the reward system is the platform's own RewardService, which "
                    + "SimulatorModule builds in preInit() with its own GameObjectRewardHandler. The "
                    + "rule draws one of five non-common kinds over FieldService.getRandomField(ANY, "
                    + "bees) and spawns it; what a sprout does not have here is its block construction "
                    + "and the Wada world-object bounding boxes it was copied from.";
        };
    }

    /**
     * What a press did.
     *
     * <p>Five values, and the split is the point: {@link #ACTIVATED} is the only one a rule produced
     * that handed something over, the two refusals are the two conditions the shared cooldown check
     * can hit, {@link #NO_FIELD} is the booster's colour gate or the sprout summoner's empty
     * candidate list, {@link #NO_REWARD} is a rule that ran and had nothing to give, and
     * {@link #RULE_NOT_PORTED} is the slice's honesty about the three kinds whose subsystem is not
     * here.
     */
    public enum Outcome {

        /** The rule ran and handed something to the player. */
        ACTIVATED,

        /**
         * Refused: the deadline is further away than {@link StructureService#COOLDOWN_GRACE_MILLIS},
         * or the player could not be resolved.
         */
        COOLDOWN,

        /**
         * Refused: no field of this booster's colour that this player's bee count opens.
         *
         * <p>The monolith threw {@code IndexOutOfBoundsException} here, out of a Bukkit right-click
         * handler. See {@link dev.matswuuu.simulator.beeswarm.field.FieldService#getRandomField}.
         */
        NO_FIELD,

        /**
         * Refused: the rule ran and its outcome was nothing — the dispenser's table was empty, or it
         * named a game object this build does not have.
         *
         * <p><b>Not an error in the rule, and not {@link #RULE_NOT_PORTED}.</b> The distinction is
         * the whole point of the value: {@code RULE_NOT_PORTED} says <em>nothing here knows how to do
         * this</em> and {@link #missingRule(StructureType)} names the subsystem that is absent, while
         * {@code NO_REWARD} says <em>the machinery ran and there was nothing to give it</em>. The
         * shipped dispenser is in the second state — its rule is registered, the platform's
         * {@code GameObjectRewardHandler} would grant the row, and the row names {@code ant-pass},
         * which is not a {@code GameObject} here. See
         * {@link dev.matswuuu.simulator.beeswarm.structure.dispenser.DispenserStructureService}.
         *
         * <p>Like every outcome but {@link #ACTIVATED}, it still costs the cooldown.
         */
        NO_REWARD,

        /**
         * Refused: this kind has no registered rule, so nothing happened.
         *
         * <p>Not an error — a statement. {@link StructureService#missingRule(StructureType)} says
         * which link each kind is waiting on.
         */
        RULE_NOT_PORTED
    }

    /**
     * What a structure does when pressed.
     *
     * <p>The monolith's {@code UserPressStructureEvent<T extends Structure>} listener body, with the
     * event replaced by the two parameters. Implementations narrow the structure themselves:
     * {@link dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructureService} casts once
     * at its own door rather than making every implementation repeat the check.
     */
    @FunctionalInterface
    public interface StructureRule {

        /**
         * @param player the presser
         * @param structure the structure pressed, already past the cooldown check
         * @return what happened; never {@code null}
         */
        Outcome apply(BeeSwarmPlayer player, Structure structure);
    }
}