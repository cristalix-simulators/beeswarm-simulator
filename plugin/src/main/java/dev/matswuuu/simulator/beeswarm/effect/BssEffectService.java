package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.beeswarm.util.SafeScheduler;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Starting, stacking, refreshing and expiring a player's effects. The monolith's
 * {@code EffectService} + {@code EffectScheduled}, minus the Spring event bus and the payload.
 *
 * <h2>What the monolith did that is not here</h2>
 *
 * <ul>
 *   <li><b>{@code EffectStartEvent} / {@code EffectEndEvent}.</b> The monolith published a Spring
 *       event for every start and end, and eleven listeners subscribed across three families —
 *       {@code FieldEffectManager}'s two (which sent {@code bss:field-boost-add} /
 *       {@code bss:field-boost-remove}), {@code EffectService}'s own three, and the ability,
 *       mark, flame and booster listeners. This port has no event bus, so the two halves of the
 *       monolith's {@code EffectService} that were <em>not</em> the event handlers are transcribed
 *       here and the eleven listeners are each either ported as a direct call
 *       ({@link BssFieldEffectService}) or named as absent. The
 *       {@code EffectsUpdatePayload} on {@code MessageChannel.EFFECT_UPDATE} is one of the absent
 *       ones: {@code BssChannel} is frozen, {@code mod-ui/hud/effect/} is client code this project
 *       does not build, and the {@code mod} module is a twelve-line entrypoint that sends nothing.
 *       <b>No channel was added.</b></li>
 *   <li><b>{@code EffectService.onModLoaded}.</b> Its one job was
 *       {@code removeIf(e -> e.getValue().isEnded())} plus replaying the global effects, and it is
 *       at {@link BssEffectMap#removeEnded(long)} and {@link #restore} instead — see those for
 *       where each half lives on this platform.</li>
 *   <li><b>{@code addGlobalEffect} / {@code removeGlobalEffect}.</b> Their only three callers were
 *       {@code DraughtPhenomenonHandler}, {@code RainPhenomenonHandler} and
 *       {@code SnowPhenomenonHandler}, all in {@code phenomenon/}. Shipping a global registry whose
 *       only readers were three classes that did not exist would be a component nothing could reach,
 *       so the pair was <b>not</b> ported — and the phenomenon system has since been removed outright,
 *       so those three readers are now permanently gone rather than pending. The pair stays
 *       unported: there is no producer left to fill a registry. The same reason
 *       {@code EffectProperties} (the monolith's config-shaped effect, which only the three
 *       phenomenon configurations used) is not ported either, and those configurations are deleted
 *       with the rest of {@code phenomenon/}.</li>
 * </ul>
 *
 * <h2>The clock is injected, and that is the whole seam</h2>
 *
 * <p>The monolith read {@code System.currentTimeMillis()} inside {@code EffectContainer.resetTime()}
 * and {@code isEnded()}, so a 900-second effect could only be proved by waiting 900 seconds — or,
 * in practice, not proved at all. Here the instant comes from the {@code LongSupplier} this class is
 * built with: production passes {@link System#currentTimeMillis}, and a test passes a mutable one
 * and drives expiry deterministically. It is stated plainly because it is a real departure from the
 * monolith's shape, and {@link BssEffectContainer} takes its clock as a parameter for the same
 * reason.
 *
 * <h2>Every mutation drops the player's stat cache, and that is load-bearing</h2>
 *
 * <p>{@code SimulatorPlayer.getStatValue} <b>caches</b> its composed value
 * ({@code statValueCache.get(name)}, then {@code return it} — read off the resolved jar with
 * {@code javap -c}). An effect that starts or ends without dropping the cache would leave the
 * player reading the pre-effect number until something else happened to miss, which is the exact
 * failure {@link dev.matswuuu.simulator.beeswarm.item.BssEquipment} documents for equipping. So
 * every add, every removal and every expiry invalidates — <b>after</b> the mutation, never before,
 * or the next read would repopulate the cache with the pre-change value.
 *
 * <h2>Enrichment happens on start, and it writes</h2>
 *
 * <p>{@link StatService#enrich} fills {@code displayName} and {@code textureDisplay} on a
 * {@link dev.matswuuu.simulator.stat.Stat}, and {@code Stat.getWithName()} renders them — an
 * un-enriched stat reads as the literal string {@code "null +800"}, which is not cosmetic but a
 * blank line on a stat screen. It runs over {@link BssEffectContainer#allStats()} (not
 * {@link BssEffectContainer#getStats()}), because a field container's per-field buffs need it too
 * and {@code getStats()} is empty for those.
 *
 * <p>This is safe <b>because the container owns its stats</b>: {@link BssEffect#toContainer()} takes
 * a {@link dev.matswuuu.simulator.stat.Stat#copy()} of every buff, so enrichment touches the
 * running effect and not the ability definition every other player reads from. A caller that
 * hand-builds a container out of a shared {@code Stat} has given away that ownership and will see
 * its definition enriched — which is harmless but means the copy was pointless.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>It reads and writes {@link BeeSwarmPlayer}'s effect map and calls
 * {@code invalidateStatCache()}, so it belongs on the tick. The scheduled form is
 * {@link #expireAllOnline()}, and it <b>must</b> go through
 * {@link SafeScheduler#scheduleRepeating}: Bukkit permanently cancels a repeating task the first
 * time it throws, without a warning, and an effect loop that died silently would leave every buff
 * in the game frozen at whatever it was when it died. Never schedule it from the injected
 * {@code executor}, which is a virtual-thread pool for I/O and database writes.
 */
@Slf4j
public class BssEffectService {

    /**
     * The task's name in a {@code SafeScheduler} log line. Specific enough to find in a wall of
     * server output, which is the only thing that name is for.
     */
    public static final String TASK_NAME = "beeswarm-effect-expiry";

    /**
     * Once a second, which is the monolith's {@code @Scheduled(fixedRate = 1, timeUnit =
     * TimeUnit.SECONDS)} on both {@code EffectService.updateGlobalEffects} and
     * {@code EffectScheduled.checkEnd}.
     *
     * <p>It is also the size of the window in which a container that has just ended still
     * contributes: {@link BssEffectMap#activeStats()} does not filter on time, because the stat
     * provider it feeds is built in {@link BeeSwarmPlayer}'s constructor and has nowhere to be told
     * what time it is. At one second that is a bonus that outlives its duration by under a second.
     * Setting this to {@code 1} removes the window at the cost of walking every online player's
     * effect map every tick; the monolith's own resolution was a second, and its was worse — it
     * wrote the bonus into the player's own stat object and never took it back until logout.
     */
    public static final long EXPIRY_PERIOD_TICKS = 20L;

    private final StatService statService;
    private final LongSupplier clock;
    private final Supplier<Collection<BeeSwarmPlayer>> onlinePlayers;

    /**
     * @param statService required: without it an effect's stat is never enriched, so every bonus it
     *                    grants renders as {@code "null +800"} on a stat screen. Required for the
     *                    same reason {@code BssSpecialItemHandler}'s bridge is.
     * @param clock       the wall clock; {@link System#currentTimeMillis} in production and a
     *                    mutable one in a test. See the class comment.
     * @param onlinePlayers who to expire. A supplier rather than a service because the platform's
     *                    {@code SimulatorPlayerService} has <b>no online-player accessor</b> —
     *                    verified with {@code javap} against the resolved jar, where its public
     *                    surface is {@code addItem}/{@code takeItem}/{@code takeItemsByIds}/
     *                    {@code hasEnoughItems}/{@code addItems}/{@code takeItems}/
     *                    {@code getResources}/{@code initializeInventory}. The composition root is
     *                    the only place that knows how a player is enumerated, and it hands a method
     *                    reference for the reason
     *                    {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemHandler}'s
     *                    {@code bukkitPlayerLookup} exists: a test supplies a fixed list and four of
     *                    five special-item kinds become testable without standing a server up.
     */
    public BssEffectService(StatService statService,
                            LongSupplier clock,
                            Supplier<Collection<BeeSwarmPlayer>> onlinePlayers) {
        this.statService = Objects.requireNonNull(statService, "statService");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.onlinePlayers = Objects.requireNonNull(onlinePlayers, "onlinePlayers");
    }

    // ------------------------------------------------------------------ start and stop

    /**
     * Starts {@code container} on {@code player}: enriches its stats, refreshes the same-texture
     * containers when it is a restoring-duration effect, puts it in the map and drops the stat cache.
     *
     * <p>The monolith's {@code EffectService.startEffect} + {@code EffectStartEvent} pair. The order
     * below is fixed and each step earns its place:
     *
     * <ol>
     *   <li><b>Begin the clock.</b> On a freshly built container only; a restored one keeps the
     *       window it had, or every login would be a new duration.</li>
     *   <li><b>The stack cap.</b> {@code !isUnbounded() && get(effectId).size() >= maxAmount} — the
     *       monolith's {@code event.setCancelled(maxAmount != -1 && effects.size() >= maxAmount)},
     *       and {@code false} here is the same refusal its cancellation was.</li>
     *   <li><b>The restoring-duration refresh</b>, <em>before</em> the put. The monolith did it in a
     *       second event handler whose order relative to the handler that did the {@code put} was
     *       whatever Spring decided, so a fresh container could be caught by its own refresh; doing
     *       it here first makes the set it refreshes exactly the ones that were already running.</li>
     *   <li><b>Enrich</b>, so nothing renders as {@code "null +800"}.</li>
     *   <li><b>Put, then invalidate.</b> In that order — invalidating first would let the next
     *       read repopulate the cache with the pre-effect value.</li>
     * </ol>
     *
     * @return whether the effect started; {@code false} means the stack was full and nothing changed
     */
    public boolean start(BeeSwarmPlayer player, BssEffectContainer container) {
        Objects.requireNonNull(container, "container");
        String effectId = Objects.requireNonNull(container.getEffectId(),
                "An effect container with a null effectId cannot be put in the map: it would key "
                        + "on null and silently collide with every other one. Build it with "
                        + "BssEffect.toContainer(), which copies the effect's @NotBlank id.");

        if (!container.isUnbounded() && player.getEffects().get(effectId).size() >= container.getMaxAmount()) {
            log.debug("Player {} cannot start '{}': {} of {} already running.", player.getId(), effectId,
                    player.getEffects().get(effectId).size(), container.getMaxAmount());
            return false;
        }

        long now = clock.getAsLong();
        if (container.getEnd() == 0L) {
            container.begin(now);
        }

        if (container.isRestoringDuration()) {
            refreshSimilar(player, container, now);
        }

        container.allStats().forEach(statService::enrich);
        player.getEffects().put(container);
        player.invalidateStatCache();
        log.debug("Started effect '{}' ({}) for player {} until {}.", effectId, container.classifier(),
                player.getId(), container.getEnd());
        return true;
    }

    /**
     * The monolith's {@code getSimilarContainers(user, texture)} + {@code resetTime()} loop: every
     * running container with the same {@link BssEffectContainer#getTexture()} gets its window
     * restarted from {@code now}.
     *
     * <p>The monolith then also notified the client of the container closest to expiring, which is
     * the HUD's business and is gone with the HUD.
     *
     * <p>Matching on texture and not on effect id is the monolith's and it is not a detail: for a
     * field effect all of {@code dice-boost}'s containers share one id but carry
     * {@code field + "_field"} textures, so a second dice on the sunflower field refreshes the one
     * on the sunflower field and leaves the clover's alone. See {@link BssFieldEffect}.
     */
    private void refreshSimilar(BeeSwarmPlayer player, BssEffectContainer container, long now) {
        for (BssEffectContainer running : player.getEffects().values()) {
            if (running.getId().equals(container.getId())) {
                continue;
            }
            if (container.getTexture().equals(running.getTexture())) {
                running.extend(now);
            }
        }
    }

    /**
     * Stops one running container. The monolith's {@code EffectService.stopEffect}, whose two halves
     * are the removal and the client payload — only the first is here.
     *
     * @return whether it was running; {@code false} means nothing changed and the cache was left
     *         alone
     */
    public boolean stop(BeeSwarmPlayer player, BssEffectContainer container) {
        if (!player.getEffects().remove(container)) {
            return false;
        }
        player.invalidateStatCache();
        log.debug("Stopped effect '{}' for player {}.", container.getEffectId(), player.getId());
        return true;
    }

    /**
     * Stops every running container for {@code effectId} and returns how many went.
     *
     * <p>The monolith's two identical three-line blocks —
     * {@code PlayerUseBoostItemListener}'s
     * {@code for (var effect : userEffects.get(itemName)) effectService.stopEffect(...)} and
     * {@code FieldEffectManager.execute}'s — over a {@link java.util.Set#copyOf} snapshot. Both used
     * {@code Set.copyOf} for the reason {@link BssEffectMap#values()} returns a fresh list: the
     * removal happens while iterating.
     */
    public int stopAll(BeeSwarmPlayer player, String effectId) {
        List<BssEffectContainer> running = List.copyOf(player.getEffects().get(effectId));
        int stopped = 0;
        for (BssEffectContainer container : running) {
            if (stop(player, container)) {
                stopped++;
            }
        }
        return stopped;
    }

    // ------------------------------------------------------------------ expiry

    /**
     * Drops every container of {@code player} whose window has closed, and invalidates the cache if
     * anything went. The monolith's {@code EffectScheduled.checkEnd}, whole:
     *
     * <pre>{@code
     *     for (var effect : effects) {
     *         if (!effect.isTickable()) continue;
     *         if (effect.isEnded()) effectService.stopEffect(gamePlayer, effect);
     *     }
     * }</pre>
     *
     * <p>Iterating {@link BssEffectMap#values()} — a fresh list — is what lets the removal happen
     * in the same pass.
     *
     * @return how many containers expired
     */
    public int expireEnded(BeeSwarmPlayer player) {
        long now = clock.getAsLong();
        List<BssEffectContainer> ended = player.getEffects().values().stream()
                .filter(container -> container.isTickable())
                .filter(container -> container.isEnded(now))
                .toList();
        for (BssEffectContainer container : ended) {
            player.getEffects().remove(container);
        }
        // One invalidation for the whole batch, and only when the batch is non-empty: a drop of an
        // empty cache every second for every online player is pure overhead.
        if (!ended.isEmpty()) {
            player.invalidateStatCache();
            log.debug("Expired {} effect(s) for player {}.", ended.size(), player.getId());
        }
        return ended.size();
    }

    /**
     * The body of the scheduled task: {@link #expireEnded} for every online player.
     *
     * <p>Per-player isolation is {@link SafeScheduler}'s job, not this method's — one player's
     * malformed container is caught by the guard and logged, and every other player is still
     * expired. Nothing here catches per player, deliberately: a blanket {@code try/catch} would hide
     * a defect behind a log line in exactly the place this project keeps being bitten.
     */
    public int expireAllOnline() {
        int expired = 0;
        for (BeeSwarmPlayer player : onlinePlayers.get()) {
            if (player == null) {
                continue;
            }
            expired += expireEnded(player);
        }
        return expired;
    }

    // ------------------------------------------------------------------ login

    /**
     * The login half of the monolith's {@code EffectService.onModLoaded}, for a path that has no
     * service instance to hand.
     *
     * <p>The monolith did two things on mod load: {@code removeIf(isEnded)} — the stale-save guard,
     * see {@link BssEffectMap#removeEnded(long)} — and re-fired {@code EffectStartEvent} for
     * anything that was not already a global effect. There is nothing to re-fire here: the
     * container's <em>effect</em> is a running {@link BssEffectContainer}, not a definition, so its
     * buffs are already the ones {@link #start} enriched and they need no second application.
     *
     * <p>So this is the stale-save guard and a cache drop, in that order — invalidate <b>after</b>,
     * because a fresh player has an empty cache anyway and the point is to be sure nothing repopulated
     * it from the pre-prune map.
     *
     * <p>Called from {@link dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument}
     * rather than from {@code SimulatorPlayerInitializer.initializeData}, because a document's
     * {@code read()} is where the containers are installed in the first place and pruning there
     * means a stale container is never in the map at all.
     *
     * @return how many were dropped
     */
    public static int restore(BeeSwarmPlayer player, long now) {
        int dropped = player.getEffects().removeEnded(now);
        if (dropped > 0) {
            player.invalidateStatCache();
        }
        return dropped;
    }
}