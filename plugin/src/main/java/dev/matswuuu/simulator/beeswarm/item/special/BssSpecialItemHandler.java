package dev.matswuuu.simulator.beeswarm.item.special;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.game.UseItemHandler;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

/**
 * What the five special items <b>do</b> when they are used: the monolith's
 * {@code UsableItemService} plus its four {@code UserActivateUsableItemEvent} listeners, collapsed
 * onto the platform's one use path.
 *
 * <h2>What the platform already owned, and why this class is short</h2>
 *
 * <p>The monolith's use path was two pieces. {@code UsableItemService.useItem} looped
 * {@code min(amount, 10)} times, fired a Spring event per iteration, and read
 * {@code event.getAmount() != 0} to mean "not cancelled"; every listener then called
 * {@code event.setAmount(0)} to refuse. On this platform all of that is {@link UseItemHandler},
 * already written and already registered by {@code SimulatorModule.registerMessageListeners} for
 * the platform's own {@code UseBoosterItemHandler}. Resolved against the
 * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar with {@code javap}:
 *
 * <pre>{@code
 *     // UseItemHandler.onMessage
 *     quantity = payload.getQuantity();
 *     if (quantity <= ZERO) return;
 *     player = (SimulatorPlayer) bukkitPlayer.getBungeePlayer();
 *     player.getInventory().getItem(payload.getItemName()).ifPresent(item -> {
 *         if (!matchByGenericSuperClass(getClass(), player, item)) return;
 *         BigNumber consumed = onUseItem(player, item, quantity);
 *         takeItem(player, item, consumed);
 *         messageService.send(bukkitPlayer, "sim:use-item-r", new UseItemPayload(name, consumed));
 *     });
 * }</pre>
 *
 * <p>So the loop's cap, the "refuse by returning zero" protocol, the {@link
 * dev.matswuuu.simulator.game.CountableItem} stack arithmetic and the client echo are all the
 * platform's. What is left for Beeswarm is the {@link #onUseItem} body: dispatch on
 * {@link BssSpecialKind} and do the thing.
 *
 * <h2>The channel is the platform's, and no channel was added</h2>
 *
 * <p>{@link UseItemHandler#getChannel()} is the hard-coded constant {@code "sim:use-item"} — a
 * {@code ldc} in the resolved jar, not a method a subclass can influence. The monolith's own
 * {@code BssChannel.USE_ITEMS = "bss:use-items"} is frozen, has no server-side listener, and is
 * <b>not</b> what a subclass of this handler listens on even if one existed. So the use path here
 * is the platform's, which is the same conclusion the booster slice reached and
 * {@code configs/README.md} already records.
 *
 * <p>What a client presses is still Wave 3: the {@code mod} module is a twelve-line entrypoint and
 * sends nothing. The server half is complete and reachable the moment a client exists, which is
 * the shape {@code UseBoosterItemHandler} already has.
 *
 * <h2>What is refused, and refused by name</h2>
 *
 * <p>Two of the five have no ported subsystem behind them, and the shape of the refusal is the one
 * {@link dev.matswuuu.simulator.beeswarm.bee.UnportedBeeProduction} set — a log naming what is
 * missing, and a refusal rather than a silent no-op:
 *
 * <ul>
 *   <li><b>{@link BssSpecialKind#MAGIC_BEAN}</b> spawns a sprout. There is no
 *       {@code SproutService} in this tree and {@link Field} has no {@code sprout} — its own
 *       javadoc lists it under "What is not here". The monolith's three <i>guards</i> are ported
 *       because they are decidable here and they are what the later wave inherits; then the spawn
 *       is refused and the item is not consumed.</li>
 *   <li><b>{@link BssSpecialKind#NIGHT_BELL}</b> sets the world time. There is no
 *       {@code DayTimeService} here, and the monolith's is not a setter — it is a 250 ms
 *       {@code @Scheduled} tick, a {@code doDaylightCycle=false} game rule applied to every world
 *       at {@code @PostConstruct}, and a {@code DayTimeChangeEvent} the rogue vicious bee's spawn
 *       and removal listeners subscribe to. Porting "set the time" without those would freeze a
 *       world at noon and break the phenomenon schedule, which is worse than refusing.</li>
 * </ul>
 *
 * <p>Both return {@link BigNumber#ZERO}, which <b>is</b> the platform's refusal: {@code takeItem}
 * returns early on a non-positive quantity, so the item is not consumed. That is the monolith's
 * {@code event.setAmount(0)} exactly, and it is the reason a refusal here cannot cost a player their
 * item.
 *
 * <h2>The counting-vs-balance answer</h2>
 *
 * <p>{@link BssSpecialKind#MICRO_CONVERTER} is the only kind that pays out, and it is the only
 * place in this slice where the question has an answer. The monolith's
 * {@code PollenConversionService.instantConvert(user, pollen)} did four things and all four are in
 * {@link #instantConvert}:
 *
 * <ol>
 *   <li>{@code honey = pollen * HONEY_PER_POLLEN}, read <b>bare</b>.</li>
 *   <li>{@code user.setHoney(user.getHoney() + honey)} — the <b>balance</b>, banked at the pay
 *       site, the same division of labour {@link dev.matswuuu.simulator.beeswarm.player.
 *       BeeSwarmPlayer#setHoney} documents.</li>
 *   <li>{@code new UserCompleteTaskEvent(user, MAKE_HONEY, honey)} and
 *       {@code addLeaderboardData(TOTAL_HONEY, honey)} — both of which are
 *       {@link CollectionProgressBridge#recordHoney}, and that method credits the
 *       <b>counter</b> {@code honey-earned}, not the balance.</li>
 *   <li>{@code user.setPollen(Math.max(user.getPollen() - pollen, 0))} — the whole bank, so
 *       zero.</li>
 * </ol>
 *
 * <p>So the micro converter is a <b>second producer of the {@code makehoney} badge's requirement</b>
 * and the treatment is the one the badge slice chose: {@code BssBadgeService.record} takes a
 * <b>delta</b> and the badge's own {@code completed} accumulator is the counter, so no resource is
 * added and none is needed. A player who converts 500 000 pollen here has moved {@code makehoney}
 * by 500 000 exactly as a hive conversion would, and the badge survives the shop purchase that spends
 * the honey. A second honey producer that credited the balance instead would reopen a completed
 * quest on the first purchase — the defect Task 4 recorded and the reason {@code honey-earned}
 * exists beside {@code honey}.
 *
 * <p><b>What is not wired is the badge's own {@code record} call.</b> It belongs on
 * {@link CollectionProgressBridge#recordHoney}, a frozen package, so the two lines the badge slice
 * named are still the two lines that would close it — and they are missing for the micro converter
 * for exactly the reason they are missing for the hive. What this class adds is the <b>producer of
 * the income</b>, and it credits the counter that already exists.
 *
 * <h2>The gating numbers are the monolith's, in Java</h2>
 *
 * <p>Three of the five carry a tuning number the monolith kept as a literal in its listener, and
 * they are constants here for the reason {@link BssSpecialItemDefinition} gives: putting a literal
 * or a {@code // todo: move to config} into {@code special.yml} would be a claim the monolith's
 * files do not support.
 *
 * <ul>
 *   <li>{@link #GOO_RADIUS} and {@link #GOO_AMOUNT}, the {@code 10, 10} in
 *       {@code GooService.onUserActivateUsableItem}. <b>Not</b> the {@code 13, 13} of
 *       {@code GumdropBarrage}, which is a different ability's own pair and belongs to
 *       {@code configs/ability.yml}.</li>
 *   <li>{@link #MAGIC_BEAN_BEES_REQUIRED}, the {@code var beesRequired = 5} that carries the
 *       monolith's own {@code // todo: move to config}.</li>
 *   <li>{@link #MICRO_CONVERTER_CAPACITY_FRACTION}, the {@code capacity * 0.8}.</li>
 * </ul>
 *
 * <h2>Where the flowers come from, and why no block is read</h2>
 *
 * <p>{@link #flowersAround} draws candidate offsets by <b>arithmetic on the player's block
 * position</b> and resolves each through {@link FieldService#getFlowerBlock}, which is a map
 * lookup on {@code (world name, x, y, z)} and reads no block. That is the same argument
 * {@code ServerBeeGatherHandler} makes for the identical call, and it is why this class needs a
 * Bukkit {@code Location} and nothing else from the server.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>It writes {@link FlowerBlock}'s state map, banks a player's honey and reads a player's stats.
 * A {@code PayloadListener} runs on the main thread, so that is where this is; nothing here may be
 * reached from the injected {@code executor}, which {@code AGENTS.md} reserves for I/O and
 * database writes.
 */
