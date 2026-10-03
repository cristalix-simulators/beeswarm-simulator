package dev.matswuuu.simulator.beeswarm.field.sprout;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.jelly.JellyItemFactory;
import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemFactory;
import dev.matswuuu.simulator.beeswarm.item.treat.TreatItemFactory;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.user.PollenFixtures;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.reward.RewardService;
import dev.matswuuu.simulator.reward.handler.player.GameObjectRewardHandler;
import org.bukkit.entity.Player;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A real {@link SproutService} for a test that needs one, beside {@link PollenFixtures} and
 * {@link dev.matswuuu.simulator.beeswarm.passive.PassiveFixtures} for the same reason: the funnel and
 * the two gathering passives each had one recipe and this is the third.
 *
 * <h2>What is real and what is not, and why the split lands here</h2>
 *
 * <p>Real: the <b>shipped</b> {@code sprout.yml} catalogue, a {@link GameObjectService} over three
 * of the shipped item catalogues ({@code treat.yml}, {@code jelly.yml},
 * {@code specialItem.yml}), the <b>platform's</b> {@link RewardService} with the platform's own
 * {@link GameObjectRewardHandler}, and the fields of whatever {@link FieldService} the caller hands
 * over.
 *
 * <p>Mocked: {@link MessageService}, which is the platform's socket — the composition root reaches it
 * through {@code SimulatorModule.preInit()} and nothing in this repository can build it. So the
 * three {@code bss:sprout-*} sends go nowhere and the chat seams are no-ops.
 *
 * <p><b>That is the right place for the split,</b> because {@link BssSproutSystemTest} needs to
 * assert on those sends and this fixture is also what
 * {@code PollenManagerNotificationTest.theRealThreeListenerChainPaysExactlyWhatNoListenerPays} uses
 * to prove the money path is untouched. A payout test needs a real catalogue and a mocked socket; a
 * payload test needs the reverse. Neither wants the other's assertions.
 */
public final class SproutFixtures {

    /**
     * The seed every drawer here uses.
     *
     * <p>{@link SproutService} takes its own {@link Random} so a pop's rolls are reproducible, and
     * this is the value. The weighted <em>kind</em> draw is not seeded — {@code WeightedRandomPicker}
     * captures a {@code ThreadLocalRandom} at construction — which is why the tests that need a
     * deterministic kind collapse {@code sproutChances} to one entry instead.
     */
    public static final long SEED = 20260929L;

    /** Wall-clock now for a fixture that does not move it; {@code fadeTime} is added on top. */
    public static final long T0 = 1_700_000_000_000L;

    private static final AtomicLong CLOCK = new AtomicLong(T0);
    private static final AtomicLong WORLD_TIME = new AtomicLong(6_000L);

    private SproutFixtures() {
    }

    /** The shipped {@code sprout.yml} catalogue as a supplier. */
    public static ConfigSupplier<SproutConfig> shippedConfig() {
        return BssTestConfigs.sproutConfig();
    }

    /**
     * A real {@link GameObjectService} over three of the shipped item catalogues.
     *
     * <p>{@link BssSpecialItemFactory} is here for {@code gumdrops}, which is the gummy sprout's
     * only row; without it the gummy and moon sprouts — the only two whose tables pay at all — would
     * have no resolvable item between them.
     */
    public static GameObjectService catalogue() {
        GameObjectService catalogue = new GameObjectService();
        catalogue.registerConfig(BssTestConfigs.treatConfig());
        catalogue.registerFactory(new TreatItemFactory());
        catalogue.registerConfig(BssTestConfigs.jellyConfig());
        catalogue.registerFactory(new JellyItemFactory());
        catalogue.registerConfig(BssTestConfigs.specialItemConfig());
        catalogue.registerFactory(new BssSpecialItemFactory());
        return catalogue;
    }

    /** The platform's own reward service, with the platform's own handler. */
    public static RewardService rewardService(GameObjectService catalogue) {
        RewardService rewardService = new RewardService();
        rewardService.registerHandler(
                new GameObjectRewardHandler(catalogue, new BeeSwarmPlayerService(null, null)));
        return rewardService;
    }

    /** The service's clock, shared so a test that moves it is the only thing that moves it. */
    public static AtomicLong clock() {
        return CLOCK;
    }

    /** The seam for {@code Bukkit.getWorlds().getFirst().getTime()} — the moon rule's clock. */
    public static AtomicLong worldTime() {
        return WORLD_TIME;
    }

    /**
     * A real service over {@code fields}, with the shipped config and no-op chat and message seams.
     *
     * <p>No online players and a {@link Bukkit#getPlayer} seam that answers {@code null}, so the
     * sends are no-ops and a test that wants to assert on them builds its own — which is what
     * {@code BssSproutSystemTest}'s harness does.
     */
    public static SproutService serviceOver(FieldService fields) {
        return serviceOver(fields, shippedConfig(), List.of(), id -> null);
    }

    /**
     * The full form: the online players, the Bukkit lookup and the config are all arguments.
     *
     * @param config      the catalogue to read; {@link #shippedConfig()} unless a test narrows it
     * @param online      who {@code bss:sprout-spawn} and {@code bss:sprout-info-upd} go to
     * @param bukkit      id → Bukkit player, the {@code Bukkit::getPlayer} seam. {@code null} for a
     *                    service whose sends are not under test
     */
    public static SproutService serviceOver(FieldService fields,
                                            ConfigSupplier<SproutConfig> config,
                                            List<BeeSwarmPlayer> online,
                                            java.util.function.Function<UUID, Player> bukkit) {
        return new SproutService(config,
                fields.getFields(),
                new Random(SEED),
                CLOCK::get,
                WORLD_TIME::get,
                rewardService(catalogue()),
                catalogue(),
                Mockito.mock(MessageService.class),
                () -> List.copyOf(online),
                bukkit == null ? id -> null : bukkit,
                message -> { },
                (player, text) -> { });
    }

    /**
     * The three channels this slice sends on, read off the frozen {@code BssChannel}.
     *
     * <p>Asserted rather than assumed: {@code BssChannel} is in the frozen {@code commons} module and
     * all three of these were declared there before this slice existed, which is why no channel was
     * added. See each payload's class comment.
     */
    public static List<String> channels() {
        return List.of(BssChannel.SPROUT_SPAWN, BssChannel.SPROUT_REMOVE,
                BssChannel.SPROUT_INFORMATION_UPDATE);
    }

    /** A player the funnel will pay and the reward service can add to. See {@link PollenFixtures}. */
    public static BeeSwarmPlayer player() {
        BeeSwarmPlayer player = BssTestConfigs.withInventoryLimits(PollenFixtures.player());
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("fire", 1, 0L));
        return player;
    }

    /** An empty list of online players, which is what a test that sends nothing wants. */
    public static List<BeeSwarmPlayer> nobody() {
        return new ArrayList<>();
    }

}
