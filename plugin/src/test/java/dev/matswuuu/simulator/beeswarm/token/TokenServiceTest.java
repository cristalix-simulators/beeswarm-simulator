package dev.matswuuu.simulator.beeswarm.token;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.message.serializer.json.JsonMessageSerializer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * {@link TokenService}: the registry, the two ways a token leaves it, and the one thing this slice
 * exists to prove — that a token is real.
 *
 * <p><b>"Real" means three things here, and there is a test for each:</b> it is created by
 * {@link #aSpawnedTokenIsInTheWorldAndAnswerableByItsId}, it <em>persists</em> — it survives every
 * pass that does not consume it, which the monolith's fifteen-second lifetime and its {@code
 * isExpired}-before-collect order made the interesting part — and it can be collected by the
 * mechanism that exists on this platform without a client, which is proximity intersection and is
 * {@link #aCandidateStandingInTheTokenCollectsItAndTakesItOutOfTheWorld}.
 *
 * <p>No test here needs a Bukkit server. The three seams the constructor takes are exactly the three
 * places the monolith reached into a container this project does not have — {@code MessageService},
 * {@code GamePlayerUtil.getGamePlayer}, {@code Bukkit.getPlayer} — and the monolith's
 * {@code SchedulerService} and {@code System.currentTimeMillis()} became the {@code tick}'s clock
 * parameter.
 */
class TokenServiceTest {

    private static final UUID OWNER = new UUID(7, 7);
    private static final UUID STRANGER = new UUID(8, 8);
    private static final String WORLD = "apiary";
    private static final String OTHER_WORLD = "meadow";
    private static final long NOW = 5_000_000L;

    private final MessageService messageService = mock(MessageService.class);
    private final Player bukkitPlayer = mock(Player.class);
    private final BeeSwarmPlayer owner = playerWithBees(OWNER, 3);

    private TokenService service() {
        return new TokenService(messageService,
                id -> OWNER.equals(id) ? bukkitPlayer : null,
                id -> OWNER.equals(id) ? owner : null);
    }

    private static BeeSwarmPlayer playerWithBees(UUID id, int bees) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(id);
        for (int i = 0; i < bees; i++) {
            player.getBees().add(new BeeSwarmPlayer.BeeEntry("worker", 1, i));
        }
        return player;
    }

    private static BssToken token(String name, double x, double y, double z, long spawnTime) {
        return BssToken.ability(name, WORLD, new V3(x, y, z), OWNER, spawnTime);
    }

    private static TokenService.Candidate candidateAt(UUID playerId, String worldId, V3 position) {
        return new TokenService.Candidate(playerId, worldId, position);
    }

    private static TokenService.Candidate ownerAt(V3 position) {
        return candidateAt(OWNER, WORLD, position);
    }

    // ------------------------------------------------------------------ registry

    @Test
    void aSpawnedTokenIsInTheWorldAndAnswerableByItsId() {
        TokenService service = service();
        BssToken token = token("beam-storm", 1, 2, 3, NOW);

        assertNull(service.byId(token.getId()), "nothing is in the world yet");
        assertEquals(0, service.size());

        TokenService.ActiveToken displaced = service.spawn(token, 1);

        assertNull(displaced, "nothing was displaced - spawn reports what it replaced, not what it "
                + "created, so a fresh insert answers null");
        assertEquals(1, service.size());
        assertSame(token, service.byId(token.getId()));
        assertEquals(List.of(token), List.copyOf(service.all()));

        // Respawning the same id replaces rather than duplicates, and says what it displaced - which
        // the monolith's `active.put`, whose return it discarded, could not.
        TokenService.ActiveToken replaced = service.spawn(token, 2);
        assertEquals(1, replaced.beeIndex());
        assertSame(token, replaced.token());
        assertEquals(1, service.size());
        assertEquals(1, service.activeTokens(OWNER, null).size(),
                "the new roster index is the one a collection will report");
    }

    @Test
    void theRegistryIsKeyedByIdAndNotByObjectIdentity() {
        // The monolith's was `Map<AbstractToken, Integer>` over an object with no equals - a
        // ConcurrentHashMap on identity hash codes - while the client twin keyed by UUID and put that
        // UUID on the wire. Two distinct tokens at the same place must both be in the world.
        TokenService service = service();
        BssToken first = token("beam-storm", 1, 2, 3, NOW);
        BssToken second = token("bear-morph", 1, 2, 3, NOW);

        service.spawn(first, 0);
        service.spawn(second, 1);

        assertEquals(2, service.size());
        assertSame(first, service.byId(first.getId()));
        assertSame(second, service.byId(second.getId()));
    }

    @Test
    void allIsASnapshotInSpawnOrder() {
        TokenService service = service();
        BssToken first = token("beam-storm", 1, 1, 1, NOW);
        BssToken second = token("bear-morph", 2, 2, 2, NOW);
        service.spawn(first, 0);
        service.spawn(second, 1);

        Collection<BssToken> snapshot = service.all();
        assertEquals(List.of(first, second), List.copyOf(snapshot));

        service.spawn(token("bomb", 3, 3, 3, NOW), 2);
        assertEquals(2, snapshot.size(), "the earlier snapshot did not grow");
        assertEquals(3, service.size());
    }

    @Test
    void activeTokensFiltersOnCanCollectAndOnTheCallersPredicate() {
        // `getActiveTokens`: `.filter(token -> token.canCollect(playerId)).filter(filter)`.
        TokenService service = service();
        BssToken mine = token("beam-storm", 1, 1, 1, NOW);
        BssToken theirs = BssToken.ability("bomb", WORLD, new V3(2, 2, 2), STRANGER, NOW);
        BssToken link = BssToken.link("token-link", WORLD, new V3(3, 3, 3), OWNER, NOW);
        service.spawn(mine, 0);
        service.spawn(theirs, 1);
        service.spawn(link, 2);

        assertEquals(Set.of(mine, link), service.activeTokens(OWNER, null));
        assertEquals(Set.of(theirs), service.activeTokens(STRANGER, null));
        assertEquals(Set.of(link),
                service.activeTokens(OWNER, t -> !t.isAbilityToken()),
                "the predicate is the second filter and it can exclude an ability token");
    }

    @Test
    void activeTokensIsUnmodifiable() {
        TokenService service = service();
        BssToken mine = token("beam-storm", 1, 1, 1, NOW);
        service.spawn(mine, 0);

        Set<BssToken> tokens = service.activeTokens(OWNER, null);
        assertThrows(UnsupportedOperationException.class, () -> tokens.remove(mine));
        assertEquals(1, service.size(), "and the removal did not reach the registry");
    }

    // ------------------------------------------------------------------ persistence

    @Test
    void aTokenSurvivesEveryPassThatDoesNotConsumeIt() {
        // "Persists", in the only sense the monolith had: TokenService.active is a plain in-memory map
        // and nothing anywhere wrote a token to Mongo or read one on login. A token outlives the bee
        // that produced it, and outlives a sweep in which the owner is elsewhere.
        TokenService service = service();
        BssToken token = token("beam-storm", 5, 64, 5, NOW);
        service.spawn(token, 2);

        for (int pass = 1; pass <= 5; pass++) {
            TokenService.TickResult result = service.tick(NOW + pass * 100L,
                    List.of(ownerAt(new V3(100, 64, 100))));
            assertEquals(0, result.expired());
            assertEquals(List.of(), result.collected());
            assertEquals(1, service.size(), "still in the world after pass " + pass);
        }

        assertSame(token, service.byId(token.getId()));

        // And it is still collectable after all five passes, with the roster index it was spawned
        // against - which is the point: persistence is what makes the eventual collection the same
        // collection the flight intended.
        CollectedToken collected = service.tick(NOW + 600L, List.of(ownerAt(token.position())))
                .collected().get(0);
        assertSame(token, collected.token());
        assertEquals(2, collected.beeIndex());
    }

    @Test
    void aTokenIsGoneTheMomentItExpiresAndTheExpiryIsCounted() {
        TokenService service = service();
        BssToken token = token("beam-storm", 5, 64, 5, NOW);
        service.spawn(token, 0);

        // The owner is standing in it, and expiry is checked first - same order as the monolith - so a
        // token that timed out on this pass is dropped rather than collected.
        TokenService.TickResult result = service.tick(NOW + BssToken.DEFAULT_EXPIRE_AFTER_MILLIS + 1,
                List.of(ownerAt(token.position())));

        assertEquals(1, result.expired());
        assertEquals(List.of(), result.collected());
        assertEquals(0, service.size());
        assertNull(service.byId(token.getId()));
    }

    @Test
    void anExpiredTokenIsDroppedEvenWithNobodyAround() {
        TokenService service = service();
        service.spawn(token("beam-storm", 5, 64, 5, NOW), 0);

        TokenService.TickResult result = service.tick(NOW + 16_000L, List.of());

        assertEquals(1, result.expired());
        assertEquals(0, service.size());
    }

    @Test
    void aSweepOverAnEmptyRegistryIsANoOpWithNoCandidates() {
        TokenService service = service();

        TokenService.TickResult result = service.tick(NOW, null);

        assertEquals(0, result.expired());
        assertEquals(List.of(), result.collected());
    }

    @Test
    void theMonolithsTickPeriodIsRecorded() {
        // `private static final long TICK_RATE = 25L`, the fixedRate of the @Scheduled sweep. Nothing
        // schedules the sweep yet - see TokenService's class comment - so this is the pin that stops
        // the number drifting while nothing reads it.
        assertEquals(25L, TokenService.TICK_PERIOD_TICKS);
    }

    // ------------------------------------------------------------------ collection

    @Test
    void aCandidateStandingInTheTokenCollectsItAndTakesItOutOfTheWorld() {
        TokenService service = service();
        BssToken token = token("beam-storm", 10, 64, 10, NOW);
        service.spawn(token, 2);

        TokenService.TickResult result = service.tick(NOW, List.of(ownerAt(new V3(10, 64, 10))));

        assertEquals(0, result.expired());
        assertEquals(1, result.collected().size());
        CollectedToken collected = result.collected().get(0);
        assertSame(owner, collected.player());
        assertSame(token, collected.token());
        assertEquals(2, collected.beeIndex());
        assertEquals("worker", collected.bee().getType(), "the roster index resolved to a real bee");
        assertEquals(0, service.size(), "and the token is gone");
    }

    @Test
    void theSweepTellsNobodyToStopDrawingTheTokenBecauseTheClientAlreadyDid() {
        // The monolith's tick sent no bss:tokens-remove: the client's own TokenService ran the same
        // intersection and played `collect` itself. Only triangulation sent it. Verified here by the
        // negative, because "the payload was not sent" is the kind of claim a reader cannot check.
        TokenService service = service();
        service.spawn(token("beam-storm", 10, 64, 10, NOW), 0);

        service.tick(NOW, List.of(ownerAt(new V3(10, 64, 10))));

        // `verifyNoInteractions`, not `verify(never()).send(any(Player.class), ...)`: Mockito's
        // `any(Class)` is an InstanceOf matcher, which does NOT match null, so a send to a null player
        // - exactly what this test is about - would slip through it. Mutation M10 found that.
        verifyNoInteractions(messageService);
    }

    @Test
    void aCandidateInAnotherWorldDoesNotCollectIt() {
        // `getNearestPlayer` kept only the players whose `getWorld().equals(tokenWorld)`. Two players
        // at the same coordinates in different worlds must not collect each other's tokens.
        TokenService service = service();
        BssToken token = token("beam-storm", 10, 64, 10, NOW);
        service.spawn(token, 0);

        TokenService.TickResult result = service.tick(NOW,
                List.of(candidateAt(OWNER, OTHER_WORLD, new V3(10, 64, 10))));

        assertEquals(List.of(), result.collected());
        assertEquals(1, service.size());

        // And in its own world, the same candidate does.
        assertEquals(1, service.tick(NOW, List.of(ownerAt(new V3(10, 64, 10)))).collected().size());
    }

    @Test
    void aCandidateWhoMayNotCollectTheTokenIsSkippedEvenStandingInIt() {
        TokenService service = service();
        service.spawn(token("beam-storm", 10, 64, 10, NOW), 0);

        TokenService.TickResult result = service.tick(NOW,
                List.of(candidateAt(STRANGER, WORLD, new V3(10, 64, 10))));

        assertEquals(List.of(), result.collected());
        assertEquals(1, service.size());
    }

    @Test
    void aTokenIsCollectedByExactlyOneCandidateEvenWhenTwoStandInIt() {
        TokenService service = service();
        BssToken token = token("beam-storm", 10, 64, 10, NOW);
        service.spawn(token, 0);

        // The monolith picked "the first in playersByWorld's list"; here that is the caller's order.
        // Two players in one token is a client problem and the monolith had the same behaviour.
        TokenService.TickResult result = service.tick(NOW, List.of(
                candidateAt(STRANGER, WORLD, new V3(10, 64, 10)),
                ownerAt(new V3(10, 64, 10))));

        assertEquals(1, result.collected().size());
        assertSame(owner, result.collected().get(0).player(), "the owner's candidate is second and "
                + "the stranger's first, but the stranger cannot collect this token, so the owner wins");
        assertEquals(0, service.size());
    }

    @Test
    void aSweepCollectsALinkTokenTooWhichIsWhatMakesTheTokenLinkHandlerWork() {
        // The monolith's tick had NO instanceof pair, so a link the server noticed fired
        // UserCollectTokenEvent<TokenLink> and GamePlayerCollectLinkTokenListener ran collectAll. The
        // pair existed only in collect(), re-entered after the link had already been consumed. This
        // is the assertion that the flag did not leak into the sweep, where it would break the whole
        // token-link ability.
        TokenService service = service();
        BssToken link = BssToken.link("token-link", WORLD, new V3(10, 64, 10), OWNER, NOW);
        service.spawn(link, 0);

        TokenService.TickResult result = service.tick(NOW, List.of(ownerAt(new V3(10, 64, 10))));

        assertEquals(1, result.collected().size(), "the link was collected");
        assertFalse(result.collected().get(0).token().isAbilityToken());
        assertEquals(0, service.size());
    }

    @Test
    void aBeeIndexThatNoLongerResolvesIsACollectionWithNoBeeNotAnException() {
        // The monolith did `gamePlayer.getBees().get(beeIndex)` inside the tick, on an ArrayList, and
        // an index past the end throws IndexOutOfBoundsException - which SafeScheduler.guard would
        // catch and turn into "every other token and every other player skipped for this pass".
        TokenService service = service();
        service.spawn(token("beam-storm", 10, 64, 10, NOW), 99);

        TokenService.TickResult result = service.tick(NOW, List.of(ownerAt(new V3(10, 64, 10))));

        assertEquals(1, result.collected().size());
        assertNull(result.collected().get(0).bee());
        assertEquals(99, result.collected().get(0).beeIndex(), "and the index is still reported");
        assertEquals(0, service.size(), "the token is still consumed");
    }

    @Test
    void aCandidateNamingAPlayerWhoHasLoggedOutCostsTheTokenAndNotTheSweep() {
        // The monolith's tick dereferenced whatever GamePlayerUtil.getGamePlayer(id) returned. The
        // platform's SimulatorPlayer.get needs Bukkit, so the seam answers null for a stranger - and a
        // null must not abort the pass.
        TokenService service = service();
        service.spawn(token("beam-storm", 10, 64, 10, NOW), 0);
        BssToken second = token("bomb", 20, 64, 20, NOW);
        service.spawn(second, 1);

        TokenService.TickResult result = service.tick(NOW, List.of(
                candidateAt(STRANGER, WORLD, new V3(10, 64, 10)),
                ownerAt(new V3(20, 64, 20))));

        assertEquals(1, result.collected().size(), "the owner still collected their own token");
        assertSame(second, result.collected().get(0).token());
        assertEquals(1, service.size(), "and the stranger's token was consumed rather than left");
    }

    @Test
    void aNullCandidateIsSkippedRatherThanDereferenced() {
        TokenService service = service();
        service.spawn(token("beam-storm", 10, 64, 10, NOW), 0);

        List<TokenService.Candidate> candidates = new ArrayList<>();
        candidates.add(null);
        candidates.add(ownerAt(new V3(10, 64, 10)));

        assertEquals(1, service.tick(NOW, candidates).collected().size());
    }

    // ------------------------------------------------------------------ collect()

    @Test
    void collectConsumesTheTokensAndReportsThemWithTheirBee() {
        TokenService service = service();
        BssToken token = token("beam-storm", 1, 1, 1, NOW);
        service.spawn(token, 1);

        List<CollectedToken> collected = service.collect(owner, List.of(token));

        assertEquals(1, collected.size());
        assertSame(token, collected.get(0).token());
        assertEquals(1, collected.get(0).beeIndex());
        assertSame(owner.getBees().get(1), collected.get(0).bee());
        assertEquals(0, service.size());
    }

    @Test
    void collectingATokenTwicePaysOnce() {
        // `if (beeIndex == null) continue;` - active.remove answering null is how a double collection
        // is refused rather than paid twice.
        TokenService service = service();
        BssToken token = token("beam-storm", 1, 1, 1, NOW);
        service.spawn(token, 0);

        assertEquals(1, service.collect(owner, List.of(token)).size());
        assertEquals(List.of(), service.collect(owner, List.of(token)), "and the second pays nothing");
        assertEquals(0, service.size());
    }

    @Test
    void collectConsumesALinkTokenWithoutReportingIt() {
        // `if (token instanceof TokenLink) continue;` came AFTER `active.remove`, so a link is
        // consumed and produces nothing. That is the whole of the token-link handler's re-entry
        // contract: it calls collectAll from inside its own event, by which point the link is gone.
        TokenService service = service();
        BssToken link = BssToken.link("token-link", WORLD, new V3(1, 1, 1), OWNER, NOW);
        service.spawn(link, 0);

        assertEquals(List.of(), service.collect(owner, List.of(link)));
        assertEquals(0, service.size(), "but it did leave the world");
    }

    @Test
    void collectDoesNotRecheckCanCollectBecauseTheMonolithDidNot() {
        // Both of the monolith's callers fed collect() from getActiveTokens, which had already
        // filtered. A caller that hands it an unfiltered collection is responsible for it, and
        // dropping the token silently would make collectAll and a hand-built collection disagree.
        TokenService service = service();
        BssToken theirs = BssToken.ability("bomb", WORLD, new V3(1, 1, 1), STRANGER, NOW);
        service.spawn(theirs, 0);

        List<CollectedToken> collected = service.collect(owner, List.of(theirs));

        assertEquals(1, collected.size());
        assertFalse(theirs.canCollect(OWNER), "and it still was not collectable by them");
    }

    @Test
    void collectAllTakesEverythingThePlayerMaySeeAndLeavesOtherPlayersTokensAlone() {
        TokenService service = service();
        BssToken mine = token("beam-storm", 1, 1, 1, NOW);
        BssToken alsoMine = token("bomb", 2, 2, 2, NOW);
        BssToken theirs = BssToken.ability("gumdrop-barrage", WORLD, new V3(3, 3, 3), STRANGER, NOW);
        BssToken theirLink = BssToken.link("token-link", WORLD, new V3(4, 4, 4), STRANGER, NOW);
        service.spawn(mine, 0);
        service.spawn(alsoMine, 1);
        service.spawn(theirs, 2);
        service.spawn(theirLink, 3);

        List<CollectedToken> collected = service.collectAll(owner);

        assertEquals(List.of(mine, alsoMine), collected.stream().map(CollectedToken::token).toList());
        assertEquals(2, service.size(), "the stranger's two are still in the world");
    }

    @Test
    void collectRejectsANullCollectionAndNullEntries() {
        TokenService service = service();

        assertEquals(List.of(), service.collect(owner, null));
        assertEquals(List.of(), service.collect(owner, java.util.Arrays.asList((BssToken) null)));
    }

    // ------------------------------------------------------------------ the client payload

    @Test
    void removeClientTokensSendsTheIdsOnTheFrozenChannel() {
        TokenService service = service();
        BssToken first = token("beam-storm", 1, 1, 1, NOW);
        BssToken second = token("bomb", 2, 2, 2, NOW);

        service.removeClientTokens(owner, List.of(first, second));

        ArgumentCaptor<Object> payload = ArgumentCaptor.forClass(Object.class);
        verify(messageService).send(eq(bukkitPlayer), eq(BssChannel.TOKENS_REMOVE),
                payload.capture(), eq(JsonMessageSerializer.class));
        TokensRemovePayload sent = (TokensRemovePayload) payload.getValue();
        assertEquals(Set.of(first.getId(), second.getId()), sent.tokenIds());
    }

    @Test
    void removeClientTokensSendsNothingForAnEmptyOrNullCollection() {
        TokenService service = service();

        service.removeClientTokens(owner, null);
        service.removeClientTokens(owner, List.of());

        verifyNoInteractions(messageService);
    }

    @Test
    void anAbsentBukkitPlayerIsALogLineAndNotASendOrAThrow() {
        // The monolith would have thrown out of `gamePlayer.getPlayer()`. The tokens are already
        // consumed by the time this runs, so the logged-out race costs an animation on a connection
        // that is gone - and a throw here would abort the rest of the collection path.
        TokenService service = service();

        service.removeClientTokens(playerWithBees(STRANGER, 1),
                List.of(token("beam-storm", 1, 1, 1, NOW)));

        verifyNoInteractions(messageService);
    }

    // ------------------------------------------------------------------ payload shape

    @Test
    void thePayloadIsASnapshotOfTheIds() {
        Set<UUID> ids = new java.util.LinkedHashSet<>(List.of(OWNER, STRANGER));
        TokensRemovePayload payload = new TokensRemovePayload(ids);

        ids.add(new UUID(9, 9));
        assertEquals(2, payload.tokenIds().size(), "the caller's set was not aliased");
        assertEquals(Set.of(OWNER, STRANGER), payload.tokenIds());
        assertThrows(UnsupportedOperationException.class, () -> payload.tokenIds().add(new UUID(9, 9)));
    }

    @Test
    void anEmptyPayloadIsEmptyRatherThanNull() {
        assertEquals(Set.of(), new TokensRemovePayload(null).tokenIds());
        assertEquals(Set.of(), new TokensRemovePayload(Set.of()).tokenIds());
    }

    @Test
    void allIsAnUnmodifiableSnapshot() {
        TokenService service = service();
        service.spawn(token("beam-storm", 1, 1, 1, NOW), 0);

        Collection<BssToken> all = service.all();
        assertEquals(1, all.size());
        assertThrows(UnsupportedOperationException.class, () -> all.clear());
        assertEquals(1, service.size(), "and the removal did not reach the registry");
    }

}