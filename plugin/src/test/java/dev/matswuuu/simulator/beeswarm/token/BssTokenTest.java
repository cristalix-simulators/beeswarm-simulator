package dev.matswuuu.simulator.beeswarm.token;

import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link BssToken}: the two lifecycle predicates and the box, which are the whole of the monolith's
 * {@code AbstractToken} arithmetic plus the arithmetic its client twin repeated.
 *
 * <p>Each test names the monolith line it pins. {@code V3} has no {@code equals} by design — see its
 * class comment, which explains why adding one would reorder swarm formation — so nothing here
 * compares a position; where the position is the subject the test asserts the coordinates.
 */
class BssTokenTest {

    private static final UUID OWNER = new UUID(1, 1);
    private static final UUID STRANGER = new UUID(2, 2);
    private static final String WORLD = "apiary";
    private static final long SPAWNED_AT = 1_000_000L;

    // ------------------------------------------------------------------ construction

    @Test
    void anAbilityTokenIsOwnedByThePlayerItWasBuiltFor() {
        BssToken token = BssToken.ability("beam-storm", WORLD, new V3(1, 2, 3), OWNER, SPAWNED_AT);

        assertEquals(Set.of(OWNER), token.getAvailablePlayers());
        assertEquals(WORLD, token.getWorldId());
        assertEquals("beam-storm", token.getName());
        assertTrue(token.isAbilityToken());
        assertEquals(SPAWNED_AT, token.getSpawnTime());
        assertEquals(BssToken.DEFAULT_EXPIRE_AFTER_MILLIS, token.getExpireAfter());
    }

    @Test
    void aLinkTokenIsNotAnAbilityToken() {
        // The monolith's `TokenService.collect` had `if (token instanceof TokenLink) continue;`, and
        // TokenLink is the one ability in the catalogue whose collection produces no ability. That
        // line became this flag - see BssToken.link's javadoc.
        BssToken link = BssToken.link("token-link", WORLD, new V3(0, 0, 0), OWNER, SPAWNED_AT);

        assertFalse(link.isAbilityToken());
        assertEquals("token-link", link.getName());
        assertEquals(BssToken.DEFAULT_EXPIRE_AFTER_MILLIS, link.getExpireAfter());
    }

    @Test
    void thePositionIsCopiedInAndOutSoATokenCannotBeMovedOrResized() {
        V3 original = new V3(10, 20, 30);
        BssToken token = BssToken.ability("beam-storm", WORLD, original, OWNER, SPAWNED_AT);

        // The monolith held a live Bukkit Location, and its client twin a live enginex V3; either could
        // be mutated under the registry while tick() was intersecting against it. Both directions copy
        // here, and this is what makes that impossible.
        original.set(99, 99, 99);
        assertEquals(10, token.position().getX());
        assertEquals(20, token.position().getY());
        assertEquals(30, token.position().getZ());

        V3 handedOut = token.position();
        handedOut.set(-1, -1, -1);
        assertEquals(10, token.position().getX());
    }

    @Test
    void aBlankNameOrWorldIsRejectedRatherThanStored() {
        // canCollect keys on a player id and a future collect listener dispatches on the name, so a
        // token answering "" to either would be a token nothing can find. The monolith's Lombok
        // builder accepted both silently.
        assertThrows(IllegalArgumentException.class,
                () -> BssToken.ability("  ", WORLD, new V3(0, 0, 0), OWNER, SPAWNED_AT));
        assertThrows(IllegalArgumentException.class,
                () -> BssToken.ability("beam-storm", "", new V3(0, 0, 0), OWNER, SPAWNED_AT));
        assertThrows(NullPointerException.class,
                () -> BssToken.ability("beam-storm", WORLD, null, OWNER, SPAWNED_AT));
    }

    @Test
    void twoTokensWithTheSameEverythingElseAreStillDifferent() {
        // The registry keys on the id, so the id is the identity - and equals says so rather than
        // falling back to a generated comparison, which would have compared two V3s by identity and
        // called two tokens at the same place unequal for the wrong reason.
        BssToken first = BssToken.ability("beam-storm", WORLD, new V3(1, 2, 3), OWNER, SPAWNED_AT);
        BssToken second = BssToken.ability("beam-storm", WORLD, new V3(1, 2, 3), OWNER, SPAWNED_AT);

        assertNotEquals(first.getId(), second.getId());
        assertNotEquals(first, second);
        assertEquals(first, first);
        assertEquals(first.hashCode(), first.hashCode());
    }