@Slf4j
public class BssSpecialItemHandler extends UseItemHandler<BeeSwarmPlayer, BssSpecialItem> {

    /**
     * The monolith's {@code gumdrop(event.getGamePlayer(), 10, 10)}: how far a gumdrop reaches, in
     * blocks.
     *
     * <p>The distribution is {@link #flowersAround}'s: {@code nextInt(radius) - radius / 2} per
     * axis, which is the monolith's {@code Utils.getRelativeBlocks} verbatim — so a radius of 10
     * means offsets in {@code [-5, 5)}, <b>not</b> in {@code [-10, 10)}.
     */
    public static final int GOO_RADIUS = 10;

    /** How many positions one gumdrop application draws, before the neighbour expansion. */
    public static final int GOO_AMOUNT = 10;

    /**
     * The cap on how many applications one press may make, and the monolith's
     * {@code UsableItemService.useItem} wrote {@code for (var i = 0; i < Math.min(amount, 10); i++)}.
     *
     * <p>Ten, not the stack size: a stack of 500 gumdrops is ten applications, which is what the
     * monolith did. This class has only the inner loop, so the cap is applied here and the
     * reachable set of applications per press is identical to the monolith's outer loop's.
     */
    public static final int MAX_ACTIVATIONS_PER_USE = 10;

