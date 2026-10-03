package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorModule;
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
import dev.matswuuu.simulator.quest.QuestService;
import dev.matswuuu.simulator.rebirth.RebirthService;
import dev.matswuuu.simulator.resourcepack.ResourcePackService;
import dev.matswuuu.simulator.settings.PlayerSettingsService;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.vip.VipService;
import dev.matswuuu.simulator.visual.VisualObjectService;
import dev.matswuuu.simulator.world.SimulatorWorldService;

/**
 * Beeswarm's player initializer: the platform's 19 services plus the composition root itself.
 *
 * <p>The base class has exactly one constructor - the bind category and 19 services, 20 arguments
 * in a fixed order - so this class only reorders <em>where</em> the game-specific argument sits.
 * {@link BeeSwarmSimulatorModule} goes first, separated by a blank line from the platform block,
 * because it is the only argument that will change as the waves land: a later wave that needs a game
 * service here reads it off the module and this constructor gains no parameter.
 * {@code alien-simulator} appends eight game services to the end of a 27-argument call instead,
 * which is why twelve of its call sites re-cast {@code playerService} to get at them.
 *
 * <p><b>Pass the module for the game's own service; keep passing the platform's twenty.</b>
 * {@code SimulatorModule}'s service fields are {@code protected} - readable from a subclass, invisible
 * to an unrelated class - so a {@code module.worldService} here would not compile, and the
 * workaround for that would be a getter per platform service, which trades one coupling for twenty.
 * That objection is why the twenty platform arguments are still constructor parameters and it is
 * unchanged. What the module replaces is the bundle the game used to hand over as its own record,
 * and the whole cost of that is the one public accessor {@link
 * BeeSwarmSimulatorModule#badgeService()} - because exactly one service is read from outside the
 * composition root today, and {@code BssItemWiringTest} asserts which one.
 *
 * <p>Wave 1 overrode no hooks. Task 24 overrides one, and the choice is forced: a badge's bonus
 * reaches {@code getStatValue} through a per-player {@code StatProvider}, and
 * {@code SimulatorPlayer} offers no way to register one after construction except from here —
 * {@code registerStatProvider} is public but the only caller-shaped place a game owns is
 * {@code initializeData}, which runs on every load. Registering it in
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer}'s constructor instead is not an
 * option, because the badge catalogue is a config prefix and that constructor is reached from
 * {@code BeeSwarmPlayerDocument.createPlayer} with nothing but a UUID.
 *
 * <p>{@code super.initializeData} runs first, deliberately: it is what calls
 * {@code statService.registerStats}, and a stat read before that throws
 * {@code IllegalStateException: Stat 'X' is not registered}. The badge service seeds entries and
 * registers a provider, and reads no stat value, so the order is belt and braces — but the reverse
 * order would be a latent trap for whatever a later wave adds here.
 *
 * <p>This call site tracks the published artifact, not simulator-core's source tree. This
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
     * The composition root, and the reason this constructor has a game-specific argument at all.
     *
     * <p>It was a {@code GameServices} record, and the "DOC DRIFT" note that used to sit here — the
     * one claiming the record was empty in Wave 1 — is now corrected rather than deferred. Wave 1
     * shipped {@code public record GameServices() {}}; Task 12 gave it the
     * {@code ServerBeeEntityController}, which this class never read; Task 24 gave it the
     * {@code BssBadgeService}, which it does; and this slice deleted the record and moved its
     * components onto the module. So there is exactly one reader here and it is the badge service —
     * see {@link #initializeData}.
     *
     * <p>Not defensively copied and not re-read at construction: the badge service is read on every
     * login, long after this constructor ran, so whatever this class held would be whatever the
     * field held <em>then</em>. Reading it when it is needed is also what makes the wiring test's
     * claim honest — a copy taken here would still be the same object, and would hide an ordering
     * mistake behind a construction-time snapshot.
     */
    private final BeeSwarmSimulatorModule module;

    public BeeSwarmPlayerInitializer(
            BeeSwarmSimulatorModule module,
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
            QuestService questService,
            BoosterService boosterService,
            RebirthService rebirthService,
            VipService vipService,
            ChatService chatService,
            LeaderboardService leaderboardService) {
        super(BIND_CATEGORY, worldService, playerService, resourcePackService,
                statService, gameObjectService, auraService, petService, perkService,
                eventService, settingsService, notificationService, visualObjectService,
                resourceConfig, guideService, battlePassService, questService, boosterService,
                rebirthService, vipService, chatService, leaderboardService);
        this.module = module;
    }

    /**
     * The one hook this class overrides: hand the player their badge bonuses and seed every
     * configured badge at {@code JUNIOR}.
     *
     * <p>{@code super.initializeData} first, so the player's stats are registered before anything
     * that could read one. Then {@link dev.matswuuu.simulator.beeswarm.badge.BssBadgeService#register},
     * which does the two things the monolith's {@code GamePlayerInitializeBadgeListener} did on
     * every login: put an entry in the player's badge map for each configured badge, and make its
     * bonus visible to {@code getStatValue}.
     *
     * <p><b>Nothing here needs a scheduled task and nothing here touches Bukkit.</b> The monolith
     * ran the seeding from a {@code @GenericEventHandler} on {@code GamePlayerInitializeEvent}; this
     * is the platform's own equivalent lifecycle hook, so {@code SafeScheduler} is not involved and
     * the injected {@code executor} is not either.
     */
    @Override
    public void initializeData(BeeSwarmPlayer simulatorPlayer) {
        super.initializeData(simulatorPlayer);
        module.badgeService().register(simulatorPlayer);
    }

}
