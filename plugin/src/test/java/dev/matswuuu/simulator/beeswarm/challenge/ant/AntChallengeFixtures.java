package dev.matswuuu.simulator.beeswarm.challenge.ant;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeConfig;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.AmuletItemFactory;
import dev.matswuuu.simulator.beeswarm.item.jelly.JellyItemFactory;
import dev.matswuuu.simulator.beeswarm.item.treat.TreatItemFactory;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.util.PlayerPosition;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.reward.RewardService;
import dev.matswuuu.simulator.reward.handler.player.GameObjectRewardHandler;
import org.bukkit.entity.Player;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;


/**
 * A real {@link AntChallengeService} over the <b>shipped</b> {@code challenge.yml}, beside
 * {@link dev.matswuuu.simulator.beeswarm.user.PollenFixtures} and
 * {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutFixtures} for the same reason: the funnel,
 * the sprout sweep and now the challenge sweep each had one recipe and this is the third.
 *
 * <h2>What is real and what is not, and why the split lands here</h2>
 *
 * <p>Real: the shipped reward table and wave ladder, a {@link FieldService} over an in-code {@code ant}
 * field (the same shape {@code PollenFixtures} builds, because a real {@code Field} needs a
 * {@link FieldArea} the config does not carry), a {@link GameObjectService} over the three shipped item
 * catalogues whose names the reward table uses, and the <b>platform's</b> {@link RewardService} with the
 * platform's own {@link GameObjectRewardHandler}.
 *
 * <p>Mocked: {@link MessageService}, which is the platform's socket and nothing in this repository can
 * build it, so the four frozen sends go nowhere and {@link #sent()} is where a test looks for them.
 * {@link Player} is a Mockito mock too, because {@code Player} is a Bukkit interface and only
 * {@code messageService.send} ever sees one.
 *
 * <h2>The arena is in code, and the numbers in it are the shipped field's own</h2>
 *
 * <p>{@link #ARENA} is a radius-8, height-0 cylinder — {@code configs/field.yml}'s rule for all sixteen
 * fields — so the monolith's {@code + 2} radius and {@code + 8} height expansions produce a radius of
 * 10 and a height of 8 around {@code (0, 64, 0)}. A test that wanted a different arena builds its own
 * {@link FieldService}; the point of doing it here once is that every other test inherits the same
 * geometry rather than restating it.
 *
 * <h2>The clock is an {@link AtomicLong} and the reward dice are seeded</h2>
 *
 * <p>The clock is the service's <em>and</em> every {@link PlayerAntChallengeData}'s, which is the point:
 * a service and its round records that disagreed about the time would be the defect this slice's
 * injected clock exists to rule out. The seed is the {@link SproutFixtures} one, so a band's two rolls
 * are reproducible.
 */
public final class AntChallengeFixtures {

    /** Wall-clock now for a fixture that does not move it. */
    public static final long T0 = 1_700_000_000_000L;

    /** The seed the reward dice use, so a band's rows are reproducible. */
    public static final long SEED = 20260929L;

    /** The world id every fixture field and position uses. A platform id, never a Bukkit name. */
    public static final String WORLD = "apiary";

    /**
     * The arena's own cylinder: {@code configs/field.yml}'s rule for all sixteen fields.
     *
     * <p>Radius 8 and height 0, which is what that file states for every field, and mid {@code (0, 64,
     * 0)} so a fixture flower's position is inside it. {@link AntChallengeService#ARENA_EXTRA_RADIUS}
     * and {@link #ARENA_EXTRA_HEIGHT} grow it to 10 and 8.
     */
    public static final FieldArea AREA = new FieldArea(WORLD, new V3(0, 64, 0), 8.0D, 0.0D);

    /** The {@code ant} field: the one {@link FieldColor#INFINITIVE} field of the sixteen. */
    public static Field antField() {
        return new Field(AntChallengeService.ARENA_FIELD_NAME, 20, 1, FieldColor.INFINITIVE,
                Map.of(dev.matswuuu.simulator.beeswarm.stat.PollenColor.RED, 35.0,
                        dev.matswuuu.simulator.beeswarm.stat.PollenColor.BLUE, 45.0,
                        dev.matswuuu.simulator.beeswarm.stat.PollenColor.WHITE, 2.0),
                AREA);
    }

    /** A field service over {@link #antField()}, with the coinciding world table. */
    public static FieldService fields() {
        return fields(List.of(antField()));
    }

    /** A field service over exactly the fields given, so a test can withhold the arena. */
    public static FieldService fields(List<Field> fields) {
        return new FieldService(TestWorldIds.NAMED, fields);
    }

    /** The shipped {@code challenge.yml} as a supplier. */
    public static ConfigSupplier<AntChallengeConfig> shippedConfig() {
        return BssTestConfigs.challengeConfig();
    }