    /**
     * The monolith's {@code PlayerUseMagicBeanListener}'s {@code var beesRequired = 5}, which
     * carries its own {@code // todo: move to config}.
     *
     * <p>Promoting a TODO to a config key would make a decision the monolith's author flagged and
     * did not make, so it stays a constant and the TODO stays unimplemented.
     */
    public static final int MAGIC_BEAN_BEES_REQUIRED = 5;

    /**
     * The monolith's {@code capacity * 0.8}: the fraction of capacity a player must hold before
     * the micro converter will convert anything.
     *
     * <p>A literal in {@code PlayerUseMicroConverterListener} and a literal here. Note the
     * consequence, which is a carried-forward balance decision rather than a defect: the shipped
     * {@code stat.yml} declares {@code CAPACITY: defaultValue 0.0}, so
     * {@code capacity * 0.8 == 0.0} and the guard can never refuse. See the "Carried forward" note
     * in {@code AGENTS.md}.
     */
    public static final double MICRO_CONVERTER_CAPACITY_FRACTION = 0.8;

    /**
     * The monolith's {@code PlayerUseNightBellListener}'s {@code timeService.setTime(12_250)}.
     *
     * <p>Carried as a constant even though {@link #useNightBell} refuses, for the same reason the
     * three above are: a reader comparing this class against the monolith should find the number
     * rather than a gap, and the wave that ports the day/night service needs the value to be here
     * already.
     */
    public static final long NIGHT_BELL_TIME = 12_250L;

    private final FieldService fieldService;
    private final CollectionProgressBridge collectionProgress;
    private final Random random;

    /**
     * How a player id becomes a Bukkit {@link Player}, for their block position.
     *
     * <p>A function for the reason {@code ServerBeeGatherHandler} documents: the composition root
     * is the only place that knows how a player is resolved, and {@code Bukkit::getPlayer} needs a
     * live server. A test supplies a fixed player instead, which is what lets four of the five
     * kinds be exercised without standing one up.
     */
    private final Function<UUID, Player> bukkitPlayerLookup;