    @Test
    void theAvailableSetIsASnapshotAndNotTheLiveOne() {
        BssToken token = BssToken.ability("beam-storm", WORLD, new V3(0, 0, 0), OWNER, SPAWNED_AT);

        Set<UUID> players = token.getAvailablePlayers();
        assertEquals(Set.of(OWNER), players);
        assertThrows(UnsupportedOperationException.class, () -> players.add(STRANGER));
        // Still the same answer afterwards, i.e. the throw did not leave a half-applied add behind.
        assertEquals(Set.of(OWNER), token.getAvailablePlayers());
    }

    // ------------------------------------------------------------------ canCollect

    @Test
    void onlyTheOwnerMayCollectAnAbilityToken() {
        // `AbstractToken.canCollect`:
        // `availablePlayers.isEmpty() || availablePlayers.contains(playerId)`, and
        // `AbilityService.createToken` did `ability.getAvailablePlayers().add(user.getId())` - one
        // owner, which is why a token is invisible and uncollectable to everyone else.
        BssToken token = BssToken.ability("beam-storm", WORLD, new V3(0, 0, 0), OWNER, SPAWNED_AT);

        assertTrue(token.canCollect(OWNER));
        assertFalse(token.canCollect(STRANGER));
    }

    // ------------------------------------------------------------------ expiry

    @Test
    void aTokenLivesForExactlyItsLifetimeAndNotOneMillisecondLonger() {
        // The monolith: `spawnTime != -1 && System.currentTimeMillis() - spawnTime > expireAfter`.
        // Strictly greater, so the boundary millisecond is still alive.
        BssToken token = BssToken.ability("beam-storm", WORLD, new V3(0, 0, 0), OWNER, SPAWNED_AT);

        assertFalse(token.isExpired(SPAWNED_AT));
        assertFalse(token.isExpired(SPAWNED_AT + BssToken.DEFAULT_EXPIRE_AFTER_MILLIS));
        assertTrue(token.isExpired(SPAWNED_AT + BssToken.DEFAULT_EXPIRE_AFTER_MILLIS + 1));
    }

    @Test
    void theDefaultLifetimeIsTheMonolithsFifteenSeconds() {
        // `AbstractAbilityBuilder`'s constructor: `expireAfter(TimeUnit.SECONDS.toMillis(15))`. A
        // builder default rather than a value in any YAML file, which is why it is a constant here.
        assertEquals(15_000L, BssToken.DEFAULT_EXPIRE_AFTER_MILLIS);
    }

    @Test
    void anExplicitLifetimeOverridesTheDefault() {
        BssToken token = BssToken.ability("beam-storm", WORLD, new V3(0, 0, 0), OWNER, SPAWNED_AT,
                500L);

        assertEquals(500L, token.getExpireAfter());
        assertFalse(token.isExpired(SPAWNED_AT + 500L));
        assertTrue(token.isExpired(SPAWNED_AT + 501L));
    }

    @Test
    void theNeverExpiresSentinelIsTheMonolithsMinusOne() {
        // `AbstractToken.isExpired` guarded `spawnTime != -1`, and `AbstractToken`'s own `expireAfter`
        // default was Long.MAX_VALUE - so a token built directly rather than through an ability could
        // outlive every comparison. Nothing in the shipped monolith ever set it, which is why no
        // factory here exposes it and why reaching it below needs reflection.
        assertEquals(-1L, BssToken.NEVER);

        BssToken forever = buildWithSpawnTime(BssToken.NEVER, Long.MAX_VALUE);

        assertFalse(forever.isExpired(SPAWNED_AT));
        assertFalse(forever.isExpired(Long.MAX_VALUE));
    }

