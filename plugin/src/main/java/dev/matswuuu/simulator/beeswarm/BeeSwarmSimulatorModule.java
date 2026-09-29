package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorModule;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.player.SimulatorPlayerFactory;
import dev.matswuuu.simulator.player.SimulatorPlayerInitializer;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import org.bukkit.plugin.Plugin;
import tools.jackson.databind.ObjectMapper;

/**
 * The composition root. Everything the game owns is wired here and in
 * {@link #registerBeans()}, by hand — there is no DI framework in this project.
 *
 * <p>{@link SimulatorModule} does the platform-generic half of the wiring in
 * {@link #preInit()}, {@link #registerBeans()}, {@link #postInit()} and the three
 * {@code register*} hooks; this subclass supplies only what is beeswarm's.
 */
public class BeeSwarmSimulatorModule extends SimulatorModule<BeeSwarmConfigModule> {

    public BeeSwarmSimulatorModule(Plugin plugin,
                                   ObjectMapper objectMapper,
                                   BeeSwarmConfigModule configModule) {
        super(plugin, objectMapper, configModule);
    }

    @Override
    protected SimulatorPlayerFactory<?> getPlayerFactory() {
        throw new UnsupportedOperationException("wired in Task 8");
    }

    @Override
    protected SimulatorPlayerInitializer<?> getPlayerInitializer() {
        throw new UnsupportedOperationException("wired in Task 8");
    }

    @Override
    protected SimulatorPlayerService<?> getPlayerService() {
        throw new UnsupportedOperationException("wired in Task 8");
    }

}
