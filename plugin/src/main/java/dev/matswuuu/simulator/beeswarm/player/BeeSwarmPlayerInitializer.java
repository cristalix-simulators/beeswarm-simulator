package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.GameServices;
import dev.matswuuu.simulator.battlepass.BattlePassService;
import dev.matswuuu.simulator.booster.BoosterService;
import dev.matswuuu.simulator.chat.ChatService;
import dev.matswuuu.simulator.leaderboard.LeaderboardService;
import dev.matswuuu.simulator.event.EventService;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.aura.AuraService;
import dev.matswuuu.simulator.game.perk.PerkService;
import dev.matswuuu.simulator.game.pet.PetService;
import dev.matswuuu.simulator.game.resource.config.GameResourceConfig;
import dev.matswuuu.simulator.guide.GuideService;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.player.SimulatorPlayerInitializer;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import dev.matswuuu.simulator.rebirth.RebirthService;
import dev.matswuuu.simulator.resourcepack.ResourcePackService;
import dev.matswuuu.simulator.settings.PlayerSettingsService;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.vip.VipService;
import dev.matswuuu.simulator.visual.VisualObjectService;
import dev.matswuuu.simulator.world.SimulatorWorldService;

/**
 * Beeswarm's player initializer: the platform's 19 services plus one {@link GameServices} bundle.
 *
 * <p>The base class has exactly one constructor - the bind category and 19 services, 20 arguments
 * in a fixed order - so this class only reorders <em>where</em> the game-specific argument sits.
 * {@link GameServices} goes first, separated by a blank line from the platform block, because it is
 * the only argument that will change as the waves land: a later wave adds its swarm service to the
 * record and this constructor gains no parameter. {@code alien-simulator} appends eight game
 * services to the end of a 27-argument call instead, which is why twelve of its call sites re-cast
 * {@code playerService} to get at them.
 *
 * <p><b>Do not pass the module in.</b> {@code SimulatorModule}'s service fields are
 * {@code protected} - readable from a subclass, invisible to an unrelated class - so a
 * {@code module.worldService} here would not compile, and the workaround (a getter per service)
 * trades one coupling for twenty.
 *
 * <p>Wave 1 overrides no hooks. Offline pollen and honey belong in {@code initializeData}, which
 * runs on every load rather than only on first join, and there is no offline accrual yet.
 *
 * <p><b>This call site tracks the published artifact, not simulator-core's source tree.</b> This
 * project depends on {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} as a released jar, and
 * Gradle prefers the remote timestamped build over {@code mavenLocal} for SNAPSHOTs — so the
 * source tree is not necessarily what this compiles against.
 *
 * <p>This has already bitten once. The tree's {@code SimulatorPlayerInitializer} gained a trailing
 * {@code LeaderboardService} (20 arguments → 21) while the published jar still had 20; the branch
 * was written against the jar, and a later publish broke the build with a constructor-arity
 * error. That is the intended failure mode: loud, immediately diagnosable, and fixed in one place.
 * <b>When a simulator-core publish changes this constructor, update the whole parameter list
 * here and in {@code BeeSwarmSimulatorModule.getPlayerInitializer()} in the same change</b> — they
 * are two halves of one signature, and the compiler will not tell you about the other one.
 */
public class BeeSwarmPlayerInitializer extends SimulatorPlayerInitializer<BeeSwarmPlayer> {

    public static final String BIND_CATEGORY = "Beeswarm Simulator";

    /**
     * The game's own services.
     *
     * <p>DOC DRIFT (this file is frozen; fix when the freeze lifts): this used to say
     * {@code GameServices} was an empty record in Wave 1. Task 12 gave it one component, the
     * {@code ServerBeeEntityController}, which this class does not yet read.
     */
    private final GameServices gameServices;

    public BeeSwarmPlayerInitializer(
            GameServices gameServices,
            SimulatorWorldService worldService,
            SimulatorPlayerService<?> playerService,
            ResourcePackService resourcePackService,
            StatService statService,
            GameObjectService gameObjectService,
            AuraService auraService,
            PetService petService,
            PerkService perkService,
            EventService eventService,
            PlayerSettingsService settingsService,
            NotificationService notificationService,
            VisualObjectService visualObjectService,
            ConfigSupplier<GameResourceConfig> resourceConfig,
            GuideService guideService,
            BattlePassService battlePassService,
            BoosterService boosterService,
            RebirthService rebirthService,
            VipService vipService,
            ChatService chatService,
            LeaderboardService leaderboardService) {
        super(BIND_CATEGORY, worldService, playerService, resourcePackService,
                statService, gameObjectService, auraService, petService, perkService,
                eventService, settingsService, notificationService, visualObjectService,
                resourceConfig, guideService, battlePassService, boosterService,
                rebirthService, vipService, chatService, leaderboardService);
        this.gameServices = gameServices;
    }

}