    public BssSpecialItemHandler(SimulatorPlayerService<BeeSwarmPlayer> playerService,
                                 MessageService messageService,
                                 FieldService fieldService,
                                 CollectionProgressBridge collectionProgress,
                                 Random random,
                                 Function<UUID, Player> bukkitPlayerLookup) {
        super(playerService, messageService);
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        // Required, and deliberately so: a second constructor that left it out would be a pay site
        // that banked honey the player can see and no counter, leaderboard or badge can — a green
        // build, a green suite and no income. PollenManager and PollenConversionService both require
        // theirs for the same reason.
        this.collectionProgress = Objects.requireNonNull(collectionProgress, "collectionProgress");
        this.random = Objects.requireNonNull(random, "random");
        this.bukkitPlayerLookup = Objects.requireNonNull(bukkitPlayerLookup, "bukkitPlayerLookup");
    }

    /**
     * The monolith's four listeners, in one switch.
     *
     * <p>The return value is the quantity <b>consumed</b>, which is the whole of the monolith's
     * {@code event.setAmount(0)} protocol: zero means "refused, take nothing" and the platform's
     * {@code takeItem} returns early on it.
     *
     * <p>One call per <b>kind</b>, not per unit. The monolith fired the event once per unit of
     * stack, so using three gumdrops there ran {@code GooService} three times; here
     * {@code UseItemHandler} calls this once with the whole requested quantity and subtracts
     * whatever comes back, so the loop is inside the branches that need it.
     */
    @Override
    protected BigNumber onUseItem(BeeSwarmPlayer player, BssSpecialItem item, BigNumber quantity) {
        BssSpecialKind kind = item.getKind();
        if (kind == null) {
            // Reachable only from an item nothing has normalised. BssSpecialItemDocument stores the
            // kind nowhere — it is config — so a document written by a build that did not normalise
            // leaves it null until SimulatorPlayerInitializer.initializeData runs, and a use that
            // arrived first would otherwise switch on null and do nothing in silence.
            log.warn("Player {} used the special item '{}', which has no kind, so it has not been "
                            + "normalised from simulator.beeswarm.item.special. The use was refused "
                            + "and the item was not consumed.",
                    player.getId(), item.getName());
            return BigNumber.ZERO;
        }
        return switch (kind) {
            case GUMDROPS -> useGumdrops(player, quantity);
            case JELLY_BEANS -> useJellyBeans(player, quantity);
            case MAGIC_BEAN -> useMagicBean(player);
            case MICRO_CONVERTER -> useMicroConverter(player, quantity);
            case NIGHT_BELL -> useNightBell(player);
        };
    }

    // ------------------------------------------------------------------ goo

