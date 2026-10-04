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
     * and the whole cost of that was one public accessor, {@code badgeService()} — which existed because
     * exactly one service was read from outside the composition root, and the badge service was it.
     *
     * <p><b>That reader is gone, so this class overrides no hook at all.</b> It was forced rather than
     * chosen: a badge's bonus reached {@code getStatValue} through a per-player {@code StatProvider},
     * and {@code SimulatorPlayer} offers no way to register one after construction except from here —
     * {@code registerStatProvider} is public but the only caller-shaped place a game owns is
     * {@code initializeData}, which runs on every load. Registering it in
     * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer}'s constructor instead was not an
     * option, because the badge catalogue was a config prefix and that constructor is reached from
     * {@code BeeSwarmPlayerDocument.createPlayer} with nothing but a UUID. The badge system is removed,
     * so {@code initializeData} goes with it and {@code super.initializeData} — which registers the
     * player's stats and must run first, because a stat read before
     * {@code statService.registerStats} throws
     * {@code IllegalStateException: Stat 'X' is not registered} — is the whole of it.
     *
     * <p><b>The module argument stays, and that is deliberate.</b> It is the seam a later wave that
     * needs a game service on login reads through, this constructor gains no parameter when that
     * arrives, and removing it would move an arity
     * {@code BssItemWiringTest.thePlayerInitializerTakesTheModuleAndOneGameSpecificArgument} pins as a
     * fact about the platform's own constructor. A parameter with no current reader is a smaller lie
     * than a constructor the platform half of the project can no longer describe.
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
     * shipped {@code public record GameServices() {};}; Task 12 gave it the
     * {@code ServerBeeEntityController}, which this class never read; Task 24 gave it the
     * {@code BssBadgeService}, which it did; and that slice deleted the record and moved its
     * components onto the module.
     *
     * <p><b>Nothing reads it today, and that is the honest state rather than a leftover.</b> The one
     * reader was the badge registration and it went with the system; the second component,
     * {@code ServerBeeEntityController}, was never read from here either. The field is the seam the
     * class comment describes and nothing more.
     *
     * <p>Still not defensively copied and not re-read at construction, for the reason that outlives
     * the reader it was written for: a future reader is called on every login, long after this
     * constructor ran, so whatever this class held would be whatever the field held <em>then</em>.
     * Reading it when it is needed is what makes the wiring test's claim honest — a copy taken here
     * would still be the same object, and would hide an ordering mistake behind a construction-time
     * snapshot.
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

}