    /**
     * Builds a token no public factory can produce.
     *
     * <p>Reflection rather than a second factory on purpose: the sentinel is unreachable in production
     * by design, and adding a public entry point for it would create the one token that could never be
     * collected away and never expire. The test is the only caller, so it is the only place the
     * private constructor is reached and the only place its shape is asserted.
     */
    private static BssToken buildWithSpawnTime(long spawnTime, long expireAfter) {
        try {
            Constructor<BssToken> constructor = BssToken.class.getDeclaredConstructor(UUID.class,
                    String.class, String.class, V3.class, java.util.Collection.class, boolean.class,
                    long.class, long.class);
            constructor.setAccessible(true);
            return constructor.newInstance(UUID.randomUUID(), "beam-storm", WORLD, new V3(0, 0, 0),
                    Set.of(OWNER), true, expireAfter, spawnTime);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("BssToken's private constructor changed shape. This test "
                    + "is the only thing that reaches it, so it has to change with it rather than be "
                    + "deleted.", e);
        }
    }

    // ------------------------------------------------------------------ the box

    @Test
    void theBoxConstantsAreTheMonolithsAndBukkits() {
        // `AbstractToken.getBoundingBox()` used `side = 0.5` on all three axes. The player's box is
        // 0.6 wide and 1.8 tall with the feet at the location, which is what an NMS bounding box
        // reports for a player who is not crouching, swimming or gliding.
        assertEquals(0.5D, BssToken.HALF_EXTENT);
        assertEquals(0.3D, BssToken.PLAYER_HALF_WIDTH);
        assertEquals(1.8D, BssToken.PLAYER_HEIGHT);
    }

    @Test
    void aPlayerStandingInTheTokenCollectsIt() {
        BssToken token = BssToken.ability("beam-storm", WORLD, new V3(10, 64, -3), OWNER, SPAWNED_AT);

        assertTrue(token.intersects(new V3(10, 64, -3)), "dead on it");
        assertTrue(token.intersects(new V3(10.4, 64, -3)), "inside the token's 1x1x1 box");
        assertTrue(token.intersects(new V3(10, 64.4, -3)),
                "and the token is below their chest - the monolith compared the player's whole "
                        + "1.8-tall box, not a point, which is why the player box grows upward");
    }

    @Test
    void touchingFacesCountAsIntersecting() {
        // AxisAlignedBB.intersects is `!(a.maxX < b.minX || b.maxX < a.minX || ...)`, so equality on
        // a face is an intersection. The token's box is centred with half-extent 0.5, and the player's
        // reaches 0.3 out from its own position, so 0.5 + 0.3 == 0.8 is exactly the face.
        BssToken token = BssToken.ability("beam-storm", WORLD, new V3(10, 64, 0), OWNER, SPAWNED_AT);

        assertTrue(token.intersects(new V3(10.8, 64, 0)));
        assertFalse(token.intersects(new V3(10.81, 64, 0)), "one centimetre further is outside");
    }

    @Test
    void aPlayerTooFarAwayDoesNotCollectIt() {
        BssToken token = BssToken.ability("beam-storm", WORLD, new V3(10, 64, 0), OWNER, SPAWNED_AT);

        assertFalse(token.intersects(new V3(11, 64, 0)), "past the face on x");
        assertFalse(token.intersects(new V3(10, 66, 0)), "above their head");
        assertFalse(token.intersects(new V3(10, 61, 0)), "below their head");
        assertFalse(token.intersects(new V3(10, 64, 1)));

        // Two blocks down is still a hit, and that is the monolith's geometry rather than a rounding
        // accident: the player's box is 1.8 tall, so standing at y=62 puts their head at 63.8 and the
        // token's underside is at 63.5.
        assertTrue(token.intersects(new V3(10, 62, 0)));
    }

    @Test
    void aNullPositionIsNotInsideAnything() {
        // The monolith's getIntersectedPlayer guarded `player == null` for a logged-out player; a null
        // V3 reaching here is that same race seen one step earlier, and it must not be a throw inside
        // the sweep - SafeScheduler would catch it and skip every other token for the tick.
        BssToken token = BssToken.ability("beam-storm", WORLD, new V3(0, 0, 0), OWNER, SPAWNED_AT);

        assertFalse(token.intersects(null));
    }

}