    /**
     * A real {@link GameObjectService} over the three shipped catalogues the reward table names from.
     *
     * <p>Treats for {@code sunflower-seed} and {@code pineapple}, amulets for the five ant amulets.
     * {@code stinger} is deliberately absent — it is the monolith's {@code item.base.other} inventory
     * family, which is not ported, and its absence is what makes the three upper bands refuse.
     */
    public static GameObjectService catalogue() {
        GameObjectService catalogue = new GameObjectService();
        catalogue.registerConfig(BssTestConfigs.treatConfig());
        catalogue.registerFactory(new TreatItemFactory());
        catalogue.registerConfig(BssTestConfigs.jellyConfig());
        catalogue.registerFactory(new JellyItemFactory());
        catalogue.registerConfig(BssTestConfigs.amuletConfig());
        catalogue.registerFactory(new AmuletItemFactory(BssTestConfigs.statService()));
        return catalogue;
    }

    /** The platform's own reward service, with the platform's own handler. */
    public static RewardService rewardService(GameObjectService catalogue) {
        RewardService rewardService = new RewardService();
        rewardService.registerHandler(
                new GameObjectRewardHandler(catalogue, new BeeSwarmPlayerService(null, null)));
        return rewardService;
    }

    /** A Bukkit player mock, which is all the message service ever sees. */
    public static Player bukkitPlayer() {
        return Mockito.mock(Player.class);
    }

    /**
     * The four channels this slice sends on, read off the frozen {@link BssChannel}.
     *
     * <p>Asserted rather than assumed: {@code BssChannel} is in the frozen {@code commons} module and
     * all four of these were declared there before this slice existed, which is why no channel was
     * added. The three the mob and lawnmower half sent on are deliberately <b>not</b> here.
     */
    public static List<String> channels() {
        return List.of(BssChannel.ANT_CHALLENGE_START, BssChannel.ANT_CHALLENGE_END,
                BssChannel.ANT_CHALLENGE_NEW_ROUND, BssChannel.ANT_CHALLENGE_DATA_UPDATE);
    }

    /** A player position at the arena's own midpoint, so it is inside every arena a test builds. */
    public static PlayerPosition inside() {
        return new PlayerPosition(WORLD, 0, 64, 0);
    }

    /** A position one block past the arena's radius-10 edge at mid height. */
    public static PlayerPosition outside() {
        return new PlayerPosition(WORLD, 11, 64, 0);
    }

    /** A position in a world this platform does not manage, which is never inside an arena. */
    public static PlayerPosition elsewhere() {
        return PlayerPosition.detached(0, 64, 0);
    }

    /** One game player, with nothing special about it. */
    public static BeeSwarmPlayer player(UUID id) {
        return BssTestConfigs.withInventoryLimits(new BeeSwarmPlayer(id));
    }

    /** One game player whose id is the one this fixture uses for {@link Harness#player}. */
    public static final UUID PLAYER_ID = new UUID(0xA27, 0xC1);

    /**
     * One service, with every seam a test can reach.
     *
     * <p>Built rather than composed so a test can move the clock, read the sends and see where a
     * teleport sent the player without reaching into the service's collaborators. The Bukkit lookup and
     * the position lookup are two separate maps on purpose: a test that wants "the player logged out"
     * clears one and not the other, which is the logged-out race the seams exist to make expressible.
     */
    public static final class Harness {

        private final AtomicLong clock = new AtomicLong(T0);
        private final Map<UUID, Player> bukkit = new java.util.HashMap<>();
        private final Map<UUID, PlayerPosition> where = new java.util.HashMap<>();
        private final Map<UUID, BeeSwarmPlayer> game = new java.util.HashMap<>();
        private final List<Sent> sent = new ArrayList<>();
        private final List<V3> teleportedInto = new ArrayList<>();
        private final List<BeeSwarmPlayer> teleportedOut = new ArrayList<>();
        private final GameObjectService catalogue = AntChallengeFixtures.catalogue();
        private final FieldService fields;
        private final ConfigSupplier<AntChallengeConfig> config;
        private final MessageService messages = Mockito.mock(MessageService.class);
        private final AntChallengeService service;

        private Harness(FieldService fields, ConfigSupplier<AntChallengeConfig> config) {
            this.fields = fields;
            this.config = config;
            this.service = new AntChallengeService(
                    fields,
                    config,
                    this.clock::get,
                    id -> this.bukkit.get(id),
                    id -> this.where.get(id),
                    id -> this.game.get(id),
                    rewardService(this.catalogue),
                    this.catalogue,
                    new Random(SEED),
                    this.messages,
                    (player, mid) -> this.teleportedInto.add(mid),
                    player -> this.teleportedOut.add(player));
            Mockito.doAnswer(invocation -> {
                this.sent.add(new Sent(invocation.getArgument(1), invocation.getArgument(2)));
                return null;
            }).when(this.messages).send(Mockito.any(Player.class), Mockito.anyString(),
                    Mockito.any(), Mockito.any());
        }

        /** A harness over the shipped {@code challenge.yml} and a field service holding the arena. */
        public static Harness over() {
            return new Harness(AntChallengeFixtures.fields(), AntChallengeFixtures.shippedConfig());
        }

