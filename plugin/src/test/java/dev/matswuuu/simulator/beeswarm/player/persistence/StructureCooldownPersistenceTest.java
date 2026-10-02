package dev.matswuuu.simulator.beeswarm.player.persistence;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.structure.StructureService;
import dev.matswuuu.simulator.beeswarm.structure.StructureType;
import dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructure;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The structure cooldown map's half of {@link BeeSwarmPlayerDocument}, and the exploit it closes.
 *
 * <h2>Why this field exists at all</h2>
 *
 * <p>The monolith's {@code User.cooldownMap} was a plain {@code Map<String, Long>} on the Mongo
 * {@code @Document User}, so a booster's one-hour cooldown survived a reconnect. An in-session map
 * would not: the cheapest exploit this game would have is press {@code booster-red}, log out, log
 * in, press it again — four seconds for an hour of doubled pollen on a field.
 *
 * <p>So the wall-clock <em>deadline</em> is stored, not a remaining duration. A save taken before a
 * deadline comes back as a cooldown that has already lapsed, which is what
 * {@link #aDeadlineThatLapsedWhileThePlayerWasOfflineIsRestoredAsALapsedOne()} asserts; storing a
 * remaining duration would hand back a fresh hour instead.
 */
class StructureCooldownPersistenceTest {

    private static final UUID ID = UUID.randomUUID();
    private static final long T0 = 1_700_000_000_000L;
    private static final long ONE_HOUR = 3_600_000L;

    private static BoosterStructure booster() {
        return new BoosterStructure(StructureType.BOOSTER, "booster-red", "booster-red",
                ONE_HOUR, FieldColor.RED);
    }

    private static StructureService service(AtomicLong clock) {
        StructureService service =
                new StructureService(java.util.Map.of("booster-red", booster()), clock::get);
        service.register(StructureType.BOOSTER, (p, s) -> StructureService.Outcome.ACTIVATED);
        return service;
    }

    @Test
    void aDeadlineSurvivesASaveAndStillRefusesThePress() {
        AtomicLong clock = new AtomicLong(T0);
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);
        service(clock).press(player, booster());

        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.write(player);
        BeeSwarmPlayer restored = document.read();

        assertEquals(T0 + ONE_HOUR, restored.getStructureCooldowns().get("booster-red"),
                "the absolute deadline, not a remaining duration");

        clock.set(T0 + 1_000L);
        assertEquals(StructureService.Outcome.COOLDOWN,
                service(clock).press(restored, booster()),
                "one second after the press the deadline is an hour away: this is the relog exploit "
                        + "the persistence closes");
    }

    @Test
    void aDeadlineThatLapsedWhileThePlayerWasOfflineIsRestoredAsALapsedOne() {
        AtomicLong clock = new AtomicLong(T0);
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);
        service(clock).press(player, booster());

        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.write(player);

        clock.set(T0 + ONE_HOUR + 60_000L);
        BeeSwarmPlayer restored = document.read();

        assertEquals(StructureService.Outcome.ACTIVATED, service(clock).press(restored, booster()),
                "the deadline is an instant, so a save taken after it lapses restores a cooldown that "
                        + "has already expired rather than a fresh hour");
    }

    @Test
    void theDocumentDoesNotAliasThePlayersLiveMap() {
        // The player's map is live and the document's is not. An alias would let a save observe a
        // press that happened after it was taken - which for a deadline means writing a cooldown the
        // player never actually started.
        AtomicLong clock = new AtomicLong(T0);
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);
        service(clock).press(player, booster());

        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.write(player);
        assertNotSame(player.getStructureCooldowns(), document.getStructureCooldowns());

        BeeSwarmPlayer restored = document.read();
        assertNotSame(restored.getStructureCooldowns(), document.getStructureCooldowns(),
                "read() installs a map that is not the document's either");
        assertNotSame(restored.getStructureCooldowns(), player.getStructureCooldowns());
    }

    @Test
    void aDocumentWrittenBeforeThisFieldExistedComesBackWithNoCooldownsRatherThanThrowing() {
        // The good failure. The field's initialiser only covers an ABSENT key; @Data's setter also
        // makes a stored `{"structureCooldowns": null}` possible, so both are handled - and neither
        // costs the player anything except one free press.
        BeeSwarmPlayerDocument absent = new BeeSwarmPlayerDocument();
        assertTrue(absent.read().getStructureCooldowns().isEmpty());

        BeeSwarmPlayerDocument explicitNull = new BeeSwarmPlayerDocument();
        explicitNull.setStructureCooldowns(null);
        BeeSwarmPlayer restored = explicitNull.read();
        assertTrue(restored.getStructureCooldowns().isEmpty(),
                "a stored null must be an empty map, not an NPE on the next press");
        assertNull(restored.getStructureCooldowns().get("booster-red"));
    }

    @Test
    void aDocumentWithNoPressesInItWritesAndReadsAnEmptyMap() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.write(new BeeSwarmPlayer(ID));

        BeeSwarmPlayer restored = document.read();
        assertTrue(restored.getStructureCooldowns().isEmpty());
        assertFalse(document.getStructureCooldowns().containsKey("booster-red"));
    }

    @Test
    void anUnpressedStructureIsNotWrittenAndTheOtherIdSurvives() {
        AtomicLong clock = new AtomicLong(T0);
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);
        player.getStructureCooldowns().put("booster-white", T0 + 5L);

        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.write(player);
        BeeSwarmPlayer restored = document.read();

        assertEquals(1, restored.getStructureCooldowns().size(),
                "only pressed structures have a deadline, so the map does not grow to ten entries "
                        + "per player and never shrink");
        assertEquals(T0 + 5L, restored.getStructureCooldowns().get("booster-white"));
        assertNull(restored.getStructureCooldowns().get("booster-red"));
    }

    @Test
    void aNullDeadlineInAStoredRowIsDroppedRatherThanUnboxedIntoTheTick() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        java.util.Map<String, Long> rows = new java.util.LinkedHashMap<>();
        rows.put("booster-red", null);
        rows.put("booster-white", T0 + 5L);
        document.setStructureCooldowns(rows);

        BeeSwarmPlayer restored = document.read();

        assertEquals(1, restored.getStructureCooldowns().size());
        assertNull(restored.getStructureCooldowns().get("booster-red"),
                "a null deadline would unbox to an NPE the next time StructureService pressed with it");
        assertEquals(T0 + 5L, restored.getStructureCooldowns().get("booster-white"));
    }
}