    /**
     * Puts goo on nearby flowers, once per unit used.
     *
     * <p>The monolith's {@code GooService.onUserActivateUsableItem}:
     *
     * <pre>{@code
     *     if (!gumdrop(event.getGamePlayer(), 10, 10)) event.setAmount(0);
     * }</pre>
     *
     * and {@code UsableItemService.useItem} fired that once per unit, so N units meant N
     * applications. This loops the same way and returns how many succeeded, which is what the
     * platform subtracts from the stack.
     *
     * <h2>What this unblocks, precisely</h2>
     *
     * <p>It is the first thing in this repository that can put {@link
     * dev.matswuuu.simulator.beeswarm.field.FlowerStateKey#GOO} into a flower's state map. Before
     * it, {@link dev.matswuuu.simulator.beeswarm.user.PollenManager}'s
     * {@code if (goo) honey += pollen * GOO} branch was <b>unreachable</b>: the key existed, the
     * reader existed, and nothing could set the state the reader tested for.
     * {@link dev.matswuuu.simulator.beeswarm.field.FlowerStateKey}'s own javadoc calls that out —
     * <i>"a key nothing can ever put in the map is a constant that reads as a feature and is not
     * one."</i>
     *
     * <p>And that state is what the {@code goo} badge counts. The monolith's
     * {@code GamePlayerCollectPollenEventListener} fired
     * {@code UserCompleteTaskEvent(COLLECT_GOO, pollen)} from inside
     * {@code if (flowerBlock.containsState(FlowerStateKey.GOO))}, so the badge counts
     * <b>pollen collected from a goo flower</b> — a delta, not a balance and not a count of
     * gumdrops used. Making the state reachable is the necessary half of that producer, and this
     * method is the whole of the necessary half.
     *
     * <p><b>What it does not do is count it.</b> The {@code record} call belongs on
     * {@link CollectionProgressBridge#recordPollen}, a frozen package, so the badge still has no
     * producer in this tree. See {@code task-24-badge-report.md} §2 for the exact line. What changed
     * is that the badge's <em>input</em> is now producible for the first time, so that line has
     * something to fire on — and the two abilities that share the state
     * ({@code Glob}, {@code GumdropBarrage}) get a second producer of it for free once their token
     * handler lands.
     *
     * @return how many units were applied, so the stack falls by exactly that
     */
    private BigNumber useGumdrops(BeeSwarmPlayer player, BigNumber quantity) {
        int requested = (int) Math.min(quantity.toDouble(), MAX_ACTIVATIONS_PER_USE);
        if (requested <= 0) {
            return BigNumber.ZERO;
        }

        Collection<FlowerBlock> candidates = flowersAround(player, GOO_RADIUS, GOO_AMOUNT);
        if (candidates.isEmpty()) {
            // The monolith's `gumdrop` returned false when `verifyOnField` failed and the caller set
            // amount to 0. "No flower in range" is the same answer for the same reason: nothing
            // happened, so nothing may be consumed.
            log.debug("Player {} used a gumdrop with no flower in range; nothing was applied and the "
                    + "item was not consumed.", player.getId());
            return BigNumber.ZERO;
        }

        int applied = 0;
        for (int activation = 0; activation < requested; activation++) {
            for (FlowerBlock flower : candidates) {
                BssGooService.setGoo(flower);
            }
            applied++;
        }
        // One application is one unit of stack, whatever it reached. The monolith consumed one per
        // iteration of its outer loop and this returns the iteration count, so a stack of three used
        // three times falls by three.
        return new BigNumber(applied);
    }

    /**
     * The candidate flowers for a gumdrop: {@link #GOO_AMOUNT} random offsets within
     * {@link #GOO_RADIUS}, each expanded to its four horizontal neighbours, resolved to flowers and
     * de-duplicated.
     *
     * <p>The monolith's {@code Utils.getRelativeBlocks(loc.getBlock(), radius, amount, true, false,
     * true)} is {@code random.nextInt(radius) - radius / 2} on x and z and a flat zero on y, and
     * then {@code setGoo} was called on each drawn block <b>and its four horizontal
     * neighbours</b>:
     *
     * <pre>{@code
     *     for (var b : blocks) {
     *         setGoo(4_000, b, b.getRelative(NORTH), b.getRelative(SOUTH),
     *                 b.getRelative(EAST), b.getRelative(WEST));
     *     }
     * }</pre>
     *
     * <p>Both are reproduced, and the {@code Set} is not a change: the monolith applied
     * {@code setGoo} twice to a flower two draws shared, and the second call overwrote the first
     * with a fresh {@code removeTime}, so the outcome is identical either way.
     *
     * <p>A position with no flower is dropped rather than creating one, which is the monolith's own
     * filter — {@code setGoo(Block...)} mapped through {@code fieldService.getFlowerBlock} and
     * {@code filter(Objects::nonNull)}. Here the resolution is a map lookup on
     * {@code (world name, x, y, z)} and reads no block, so no loaded chunk is needed.
     */
    private Collection<FlowerBlock> flowersAround(BeeSwarmPlayer player, int radius, int amount) {
        Location origin = locationOf(player);
        if (origin == null) {
            return List.of();
        }

        Set<FlowerBlock> flowers = new LinkedHashSet<>();
        int half = radius / 2;
        for (int draw = 0; draw < amount; draw++) {
            int x = this.random.nextInt(radius) - half;
            int z = this.random.nextInt(radius) - half;
            for (int[] offset : NEIGHBOUR_OFFSETS) {
                Location candidate = origin.clone().add(x + offset[0], 0, z + offset[1]);
                FlowerBlock flower = this.fieldService.getFlowerBlock(candidate);
                if (flower != null) {
                    flowers.add(flower);
                }
            }
        }
        return flowers;
    }

