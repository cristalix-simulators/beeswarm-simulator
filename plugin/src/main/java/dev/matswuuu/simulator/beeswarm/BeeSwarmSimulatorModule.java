package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorModule;
import dev.matswuuu.simulator.beeswarm.bee.ServerBeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.UnportedBeeProduction;
import dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerFactory;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInitializer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.SimulatorPlayerFactory;
import dev.matswuuu.simulator.player.SimulatorPlayerInitializer;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import org.bukkit.plugin.Plugin;
import tools.jackson.databind.ObjectMapper;

import java.util.Objects;
import java.util.UUID;

/**
 * The composition root. Everything the game owns is wired here and in
 * {@link #registerBeans()}, by hand — there is no DI framework in this project.
 *
 * <p>{@link SimulatorModule} does the platform-generic half of the wiring in
 * {@link #preInit()}, {@link #registerBeans()}, {@link #postInit()} and the three
 * {@code register*} hooks; this subclass supplies only what is beeswarm's.
 */
public class BeeSwarmSimulatorModule extends SimulatorModule<BeeSwarmConfigModule> {

    /**
     * Assigned in {@link #registerBeans()} and read by {@link #getPlayerInitializer()}. Not final
     * and not set in the constructor because nothing may be built before {@code registerBeans()} —
     * see the three overrides below for which hook runs when.
     */
    private GameServices gameServices;

    public BeeSwarmSimulatorModule(Plugin plugin,
                                   ObjectMapper objectMapper,
                                   BeeSwarmConfigModule configModule) {
        super(plugin, objectMapper, configModule);
    }

    /**
     * {@code AbstractModule.init()} runs {@code preInit()} → {@code registerBeans()} →
     * {@code postInit()}, in that order. Anything the game builds for its own services belongs
     * here, between the platform's two halves, so that both {@code getPlayer*} hooks that run in
     * {@code postInit()} can see it.
     *
     * <h2>The order of the four statements below is load-bearing</h2>
     *
     * <p>{@link ServerBeeHiveHandler}'s constructor registers itself in the controller's handler
     * chain, and {@link PollenConversionService} reads that chain back through
     * {@code getHandler(BeeHiveHandler.class)} when a player runs dry. So the controller must exist
     * before the service, and the service before the handler that takes it — otherwise
     * {@code convert} takes the "no handler registered" branch of its own null check and warns on a
     * path that is in fact wired.
     *
     * <p>{@code worldService} is readable here: {@code SimulatorModule} assigns it in
     * {@code preInit()}, which has already run. That is the whole reason this wiring is in
     * {@code registerBeans()} rather than in the constructor.
     */
    @Override
    protected void registerBeans() {
        super.registerBeans();

        ServerBeeEntityController beeController = new ServerBeeEntityController();
        PollenConversionService conversionService = new PollenConversionService(beeController);
        new ServerBeeHiveHandler(
                beeController,
                new WorldHiveSlots(worldService),
                conversionService,
                new UnportedBeeProduction(),
                this::findPlayer);

        this.gameServices = new GameServices(beeController);
    }

    @Override
    protected SimulatorPlayerFactory<?> getPlayerFactory() {
        return new BeeSwarmPlayerFactory();
    }

    /**
     * Runs from {@code postInit()}, after {@link #registerBeans()}, so {@link #gameServices} is set.
     *
     * <p>The nineteen platform services are read by bare name: they are {@code protected} fields of
     * {@code SimulatorModule} and this class is its subclass. Passing them one by one is what the
     * base constructor takes; the only game-specific argument is {@code gameServices}, kept first
     * so later waves do not disturb the platform block.
     *
     * <p>The {@code requireNonNull} is the whole point of the ordering. {@code gameServices} is a
     * handoff between two methods, so a future edit that moves the assignment out of
     * {@code registerBeans()} — or overrides the hook and forgets to call {@code super} — would
     * otherwise surface as an initializer carrying a null bundle, discovered by the first player
     * who logs in rather than at boot.
     */
    @Override
    protected SimulatorPlayerInitializer<?> getPlayerInitializer() {
        return new BeeSwarmPlayerInitializer(
                Objects.requireNonNull(gameServices, "registerBeans() must run before postInit()"),
                worldService, playerService, resourcePackService,
                statService, gameObjectService, auraService, petService, perkService,
                eventService, settingsService, notificationService, visualObjectService,
                configModule.getGameResourceConfig(), guideService, battlePassService,
                boosterService, rebirthService, vipService, chatService, leaderboardService);
    }

    /**
     * <b>The one hook that runs too early.</b> {@code SimulatorModule} calls this at the top of its
     * {@code preInit()}, which {@code AbstractModule.init()} runs <em>before</em>
     * {@link #registerBeans()}. So this method may only touch what the base class has already
     * assigned: {@code donateService} and {@code configModule} are both set by then, while
     * {@code statService}, {@code gameObjectService} and {@code guideService} are not — which is
     * why {@link #gameServices} cannot be an argument here, and why {@code BeeSwarmPlayerService}
     * takes only the two the base constructor needs.
     *
     * @see SimulatorPlayerService
     */
    @Override
    protected SimulatorPlayerService<?> getPlayerService() {
        return new BeeSwarmPlayerService(donateService, configModule.getPlayerConfig());
    }

    /**
     * Resolves a player id for the hive handler's payout.
     *
     * <p>A function rather than a direct call, because
     * {@code dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler} must stay
     * unit-testable and {@link SimulatorPlayer#get(UUID)} is a static that goes through
     * {@code Bukkit}, which a test cannot call. The composition root is the only place that knows
     * how a player is resolved, so the seam lives here.
     *
     * <p>Main thread only, and it is: the sole caller is {@code makeHoney}, from inside the tick.
     * Answers {@code null} for an absent player, which the handler treats as a logged-out race.
     */
    private BeeSwarmPlayer findPlayer(UUID playerId) {
        return SimulatorPlayer.get(playerId);
    }

    @Override
    public void postInit() {
        super.postInit();
        // Scheduled here rather than in registerBeans, and the reason is ordering, not
        // availability: SimulatorModule.preInit() already schedules eight Bukkit tasks, so this is
        // NOT the first hook to run inside a live server and should not be described as one. What
        // makes postInit the right place is that gameServices is assigned in registerBeans(), and
        // registerBeans is also where the controller's world hooks become resolvable. Starting any
        // earlier would find a null controller.
        Objects.requireNonNull(gameServices, "registerBeans() must run before postInit()")
                .beeController()
                .start(plugin);
    }

}
