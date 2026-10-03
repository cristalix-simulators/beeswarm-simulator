package dev.matswuuu.simulator.beeswarm.token;

import dev.matswuuu.simulator.beeswarm.util.V3;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * One token: a named point in a world, visible to some players, collectable by whoever is standing
 * in it. The monolith's
 * {@code dev.matswuuu.beeswarm.entity.token.AbstractToken} — plus the two pieces of the
 * <em>client's</em> {@code dev.matswuuu.beeswarm.token.Token} that were state rather than rendering,
 * and minus everything that was rendering.
 *
 * <h2>This is not the monolith's {@code AbstractAbility}, and the difference is the point</h2>
 *
 * <p>In the monolith {@code AbstractAbility extends AbstractToken}, so an ability definition carried
 * a UUID, a {@code Location}, a spawn time and a set of players, and {@code AbilityService
 * .createToken} mutated the shared definition in place to turn it into a token. That worked because
 * every bee owned its own ability instance — {@code AbilityService.createAbility} deserialised a
 * fresh one per bee and copied {@code probability} and {@code gifted} onto it.
 *
 * <p>This platform has <b>one shared {@link dev.matswuuu.simulator.beeswarm.ability.AbstractAbility}
 * per catalogue entry</b>, read by every player (see {@code AbilitySlot}'s class comment). A token
 * therefore cannot be an ability: putting a position on a definition would let one player's bee move
 * every other player's token. So a token <em>names</em> an ability and owns the per-flight state, and
 * {@link #name()} is the only thing the two share. That is why {@code AbilityService.createToken} is
 * not ported as a mutation and {@link TokenService#spawn} is the factory instead.
 *
 * <h2>What came from the client half, and why it is only the state</h2>
 *
 * <p>The monolith had <b>two</b> token classes: the server's {@code AbstractToken}, and
 * {@code dev.matswuuu.beeswarm.token.Token} in {@code beeswarm-mod-mob}, an armor stand carrying
 * the NBT keys {@code bedrockModel2} and {@code animation}. The client one owned {@code pos},
 * {@code uuid}, {@code lifetime}, {@code availablePlayers} and {@code spawnTime} — all of which the
 * server already had — plus {@code bedrockModel} (a resource-pack path, {@code bedrock/token/%s.zip},
 * built by {@code TokenModelBundler}), the {@link
 * dev.matswuuu.simulator.visual.display.model.ModelDisplay} equivalent, the entity and the
 * {@code idle}/{@code collect} animations. None of the second group is here: the {@code mod} module is
 * a twelve-line entrypoint and the resource pack carries no token models. What survived is the
 * arithmetic both halves did, and {@link #isExpired(long)} and {@link #canCollect(UUID)} are the same
 * two expressions in both.
 *
 * <h2>The bounding box is arithmetic, and the box is the monolith's</h2>
 *
 * <p>{@code AbstractToken.getBoundingBox()} returned {@code net.minecraft.server.v1_12_R1
 * .AxisAlignedBB}, a 1.12.2 NMS type this platform does not have, and
 * {@code TokenService.getIntersectedPlayer} intersected it with {@code PlayerUtil.getEntity(player)
 * .boundingBox} — sprukkit's own NMS wrapper. Both are gone and {@link #intersects(V3)} replaces
 * them with the same two boxes written out:
 *
 * <ul>
 *   <li>the token's, {@code [x ± 0.5, y ± 0.5, z ± 0.5]} — the monolith's {@code side = 0.5} box,
 *       centred on the token on all three axes;</li>
 *   <li>the player's, {@code [x ± 0.3, y..y + 1.8, z ± 0.3]} with the position as the feet —
 *       Bukkit's standing-player hitbox, which is what the NMS bounding box reports for a player
 *       who is not crouching, swimming or gliding.</li>
 * </ul>
 *
 * <p><b>One divergence inside the monolith is worth naming, because the two of its boxes disagree.</b>
 * The server's {@code getBoundingBox} centred the box on {@code y}; the client's {@code Token.spawn}
 * built {@code AxisAlignedBB.of(x - 0.5, y, z - 0.5, x + 0.5, y + 1.0, z + 0.5)} — feet at {@code y}
 * and one block tall. The server half is the one that decided collection, so the server half is what
 * is ported; a token that used to be collectable only from head height is collectable from the
 * ground up, which is one block more forgiving and never less.
 *
 * <h2>{@code worldId} is the platform's world identity — the only one there is</h2>
 *
 * <p>The monolith filtered candidate players with {@code player.getWorld().equals(tokenWorld)} on a
 * Bukkit {@code World}. Here the token carries a {@link dev.matswuuu.simulator.world.SimulatorWorld}
 * id — the same identity {@code EnemyMobService} and {@code HiveZone} use — and
 * {@link TokenService#tick} compares it with the candidate's. This is the same filter by a name that
 * exists on both sides, and it is what lets the whole tick be unit-tested: {@code Bukkit.getWorld}
 * cannot be called from a test.
 *
 * <p><b>It is not, and no longer is anywhere else either, {@code Location.getWorld().getName()}.</b>
 * A {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition} used to key flowers on the Bukkit
 * world name, which made this id a second convention rather than the only one, and four slices
 * narrowed around the disagreement instead of settling it. There is one convention now: {@code
 * FieldPosition}, {@link dev.matswuuu.simulator.beeswarm.util.PlayerPosition}, {@code HiveZone},
 * {@code EnemyMobService} and this field all carry a {@code SimulatorWorld} id, and
 * {@link dev.matswuuu.simulator.beeswarm.field.WorldIds} is the single place a Bukkit world becomes
 * one. A slice that needs a {@code Location} from a token resolves it the way
 * {@link dev.matswuuu.simulator.beeswarm.structure.StructurePlacements.StructurePlacement#location(org.bukkit.World)}
 * does — by taking the resolved world as an argument.
 *
 * <h2>Immutable, and the position is copied in and out</h2>
 *
 * <p>The monolith's {@code AbstractToken} was a Lombok {@code @SuperBuilder} with
 * {@code @NonFinal} {@code spawnTime} and {@code location}, mutated in three places. Here the only
 * mutation was the spawn-time stamp and that happens once, at {@link TokenService#spawn}, so the
 * token is built whole. {@link #position()} hands back a copy, because {@link V3} is mutable and a
 * live one would let any caller move a token that the service is already intersecting against.
 *
 * @see TokenService for the registry and the lifecycle
 */
public final class BssToken {

    /**
     * The monolith's {@code AbstractAbilityBuilder} constructor:
     * {@code expireAfter(TimeUnit.SECONDS.toMillis(15))}.
     *
     * <p>It was a builder default rather than a value in any YAML file, so it is a constant here for
     * the same reason. Fifteen seconds is how long a bee's ability token waits for somebody to walk
     * into it before it disappears.
     */
    public static final long DEFAULT_EXPIRE_AFTER_MILLIS = 15_000L;

    /** The monolith's {@code AbstractToken.getBoundingBox()} {@code side = 0.5}. */
    public static final double HALF_EXTENT = 0.5D;

    /** Bukkit's standing-player hitbox half-width. The monolith read this off the NMS entity. */
    public static final double PLAYER_HALF_WIDTH = 0.3D;

    /** Bukkit's standing-player height, from the feet up. */
    public static final double PLAYER_HEIGHT = 1.8D;

    /**
     * {@code spawnTime} for a token that never expires — the monolith's {@code -1}, and the sentinel
     * {@link #isExpired(long)} tests for.
     *
     * <p>Nothing in the monolith ever set it: {@code AbstractAbilityBuilder} gave every ability a
     * 15-second lifetime and {@code AbstractToken}'s own {@code expireAfter} default was
     * {@code Long.MAX_VALUE}, so the sentinel was reachable only by a token built directly rather
     * than through an ability. It is a constant rather than a literal here for the same reason.
     */
    public static final long NEVER = -1L;

    private final UUID id;
    private final String name;
    private final String worldId;
    private final V3 position;
    private final Set<UUID> availablePlayers;
    private final boolean abilityToken;
    private final long expireAfter;
    private final long spawnTime;

    private BssToken(UUID id,
                     String name,
                     String worldId,
                     V3 position,
                     Collection<UUID> availablePlayers,
                     boolean abilityToken,
                     long expireAfter,
                     long spawnTime) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = requireText(name, "name");
        this.worldId = requireText(worldId, "worldId");
        this.position = Objects.requireNonNull(position, "position").copy();
        this.availablePlayers = new LinkedHashSet<>();
        if (availablePlayers != null) {
            this.availablePlayers.addAll(availablePlayers);
        }
        this.abilityToken = abilityToken;
        this.expireAfter = expireAfter;
        this.spawnTime = spawnTime;
    }

    /**
     * An ability token: one that grants what its {@link #name()} names when it is collected.
     *
     * <p>{@code availablePlayers} is the monolith's {@code createToken}'s
     * {@code ability.getAvailablePlayers().add(user.getId())} — one owner, which is why the token is
     * invisible and uncollectable to everyone else. See {@link #canCollect(UUID)}.
     */
    public static BssToken ability(String name, String worldId, V3 position, UUID playerId, long spawnTime) {
        return ability(name, worldId, position, playerId, spawnTime, DEFAULT_EXPIRE_AFTER_MILLIS);
    }

    /** {@link #ability} with an explicit lifetime, for a caller that has one. */
    public static BssToken ability(String name,
                                   String worldId,
                                   V3 position,
                                   UUID playerId,
                                   long spawnTime,
                                   long expireAfter) {
        return new BssToken(UUID.randomUUID(), name, worldId, position, Set.of(playerId), true,
                expireAfter, spawnTime);
    }

    /**
     * A token that is <b>not</b> an ability — the monolith's {@code TokenLink}.
     *
     * <p>It exists because {@code TokenService.collect} had two {@code instanceof} skips and this is
     * the one that is still reachable: a {@code token-link} token is <em>consumed</em> by a collection
     * — removed from the registry — and produces <b>no</b> collect, because the link was the client
     * that had already been resolved by the time the server walked into it. The monolith's re-entry
     * argument is in {@link TokenService#collect}'s javadoc and in the second half of this class's
     * client story: the client's own {@code TokenService} ran the same intersection and played
     * {@code collect} itself, which is why {@link TokenService#tick} does send this one. See {@link
     * dev.matswuuu.simulator.beeswarm.ability.tokenlink.TokenLink}.
     *
     * <p>The other skip, {@code !(token instanceof AbstractAbility)}, cannot be reproduced as a
     * distinct case: on this platform every token is built through one of these two factories, and
     * {@link #isAbilityToken()} is the single flag both of the monolith's {@code instanceof} tests
     * collapsed into.
     */
    public static BssToken link(String name, String worldId, V3 position, UUID playerId, long spawnTime) {
        return new BssToken(UUID.randomUUID(), name, worldId, position, Set.of(playerId), false,
                DEFAULT_EXPIRE_AFTER_MILLIS, spawnTime);
    }

    /**
     * The token's identity, and the key {@link TokenService} indexes it under.
     *
     * <p>The monolith keyed its registry by the token <em>object</em>, which inherited identity
     * hashing from {@code Object}; the client half keyed by this UUID and sent it on the wire. A
     * {@code UUID} key is the one both halves agreed on, so it is the one here.
     */
    public UUID getId() {
        return this.id;
    }

    /**
     * The ability this token grants — the monolith's {@code AbstractToken.name}, and the same string
     * {@code AbstractAbility.getName()} holds. It is what the client would render (a model named
     * after it) and what a future collect listener would dispatch on.
     */
    public String getName() {
        return this.name;
    }

    /** The world this token is in, by {@link dev.matswuuu.simulator.world.SimulatorWorld} id. */
    public String getWorldId() {
        return this.worldId;
    }

    /** A copy of the token's position. See the class comment on why this is not the live {@link V3}. */
    public V3 position() {
        return this.position.copy();
    }

    /**
     * Who may see and collect this token. Empty means everybody — the monolith's
     * {@code AbstractToken.availablePlayers} default, and {@code createToken}'s reason never to leave
     * it empty for an ability.
     */
    public Set<UUID> getAvailablePlayers() {
        return Set.copyOf(this.availablePlayers);
    }

    /** {@code true} for {@link #ability}, {@code false} for {@link #link}. */
    public boolean isAbilityToken() {
        return this.abilityToken;
    }

    /** How long after {@link #getSpawnTime()} this token stops existing, in milliseconds. */
    public long getExpireAfter() {
        return this.expireAfter;
    }

    /**
     * When this token appeared, in epoch millis.
     *
     * <p><b>Stamped once, at construction, and that is a change.</b> The monolith defaulted
     * {@code spawnTime = TimeUtil.millis()} on the builder and then had {@code
     * ServerBeeAbilityHandler.spawnToken} stamp it <em>again</em> on arrival, because the token
     * existed for the whole flight and its clock had to start when it landed. Here a token is built at
     * the moment it spawns, so there is no clock to restart and the two stamps are one.
     */
    public long getSpawnTime() {
        return this.spawnTime;
    }

    /**
     * The monolith's {@code isExpired()}, verbatim except that {@code now} is a parameter:
     * {@code spawnTime != -1 && System.currentTimeMillis() - spawnTime > expireAfter}.
     *
     * <p>Strictly greater, so a token is alive for exactly {@code expireAfter} millis and expires on
     * the next comparison after that. The {@code spawnTime != -1} guard is the monolith's sentinel
     * for "never expires" and is kept: it is the only way this class expresses a token with no
     * lifetime, and {@link #NEVER} is it.
     */
    public boolean isExpired(long now) {
        return this.spawnTime != NEVER && now - this.spawnTime > this.expireAfter;
    }

    /**
     * The monolith's {@code canCollect}, verbatim: an empty {@code availablePlayers} means everybody.
     *
     * <p><b>What is not here is {@code AbstractAbility}'s override</b>, which added
     * {@code && tokenSpawned}. That flag existed because the monolith's token existed <em>before</em> it
     * was in the world — {@code createToken} built it during the bee's flight and only
     * {@code spawnToken} registered it, and the registry was reachable from
     * {@code TriangulationManagerImpl} in between. A token built through either factory here is
     * spawned by construction, so the flag is structural and has nothing to guard.
     */
    public boolean canCollect(UUID playerId) {
        return this.availablePlayers.isEmpty() || this.availablePlayers.contains(playerId);
    }

    /**
     * Whether a player standing at {@code feet} overlaps this token.
     *
     * <p>Two boxes, touching counts as overlapping — {@code AxisAlignedBB.intersects} is
     * {@code !(a.maxX < b.minX || b.maxX < a.minX || …)}, so equality on a face is an intersection and
     * this is {@code <=} on both axes. See the class comment for where the two boxes come from.
     *
     * @param feet the player's position, which is where their feet are. The monolith read the NMS
     *             bounding box, whose minimum corner is the same point.
     */
    public boolean intersects(V3 feet) {
        if (feet == null) {
            return false;
        }
        V3 at = this.position;
        double playerMinX = feet.getX() - PLAYER_HALF_WIDTH;
        double playerMaxX = feet.getX() + PLAYER_HALF_WIDTH;
        double playerMinY = feet.getY();
        double playerMaxY = feet.getY() + PLAYER_HEIGHT;
        double playerMinZ = feet.getZ() - PLAYER_HALF_WIDTH;
        double playerMaxZ = feet.getZ() + PLAYER_HALF_WIDTH;

        return at.getX() + HALF_EXTENT >= playerMinX && at.getX() - HALF_EXTENT <= playerMaxX
                && at.getY() + HALF_EXTENT >= playerMinY && at.getY() - HALF_EXTENT <= playerMaxY
                && at.getZ() + HALF_EXTENT >= playerMinZ && at.getZ() - HALF_EXTENT <= playerMaxZ;
    }

    @Override
    public boolean equals(Object other) {
        // Identity is the UUID and nothing else, and deliberately not a Lombok @Data: the position is
        // a V3, which has no equals, so a generated one would compare it by identity and two tokens at
        // the same place would not be equal. The registry keys on the id, so the id is the identity.
        if (this == other) {
            return true;
        }
        return other instanceof BssToken token && this.id.equals(token.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public String toString() {
        return "BssToken[" + this.name + ", " + this.worldId + ", " + this.position + ", expires "
                + this.expireAfter + "ms after " + this.spawnTime + (this.abilityToken ? "" : ", link")
                + "]";
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("A token's " + field + " is the key everything else is "
                    + "resolved by, so a blank one is not a token. Got '" + value + "'.");
        }
        return value;
    }

}