    /** The drawn position and its four horizontal neighbours, in the monolith's block order. */
    private static final int[][] NEIGHBOUR_OFFSETS = {
            {0, 0},
            {0, -1},
            {0, 1},
            {-1, 0},
            {1, 0}
    };

    // ------------------------------------------------------- micro converter

    /**
     * Converts the player's whole pollen bank to honey, once per unit used.
     *
     * <p>The monolith's {@code PlayerUseMicroConverterListener}, whole:
     *
     * <pre>{@code
     *     var capacity = gamePlayer.getCapacity();
     *     if (gamePlayer.getPollen() < capacity * 0.8) {
     *         event.setAmount(0);
     *         MessageUtil.sendMessage(gamePlayer, BEESWARM_CHAT_ITEM_USABLE_MICRO_CONVERTER_LOW_POLLEN);
     *     } else if (!pollenConversionService.instantConvert(gamePlayer, gamePlayer.getPollen())) {
     *         event.setAmount(0);
     *     }
     * }</pre>
     *
     * <p>Both refusals are ported and both return zero so the item is not consumed — the monolith's
     * {@code event.setAmount(0)} exactly. The {@code MessageUtil.sendMessage} is gone because this
     * project has no i18n layer and no message utility, which is the omission
     * {@code PollenConversionService} records for its own two messages.
     *
     * <p>See the class comment for the counting-vs-balance answer, which is
     * {@link #instantConvert}'s third step.
     */
    private BigNumber useMicroConverter(BeeSwarmPlayer player, BigNumber quantity) {
        int requested = (int) Math.min(quantity.toDouble(), MAX_ACTIVATIONS_PER_USE);
        if (requested <= 0) {
            return BigNumber.ZERO;
        }

        // The monolith's own guard, in its own order: the capacity check comes first and the
        // conversion only in the else. A player whose capacity is the shipped 0.0 can never satisfy
        // a 0.8-of-capacity threshold, so with the shipped stat.yml this branch is never taken -
        // a carried-forward balance decision, recorded rather than worked around.
        if (player.getPollen() < player.getCapacity() * MICRO_CONVERTER_CAPACITY_FRACTION) {
            log.debug("Player {} used a micro converter holding {} of a capacity of {}; refused and "
                    + "the item was not consumed.",
                    player.getId(), player.getPollen(), player.getCapacity());
            return BigNumber.ZERO;
        }

        int converted = 0;
        for (int activation = 0; activation < requested; activation++) {
            if (!instantConvert(player)) {
                // The monolith's own second refusal: instantConvert returned false because the bank
                // was empty, and it stopped rather than looping. The capacity guard above normally
                // catches that first; this catches the case where the bank drained between two
                // activations of one press.
                break;
            }
            converted++;
        }
        return new BigNumber(converted);
    }

