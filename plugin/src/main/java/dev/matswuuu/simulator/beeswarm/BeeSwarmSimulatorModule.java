package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorModule;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerFactory;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInitializer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.player.SimulatorPlayerFactory;
import dev.matswuuu.simulator.player.SimulatorPlayerInitializer;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import org.bukkit.plugin.Plugin;
import tools.jackson.databind.ObjectMapper;

import java.util.Objects;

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
     */
    @Override
    protected void registerBeans() {
        super.registerBeans();
        this.gameServices = new GameServices();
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

}