        /** A harness whose field catalogue does not declare the arena. */
        public static Harness withoutArena() {
            return new Harness(AntChallengeFixtures.fields(List.of()),
                    AntChallengeFixtures.shippedConfig());
        }

        /** A harness over a different config, for a test that needs its own bands. */
        public static Harness over(ConfigSupplier<AntChallengeConfig> config) {
            return new Harness(AntChallengeFixtures.fields(), config);
        }

        /**
         * A harness over the shipped config and a field service the CALLER supplies.
         *
         * <p>For a test whose field is a {@link dev.matswuuu.simulator.beeswarm.field.PollenFixtures}
         * one rather than the arena — {@code PollenManagerNotificationTest}'s two ant-challenge proofs,
         * which need the arena's <em>name</em> to be something else so the listener declines, and the
         * arena's <em>colour</em> to be {@code INFINITIVE} so the funnel pays no pollen.
         */
        public static Harness over(FieldService fields) {
            return new Harness(fields, AntChallengeFixtures.shippedConfig());
        }

        /** The service under test. */
        public AntChallengeService service() {
            return this.service;
        }

        /** The clock the service and every round record share. */
        public AtomicLong clock() {
            return this.clock;
        }

        /** Moves the clock. A test that opens a round has to move it past the three-second lock. */
        public Harness at(long millis) {
            this.clock.set(millis);
            return this;
        }

        /** The clock's value. */
        public long now() {
            return this.clock.get();
        }

        /** Every send, in order. */
        public List<Sent> sent() {
            return List.copyOf(this.sent);
        }

        /** Every channel anything was sent on, in order. */
        public List<String> channelsSent() {
            return this.sent.stream().map(Sent::channel).toList();
        }

        /** Where a start sent the player, as the {@code V3} the teleport seam was handed. */
        public List<V3> teleportedInto() {
            return List.copyOf(this.teleportedInto);
        }

        /** Who an end put back on the arena world's spawn. */
        public List<BeeSwarmPlayer> teleportedOut() {
            return List.copyOf(this.teleportedOut);
        }

        /**
         * The game-object catalogue the reward validation reads.
         *
         * <p>Named {@code objects} and not {@code catalogue}: this class has a field called
         * {@code catalogue} whose initializer calls {@link AntChallengeFixtures#catalogue()}, and a
         * method of the same name here would be what that initializer resolved to — returning a field
         * that is still null. That is a self-reference that compiles, initialises to null and fails at
         * the first constructor argument.
         */
        public GameObjectService objects() {
            return this.catalogue;
        }

        /** The field service the arena and the pollen filter read. */
        public FieldService fields() {
            return this.fields;
        }

        /** The config this service reads per call, for a test that wants to assert on the shipped table. */
        public ConfigSupplier<AntChallengeConfig> shippedConfig() {
            return this.config;
        }

        /**
         * Drops a player from the <b>game</b> lookup only, leaving the Bukkit and position lookups
         * intact.
         *
         * <p>The mirror image of "logged out", and the one {@link
         * dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService#endChallenge} is guarded
         * against: a challenge in the registry whose owner the platform can no longer resolve is paid
         * nothing and ends silently. The sweep's own check is the Bukkit lookup, so a player in this
         * state survives a sweep and is dropped by nothing — which is exactly the monolith's situation
         * and why the two seams are separate maps rather than one.
         */
        public Harness forget(UUID id) {
            this.game.remove(id);
            return this;
        }

        /**
         * Registers a player as present in all three lookups, inside the arena by default.
         *
         * <p>The game lookup is a <em>reference</em> and the Bukkit one is a mock, so {@link
         * BeeSwarmPlayer#getPlayer()} is not involved: the service never asks the game player for its
         * Bukkit entity, which is the whole point of the two seams.
         */
        public BeeSwarmPlayer player() {
            return player(new UUID(0xA27, 0xC1), inside());
        }

        /**
         * Removes a player from all three lookups: the Bukkit one, the position one and the game one.
         *
         * <p>"The player has gone entirely", which is the state the sweep's second drop condition
         * handles. {@link #forget(UUID)} removes only the game one, and {@link #player(UUID,
         * PlayerPosition)} only ever adds — so a test that wants the third of the three races has to say
         * which one it is asking about rather than passing a null that could mean any of them.
         */
        public Harness leave(UUID id) {
            this.bukkit.remove(id);
            this.where.remove(id);
            this.game.remove(id);
            return this;
        }

        /** Registers a player under an explicit id and position. */
        public BeeSwarmPlayer player(UUID id, PlayerPosition position) {
            BeeSwarmPlayer player = AntChallengeFixtures.player(id);
            this.game.put(id, player);
            if (position != null) {
                this.bukkit.put(id, bukkitPlayer());
                this.where.put(id, position);
            }
            return player;
        }

    }

    /**
     * One recorded send.
     *
     * @param channel the frozen {@link BssChannel} string
     * @param payload the payload record, which is what a test asserts on
     */
    public record Sent(String channel, Object payload) {
    }

    private AntChallengeFixtures() {
    }

}