    /**
     * One conversion: the whole bank to honey at {@code HONEY_PER_POLLEN}, and the bridge call
     * that credits the counter.
     *
     * <p>Returns {@code false} for the monolith's {@code instantConvert} returning {@code false},
     * which it did on exactly one path — {@code !bypass && pollen == 0}, the
     * {@code BEESWARM_STRUCTURE_INSTANT_CONVERTER_NOT_ENOUGH_POLLEN} refusal.
     *
     * <p><b>{@code HONEY_PER_POLLEN} is read bare</b>, and that is the monolith's own arithmetic:
     * {@code honey = pollen * HONEY_PER_POLLEN} with a declared {@code defaultValue: 1.0}. This
     * platform's {@code percent} convention is {@code 1 + value} and this stat is declared
     * {@code flat}, so there is nothing to add in either direction — but the bare read is the
     * reason a converter pays honey equal to the pollen at the shipped default, and applying
     * {@code 1 + value} would double every conversion. See {@link BeeStatNames}.
     *
     * <p><b>Threading:</b> main thread. It writes the player's pollen and honey and reads a stat.
     */
    private boolean instantConvert(BeeSwarmPlayer player) {
        double pollen = player.getPollen();
        if (pollen == 0) {
            return false;
        }
        double honey = pollen * player.getStatValue(BeeStatNames.HONEY_PER_POLLEN).toDouble();
        // The balance, at the pay site, in the same order the monolith used.
        player.setHoney(player.getHoney() + honey);
        // The COUNTER and the leaderboard criterion, in one call. After the balance is banked, so
        // the bridge reports the honey that was actually paid - and recordHoney credits
        // `honey-earned`, never `honey`, which is what keeps a completed "make ten honey" line
        // completed when the player spends at the shop.
        this.collectionProgress.recordHoney(player, honey);
        // The monolith's Math.max(getPollen() - pollen, 0), kept as written rather than
        // setPollen(0): the two differ if the balance changed between the two reads above, and the
        // monolith's form cannot go negative.
        player.setPollen(Math.max(player.getPollen() - pollen, 0));
        return true;
    }

    // --------------------------------------------------------- magic bean

    /**
     * The monolith's {@code PlayerUseMagicBeanListener}, and the three guards it applied.
     *
     * <p>All three are ported because they are decidable here and they are what the later wave
     * inherits:
     *
     * <ol>
     *   <li>{@code user.getBees().getAmount() < beesRequired} with {@code beesRequired = 5}. The
     *       monolith's {@code getBees().getAmount()} was {@code getNotNullBees().size()}, which is
     *       what {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} already reads the same
     *       way — and it is a <b>count</b>, not the {@code BEES_AMOUNT} stat, which is how many fly
     *       out at once.</li>
     *   <li>{@code fieldService.verifyOnField(user) == null} — not standing on a field.</li>
     *   <li>{@code field.getFieldColor() == INFINITIVE}, which may not carry a sprout.</li>
     * </ol>
     *
     * <p>The monolith's fourth guard, {@code field.getSprout() != null}, is not ported because
     * {@link Field} has no {@code sprout} — its javadoc lists it under "What is not here". It is
     * recorded here rather than skipped silently, because a guard that cannot be evaluated is a
     * behaviour a later wave must not assume was ever applied.
     *
     * <p>Then the spawn itself, which is refused and named. The three guards above all return zero
     * silently at {@code debug}, exactly as the monolith's listeners did apart from their i18n
     * messages.
     */
    private BigNumber useMagicBean(BeeSwarmPlayer player) {
        if (player.getBees().size() < MAGIC_BEAN_BEES_REQUIRED) {
            log.debug("Player {} used a magic bean with {} bees and {} required; refused.",
                    player.getId(), player.getBees().size(), MAGIC_BEAN_BEES_REQUIRED);
            return BigNumber.ZERO;
        }
        Field field = this.fieldService.getField(locationOf(player));
        if (field == null) {
            log.debug("Player {} used a magic bean off a field; refused.", player.getId());
            return BigNumber.ZERO;
        }
        if (field.getFieldColor() == FieldColor.INFINITIVE) {
            log.debug("Player {} used a magic bean on the infinitive field '{}'; refused.",
                    player.getId(), field.getName());
            return BigNumber.ZERO;
        }
        log.warn("Player {} used a magic bean on field '{}'. The spawn is refused: the monolith's "
                        + "SproutService and Field.sprout are not ported, so there is no sprout to "
                        + "spawn. The item was not consumed. The three guards above are the "
                        + "monolith's own and are live.",
                player.getId(), field.getName());
        return BigNumber.ZERO;
    }

