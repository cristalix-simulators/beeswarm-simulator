package dev.matswuuu.simulator.beeswarm.field.sprout;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutDefinition;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutDrop;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutTables;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.reward.RewardService;
import dev.matswuuu.simulator.reward.config.GameObjectReward;
import dev.matswuuu.simulator.reward.config.Reward;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Every live sprout: how one appears, how it fills, who is paid when it pops, and how it goes away.
 * The monolith's {@code dev.matswuuu.beeswarm.field.sprout.SproutService} plus its
 * {@code SproutUpdaterTask} and its {@code SproutPopListener}, with the Spring event bus replaced by
 * direct calls.
 *
 * <h2>The three events became three methods, and no bus was added</h2>
 *
 * <p>The monolith published three Bukkit events and hung four listeners on them. There is no
 * application event bus on this platform — {@code EventService} is a registry of timed
 * <em>world</em> events, not pub/sub, and {@code AGENTS.md} forbids adding a container. So:
 *
 * <table border="1">
 *   <caption>events</caption>
 *   <tr><th>monolith</th><th>here</th></tr>
 *   <tr><td>{@code UserSproutSpawnEvent} → {@code SproutSpawnClientEventListener}</td>
 *       <td>{@link #spawnSprout} → {@link #sendSpawn}</td></tr>
 *   <tr><td>{@code UserSproutSpawnEvent} → {@code SproutSpawnMessageListener}</td>
 *       <td>{@link #spawnSprout} → the {@code announce} seam</td></tr>
 *   <tr><td>{@code SproutPopEvent} → {@code SproutPopListener}</td><td>{@link #pop}</td></tr>
 *   <tr><td>{@code SproutRemoveEvent}, {@code ConstructionRemovedEvent}</td>
 *       <td>{@link #removeSprout}, which sends {@code bss:sprout-remove} itself</td></tr>
 * </table>
 *
 * <p>This is the same flattening {@code StructureService} did for
 * {@code UserPressStructureEvent} and {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} did
 * for {@code PlayerCollectPollenEvent}: the call <em>is</em> the publish, and a listener list would
 * be the second invisible place behaviour could appear from.
 *
 * <h2>The updater task is {@link #tick()} on this class, and that is the convention</h2>
 *
 * <p>The monolith's {@code SproutUpdaterTask} was a {@code @Component} with
 * {@code @Scheduled(fixedRate = 1, SECONDS)} doing three things per pass. Every sweep in this
 * repository is a method on the service that owns the state it walks — {@code SprinklerService.tick},
 * {@code FlameService.tick}, {@code BubbleService.tick}, {@code WalkingPassiveService.tick},
 * and {@code FieldService.removeExpiredStates} for the one that
 * was itself a separate {@code @Component} in the monolith and was folded here for exactly this
 * reason. So the class is gone and {@link #tick()} is its body, scheduled by the composition root
 * through {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler} at
 * {@link #PERIOD_TICKS}. {@link #TASK_NAME} and {@link #PERIOD_TICKS} are here rather than in the
 * root because {@code FieldService.STATE_SWEEP_TASK_NAME} is.
 *
 * <p><b>The sweep is the fastest thing in this repository and the one with the most state it
 * touches</b>, which is why the guard matters: it walks every field, sends a payload per online
 * player per sprout, rolls the whole drop table on a pop and hands it to the platform's reward
 * service. A throw anywhere in it would leave every sprout in the game frozen at whatever it had
 * grown, with no error anywhere.
 *
 * <h2>The moon rule, and why the world clock is a seam</h2>
 *
 * <p>{@link #randomSproutName()} is the monolith's, whole:
 *
 * <pre>{@code
 *     var time = Bukkit.getWorlds().getFirst().getTime();
 *     var day = (time < 12_300) || (time > 23_850);
 *     var sproutName = sproutConfiguration.getSproutChances().get();
 *     return sproutName.equals(SproutName.COMMON_SPROUT) && !day ? SproutName.MOON_SPROUT : sproutName;
 * }</pre>
 *
 * <p>so a <b>common</b> sprout drawn at night becomes a moon one and nothing else is substituted.
 * {@code Bukkit.getWorlds().getFirst().getTime()} is the only Bukkit read in the class, and it is a
 * {@link LongSupplier} so the rule is assertable: {@code 12_300 <= time <= 23_850} is day and the
 * complement is night. It is deliberately <em>not</em> rewritten against a
 * {@link dev.matswuuu.simulator.world.SimulatorWorld} — the monolith asked the first loaded Bukkit
 * world, and "which world is first" is a Bukkit answer, not a platform-id answer. This is not the
 * world-identity hazard four slices spent time on: nothing here compares world <em>names</em>, and
 * the world's time is not an identity.
 *
 * <h2>The payout is the platform's, and the table is rolled here</h2>
 *
 * <p>The monolith's {@code SproutPopListener} called its own {@code RewardService.reward(...)} with
 * the {@code Set<Reward>} the sprout had been built with, and its {@code ItemRewardHandler} did the
 * rolling: {@code reward.randomize()} for the probability and
 * {@code (long) (reward.randomizeAmount() * multiplier)} for the amount, per row, at pop time.
 *
 * <p>Here {@link #rollRewards} does both rolls and produces
 * {@link dev.matswuuu.simulator.reward.config.GameObjectReward}s, which the <b>platform's</b>
 * {@link RewardService#reward(java.util.Collection, dev.matswuuu.simulator.reward.RewardTarget)}
 * dispatches to its own {@code GameObjectRewardHandler}. That handler's body is the monolith's
 * {@code ItemRewardHandler} line for line — {@code create(name)}, {@code setQuantity} when the
 * object is countable, {@code playerService.addItem} — so no handler is registered here and no
 * second payout path exists.
 *
 * <p><b>One unknown name refuses the whole table, and that is a decision this port made.</b>
 * {@code create(name)} throws {@link IllegalArgumentException} for a name no definition declares,
 * and {@link #pop} runs from inside a Bukkit repeating task where a throw takes the whole sweep
 * with it. The monolith iterated its rows and would have granted the resolvable prefix before
 * throwing on the unknown one, so its payout depended on row order. Twelve of the twenty-six names
 * in the shipped tables are not {@code GameObject}s in this build, so this is not hypothetical. See
 * {@link #pay}.
 *
 * <h2>The 40% rule, and the summoner's ten percent</h2>
 *
 * <p>{@link #getRewardedPlayers} is the monolith's, whole: every player's share is
 * {@code collected / health} clamped at one, the shares are sorted descending, and the top
 * {@code ceil(size * 0.4)} are paid. Then the summoner — and only the summoner — gets
 * {@code +0.1} added, and only if their share is below one.
 *
 * <p>So a sprout a player summoned and then fully filled pays them a full share and takes nothing
 * away from anyone else, and a summoned sprout they contributed nothing to still pays them a tenth.
 * That is the monolith's asymmetry and it is kept; it is the only reason {@link #getSummoner()} can
 * be null at all and the only reason it is stored.
 *
 * <p><b>No per-player cap is applied to the payout.</b> A player in the top 40% is paid the whole
 * table at once — the share is used to <em>select</em> who is paid, never to scale what. The
 * monolith's {@code rewardService.reward(...)} took no multiplier from this caller either.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>{@link #tick()} walks the fields and the online players and sends payloads; {@link #pop}
 * reaches the platform's {@code RewardService}, which creates items and calls
 * {@code playerService.addItem}; {@link #spawnSprout} writes {@link Field#setSprout}. None of it may
 * be called from the injected {@code executor}, which is a virtual-thread pool for I/O and database
 * writes.
 */
@Slf4j
public class SproutService {

    /**
     * The sweep's period in ticks: 20, which is one second.
     *
     * <p>The monolith's {@code @Scheduled(fixedRate = 1, TimeUnit.SECONDS)} on
     * {@code SproutUpdaterTask}, unchanged. It is also the resolution at which a sprout's
     * {@code removeTime} is honoured, so a sprout can live up to a second past its
     * {@code fadeTime}.
     */
    public static final long PERIOD_TICKS = 20L;

    /** {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler}'s task name for this sweep. */
    public static final String TASK_NAME = "beeswarm:sprout-updater";

    /**
     * The share of contributing players a pop pays, as the monolith's literal {@code 0.4}.
     *
     * <p>It is a <em>fraction of players</em> and not a fraction of pollen: three contributors pay
     * two ({@code ceil(3 * 0.4) = 2}), ten pay four, one pays one. So a sprout nobody but one player
     * touched always pays that player, however little they put in.
     */
    public static final double REWARDED_FRACTION = 0.4D;

    /**
     * What the summoner is paid on top of their share, as the monolith's literal {@code 0.1}.
     *
     * <p>Added to their share and only when it is below one, so a summoner who filled the sprout
     * gets a full share and no bonus.
     */
    public static final double SUMMONER_BONUS = 0.1D;

    /**
     * The fraction of a field's bee gate a sprout's starting health scales by.
     *
     * <p>The monolith's {@code (field.getBeesRequired() + 3) / 100D}. It is why a common sprout on
     * {@code mountain} — gated at fifteen bees — is roughly 1.5% of what the same sprout is on
     * {@code sunflower}, which is gated at zero.
     */
    private static final double HEALTH_PER_BEE_GATE = 100.0D;

    private final ConfigSupplier<SproutConfig> sproutConfig;
    private final List<Field> fields;
    private final Random random;
    private final LongSupplier clock;
    private final LongSupplier worldTime;
    private final RewardService rewardService;
    private final GameObjectService gameObjectService;
    private final MessageService messageService;
    private final Supplier<Collection<BeeSwarmPlayer>> onlinePlayers;
    private final Function<UUID, Player> bukkitPlayerLookup;
    private final Consumer<String> announce;
    private final BiConsumer<BeeSwarmPlayer, String> message;

    /** The sweep's own deadline for the next random spawn; zero means "due now", as in the monolith. */
    private long nextSpawned;

    /**
     * @param sproutConfig a <b>supplier</b>, not a bean: {@code ConfigurationService.reload()}
     *                     rebinds a prefix into a fresh instance, so a captured bean would freeze
     *                     the weights, the durations and the tables until the next restart. The
     *                     rebase and the table resolution happen per read.
     * @param fields       the fields a sprout may be on, in catalogue order. Copied, so a
     *                     {@link dev.matswuuu.simulator.beeswarm.field.FieldService} re-expansion
     *                     cannot change the set the sweep walks mid-pass
     * @param random       the drawer: the kind draw, the health roll, the field shuffle and every
     *                     drop row's probability and amount. One {@code Random} so a seeded test
     *                     reproduces a whole pop
     * @param clock        wall-clock now, for {@code removeTime}, {@code nextSpawned} and the
     *                     sweep's own expiry comparison
     * @param worldTime    {@code Bukkit.getWorlds().getFirst().getTime()}; see {@link #randomSproutName()}
     * @param rewardService the <b>platform's</b> {@link RewardService}, which
     *                     {@code SimulatorModule.preInit()} builds with its own
     *                     {@code GameObjectRewardHandler}. Not this repository's
     * @param gameObjectService for <b>validating</b> a row's name before {@link RewardService}
     *                          creates it — {@code create(String)} throws for an unknown name
     * @param messageService      for the three {@code bss:sprout-*} channels
     * @param onlinePlayers       the enumeration seam; {@code Bukkit::getOnlinePlayers} narrowed by
     *                             the composition root, which is the only place that knows how
     *                             {@code SimulatorPlayerService} reaches a player. It is also how
     *                             the pop finds its contributors, which is the monolith's
     *                             {@code Bukkit.getPlayer(id)} followed by
     *                             {@code GamePlayerUtil.getGamePlayer(player)}
     * @param bukkitPlayerLookup  id → Bukkit player, for the three sends and the spawn
     *                             announcement's player name. A seam rather than
     *                             {@code player.getPlayer()} because {@code SimulatorPlayer.getPlayer}
     *                             goes through {@code Bukkit} and a unit test cannot call it — the
     *                             same reason {@link dev.matswuuu.simulator.beeswarm.token.TokenService}
     *                             and {@link dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityService}
     *                             take one. It answers null for the logged-out race the monolith's
     *                             {@code if (player == null || !player.isOnline()) continue} covered
     * @param announce            a chat line to everyone, for the spawn announcement. A literal, not
     *                             an i18n key: {@code AGENTS.md} says user-facing strings are
     *                             hardcoded literals, and the monolith's were Wada palette keys
     *                             with no reader here
     * @param message             a chat line to one player, for the pop's damage and reward lines
     */
    public SproutService(ConfigSupplier<SproutConfig> sproutConfig,
                         Collection<Field> fields,
                         Random random,
                         LongSupplier clock,
                         LongSupplier worldTime,
                         RewardService rewardService,
                         GameObjectService gameObjectService,
                         MessageService messageService,
                         Supplier<Collection<BeeSwarmPlayer>> onlinePlayers,
                         Function<UUID, Player> bukkitPlayerLookup,
                         Consumer<String> announce,
                         BiConsumer<BeeSwarmPlayer, String> message) {
        this.sproutConfig = Objects.requireNonNull(sproutConfig, "sproutConfig");
        this.fields = List.copyOf(Objects.requireNonNull(fields, "fields"));
        this.random = Objects.requireNonNull(random, "random");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.worldTime = Objects.requireNonNull(worldTime, "worldTime");
        this.rewardService = Objects.requireNonNull(rewardService, "rewardService");
        this.gameObjectService = Objects.requireNonNull(gameObjectService, "gameObjectService");
        this.messageService = Objects.requireNonNull(messageService, "messageService");
        this.onlinePlayers = Objects.requireNonNull(onlinePlayers, "onlinePlayers");
        this.bukkitPlayerLookup = Objects.requireNonNull(bukkitPlayerLookup, "bukkitPlayerLookup");
        this.announce = Objects.requireNonNull(announce, "announce");
        this.message = Objects.requireNonNull(message, "message");
    }

    // ------------------------------------------------------------------ the sweep

    /**
     * One pass: maybe spawn one, then service every field that has a sprout. The monolith's
     * {@code SproutUpdaterTask.run()}, whole, in its order.
     *
     * <pre>{@code
     *     var current = TimeUtil.millis();
     *     spawnRandom();
     *     for (var field : fields.values()) {
     *         var sprout = field.getSprout();
     *         if (sprout == null) continue;
     *         ... per-player information update ...
     *         if (sprout.getRemoveTime() < current)      removeSprout(field);
     *         else if (total >= sprout.getHealth()) { pop; removeSprout(field); }
     *     }
     * }</pre>
     *
     * <p><b>The information update runs before the expiry check,</b> so a sprout that is about to be
     * removed still sends its last update — and then a removed one sends nothing more because
     * {@link Field#getSprout()} is null on the next pass. That is the monolith's order and it is
     * why a client never shows a sprout's final state at zero; it shows the update from the pass
     * before the pop.
     *
     * <p><b>Expiry beats a full sprout.</b> A sprout whose {@code removeTime} has passed is removed
     * and pays nothing even if it was filled on the same pass — the monolith's
     * {@code if / else if}. The window is one second wide and it is kept rather than re-ordered,
     * because re-ordering it would hand out a reward the monolith refused.
     *
     * <p><b>One bad field does not stop the pass.</b> Each field is serviced inside its own
     * {@code try}, because the whole loop runs under {@link
     * dev.matswuuu.simulator.beeswarm.util.SafeScheduler}'s guard, and the guard's granularity is
     * the whole task: an uncaught throw in field three would cost every other field the pass as
     * well, and — because Bukkit <em>permanently cancels</em> a repeating task the first time it
     * throws — would then cost them every pass for the life of the server. The monolith had the
     * same exposure with none of the guard; {@code WalkingPassiveService} already takes the same
     * per-player {@code try} for the same reason.
     */
    public void tick() {
        long now = this.clock.getAsLong();
        spawnRandom(now);

        for (Field field : this.fields) {
            try {
                service(field, now);
            } catch (RuntimeException e) {
                log.error("A sprout on field '{}' threw during the sweep; the other fields are "
                        + "unaffected", field.getName(), e);
            }
        }
    }

    private void service(Field field, long now) {
        Sprout sprout = field.getSprout();
        if (sprout == null) {
            return;
        }

        Map<UUID, Double> rewarded = getRewardedPlayers(sprout);
        sendInformationUpdate(field, sprout, rewarded);

        if (sprout.getRemoveTime() < now) {
            removeSprout(field);
        } else if (sprout.getTotal() >= sprout.getHealth()) {
            pop(field, sprout, rewarded);
            removeSprout(field);
        }
    }

    /**
     * Maybe spawn one on a random free field. The monolith's {@code spawnRandom}, whole.
     *
     * <pre>{@code
     *     var current = TimeUtil.millis();
     *     if (nextSpawned > current) return;
     *     nextSpawned = current + sproutConfiguration.getRandomSpawnTime().toMillis();
     *     var list = new ArrayList<>(fields.values());
     *     Collections.shuffle(list);
     *     list.stream()
     *         .filter(v -> v.getFieldColor() != Field.FieldColor.INFINITIVE && v.getSprout() == null)
     *         .findFirst()
     *         .ifPresent(field -> sproutService.spawnSprout(null, field));
     * }</pre>
     *
     * <p>Three things are preserved exactly, and each is a rule rather than a detail:
     *
     * <ul>
     *   <li><b>The deadline is set before the draw, and it is set even when no field qualifies.</b>
     *       A server whose every non-infinitive field already has a sprout waits another fifteen
     *       minutes rather than retrying every second.</li>
     *   <li><b>{@link FieldColor#INFINITIVE} is skipped unconditionally.</b> {@code ant} is the one
     *       such field, and it is also the one field no drop table names, so a sprout there would
     *       grow forever and pay nothing.</li>
     *   <li><b>The draw is uniform over the qualifying fields</b>, by shuffling and taking the
     *       first. {@link Collections#shuffle(List, Random)} takes this class's injected
     *       {@code Random} rather than the JDK's shared one, which is not a different
     *       distribution — it is the same uniform shuffle — and is what makes a seeded test name
     *       the field it lands on.</li>
     * </ul>
     */
    private void spawnRandom(long now) {
        if (this.nextSpawned > now) {
            return;
        }
        this.nextSpawned = now + this.sproutConfig.get().getRandomSpawnTime().toMillis();

        List<Field> candidates = new ArrayList<>(this.fields);
        Collections.shuffle(candidates, this.random);
        for (Field field : candidates) {
            if (field.getFieldColor() != FieldColor.INFINITIVE && field.getSprout() == null) {
                spawnSprout(null, field);
                return;
            }
        }
        log.debug("No field was free for a random sprout; the next one is due at {}.",
                this.nextSpawned);
    }

    // ------------------------------------------------------------------ spawning

    /**
     * Spawns a drawn kind on a field — the monolith's two-argument overload, whole.
     *
     * <p>{@link #randomSproutName()} supplies the kind and the health comes from
     * {@link #spawnSprout(String, BeeSwarmPlayer, Field)}. This is the path the sweep takes and the
     * one that passes a null summoner.
     */
    public void spawnSprout(BeeSwarmPlayer summoner, Field field) {
        spawnSprout(randomSproutName(), summoner, field);
    }

    /**
     * Spawns a named kind on a field with a rolled health — the monolith's three-argument overload.
     *
     * <pre>{@code
     *     var min = jsonObject.get("min").getAsLong();
     *     var max = jsonObject.get("max").getAsLong();
     *     var required = RandomUtils.nextLong(min, max) * (field.getBeesRequired() + 3) / 100D;
     *     spawnSprout(sproutName, summoner, field, required);
     * }</pre>
     *
     * <p><b>{@code [min, max)} and not {@code [min, max]}.</b>
     * {@code RandomUtils.nextLong(start, end)} is {@code (long) (start + (end - start) *
     * random.nextDouble())}, so {@code max} is unreachable and {@code min} is not rolled away by a
     * whole interval. {@link #rollHealth} is that expression.
     *
     * <p><b>The scaling is by the field's bee gate and it is applied to the health only.</b> The
     * world-text label the monolith drew read the unscaled {@code required} while the health it
     * compared against was {@code (long) required} — the same number, since the scale is already
     * inside {@code required}. So the health is the label's number truncated, and there is nothing
     * else to keep.
     *
     * @throws IllegalArgumentException if this config declares no kind under {@code sproutName}. The
     *                                  monolith would have thrown a bare
     *                                  {@code NullPointerException} out of a right-click callback,
     *                                  after the summoner's four-hour cooldown had been charged
     */
    public void spawnSprout(String sproutName, BeeSwarmPlayer summoner, Field field) {
        SproutConfig config = this.sproutConfig.get();
        SproutDefinition definition = config.getTypes().get(sproutName);
        if (definition == null) {
            throw new IllegalArgumentException("No sprout kind named '" + sproutName + "' is "
                    + "declared under simulator.beeswarm.sprout.types; this configuration has "
                    + config.getTypes().keySet());
        }
        spawnSprout(sproutName, summoner, field, rollHealth(definition, field));
    }

    /**
     * Spawns a named kind with an exact starting health — the monolith's four-argument overload,
     * and the one an admin path uses.
     *
     * <p>This is where the monolith's two events are fired, and it is the whole of what they did:
     * {@link #sendSpawn} to every online player (the
     * {@code SproutSpawnClientEventListener}) and one chat line (the
     * {@code SproutSpawnMessageListener}).
     *
     * <p><b>An existing sprout is removed first, silently.</b> The monolith's
     * {@code if (field.getSprout() != null) removeSprout(field)} ran <em>before</em> the new sprout
     * was built, so the superseded one broadcast {@code bss:sprout-remove} and then the new one
     * broadcast {@code bss:sprout-spawn} — two packets for what a client sees as a replacement. It
     * is kept, and a client that treats the second as a replacement is correct.
     *
     * <p><b>The announce distinguishes a summoned sprout from a wild one</b>, which is the only
     * content the monolith's {@code BEESWARM_SPROUT_SPAWNED} versus {@code
     * BEESWARM_SPROUT_PLAYERSPawnED} keys carried. Both become hardcoded literals here; a player
     * Bukkit cannot name is announced as a wild spawn rather than as a throw.
     */
    public void spawnSprout(String sproutName, BeeSwarmPlayer summoner, Field field, double required) {
        Objects.requireNonNull(sproutName, "sproutName");
        Objects.requireNonNull(field, "field");
        if (field.getSprout() != null) {
            removeSprout(field);
        }

        Sprout sprout = new Sprout(field.getName(), this.clock.getAsLong()
                        + this.sproutConfig.get().getFadeTime().toMillis(),
                sproutName, summoner == null ? null : summoner.getId(),
                (long) required);
        field.setSprout(sprout);

        sendSpawn(field, sprout);
        String where = "the " + field.getName() + " field";
        String what = sproutName + " sprout";
        if (summoner == null) {
            this.announce.accept("A " + what + " has appeared on " + where + "!");
        } else {
            String name = playerName(summoner);
            this.announce.accept(name + " has summoned a " + what + " on " + where + "!");
        }
        log.info("A {} appeared on {} ({} pollen needed, summoner: {}, until {}).", sproutName,
                field.getName(), sprout.getHealth(), sprout.getSummoner(), sprout.getRemoveTime());
    }

    /**
     * The kind a random spawn draws: the monolith's {@code getRandomSproutName}, whole.
     *
     * <p>Draw from {@code sproutChances} through {@link WeightedRandomPicker} — the class
     * {@code ProbabilityMap} was replaced by in Task 46 and the one {@code FieldService} already
     * draws with — and substitute
     * {@link SproutName#MOON_SPROUT} for a common sprout drawn at night.
     *
     * <p><b>Day is {@code 12_300 <= time <= 23_850}</b>, the monolith's own arithmetic, so the night
     * window is the 550 ticks on either side of midnight rather than the other way round. Those two
     * constants are named in the report and pinned by a test; they are not obvious and they are not
     * this port's to round.
     */
    public String randomSproutName() {
        String drawn = new WeightedRandomPicker<>(drawableChances()).pick();
        return drawn.equals(SproutName.COMMON_SPROUT) && !isDay(this.worldTime.getAsLong())
                ? SproutName.MOON_SPROUT
                : drawn;
    }

    /**
     * {@code time < 12_300 || time > 23_850}, the monolith's {@code !day}.
     *
     * <p>Public because it is a rule about two numbers and a test that could not reach it would be
     * a test about nothing.
     */
    public static boolean isDay(long worldTime) {
        return worldTime < 12_300L || worldTime > 23_850L;
    }

    /**
     * The weights a draw can use: {@code sproutChances} with the non-positive entries dropped.
     *
     * <p>{@link WeightedRandomPicker} skips a literal {@code 0.0} at draw time but <b>rejects a
     * negative weight</b> in its constructor, so the filter has to live in the caller — exactly the
     * split {@code FieldService.drawableColors} makes, and
     * documents.
     */
    private Map<String, Double> drawableChances() {
        Map<String, Double> drawable = new LinkedHashMap<>();
        for (Map.Entry<String, Double> weight
                : this.sproutConfig.get().getSproutChances().entrySet()) {
            if (weight.getValue() != null && weight.getValue() > 0) {
                drawable.put(weight.getKey(), weight.getValue());
            }
        }
        return drawable;
    }

    /**
     * The starting health for a kind on a field: a uniform draw over {@code [min, max)}, scaled by
     * the field's bee gate.
     *
     * <p>{@link SproutConfig} declares {@code @Positive} on both bounds, so {@code max > min} always
     * holds here and the interval is non-degenerate. The <em>drop rows</em> are a different story and
     * do allow {@code min > max}; see {@link SproutDrop#roll(double)}.
     */
    private double rollHealth(SproutDefinition definition, Field field) {
        long rolled = (long) (definition.getMin() + (definition.getMax() - definition.getMin())
                * this.random.nextDouble());
        return rolled * (field.getBeesRequired() + 3) / HEALTH_PER_BEE_GATE;
    }

    // ------------------------------------------------------------------ removing

    /**
     * Takes the sprout off a field and tells every client. The monolith's {@code removeSprout},
     * whole.
     *
     * <pre>{@code
     *     var sprout = field.getSprout();
     *     new SproutRemoveEvent(field, sprout).callEvent();
     *     new ConstructionRemovedEvent(sprout.getConstruction(), CUSTOM).callEvent();
     *     field.setSprout(null);
     *     wada.getWorldTextManager().remove(sprout.getWorldText());
     *     ModTransferManager.get().sendAll(MessageChannel.SPROUT_REMOVE, field.getName());
     * }</pre>
     *
     * <p>Of those five lines, two survive: {@code field.setSprout(null)} and the broadcast. The two
     * events had one listener each and both listeners were client-side
     * ({@code ConstructionRemovedSprinklerListener} looked the construction up in the owner's
     * inventory, which this port's sprinkler does not do because the owner is the receiver), and the
     * Wada world text had no reader here. The broadcast is a genuine broadcast rather than a
     * per-player send, because a sprout belongs to a field.
     *
     * <p><b>A field with no sprout is a no-op, and the monolith would have thrown.</b> It did
     * {@code new SproutRemoveEvent(field, null)} and then {@code sprout.getConstruction()}. This is
     * a return because this method has three callers — the sweep, {@link #spawnSprout} superseding
     * one, and the admin remove path — and a null-deref out of a repeating task is the exact failure
     * {@code SafeScheduler} exists to make loud.
     */
    public void removeSprout(Field field) {
        Objects.requireNonNull(field, "field");
        Sprout sprout = field.getSprout();
        if (sprout == null) {
            return;
        }
        field.setSprout(null);
        List<Player> listeners = new ArrayList<>();
        for (BeeSwarmPlayer player : online()) {
            Player bukkit = this.bukkitPlayerLookup.apply(player.getId());
            if (bukkit != null) {
                listeners.add(bukkit);
            }
        }
        if (!listeners.isEmpty()) {
            this.messageService.send(listeners, BssChannel.SPROUT_REMOVE,
                    new SproutRemovePayload(field.getName()), JsonMessageSerializer.class);
        }
    }

    // ------------------------------------------------------------------ the pop, and the payout

    /**
     * Pays everyone a pop owes, then tells each contributor what they did. The monolith's
     * {@code SproutPopListener}, whole.
     *
     * <pre>{@code
     *     var rewardedPlayers = sproutService.getRewardedPlayers(sprout);
     *     for (var playerId : collectedPollenMap.keySet()) {
     *         var player = Bukkit.getPlayer(playerId);
     *         if (player == null || !player.isOnline()) continue;
     *         ... damage line ...
     *         new UserCompleteTaskEvent(gamePlayer, QuestRequirement.DESTROY_SPROUT, 1).callEvent();
     *         if (!rewardedPlayers.containsKey(playerId)) { not-rewarded line; continue; }
     *         if (playerId.equals(sprout.getSummoner()) && rewardPercent < 1) { bonus line; }
     *         rewardService.reward(gamePlayer, ..., sprout.getReward());
     *     }
     * }</pre>
     *
     * <p><b>Every contributor is told their damage, rewarded or not</b>, because the damage line
     * comes before the rewarded test. A contributor outside the top 40% learns they contributed and
     * that they were not paid, which is two different facts and the monolith sent both.
     *
     * <p><b>The quest notification is gone.</b> It was
     * {@code UserCompleteTaskEvent(QuestRequirement.DESTROY_SPROUT, 1)}, and
     * {@code DESTROY_SPROUT} has no counterpart on this platform — {@code quest/} is frozen and
     * {@code CollectionProgressBridge} exists precisely because {@code ResourceRequirement} reads a
     * <em>balance</em>, so a one-shot "sprouts destroyed" count has nothing to be recorded in. Adding
     * a {@code sprouts-destroyed} resource would be inventing a balance number. The badge catalogue
     * used to declare a {@code DESTROY_SPROUT} requirement with exactly that problem and was removed
     * with the badge system; nothing in this tree counts sprouts destroyed.
     *
     * <p><b>A contributor who has logged out costs this pop its line, not the pop.</b> The monolith
     * skipped them with {@code continue}; this does the same through {@link #playerLookup}, which
     * answers null for the same race.
     *
     * @param rewarded the shares, computed once by {@link #service} and passed in. The monolith's
     *                 {@code SproutPopListener} recomputed them, which was the same answer twice and
     *                 is a wasted O(players log players) on a once-a-second sweep
     */
    public void pop(Field field, Sprout sprout, Map<UUID, Double> rewarded) {
        Objects.requireNonNull(sprout, "sprout");
        log.info("Popping the {} on {} ({}); paying {}", sprout.getName(), field.getName(),
                sprout.getSummoner(), rewarded.keySet());

        List<GameObjectReward> rewards = rollRewards(sprout);
        Map<UUID, BeeSwarmPlayer> online = new LinkedHashMap<>();
        for (BeeSwarmPlayer candidate : online()) {
            online.put(candidate.getId(), candidate);
        }

        for (Map.Entry<UUID, Long> contribution : sprout.getCollectedPollen().entrySet()) {
            BeeSwarmPlayer player = online.get(contribution.getKey());
            if (player == null) {
                continue;
            }
            long health = sprout.getHealth();
            long damage = Math.min(contribution.getValue(), health);
            double damagePercent = (damage * 100.0D) / health;
            this.message.accept(player, "You added " + damage + " pollen ("
                    + Math.round(damagePercent) + "%) to the " + sprout.getName() + " sprout.");

            Double share = rewarded.get(contribution.getKey());
            if (share == null) {
                this.message.accept(player,
                        "Only the best " + (int) (REWARDED_FRACTION * 100) + "% of a sprout's "
                                + "helpers are paid, and this was not your sprout.");
                continue;
            }
            if (contribution.getKey().equals(sprout.getSummoner()) && share < 1.0D) {
                this.message.accept(player,
                        "As its summoner you are also paid a bonus for this sprout.");
            }
            pay(player, rewards);
        }
    }

    /**
     * The reward rows one pop hands out: every row of the field's table, rolled once.
     *
     * <p>The monolith rolled each row <em>individually</em> — {@code reward.randomize()} then
     * {@code randomizeAmount()} — which meant a player in the top 40% could get a different table
     * from another player in the top 40%, for the same sprout, in the same second. Rolling once per
     * pop and handing the same rows to everyone is the only shape the platform's
     * {@link RewardService#reward(java.util.Collection, dev.matswuuu.simulator.reward.RewardTarget)}
     * can express: it takes a collection, so there is one collection per call, and calling it once
     * per player with a fresh roll each would be a bug dressed as fidelity.
     *
     * <p>The trade is named: a sprout that pops with four helpers pays all four the same draw, where
     * the monolith might have given the top one a diamond egg and the fourth a strawberry.
     *
     * <p><b>A row whose name is not a {@code GameObject} is not silently dropped.</b> It makes the
     * whole table a refusal — see {@link #pay}.
     *
     * <p><b>An empty table is a real answer.</b> {@code ant} names no rows in any of the seven
     * tables, so a sprout there pops and pays nothing, and the log says which table was empty.
     */
    public List<GameObjectReward> rollRewards(Sprout sprout) {
        SproutTables tables = tables();
        List<SproutDrop> table = tables.tableFor(sprout.getName(), sprout.getField());
        if (table.isEmpty()) {
            log.warn("The {} sprout on field '{}' pays nothing: no drop table names that field "
                    + "pair. Known fields for {} are {}.", sprout.getName(), sprout.getField(),
                    sprout.getName(), tables.byKind().getOrDefault(sprout.getName(), Map.of()).keySet());
            return List.of();
        }

        List<GameObjectReward> rewards = new ArrayList<>(table.size());
        Set<String> seen = new LinkedHashSet<>();
        for (SproutDrop drop : table) {
            // One roll per row for both decisions, exactly as the monolith took one Random per row:
            // rolling the probability and the amount off the same value keeps a seeded pop
            // reproducible from its seed alone.
            double roll = this.random.nextDouble();
            if (!drop.drops(roll)) {
                continue;
            }
            long amount = drop.roll(roll);
            if (amount < 1L) {
                // The monolith's ItemRewardHandler had this exact line, for the same reason: an
                // amount of zero is not an item.
                continue;
            }
            GameObjectReward reward = new GameObjectReward();
            reward.setId(drop.getName());
            reward.setName(drop.getName());
            reward.setQuantity(new BigNumber(amount));
            rewards.add(reward);
            seen.add(drop.getName());
        }
        log.debug("The {} on {} rolled {} row(s): {}", sprout.getName(), sprout.getField(),
                rewards.size(), seen);
        return rewards;
    }

    /**
     * Hands one player's rows to the platform's reward service — or refuses the whole table.
     *
     * <p><b>The refusal is this port's decision, not the monolith's.</b> The monolith's
     * {@code ItemRewardHandler} granted row by row and would have thrown out of
     * {@code playerService.addItem} on the first unknown name, leaving the rows before it granted
     * and the rows after it ungranted — a payout that depended on the order the YAML happened to
     * list, reached from inside a Bukkit repeating task. So every name is checked with the
     * <b>non-throwing</b> {@link GameObjectService#getDefinition} first, and one unknown name refuses
     * the lot. Same rule and the same reasoning as
     * {@link dev.matswuuu.simulator.beeswarm.structure.dispenser.DispenserStructureService}.
     *
     * <p>A partial payout is invisible: {@code AGENTS.md} says user-facing strings are hardcoded
     * literals, so the player is told nothing either way, and a sprout that quietly skipped a
     * declared item reads as a sprout that worked. The log names every missing name.
     *
     * <p>An empty row list is also a refusal, and also silent for the same reason — it is what a
     * field with no table rows produces, and what every row's probability missing produces.
     */
    private void pay(BeeSwarmPlayer player, List<GameObjectReward> rewards) {
        if (rewards.isEmpty()) {
            return;
        }
        Set<String> missing = new LinkedHashSet<>();
        for (GameObjectReward reward : rewards) {
            if (this.gameObjectService.getDefinition(reward.getName()).isEmpty()) {
                missing.add(reward.getName());
            }
        }
        if (!missing.isEmpty()) {
            log.warn("Sprout reward refused: {} names no GameObject in this build ({}). The whole "
                    + "table was refused rather than paying the rest, because a partial payout is "
                    + "invisible to the player.", missing, rewards);
            return;
        }
        // Widened to List<Reward> rather than passed as List<GameObjectReward>, for
        // DispenserStructureService's reason and its comment: the platform's handler bridges the
        // generic back to GameObjectReward on the way in, which it can only do because the runtime
        // element is one.
        List<Reward> rows = List.copyOf(rewards);
        this.rewardService.reward(rows, player);
    }

    // ------------------------------------------------------------------ who is paid

    /**
     * The players a pop would pay, and by how much — the monolith's {@code getRewardedPlayers},
     * whole.
     *
     * <pre>{@code
     *     var map = new HashMap<>();
     *     for (var e : sprout.getCollectedPollenMap().entrySet()) {
     *         map.put(e.getKey(), Math.min(e.getValue() / (double) health, 1));
     *     }
     *     map = map.entrySet().stream()
     *             .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
     *             .limit((long) Math.ceil(map.size() * 0.4))
     *             .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
     *     var summoner = sprout.getSummoner();
     *     if (summoner != null && map.getOrDefault(summoner, 0D) < 1) {
     *         map.merge(summoner, 0.1, Double::sum);
     *     }
     *     return map;
     * }</pre>
     *
     * <p><b>The share selects, it does not scale.</b> {@link #pay} hands every selected player the
     * whole rolled table; the value here is used for exactly two things — the summoner bonus test and
     * the {@code rewarded} boolean on {@link #sendInformationUpdate}. That is the monolith's shape
     * and it is worth being explicit about, because "a 40% share" reads like a multiplier.
     *
     * <p><b>The {@code Math.min(share, 1)} clamp is unreachable, and it is kept anyway.</b>
     * {@link Sprout#addCollected} caps {@code total} at {@code health}, so no contributor's
     * {@code collected / health} can exceed one — which makes mutation "drop the clamp at one" the
     * one survivor in this slice's mutation set, and it survives for a structural reason rather
     * than for want of a test: no input reaches the line with a share above one. It is the
     * monolith's own {@code Math.min(rewardPercent, 1)}, kept because a share is a ratio of two
     * independently-written longs and a future {@code addCollected} that stopped capping would make
     * it load-bearing immediately.
     *
     * <p><b>Ties are broken by nothing and the order is unspecified.</b> The monolith sorted by value
     * descending and kept the first {@code ceil(n * 0.4)}; two contributors with the same share are
     * equally eligible and which of them is in the cut is {@link Collections#sort}'s choice on the
     * map's iteration order. {@link #getCollectedPollen()} returns insertion order so this method is
     * at least <em>repeatable</em> for a given sequence of contributions, which the monolith's
     * {@code HashMap} was not.
     *
     * <p><b>The summoner bonus can put the summoner in the map when they were not otherwise
     * eligible.</b> {@code merge} on a key the {@code limit} dropped adds it, so a player who
     * summoned a sprout and contributed nothing to it is still in {@code rewardedPlayers} and is
     * still paid — with {@code 0.0D} as their share, which is below one and so also earns them the
     * bonus line. That is the monolith's code and it is preserved rather than tidied, because
     * "you summoned it, you get paid" is the intended reading.
     */
    public Map<UUID, Double> getRewardedPlayers(Sprout sprout) {
        long health = sprout.getHealth();
        Map<UUID, Double> shares = new LinkedHashMap<>();
        for (Map.Entry<UUID, Long> entry : sprout.getCollectedPollen().entrySet()) {
            double share = health == 0L ? 0.0D : entry.getValue() / (double) health;
            shares.put(entry.getKey(), Math.min(share, 1.0D));
        }

        long keep = (long) Math.ceil(shares.size() * REWARDED_FRACTION);
        List<Map.Entry<UUID, Double>> byShare = new ArrayList<>(shares.entrySet());
        byShare.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        Map<UUID, Double> rewarded = new LinkedHashMap<>();
        for (Map.Entry<UUID, Double> entry : byShare.subList(0, (int) Math.min(keep, byShare.size()))) {
            rewarded.put(entry.getKey(), entry.getValue());
        }

        UUID summoner = sprout.getSummoner();
        if (summoner != null && rewarded.getOrDefault(summoner, 0.0D) < 1.0D) {
            rewarded.merge(summoner, SUMMONER_BONUS, Double::sum);
        }
        return rewarded;
    }

    // ------------------------------------------------------------------ the client half

    /**
     * Tells every online player a sprout appeared — the monolith's {@code sendInfo}, called from its
     * {@code SproutSpawnClientEventListener} for each online player.
     *
     * <p>Sent at spawn only. The monolith's {@code GamePlayerInitializeSproutEventListener} also sent
     * it on every player login, and that listener is <b>not</b> ported: its whole body is one send,
     * the channel has no listener on this side and the {@code mod} module sends nothing, and reaching
     * it would mean making {@code BeeSwarmPlayerInitializer} read a module service at all — and it
     * reads none, since the badge registration went with the badge system, so
     * {@code BssItemWiringTest.noServiceThePlayerInitializerReadsAnyLonger} is the assertion that
     * names that as a zero rather than an open list. A player who joins while a sprout is up is told by the next
     * {@link #sendInformationUpdate}, which carries everything the spawn payload does except the
     * countdown.
     *
     * <p><b>A player Bukkit cannot name is skipped, not a throw.</b> The monolith would have thrown
     * out of {@code getPlayer()}; the send happens on the spawn path and a quit between the two
     * would otherwise take a right-click callback down.
     */
    public void sendSpawn(Field field, Sprout sprout) {
        SproutSpawnPayload payload = new SproutSpawnPayload(field.getName(), sprout.getName(),
                (int) sprout.getHealth(), sprout.getRemoveTime());
        for (BeeSwarmPlayer player : online()) {
            Player bukkit = this.bukkitPlayerLookup.apply(player.getId());
            if (bukkit != null) {
                this.messageService.send(bukkit, BssChannel.SPROUT_SPAWN, payload,
                        JsonMessageSerializer.class);
            }
        }
    }

    /**
     * Tells every online player how this sprout is going for them — the monolith's per-sweep send,
     * whole.
     *
     * <p>{@code (int) total} is the monolith's cast and is kept here;
     * {@link SproutInformationUpdatePayload} explains why the per-player figure is a {@code long}
     * instead.
     */
    public void sendInformationUpdate(Field field, Sprout sprout, Map<UUID, Double> rewarded) {
        int total = (int) sprout.getTotal();
        for (BeeSwarmPlayer player : online()) {
            Player bukkit = this.bukkitPlayerLookup.apply(player.getId());
            if (bukkit != null) {
                this.messageService.send(bukkit, BssChannel.SPROUT_INFORMATION_UPDATE,
                        new SproutInformationUpdatePayload(field.getName(),
                                sprout.getTotalOf(player.getId()), total,
                                rewarded.containsKey(player.getId())),
                        JsonMessageSerializer.class);
            }
        }
    }

    // ------------------------------------------------------------------ reads

    /** Every field's sprout, in field order, skipping the empty ones. The monolith's whole method. */
    public Collection<Sprout> getSprouts() {
        List<Sprout> sprouts = new ArrayList<>();
        for (Field field : this.fields) {
            Sprout sprout = field.getSprout();
            if (sprout != null) {
                sprouts.add(sprout);
            }
        }
        return Collections.unmodifiableList(sprouts);
    }

    /**
     * The inherited drop tables, resolved from the config as it is <em>now</em>.
     *
     * <p>Resolved per call rather than in the constructor, because the config is a
     * {@link ConfigSupplier}: a {@code /sim reload} rebinds the prefix into a fresh instance and
     * resolves nothing in it until something asks. A sprout that spawned before a rebalance pops on
     * the new table — see {@link Sprout}'s class comment for why that is the right way round.
     *
     * <p><b>A {@code parent} cycle or a dangling {@code parent} throws from here.</b> That is a boot
     * failure, and the message names the kind.
     */
    public SproutTables tables() {
        return SproutTables.resolve(this.sproutConfig.get());
    }

    /** The live config, which is a supplier rather than a bean. */
    public ConfigSupplier<SproutConfig> config() {
        return this.sproutConfig;
    }

    /** The drawer's state, exposed so a test can put it on either side of its deadline. */
    public long getNextSpawned() {
        return nextSpawned;
    }

    private Collection<BeeSwarmPlayer> online() {
        Collection<BeeSwarmPlayer> players = this.onlinePlayers.get();
        return players == null ? List.of() : players;
    }

    /**
     * A player's name for the spawn announcement, or their id when Bukkit cannot name them.
     *
     * <p>Not a throw: the monolith's {@code summoner.getPlayer().getName()} would have, on the spawn
     * path, for a player who quit between pressing the NPC and the announcement.
     */
    private String playerName(BeeSwarmPlayer player) {
        Player bukkit = this.bukkitPlayerLookup.apply(player.getId());
        return bukkit == null ? player.getId().toString() : bukkit.getName();
    }

}
