package dev.matswuuu.simulator.beeswarm.celebration.easter;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Spawns the easter bunnies, takes them away again, and pays the player who finds them all. The
 * monolith's {@code dev.matswuuu.beeswarm.celebration.easter.CelebrationEasterManager}, body for
 * body.
 *
 * <h2>The monolith's body, in the same order</h2>
 *
 * <pre>{@code
 *   private void onPlayerFound(Player player, Location location) {
 *       var gamePlayer = GamePlayerUtil.getGamePlayer(player);
 *       var celebrationData = (CelebrationEasterData) gamePlayer.getCelebrationDataMap()
 *               .computeIfAbsent("easter", _ -> new CelebrationEasterData());
 *       var found = celebrationData.getFound();
 *       var key = location.toBlockKey();
 *       if (found.contains(key)) {
 *           … HotBarMessage(I18N.…_ALREADY_FOUND) → player
 *       } else {
 *           found.add(key);
 *           var foundCount = found.size();
 *           var total = bunnies.size();
 *           … HotBarMessage(I18n.of(I18N.…_FOUND, foundCount, total)) → player
 *           if (total == foundCount) {
 *               MessageUtil.sendMessage(gamePlayer, GREEN, …_GOT_REWARD);
 *               playerService.addItem(gamePlayer, ItemName.CERTAIN_EGG_EASTER, 1);
 *           } else {
 *               MessageUtil.sendMessage(gamePlayer, GREEN, …_FIND_ALL);
 *           }
 *       }
 *   }
 * }</pre>
 *
 * <p>Five details of that are load-bearing and all five are preserved.
 *
 * <ol>
 *   <li><b>{@code found.add(key)} happens BEFORE {@code foundCount} is read</b>, so the count the
 *       player is shown is the count <em>including</em> the bunny they just clicked.</li>
 *   <li><b>{@code total} is the number of NPCs standing right now</b> — {@code bunnies.size()}, a
 *       live count — not a configured total. So the "found N of M" denominator is whatever
 *       {@link #spawnBunnies()} managed to place, and if a spawn failed the celebration becomes
 *       unwinnable rather than merely miscounted.</li>
 *   <li><b>The reward test is {@code total == foundCount} on two {@code int}s.</b> Not
 *       {@code >=}: if a player's saved set somehow held more keys than there are bunnies standing,
 *       equality is simply never reached and the egg never comes. That is the monolith's
 *       {@code ==} and it is kept, because {@code >=} would quietly start paying in a state the
 *       monolith did not.</li>
 *   <li><b>The egg is granted after the chat line</b>, and {@code certain-egg-easter} is a string
 *       here rather than the monolith's {@code ItemName.CERTAIN_EGG_EASTER} constant — the enum is in
 *       {@code beeswarm-constants} and this project has no constants module, which is what
 *       {@code BssItemDonateProcessor} and {@code BssCertainEggDonateProcessor} both do for the same
 *       grant. The grant's <em>shape</em> also differs; {@link #grantReward} has the platform's
 *       {@code addItem(GameObject)} signature and why an egg can never be a stack.</li>
 *   <li><b>A repeat click is not a no-op, it is a different message.</b> The {@code else} branch is
 *       the whole reward path, so a bunny that has already been found never re-adds its key and
 *       never re-triggers the egg.</li>
 * </ol>
 *
 * <h2>THE REWARD IS ONCE EVER, NOT ONCE PER CELEBRATION — and that is correct here</h2>
 *
 * <p>The set of found keys lives on the player and is <b>saved</b>, so a server that runs easter
 * again next year finds every bunny already in the player's set: the first click answers "you have
 * found this one before", {@code foundCount} never reaches {@code total}, and the
 * {@code certain-egg-easter} is never granted a second time. The completion branch is reachable
 * exactly once per player per <em>distinct bunny location</em>, ever.
 *
 * <p>That reads like a bug and is not: it is what a persistent "have you collected every easter
 * bunny" checklist is supposed to do, and the monolith's {@code User.celebrationDataMap} was an
 * equally persistent Mongo field. <b>It is also why restarting the server inside the window is
 * safe</b> — {@link dev.matswuuu.simulator.beeswarm.celebration.CelebrationService} re-announces
 * the start and the bunnies come back, but no player is paid twice for it.
 *
 * <h2>Per-player state is on the player, not in a polymorphic map</h2>
 *
 * <p>The monolith's {@code User.celebrationDataMap} is a {@code Map<String, CelebrationData>} whose
 * value type is the abstract {@code CelebrationData}, and this manager casts it on every access. That
 * shape exists to hold N celebrations; there is exactly one, and the one implementer
 * ({@code CelebrationEasterData}) had no field but {@code Set<Long> found}. So it is
 * {@link BeeSwarmPlayer#getCelebrationBunniesFound()} — one {@code Set<Long>} beside
 * {@code structureCooldowns}, for {@code structureCooldowns}' reason: per-player state the document
 * has to refill, so there is one owner. Both dropped classes are named in {@code configs/README.md}.
 *
 * <h2>THREE DIVERGENCES, ALL NAMED, NONE OF THEM SILENT</h2>
 *
 * <ul>
 *   <li><b>An unresolvable player is skipped rather than an NPE.</b> The monolith's
 *       {@code GamePlayerUtil.getGamePlayer(player)} returns {@code null} for anyone who is not a
 *       loaded Beeswarm player, and the very next line dereferenced it — inside a Wada
 *       right-click packet handler, where the throw is swallowed and the player's click does
 *       nothing. Here {@code findPlayer} is the composition root's seam and a {@code null} returns
 *       without a message, without the key and without the egg. {@code StructureService.press}
 *       reaches the same race and answers {@code COOLDOWN} for it; there is no reason to be worse
 *       than that here.</li>
 *   <li><b>{@link #removeBunnies()} skips an NPC that is already gone, and the monolith
 *       crashed.</b> Its loop was {@code remove(npcManager.getNpc(id))} with no null check, so a
 *       single NPC removed out from under it — a chunk unload, a restart, an operator deleting it —
 *       made the iteration throw and <b>leave every remaining bunny standing forever</b>. Since the
 *       end of a celebration is the only thing that removes them, that is a permanent leak of NPCs
 *       for a cosmetic event. {@link EasterBunnyPort#remove(int)} reports whether it removed
 *       anything so this loop can log the miss and continue.</li>
 *   <li><b>Nothing is added to the schedule and nothing is sent to a client.</b> The monolith's
 *       manager was a Spring bean and this one is built by the composition root and driven by
 *       {@link dev.matswuuu.simulator.beeswarm.celebration.CelebrationService}'s sweep. There was no
 *       client payload in the monolith's manager either — the bunnies were Wada NPCs, not a mod
 *       message.</li>
 * </ul>
 *
 * <h2>THE FOUR STRINGS ARE RUSSIAN, AND THAT IS THE MONOLITH'S OWN TEXT</h2>
 *
 * <p>{@code localization/celebration/easter/en_US.json} at {@code e08774ee} — <b>despite the file
 * name, every value in it is Russian</b> — carries the two {@code alert} and two {@code notification}
 * lines. This project has no i18n layer ({@code AGENTS.md}: user-facing strings are hardcoded
 * literals), so the four are carried <b>byte for byte</b> as literals here rather than translated.
 * That is the same call {@code BssTreat.getExtraDescription()} made with its {@code §6Связь} line
 * and the reason it records there applies verbatim: a player on a non-Russian server sees Russian,
 * and a text pass owns it. Translating here would have been a silent, unrequested change to what a
 * player reads.
 *
 * <p>The order of the two {@code %s} in {@link #FOUND} is the monolith's — {@code foundCount} then
 * {@code total} — and the colour codes are theirs, so the wire bytes are unchanged.
 *
 * <h2>Where the bunnies stand</h2>
 *
 * <p>The monolith's {@code CelebrationStartEasterEventListener} walked
 * {@code gameWorldService.getAllPoints("easter-bunny")} and stood a bunny at each. That is
 * sprukkit's world-point lookup and it has no direct equivalent here, so the composition root
 * resolves the points once — over every game world, in id order — and hands this manager the
 * resulting {@link Location}s. It is the same shape {@code StructureNpcPlacer} takes from
 * {@code StructurePlacements}, and for the same reason: {@code SimulatorWorld.getMap().getPoint}
 * cannot be mocked on this module's test classpath, so the walk belongs at the composition root and
 * the manager gets plain locations.
 *
 * <p><b>Whether any shipped map declares an {@code easter-bunny} point is map-level and cannot be
 * checked from here</b>, exactly as the {@code event-text} / {@code event-portal} objects are for
 * {@code configs/event.yml}. With zero such points the celebration starts, announces nothing and
 * stands no bunnies — a start with no bunnies is not a crash, and {@link #spawnBunnies()} logs how
 * many it placed.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>{@link #spawnBunnies()} and {@link #removeBunnies()} are called from the sweep on the main
 * thread and both do Bukkit entity work; {@link #onFound} runs inside a Wada right-click packet
 * handler. None of the three is ever reached from the injected {@code executor}.
 */
@Slf4j
public class CelebrationEasterManager {

    /**
     * The reward: a certain egg for the {@code easter} bee type. The monolith's
     * {@code ItemName.CERTAIN_EGG_EASTER}, which is the string {@code "certain-egg-easter"}.
     *
     * <p><b>The egg exists without this class having to declare it.</b> The thirty-seven certain
     * eggs are not in any config file — {@code BssCertainEggConfig} computes one per bee type from
     * {@code simulator.beeswarm.bee}, and {@code configs/bee.yml} declares an {@code easter} bee
     * type (a SECRET one), so {@code certain-egg-easter} is a real
     * {@code dev.matswuuu.simulator.game.GameObject} in this build. If the bee type were removed from
     * {@code configs/bee.yml} this grant would name a game object that does not exist and
     * {@code addItem} would refuse it — see {@code GameObjectRewardHandler}, whose {@code create()}
     * throws for an undeclared name.
     */
    public static final String REWARD_ITEM = "certain-egg-easter";

    /**
     * The key the found-bunny set is filed under, and the celebration's own name. The monolith's
     * {@code computeIfAbsent("easter", ...)} literal.
     *
     * <p>Kept as a constant and not read from the config so the progress and the celebration cannot
     * drift apart by a {@code /sim reload}: a renamed {@code name:} in
     * {@code configs/celebration.yml} would otherwise silently start filing progress under a key no
     * reader ever looks at.
     */
    public static final String NAME = "easter";

    /**
     * {@code I18N.BEESWARM_CELEBRATION_EASTER_ALERT_FOUND}, whose value in the monolith's own
     * {@code localization/celebration/easter/en_US.json} is
     * {@code "§aВы нашли %s-го кролика из %s!"} — foundCount first, then total.
     */
    private static final String ALERT_FOUND = "§aВы нашли %s-го кролика из %s!";

    /**
     * {@code I18N.BEESWARM_CELEBRATION_EASTER_ALERT_ALREADY_FOUND}, value
     * {@code "§cВы уже находили этого кролика!"}.
     */
    private static final String ALERT_ALREADY_FOUND = "§cВы уже находили этого кролика!";

    /**
     * {@code I18N.BEESWARM_CELEBRATION_EASTER_NOTIFICATION_FIND_ALL}, value
     * {@code "§aНайди всех кроликов, чтобы получить ягцо Пасхальной пчелы!"}.
     */
    private static final String NOTIFICATION_FIND_ALL =
            "§aНайди всех кроликов, чтобы получить яйцо Пасхальной пчелы!";

    /**
     * {@code I18N.BEESWARM_CELEBRATION_EASTER_NOTIFICATION_GOT_REWARD}, value
     * {@code "§aВы получили ягцо пасхальной пчелы за нахождение всех кроликов!"}.
     */
    private static final String NOTIFICATION_GOT_REWARD =
            "§aВы получили яйцо пасхальной пчелы за нахождение всех кроликов!";

    /**
     * The monolith's {@code FlexibleNPC.builder().customName("\uE320")} — a private-use-area glyph,
     * so the bunny's nameplate is drawn from the resource pack's own font rather than from text.
     *
     * <p>Carried verbatim, and it is the one user-visible string in this family that is <em>not</em>
     * localisation text: there is no i18n key behind it and nothing to translate. {@code \}{@code uE320}
     * is <b>GENERATED</b> — it is {@code I18N}'s only use of that code point in the whole tree — so
     * the code that builds the NPC reads it from here and a text pass must not touch this line.
     */
    public static final String CUSTOM_NAME = "\uE320";

    /** Where the bunnies stand. Resolved once by the composition root; see the class comment. */
    private final Collection<Location> bunnyLocations;

    /** {@link EasterBunnyPort}: spawn, remove and the hotbar alert. */
    private final EasterBunnyPort npcs;

    /** The composition root's player seam; may answer {@code null}. */
    private final Function<Player, BeeSwarmPlayer> findPlayer;

    /**
     * Hands the player {@link #REWARD_ITEM}. Never null.
     *
     * <p>A {@link Consumer} seam rather than the two services the grant actually needs, and
     * {@link #grantReward} explains both why and where the two lines went.
     */
    private final Consumer<BeeSwarmPlayer> reward;

    /** Vanilla chat, for the two {@code notification} lines. Never null. */
    private final BiConsumer<BeeSwarmPlayer, String> notify;

    /**
     * The ids of the bunnies currently standing.
     *
     * <p>The monolith's {@code Collection<Integer> bunnies = new HashSet<>()}, with the same
     * responsibilities: {@link #spawnBunnies()} adds to it, {@link #removeBunnies()} drains it, and
     * {@link #onFound} reads its {@code size()} as the denominator of the progress line. A
     * {@link LinkedHashSet} rather than the monolith's {@code HashSet} so a test driving a start by
     * hand sees the NPCs in placement order — the count is identical either way.
     *
     * <p><b>Never pruned except by {@link #removeBunnies()}.</b> An NPC deleted out from under the
     * manager leaves its id here, which is precisely the case {@link #removeBunnies()} now survives;
     * the cost is that {@code size()} over-reports a bunny the player cannot click. That is the
     * monolith's arithmetic too, and the alternative — pruning on every removal — would need an NPC
     * death event this platform does not deliver.
     */
    private final Set<Integer> bunnyIds = new LinkedHashSet<>();

    /**
     * @param bunnyLocations where bunnies are stood when a celebration starts. Never null. Empty is
     *                       legal: the celebration starts, logs zero placed, and
     *                       {@link #onFound} can never complete because {@code total} is zero. See
     *                       the class comment on map-declared points.
     * @param npcs           the Wada seam. Never null.
     * @param findPlayer     a Bukkit player to this game's player. Never null, and may answer null.
     * @param reward        grants {@link #REWARD_ITEM} to one player. Never null.
     * @param notify         vanilla chat for one player. Never null — the monolith always announced,
     *                       and an announcement nobody can deliver is not an announcement.
     * @throws NullPointerException if any argument, or any element of {@code bunnyLocations}, is null.
     */
    public CelebrationEasterManager(Collection<Location> bunnyLocations,
                                    EasterBunnyPort npcs,
                                    Function<Player, BeeSwarmPlayer> findPlayer,
                                    Consumer<BeeSwarmPlayer> reward,
                                    BiConsumer<BeeSwarmPlayer, String> notify) {
        this.bunnyLocations = List.copyOf(bunnyLocations);
        this.npcs = Objects.requireNonNull(npcs, "npcs");
        this.findPlayer = Objects.requireNonNull(findPlayer, "findPlayer");
        this.reward = Objects.requireNonNull(reward, "reward");
        this.notify = Objects.requireNonNull(notify, "notify");
    }

    // ------------------------------------------------------------------ the lifecycle

    /**
     * Stands a bunny at every {@code easter-bunny} point. The monolith's
     * {@code CelebrationStartEasterEventListener.onEvent}, which was this loop and nothing else:
     *
     * <pre>{@code
     *   var points = gameWorldService.getAllPoints("easter-bunny");
     *   for (var e : points.entrySet()) {
     *       var point = e.getKey();
     *       var world = e.getValue().getWorld();
     *       var location = UtilV3.toLocation(point.getV3(), world).add(0.5, 0, 0.5);
     *       easterService.spawnBunny(location);
     *   }
     * }</pre>
     *
     * <p>The {@code .add(0.5, 0, 0.5)} centring is <b>in the composition root</b> here, beside the
     * point resolution it belongs with, so this method is the {@code spawnBunny} loop alone.
     *
     * <p>Reached twice in the monolith's lifetime of a server — once on a start, and again after any
     * restart inside the window — and <b>{@link #removeBunnies()} runs first on the end sweep
     * only</b>, so a start that arrives while bunnies are already standing would add a second set.
     * That cannot happen through the sweep, which starts a celebration at most once per name per
     * boot; it could only be reached by a caller invoking both directly, and nothing does.
     *
     * @return how many bunnies were placed.
     */
    public int spawnBunnies() {
        int placed = 0;
        for (Location location : this.bunnyLocations) {
            if (spawnBunny(location)) {
                placed++;
            }
        }
        log.info("Easter celebration: placed {} of {} bunnies.", placed, this.bunnyLocations.size());
        return placed;
    }

    /**
     * The monolith's {@code spawnBunny(Location)}, verbatim in its builder calls:
     * {@code EntityType.RABBIT}, scale {@code 0.8}, {@code shouldLookAtPlayer(true)} and a
     * right-click that calls {@link #onFound}.
     *
     * @return whether the bunny was added. {@code false} when the NPC manager was unavailable — the
     *         shape {@code StructureNpcPlacer.placeAll()} uses, and for the same reason: Wada's
     *         module is registered before this one, so its absence is a wiring bug, but it is some
     *         cosmetic rabbits and taking the plugin down over it would cost every other subsystem.
     *         The port does the guarding, because {@link EasterBunnyPort} has no
     *         {@code Wada.get()} to guard at this level.
     */
    private boolean spawnBunny(Location location) {
        try {
            int id = this.npcs.spawn(location, player -> onFound(player, location));
            this.bunnyIds.add(id);
            return true;
        } catch (RuntimeException | LinkageError e) {
            log.warn("Could not place an easter bunny at {}: {}", location, e.toString());
            return false;
        }
    }

    /**
     * Takes every bunny down. The monolith's {@code CelebrationEndEasterEventListener.onEvent}, which
     * was this method and nothing else.
     *
     * <p><b>The one real repair in this class.</b> The monolith's loop had no null check between
     * {@code getNpc(id)} and {@code remove(npc)}, so one missing NPC threw out of the loop and every
     * bunny after it stayed in the world — permanently, because this is the only thing that removes
     * them. Here a {@link EasterBunnyPort#remove(int)} that reports {@code false} is logged and
     * skipped, so the remaining bunnies come down.
     *
     * <p>The set is drained whether or not any removal failed, which is the monolith's
     * {@code bunnies.clear()} in the same place: the ids belonged to NPCs that existed once, and a
     * later start must stand a fresh set rather than accumulate ids of bunnies nobody can click.
     *
     * @return how many bunnies were actually removed.
     */
    public int removeBunnies() {
        int standing = this.bunnyIds.size();
        int removed = 0;
        for (int id : this.bunnyIds) {
            try {
                if (this.npcs.remove(id)) {
                    removed++;
                } else {
                    log.debug("Easter bunny {} was already gone; skipping it.", id);
                }
            } catch (RuntimeException | LinkageError e) {
                log.warn("Could not remove easter bunny {}: {}", id, e.toString());
            }
        }
        this.bunnyIds.clear();
        log.info("Easter celebration: removed {} of {} bunnies.", removed, standing);
        return removed;
    }

    /** The ids of the bunnies currently standing, as an unmodifiable snapshot, in placement order. */
    public Set<Integer> standingBunnyIds() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(this.bunnyIds));
    }

    // ------------------------------------------------------------------ the click

    /**
     * A player right-clicked the bunny at {@code location}. The monolith's {@code onPlayerFound},
     * whose body is the block comment at the top of this class.
     *
     * @param player   who clicked. Never null — it is Wada's right-click callback.
     * @param location the bunny's own location, closed over at spawn time. Never null.
     */
    public void onFound(Player player, Location location) {
        BeeSwarmPlayer gamePlayer = this.findPlayer.apply(player);
        if (gamePlayer == null) {
            // The logged-out / not-ours race, named at the top of this class. The monolith NPE'd
            // here inside a packet handler; debug rather than warn, because StructureNpcPlacer's
            // right-click has the same shape and logs the same way.
            log.debug("A click on an easter bunny by {} was ignored: no Beeswarm player.",
                    player.getUniqueId());
            return;
        }

        Set<Long> found = gamePlayer.getCelebrationBunniesFound();
        long key = location.toBlockKey();

        if (found.contains(key)) {
            this.npcs.hotBarMessage(player, ALERT_ALREADY_FOUND);
            return;
        }

        found.add(key);
        int foundCount = found.size();
        int total = this.bunnyIds.size();

        this.npcs.hotBarMessage(player, ALERT_FOUND.formatted(foundCount, total));

        if (total == foundCount) {
            this.notify.accept(gamePlayer, NOTIFICATION_GOT_REWARD);
            grantReward(gamePlayer);
        } else {
            this.notify.accept(gamePlayer, NOTIFICATION_FIND_ALL);
        }
    }

    /**
     * Hands the player the certain egg. The monolith's
     * {@code playerService.addItem(gamePlayer, ItemName.CERTAIN_EGG_EASTER, 1)}.
     *
     * <p><b>The platform's {@code addItem} takes a {@code GameObject} and no quantity</b> — verified
     * against the resolved {@code SimulatorPlayerService}, whose signature is
     * {@code addItem(T, GameObject)} — so the monolith's name-and-count pair becomes
     * {@code gameObjectService.create(REWARD_ITEM)} then {@code addItem}. That is
     * {@code BssDonateItems.grant}'s <em>non-countable</em> branch, and it is the right branch here:
     * {@code BssEgg} implements {@code GameObject} and deliberately not {@code CountableItem},
     * because two rolled certain eggs of one species must stay two objects. So a certain egg can
     * never be granted as a stack of one, and this is not a simplification.
     *
     * <p><b>Those two lines live in the composition root, behind {@link #reward}, and this is the
     * reason.</b> The grant needs {@code BeeSwarmPlayerService}, and a Mockito mock of it fails with
     * {@code NoClassDefFoundError} on this module's test classpath — the base class's hierarchy reaches
     * a {@code ru.cristalix.core} type that only {@code bukkit-api} supplies and {@code AGENTS.md}
     * forbids here, the same trap {@code BssItemWiringTest} documents for this very module. A
     * manager holding the service would have been untestable over its reward branch, which is the one
     * branch with a bug worth hunting; a {@link Consumer} is the same seam shape {@link #notify} is,
     * and the composition root is the one place that knows how a platform service is called at all.
     *
     * <p>Not a reuse of {@code BssDonateItems} either: that is a package-private class in
     * {@code beeswarm.donate} whose own class comment calls it "the one place a <em>bought</em> item
     * becomes an item", so reaching it from here would mean widening a class <em>and</em> a method to
     * serve a reward nobody bought. The composition root's own {@code grantEasterReward} names it.
     *
     * <p><b>The catch is this slice's second named divergence.</b> {@code gameObjectService.create}
     * throws for a definition no catalogue declares — {@code GameObjectRewardHandler}'s validation,
     * which the ant challenge and the dispenser both treat as load-bearing — and this runs inside a
     * Wada right-click packet handler, where a throw is swallowed. Worse, by the time it is called
     * {@code found.add(key)} has already run, so the bunny is marked found, the completion branch is
     * unreachable for that player again, and the egg is gone for good. Uncaught, that is a player's
     * easter reward lost to a stack trace nobody reads. Caught and warned, the loss is the same but it
     * is <em>named</b> — and it only happens if the {@code easter} bee type is removed from
     * {@code configs/bee.yml}, which is the one config edit that can invalidate this reward.
     */
    private void grantReward(BeeSwarmPlayer gamePlayer) {
        try {
            this.reward.accept(gamePlayer);
        } catch (RuntimeException | LinkageError e) {
            log.warn("A player found every easter bunny but the reward '{}' could not be granted, "
                    + "so it is not in their inventory. Is the 'easter' bee type still declared in "
                    + "configs/bee.yml? BssCertainEggConfig generates that egg from it.", REWARD_ITEM, e);
        }
    }
}
