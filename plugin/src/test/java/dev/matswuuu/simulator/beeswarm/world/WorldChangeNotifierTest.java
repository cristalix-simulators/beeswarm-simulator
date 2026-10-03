package dev.matswuuu.simulator.beeswarm.world;

import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The world family's one live server-side behaviour: the {@code bss:change_world} producer.
 *
 * <h2>Why this class exists at all</h2>
 *
 * <p>Everything else in the monolith's world family is superseded by the platform — the catalogue,
 * both lookups, the teleport, the accessible filter, the menu and both commands. This is the
 * exception, and it is the exception because a search of every class in the resolved
 * {@code dev.matswuuu.simulator:plugin} jar finds the string {@code change_world} <b>nowhere in
 * it</b>. Before this slice the frozen constant in {@code BssChannel} had no writer in either
 * repository, so the monolith's client-side {@code WorldService} — which keeps a {@code worldName}
 * and fires an element event and a world event on receipt — was listening to nothing.
 *
 * <h2>What is asserted, and what deliberately is not</h2>
 *
 * <p>The two resolutions and the one skip, driven through {@link WorldChangeNotifier#send} being
 * overridden so no Bukkit server is needed. <b>The packet bytes are not asserted</b>: they are a lone
 * {@code writeString} on a Wada transfer, and
 * {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandlerTest} sets the
 * precedent for leaving a Wada send to be read rather than reimplemented in a test. What is asserted
 * is that the <em>right string</em> reaches the send, because that is the part carrying a decision —
 * the starting world on login, the arrived-in world on a change, nothing at all for a world the
 * platform does not manage.
 *
 * <h2>The unmanaged-world skip is the load-bearing assertion here</h2>
 *
 * <p>The monolith wrote {@code beeSwarmWorld.getMapName()} with no null check and raised an NPE
 * inside a LOWEST listener for a player who changed world into anything the game did not own.
 * Bukkit catches and logs a listener exception and carries on, so the <em>observable</em> monolith
 * behaviour for that case and this skip are the same — the client is not told — and only the stack
 * trace is gone. A test demanding the throw would be asserting a log line; one demanding a send would
 * be asserting a payload no client could use. Silence is the behaviour, and silence is what this
 * pins.
 */
class WorldChangeNotifierTest {

    private static final String START = "apiary";
    private static final String FIELDS = "fields";
    private static final String UNMANAGED = null;

    private Player player;
    private World bukkitWorld;
    private String currentWorldId;
    private RecordingNotifier notifier;

    @BeforeEach
    void setUp() {
        this.bukkitWorld = mock(World.class);
        this.player = mock(Player.class);
        when(this.player.getWorld()).thenReturn(this.bukkitWorld);
        this.currentWorldId = FIELDS;
        this.notifier = new RecordingNotifier();
    }

    /** The composition root's Bukkit&rarr;id translation, with {@link #currentWorldId} as its answer. */
    private String resolve(World world) {
        return this.bukkitWorld == world ? this.currentWorldId : UNMANAGED;
    }

    private void arrivingIn(String worldId) {
        this.currentWorldId = worldId;
    }

    // ---------------------------------------------------------------- the two sends

    @Test
    @DisplayName("a join seeds the starting world even when the player stands elsewhere")
    void aJoinSeedsTheStartingWorld() {
        arrivingIn(FIELDS);

        this.notifier.joinOnly(this.player);

        assertEquals(List.of(START), this.notifier.sent,
                "the seed is the STARTING world and not the world the player happens to be standing "
                        + "in: the monolith's login handler both told the client START and teleported "
                        + "there in the same tick, and at MONITOR this handler runs after the platform's "
                        + "initializer has done that teleport - so the two agree in practice and the "
                        + "starting world is the one to name when they somehow do not");
    }

    @Test
    @DisplayName("a world change reports the world arrived in")
    void aChangeReportsTheArrivedInWorld() {
        arrivingIn(FIELDS);

        this.notifier.report(this.player);

        assertEquals(List.of(START, FIELDS), this.notifier.sent,
                "two sends and not one: the seed the client needs because it starts with an empty "
                        + "worldName, then the update. Collapsing them would leave a login that "
                        + "changes no world with nothing at all");
    }

    @Test
    @DisplayName("a change into a world the platform does not manage says nothing")
    void anUnmanagedWorldIsSkippedRatherThanReported() {
        arrivingIn(UNMANAGED);

        this.notifier.report(this.player);

        assertEquals(List.of(START), this.notifier.sent,
                "the seed still goes out; only the change is dropped. Sending a null world id would "
                        + "be a payload no client could use, and the monolith's NPE here was caught "
                        + "and logged by Bukkit, which means it told the client nothing either");
    }

    // ---------------------------------------------------------------- independence

    @Test
    @DisplayName("the two handlers are independent — a change alone reports, a join alone seeds")
    void theTwoHandlersAreIndependent() {
        this.notifier.changeOnly(this.player);
        assertEquals(List.of(FIELDS), this.notifier.sent, "a change reports on its own");

        this.notifier.sent.clear();
        this.notifier.joinOnly(this.player);
        assertEquals(List.of(START), this.notifier.sent, "a join seeds on its own");
    }

    @Test
    @DisplayName("a join into an unmanaged world still seeds — the seed never consults the world")
    void aJoinDoesNotDependOnTheWorldResolving() {
        arrivingIn(UNMANAGED);

        this.notifier.joinOnly(this.player);

        assertTrue(this.notifier.sent.contains(START),
                "the join handler reads the starting-world seam and nothing else, so a player "
                        + "standing in a world the platform does not manage is still told what the "
                        + "game thinks the starting world is");
    }

    // ---------------------------------------------------------------- the loud half

    @Test
    @DisplayName("a starting-world seam answering null fails loudly instead of sending null")
    void aNullStartingWorldIsLoud() {
        RecordingNotifier nullSeam = new RecordingNotifier(() -> null);

        NullPointerException thrown = assertThrows(NullPointerException.class,
                () -> nullSeam.joinOnly(this.player),
                "a client told \"no world\" is worse than a failed login, and getStartingWorld() "
                        + "cannot produce null - so a null here means a seam wired to something "
                        + "else, which is exactly what should be loud");

        assertTrue(thrown.getMessage().contains("starting world"),
                "and the message has to say which seam, or the stack trace points at a listener:\n"
                        + thrown.getMessage());
        assertEquals(List.of(), nullSeam.sent, "and nothing went on the wire");
    }

    /** Records what would have gone on the wire, so no Bukkit server has to exist. */
    private final class RecordingNotifier extends WorldChangeNotifier {

        private final List<String> sent = new ArrayList<>();

        private RecordingNotifier() {
            this(() -> START);
        }

        private RecordingNotifier(java.util.function.Supplier<String> startingWorldId) {
            super(startingWorldId, WorldChangeNotifierTest.this::resolve);
        }

        private void joinOnly(Player player) {
            super.onJoin(new Join(player));
        }

        private void changeOnly(Player player) {
            super.onPlayerChangedWorld(new Change(player, null));
        }

        @Override
        protected void send(Player player, String worldId) {
            this.sent.add(worldId);
        }
    }

    /**
     * The two event types carry a lot of surface and the handlers only read {@code getPlayer()}, so
     * subclasses are enough and keep the test off a live server. If a future diamondpaper makes
     * either final this fails loudly rather than silently skipping.
     */
    private static final class Join extends org.bukkit.event.player.PlayerJoinEvent {
        private Join(Player player) {
            super(player, "join");
        }
    }

    private static final class Change extends org.bukkit.event.player.PlayerChangedWorldEvent {
        private Change(Player player, World from) {
            super(player, from);
        }
    }

}