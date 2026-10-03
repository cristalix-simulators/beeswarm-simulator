package dev.matswuuu.simulator.beeswarm.token;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * A collected token, with everything the monolith's {@code UserCollectTokenEvent} carried.
 *
 * <h2>There is no event bus here, so this is the event</h2>
 *
 * <p>The monolith published a Spring {@code UserCollectTokenEvent} and <b>eighteen</b> listeners
 * subscribed to it, sixteen of them ability listeners that each began
 * {@code instanceof <SomeAbility>} before doing anything. Nothing here has a bus — see
 * {@code CollectionProgressBridge}'s class comment for the long argument that reintroducing one on
 * top of the platform's addressed requirement mechanism would add a second, invisible way for income
 * to be lost — and reintroducing a smaller one inside {@code token/} would be the same mistake in a
 * new place.
 *
 * <p>So {@link TokenService#collect}, {@link TokenService#collectAll} and {@link
 * TokenService#tick(long, java.util.Collection)} <b>return</b> what they collected, and whoever is
 * holding the service decides what a collection means. The payload is this record rather than an
 * argument list so the four fields stay together across the return, and so a listener written later
 * gets the token, the bee and the owner without re-deriving any of them.
 *
 * <h2>{@code bee} is nullable and that is the fix, not a simplification</h2>
 *
 * <p>The monolith's {@code tick} and {@code collect} both did
 * {@code var bee = gamePlayer.getBees().get(beeIndex)} <b>inside the tick</b>, and {@code
 * getBees().get(int)} on an {@code ArrayList} throws {@code IndexOutOfBoundsException} for an index
 * past the end. A token's {@code beeIndex} is remembered from the moment it spawned, and the roster
 * can shrink underneath it — a bee released through some other path, a document read that carried
 * fewer bees. The monolith's answer was that exception, thrown from inside a {@code @Scheduled}
 * method, where it aborted the <em>rest</em> of that tick: every other token, and every other
 * player, skipped for that pass.
 *
 * <p>Here a token whose index no longer resolves is collected with a {@code null} bee, and it is
 * still collected — the token was standing there, the player walked into it, and refusing the
 * collection because an unrelated roster changed would be a second defect. What the holder does with a
 * {@code null} bee is its own business, and the listener that cares will ask
 * {@link #beeIndex()} instead.
 *
 * <h2>What the monolith's {@code flowerBlock} field became, and why nothing</h2>
 *
 * <p>{@code UserCollectTokenEvent} carried a {@code FlowerBlock} resolved at
 * {@code fieldService.getFlowerBlock(token.getLocation())}, and exactly <b>one</b> of the eighteen
 * listeners read it: {@code GamePlayerCollectLinkTokenListener}, for {@code token-link}. It is not
 * carried here, and the reason is a real gap rather than an omission:
 *
 * <ul>
 *   <li>{@code FieldService.getFlowerBlock} takes a Bukkit {@code Location}, and
 *       {@code FieldPosition.of(Location)} answers {@code null} unless
 *       {@code location.getWorld() != null} — it keys flowers on {@code World.getName()}.</li>
 *   <li>A {@link BssToken} has no {@code Location}: it has a {@link dev.matswuuu.simulator.world.SimulatorWorld}
 *       id. That is now the <em>same</em> identity a {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition}
 *       carries, so the two are comparable — but they are still not a {@code Location}, and this
 *       field stays absent.</li>
 *   <li>{@code SimulatorWorld} exposes no Bukkit {@code World} at all — only {@code getMap()}, a
 *       {@code dev.matswuuu.world.BaseWorld}, which needs {@code ru.cristalix.core:bukkit-api} and may
 *       not be on this module's test classpath.</li>
 * </ul>
 *
 * <p>So the only way to fill the field would be a {@code Function} this slice invents: resolving the
 * id back to a Bukkit {@code World} needs the composition root, exactly as
 * {@link dev.matswuuu.simulator.beeswarm.structure.StructurePlacements.StructurePlacement} does it. The {@code token-link} listener, when it is
 * written, takes a {@code FieldService} and resolves the flower itself from the token it is handed —
 * and by then it will also have the collecting player's Bukkit {@code Player}, whose world is the
 * token's world because {@link TokenService#tick} only offers a token to a candidate in the same
 * world.
 */
public record CollectedToken(BeeSwarmPlayer player, BssToken token, int beeIndex, BeeSwarmPlayer.BeeEntry bee) {

    /**
     * @param player   who collected it. Never {@code null}: every caller of {@code collect} and
     *                 {@code tick} already holds one, and the monolith's {@code UserCollectTokenEvent}
     *                 could not be constructed without a {@code User} either.
     * @param token    what was collected. Never {@code null} — the registry cannot hold a null and
     *                 {@code collect} skips a token that is not in it.
     * @param beeIndex the roster index the token remembered when it spawned. Kept beside a possibly
     *                 {@code null} {@code bee} so a listener can report what the index was.
     * @param bee      the bee at that index, or {@code null} if the roster no longer has one. See the
     *                 class comment; this is the monolith's latent {@code IndexOutOfBoundsException}.
     */
    public CollectedToken {
        java.util.Objects.requireNonNull(player, "player");
        java.util.Objects.requireNonNull(token, "token");
    }

}