    // --------------------------------------------------------- jelly beans

    /**
     * The monolith's {@code JellyBeansManager.onUserActivateUsableItem}: one live gate and a
     * commented-out body.
     *
     * <p>The gate — {@code fieldService.verifyOnField(user) == null} refuses — is ported. The body
     * is not, and the reason is not a gap in this port: at {@code e08774ee} the monolith's
     * {@code JellyBeansManager} has its entire activation body commented out, including the
     * {@code BeanEffect} construction, the {@code TokenSpawnEvent} and the
     * {@code ModTransferManager.send(ITEM_JELLYBEANS_TOKEN_SPAWN, …)}, and its
     * {@code onUserCollectsToken} handler is commented out in full. {@code jellyBeans.yml} has its
     * whole {@code beans} and {@code sharingBonusBean} block commented out too, and
     * {@code AbstractItem.TYPE_MAP} has its {@code TYPE_MAP.put("jelly-beans", JellyBeans.class)}
     * line commented out — so the monolith did not register the type either.
     *
     * <p>So the monolith's live behaviour on a field is: the gate passes, the body does nothing, and
     * {@code UsableItemService}'s {@code if (event.getAmount() != 0)} spends the unit. That is what
     * this does. It is preserved rather than "fixed" because reversing it is a Wave 3 design call
     * and the brief for this slice is to port server-side behaviour, not to improve it — and it is
     * stated here so the reader is not left to infer it.
     *
     * <p>{@link BssSpecialItemDefinition#getBeansAmount()} carries the monolith's {@code 6} and has
     * no use here until the body returns. Writing the seven commented-out beans down instead would
     * be inventing balance the monolith never committed to.
     */
    private BigNumber useJellyBeans(BeeSwarmPlayer player, BigNumber quantity) {
        if (this.fieldService.getField(locationOf(player)) == null) {
            log.debug("Player {} used jelly beans off a field; refused.", player.getId());
            return BigNumber.ZERO;
        }
        return new BigNumber(quantity.toDouble());
    }

    // --------------------------------------------------------- night bell

    /**
     * The monolith's {@code PlayerUseNightBellListener}, whose whole body was
     * {@code timeService.setTime(12_250)}.
     *
     * <p>Refused, and the refusal is the honest one — see the class comment for why the monolith's
     * {@code DayTimeService} is a subsystem rather than a setter.
     * {@link #NIGHT_BELL_TIME} carries the value so the wave that ports the service has it.
     */
    private BigNumber useNightBell(BeeSwarmPlayer player) {
        log.warn("Player {} used a night bell. The time change is refused: the monolith's "
                        + "DayTimeService is not ported - it is a scheduler, a doDaylightCycle game "
                        + "rule and a DayTimeChangeEvent, not a setter - so there is no time to set. "
                        + "The item was not consumed. The monolith set the time to {}.",
                player.getId(), NIGHT_BELL_TIME);
        return BigNumber.ZERO;
    }

    // ------------------------------------------------------------- helpers

    /**
     * The player's location, or {@code null} when they are gone or in no world.
     *
     * <p>The one place the handler reaches for Bukkit, and the reason the gumdrop path needs a
     * position while the other four do not. Overridable through {@link #bukkitPlayerLookup}: the
     * composition root supplies {@code Bukkit::getPlayer} and a test supplies a fixed player over a
     * mocked {@code World}, which is what {@code FieldServiceTest} already does.
     */
    private Location locationOf(BeeSwarmPlayer player) {
        Player bukkitPlayer = this.bukkitPlayerLookup.apply(player.getId());
        if (bukkitPlayer == null) {
            return null;
        }
        Location location = bukkitPlayer.getLocation();
        return location == null || location.getWorld() == null ? null : location;
    }

}
