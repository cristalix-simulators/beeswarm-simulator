package dev.matswuuu.simulator.beeswarm.token;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.V3;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Every live token, and the two ways one stops existing. The monolith's
 * {@code dev.matswuuu.beeswarm.entity.token.TokenService}, minus the Spring event bus and minus the
 * one of its seven methods that has no reader on this platform.
 *
 * <h2>The seven methods of the monolith, one at a time</h2>
 *
 * <table border="1">
 *   <caption>{@code TokenService}</caption>
 *   <tr><th>monolith</th><th>here</th></tr>
 *   <tr><td>{@code spawnToken(AbstractToken, int)}</td><td>{@link #spawn}</td></tr>
 *   <tr><td>{@code getActiveTokens(User, Predicate)}</td><td>{@link #activeTokens}</td></tr>
 *   <tr><td>{@code collect(User, Collection)}</td><td>{@link #collect}</td></tr>
 *   <tr><td>{@code collectAll(User)}</td><td>{@link #collectAll}</td></tr>
 *   <tr><td>{@code removeClientTokens(User, Collection)}</td><td>{@link #removeClientTokens}</td></tr>
 *   <tr><td>{@code tick()}</td><td>{@link #tick}</td></tr>
 *   <tr><td>{@code onUserCollectToken(UserCollectTokenEvent)}</td>
 *       <td><b>excluded</b> — quest progress, and {@code quest/} is frozen</td></tr>
 * </table>
 *
 * <p><b>{@code collect} and {@code tick} return instead of publishing.</b> See {@link CollectedToken}
 * for the whole argument; the short version is that the monolith fired
 * {@code UserCollectTokenEvent} and sixteen listeners each began with an {@code instanceof} check,
 * and there is no bus here to fire into and no listener to receive it. Returning the collection is
 * the same information with a compile-time consumer.
 *
 * <h2>{@code onUserCollectToken} is the one exclusion, and it is a quest problem</h2>
 *
 * <p>That method was the monolith's own {@code @GenericEventHandler} on {@code
 * UserCollectTokenEvent}, and its body was two {@code UserCompleteTaskEvent}s:
 * {@code (COLLECT_ABILITY, token.getName(), 1L)} and {@code (COLLECT_ABILITY, EMPTY_KEY, 1L)} — a
 * per-ability count and a total. Neither has a producer here: {@code
 * CollectionProgressBridge}'s class comment is the long argument that {@code ResourceRequirement} reads
 * a <em>balance</em> and that this platform has no {@code COLLECT_ABILITY} resource, and
 * {@code configs/README.md}'s badge section already records {@code COLLECT_ABILITY} as one of the nine
 * badge requirements with no producer. {@code quest/} is frozen for this slice in any case, and
 * inventing a {@code abilities-collected} resource would be inventing a balance number.
 *
 * <h2>Nothing schedules {@link #tick}, and that is the deliberate finding</h2>
 *
 * <p>No token is ever spawned on this platform: {@code ServerBeeAbilityHandler} is not registered and
 * cannot be, because four of the seven steps in its {@code getToken} have no input here — the
 * {@code AbilityType} derivation needs {@code User.getTargetMobs()} and "which field is the player
 * standing in", the passability scan needs the NMS {@code World}, and the ability slots come from the
 * un-ported {@code beeType.yml}. A 1.25&nbsp;Hz sweep over a map that is always empty is a Bukkit task
 * that can never do anything, and {@code BeeAbilityHandler}'s class comment is explicit that a token
 * nothing collects is worse than no token at all. So the sweep is not scheduled, and the slice that
 * registers the handler schedules it through {@code SafeScheduler} in the same commit, where the
 * reason it exists is visible next to the producer.
 *
 * <h2>The registry is keyed by id, and is a {@code LinkedHashMap}</h2>
 *
 * <p>The monolith's was {@code Map<AbstractToken, Integer>} — a {@code ConcurrentHashMap} keyed by an
 * object with no {@code equals}, so identity hashing — while the client half keyed by UUID and put
 * that UUID on the wire. The id is the one thing both halves agreed on.
 *
 * <p>Concurrent bought nothing: {@code tick} was the only mutator and Spring's scheduler ran it on one
 * thread, which is also why this class is main-thread-only like everything else in this repository. A
 * {@code LinkedHashMap} is used instead so iteration order is spawn order; the monolith's was hash
 * order and {@code getActiveTokens} already returned a {@code Collectors.toSet()} {@code HashSet}, so
 * nothing depended on it. A test can now say <em>which</em> of two tokens was collected.
 *
 * <h2>What the monolith got wrong that this does not repeat</h2>
 *
 * <ul>
 *   <li><b>A bee index that no longer resolves no longer throws.</b> The monolith's {@code tick} and
 *       {@code collect} both did {@code user.getBees().get(beeIndex)} — an {@code ArrayList} index that
 *       throws for an index past the end — from inside the tick, where the exception aborted the rest of
 *       the pass. See {@link CollectedToken}.</li>
 *   <li><b>{@link #collect} trusts its caller's collection, exactly as the monolith did.</b> A token
 *       that is not in the registry is skipped, which is how a double collection is refused rather
 *       than paid twice, but {@link BssToken#canCollect(UUID)} is not re-checked: the monolith did not
 *       either, because both of its callers fed this from {@link #activeTokens}, which had already
 *       filtered.</li>
 *   <li><b>A candidate naming a player who has logged out costs that token, not the tick.</b> The
 *       monolith's {@code tick} reached the player through {@code GamePlayerUtil.getGamePlayer(id)} and
 *       dereferenced whatever came back.</li>
 * </ul>
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>{@link #tick} intersects a player standing somewhere, and the candidates it is handed carry a
 * {@link Player}'s position, so building them is Bukkit work. The scheduled form belongs on the tick and
 * must go through {@code SafeScheduler}: Bukkit permanently cancels a repeating task the first time it
 * throws, so a token sweep that died silently would leave every ability token in the world with
 * nothing collecting them. Never from the injected {@code executor}, which is a virtual-thread pool
 * for I/O and database writes.
 */
@Slf4j
public class TokenService {

    /**
     * The monolith's {@code private static final long TICK_RATE = 25L}, the {@code fixedRate} of its
     * {@code @Scheduled} sweep — twenty-five ticks, or 1.25 seconds.
     *
     * <p>Recorded for the slice that schedules the sweep and pinned by a test so it cannot drift while
     * nothing reads it. Nothing reads it today; see the class comment.
     */
    public static final long TICK_PERIOD_TICKS = 25L;

    private final Map<UUID, ActiveToken> active = new LinkedHashMap<>();
    private final MessageService messageService;
    private final Function<UUID, Player> bukkitPlayerLookup;
    private final Function<UUID, BeeSwarmPlayer> playerLookup;

    /**
     * @param messageService     required. Without it {@link #removeClientTokens} cannot tell a client
     *                           anything, and the triangulation path would consume a token and leave
     *                           the client drawing it for the rest of its fifteen seconds. Required for
     *                           the same reason {@code BssSpecialItemHandler}'s bridge is: a collection
     *                           that banks something nothing can report is a green build and a bug.
     * @param bukkitPlayerLookup how a player id becomes the Bukkit {@link Player} a message is sent
     *                           to.
     * @param playerLookup       how a player id becomes the {@link BeeSwarmPlayer} {@link #tick}
     *                           collects for. Both of these are functions rather than direct calls
     *                           because the composition root is the only place that knows how a player
     *                           is resolved, and {@code Bukkit::getPlayer} and
     *                           {@code SimulatorPlayer.get} both need a live server — the argument
     *                           {@code ServerBeeGatherHandler}'s and {@code HiveManager}'s own seams
     *                           make. A test supplies fixed answers, which is what lets a token be
     *                           collected without standing a server up.
     */
    public TokenService(MessageService messageService,
                        Function<UUID, Player> bukkitPlayerLookup,
                        Function<UUID, BeeSwarmPlayer> playerLookup) {
        this.messageService = Objects.requireNonNull(messageService, "messageService");
        this.bukkitPlayerLookup = Objects.requireNonNull(bukkitPlayerLookup, "bukkitPlayerLookup");
        this.playerLookup = Objects.requireNonNull(playerLookup, "playerLookup");
    }

    // ------------------------------------------------------------------ registry

    /**
     * Puts a token in the world. The monolith's {@code spawnToken}, plus the {@code tokenSpawned} stamp
     * {@code ServerBeeAbilityHandler.spawnToken} set alongside it.
     *
     * <p>{@code tokenSpawned} has no equivalent here because a {@link BssToken} is built at the moment
     * it spawns; see {@link BssToken}'s class comment. Everything else is the same: the token is
     * registered under its id against the roster index of the bee that produced it.
     *
     * @return the {@link ActiveToken} this replaced, or {@code null}. The monolith's {@code active.put}
     *         returned nothing, so a replacement was invisible — one token quietly shadowing another
     *         for the same bee. This is where a caller finds out.
     */
    public ActiveToken spawn(BssToken token, int beeIndex) {
        Objects.requireNonNull(token, "token");
        return this.active.put(token.getId(), new ActiveToken(token, beeIndex));
    }

    /** How many tokens are in the world. */
    public int size() {
        return this.active.size();
    }

    /** The token with this id, or {@code null}. The client half's {@code TokenService.getToken}. */
    public BssToken byId(UUID id) {
        ActiveToken entry = this.active.get(id);
        return entry == null ? null : entry.token();
    }

    /**
     * Every live token, in spawn order, as a snapshot. The caller cannot remove from the registry
     * through it, and {@link #tick} iterates a copy for the same reason the monolith iterated a
     * {@code ConcurrentHashMap}'s weakly-consistent view.
     */
    public Collection<BssToken> all() {
        List<BssToken> tokens = new ArrayList<>(this.active.size());
        for (ActiveToken entry : this.active.values()) {
            tokens.add(entry.token());
        }
        return Collections.unmodifiableList(tokens);
    }

    /**
     * Every live token {@code playerId} may collect, passing {@code filter}. The monolith's
     * {@code getActiveTokens}, whole:
     *
     * <pre>{@code
     *     return active.keySet().stream()
     *             .filter(token -> token.canCollect(playerId))
     *             .filter(filter)
     *             .collect(Collectors.toSet());
     * }</pre>
     *
     * <p>Both filters and the {@code Set} answer. A {@code null} filter is accepted and matches
     * everything, which is what {@code collectAll} passed ({@code _ -> true}); the monolith could not
     * accept one because its parameter was typed.
     */
    public Set<BssToken> activeTokens(UUID playerId, Predicate<BssToken> filter) {
        Set<BssToken> tokens = new LinkedHashSet<>();
        for (ActiveToken entry : this.active.values()) {
            BssToken token = entry.token();
            if (!token.canCollect(playerId)) {
                continue;
            }
            if (filter != null && !filter.test(token)) {
                continue;
            }
            tokens.add(token);
        }
        return Collections.unmodifiableSet(tokens);
    }

    // ------------------------------------------------------------------ collection

    /**
     * Consumes {@code tokens} and reports what {@code player} actually got. The monolith's
     * {@code collect}, whole:
     *
     * <pre>{@code
     *     for (var token : tokens) {
     *         var beeIndex = active.remove(token);
     *         if (beeIndex == null) continue;
     *         if (token instanceof TokenLink) continue;
     *         if (!(token instanceof AbstractAbility)) continue;
     *         ...
     *         new UserCollectTokenEvent<>(gamePlayer, token, bee, flowerBlock).callEvent();
     *     }
     * }</pre>
     *
     * <p><b>Removal first, and that ordering is load-bearing.</b> A token leaves the world whether or
     * not anything is done with it, so a token nobody can act on — a {@code token-link}, whose listener
     * had already run by the time it got here — still disappears. That is the monolith's behaviour and
     * the reason a triangulation does not leave the tokens it ate still standing in the field.
     *
     * <p><b>The {@code token-link} skip is load-bearing too, and it is not the same as the sweep's.</b>
     * {@code GamePlayerCollectLinkTokenListener} called {@code tokenService.collectAll(user)} from
     * inside its own {@code UserCollectTokenEvent} handler, i.e. <em>after</em> {@code collect} had
     * already consumed the link and fired the event. Re-entering {@code collect} with that link in the
     * collection would find nothing to remove, so the two {@code instanceof} lines were belt to that
     * braces. {@link #tick} has no such pair and {@link BssToken#isAbilityToken()} is where the
     * monolith's {@code instanceof AbstractAbility} became a flag.
     *
     * @return one {@link CollectedToken} per token that was in the registry and is an ability token,
     *         in the order of {@code tokens}. A token not in the registry, and a {@code token-link},
     *         are both consumed-or-ignored and produce nothing.
     */
    public List<CollectedToken> collect(BeeSwarmPlayer player, Collection<BssToken> tokens) {
        Objects.requireNonNull(player, "player");
        List<CollectedToken> collected = new ArrayList<>();
        if (tokens == null) {
            return collected;
        }
        for (BssToken token : tokens) {
            if (token == null) {
                continue;
            }
            ActiveToken entry = this.active.remove(token.getId());
            if (entry == null) {
                continue;
            }
            if (!token.isAbilityToken()) {
                continue;
            }
            collected.add(new CollectedToken(player, token, entry.beeIndex(),
                    beeAt(player, entry.beeIndex())));
        }
        return collected;
    }

    /**
     * {@link #collect} over {@link #activeTokens}(player, null) — the monolith's {@code collectAll},
     * which was {@code collect(gamePlayer, getActiveTokens(gamePlayer, _ -> true))}.
     *
     * <p>This is the {@code token-link} path: collecting a link collects everything else the player
     * can see. It does not collect the link <em>itself</em>, because by the time a caller reaches this
     * the link has already been consumed — {@link #collect} removed it before the listener ran. See
     * {@link #collect}.
     */
    public List<CollectedToken> collectAll(BeeSwarmPlayer player) {
        return collect(player, activeTokens(player.getId(), null));
    }

    /**
     * Tells one player's client to stop drawing {@code tokens}. The monolith's
     * {@code removeClientTokens}, whole:
     *
     * <pre>{@code
     *     var ids = tokens.stream().map(AbstractToken::getId).collect(Collectors.toSet());
     *     messageService.send(gamePlayer.getPlayer(), MessageChannel.TOKENS_REMOVE,
     *             new TokensRemovePayload(ids), JsonMessageSerializer.class);
     * }</pre>
     *
     * <p>One player, not a broadcast: the tokens carry an owner and the monolith sent to
     * {@code gamePlayer.getPlayer()}. The channel is the frozen
     * {@link BssChannel#TOKENS_REMOVE} — {@code "bss:tokens-remove"} — and <b>no channel was
     * added</b>; see {@link TokensRemovePayload}.
     *
     * <p><b>Neither {@link #tick} nor {@link #collect} sends this</b>, and that is the monolith's
     * asymmetry rather than an omission: a proximity collection needs no message because the client's
     * own {@code TokenService} ran the same intersection and played {@code collect} itself. Only
     * triangulation — tokens inside a triangle, with no player standing in them — had to be told.
     * {@code TriangulationManagerImpl} was the single caller and it called this <em>alongside</em> its
     * {@code collect}; that is where this is called from here.
     *
     * <p><b>An absent Bukkit player is a log line, not a send and not a throw.</b> The monolith would
     * have thrown out of {@code getPlayer()}. The tokens are already consumed by the time this runs, so
     * a player who quits between the two loses nothing but an animation on a connection that is gone,
     * and this repository's rule is that a logged-out race costs a line rather than the tick — the same
     * one {@code ServerBeeHiveHandler.makeHoney} drops for the same reason.
     */
    public void removeClientTokens(BeeSwarmPlayer player, Collection<BssToken> tokens) {
        Objects.requireNonNull(player, "player");
        if (tokens == null || tokens.isEmpty()) {
            return;
        }
        Player bukkit = this.bukkitPlayerLookup.apply(player.getId());
        if (bukkit == null) {
            log.debug("Player {} consumed {} token(s) and has no Bukkit player, so the client was not "
                            + "told to stop drawing them. They are consumed either way.",
                    player.getId(), tokens.size());
            return;
        }
        Set<UUID> ids = new LinkedHashSet<>();
        for (BssToken token : tokens) {
            if (token != null) {
                ids.add(token.getId());
            }
        }
        this.messageService.send(bukkit, BssChannel.TOKENS_REMOVE, new TokensRemovePayload(ids),
                JsonMessageSerializer.class);
    }

    // ------------------------------------------------------------------ the sweep

    /**
     * One pass: drop what has expired, then hand every survivor to a candidate standing in it. The
     * monolith's {@code tick}, whole, in its order.
     *
     * <pre>{@code
     *     if (active.isEmpty()) return;
     *     ... build playersByWorld ...
     *     for (var e : active.entrySet()) {
     *         var token = e.getKey();
     *         if (token.isExpired()) { iterator.remove(); continue; }
     *         var gamePlayer = getNearestPlayer(token, playersByWorld);
     *         if (gamePlayer != null) {
     *             iterator.remove();
     *             ...
     *             schedulerService.runTask(() -> new UserCollectTokenEvent<>(...).callEvent());
     *         }
     *     }
     * }</pre>
     *
     * <p>Four things to be exact about:
     *
     * <ul>
     *   <li><b>Expiry is checked before collection</b>, so a token that timed out on this tick is gone
     *       rather than collected. Same order, and the order is what makes a stale token uncollectable
     *       the instant it expires.</li>
     *   <li><b>The event was posted to the next tick</b> by {@code SchedulerService.runTask}, so a
     *       listener mutating the registry ran outside the iteration. Here the removals happen inline
     *       over a copy and the result is <b>returned</b>, so applying it is the caller's decision and
     *       the reentrancy the post was buying is not reintroduced.</li>
     *   <li><b>A {@code token-link} IS collected by the sweep</b>, and that is deliberate and not the
     *       same as {@link #collect}. The monolith's tick had no {@code instanceof} pair, so a link the
     *       server noticed fired {@code UserCollectTokenEvent<TokenLink>} and the listener ran
     *       {@code collectAll}. Skipping links here would break that: a link the client noticed and
     *       the server did not would never collect anything, and the tokens it was drawn to connect
     *       would sit in the field until they expired.</li>
     *   <li><b>One candidate wins</b> per token — the first in {@code candidates} order that is in the
     *       token's world and intersecting it. The monolith iterated a {@code ConcurrentHashMap} and a
     *       {@code List} of online players, so "first" was hash order there and is the caller's order
     *       here. Two players in one token is a client problem, and the monolith had the same
     *       last-writer-loses behaviour.</li>
     * </ul>
     *
     * @param now        the wall clock. A parameter so a fifteen-second lifetime can be proved rather
     *                   than waited out — the monolith read {@code System.currentTimeMillis()} inside
     *                   {@code isExpired()} and could not.
     * @param candidates who is standing where, right now. A snapshot, not a live view: the caller
     *                   reads Bukkit positions before calling and nothing here re-reads them, so a
     *                   player who moves during the pass is judged on where they were. {@code null} or
     *                   empty is an expiry-only pass, which is what {@code if (active.isEmpty()) return}
     *                   short-circuited in the monolith.
     */
    public TickResult tick(long now, Collection<Candidate> candidates) {
        if (this.active.isEmpty()) {
            return new TickResult(0, List.of());
        }

        int expired = 0;
        List<CollectedToken> collected = new ArrayList<>();
        for (ActiveToken entry : List.copyOf(this.active.values())) {
            BssToken token = entry.token();
            if (token.isExpired(now)) {
                if (this.active.remove(token.getId()) != null) {
                    expired++;
                }
                continue;
            }
            Candidate collector = firstCandidateFor(token, candidates);
            if (collector == null) {
                continue;
            }
            ActiveToken removed = this.active.remove(token.getId());
            if (removed == null) {
                continue;
            }
            BeeSwarmPlayer player = this.playerLookup.apply(collector.playerId());
            if (player == null) {
                // The candidate said this player was standing here and the player is not in the
                // registry: a logged-out race between the caller building the candidates and this
                // line. The token is consumed either way - it was in the world and it was taken - and
                // nothing is reported, because there is no player to have collected it.
                log.debug("Token {} at {} was reached by a candidate naming player {}, who is not "
                                + "loaded; it was consumed and nothing was collected.",
                        token.getId(), token.position(), collector.playerId());
                continue;
            }
            collected.add(new CollectedToken(player, token, removed.beeIndex(),
                    beeAt(player, removed.beeIndex())));
        }
        return new TickResult(expired, collected);
    }

    /**
     * The monolith's {@code getNearestPlayer} + {@code getIntersectedPlayer}, flattened.
     *
     * <p>Its two steps were: if the token named any players, resolve those and keep the ones in the
     * token's world; otherwise take every online player in the token's world. Then intersect. Both
     * halves reduce to "a candidate who may collect it, in its world, standing in it", and the
     * {@code availablePlayers}-empty case is already {@link BssToken#canCollect(UUID)}.
     */
    private Candidate firstCandidateFor(BssToken token, Collection<Candidate> candidates) {
        if (candidates == null) {
            return null;
        }
        for (Candidate candidate : candidates) {
            if (candidate == null) {
                continue;
            }
            if (!token.canCollect(candidate.playerId())) {
                continue;
            }
            // The monolith's `player.getWorld().equals(tokenWorld)`, on the platform's world identity.
            if (!token.getWorldId().equals(candidate.worldId())) {
                continue;
            }
            if (token.intersects(candidate.position())) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * The bee at {@code beeIndex}, or {@code null}.
     *
     * <p>{@code getBees().get(int)} would throw for an index past the end, and the monolith called it
     * from inside its tick; see {@link CollectedToken} for what that cost.
     */
    private static BeeSwarmPlayer.BeeEntry beeAt(BeeSwarmPlayer player, int beeIndex) {
        List<BeeSwarmPlayer.BeeEntry> bees = player.getBees();
        return beeIndex < 0 || beeIndex >= bees.size() ? null : bees.get(beeIndex);
    }

    // ------------------------------------------------------------------ records

    /** A token and the roster index of the bee that produced it. The monolith's map value. */
    public record ActiveToken(BssToken token, int beeIndex) {
    }

    /**
     * One player standing somewhere, for {@link #tick}.
     *
     * <p>{@code position} is the player's <b>feet</b>, which is where {@code Bukkit.getPlayer(id)
     * .getLocation()} is; {@link BssToken#intersects} treats it as the minimum corner of a standing
     * player. It is held by reference, so the caller must hand over a snapshot it is not about to move
     * — {@code BeeEntityController.getPlayerPosition} returns a fresh {@link V3} on every call, which is
     * why that is the seam to use.
     */
    public record Candidate(UUID playerId, String worldId, V3 position) {
    }

    /**
     * What one pass did.
     *
     * @param expired   tokens dropped because their lifetime closed. The monolith reported nothing
     *                  here — it removed them and carried on — and a caller that cannot see it has no
     *                  way to tell "nothing happened" from "everything timed out".
     * @param collected never {@code null}; empty when nothing was collected.
     */
    public record TickResult(int expired, List<CollectedToken> collected) {
        public TickResult {
            collected = Collections.unmodifiableList(List.copyOf(collected));
        }
    }

}