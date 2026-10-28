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

public class BeeSwarmModule extends SimulatorModule<BeeSwarmConfigModule> {

    public BeeSwarmModule(Plugin plugin,
                          ObjectMapper objectMapper,
                          BeeSwarmConfigModule configModule) {
        super(plugin, objectMapper, configModule);
    }

    @Override
    protected SimulatorPlayerFactory<?> getPlayerFactory() {
        return new BeeSwarmPlayerFactory();
    }

    @Override
    protected SimulatorPlayerInitializer<?> getPlayerInitializer() {
        return new BeeSwarmPlayerInitializer(
                worldService,
                playerService,
                resourcePackService,
                statService,
                gameObjectService,
                auraService,
                petService,
                perkService,
                eventService,
                settingsService,
                notificationService,
                visualObjectService,
                configModule.getGameResourceConfig(),
                guideService,
                battlePassService,
                questService,
                boosterService,
                rebirthService,
                talentService,
                vipService,
                chatService,
                leaderboardService
        );
    }

    @Override
    protected SimulatorPlayerService<?> getPlayerService() {
        return new BeeSwarmPlayerService(donateService, configModule.getPlayerConfig());
    }

    @Override
    protected void registerBeans() {
        super.registerBeans();
    }

    @Override
    protected void registerEventListeners() {
        super.registerEventListeners();
    }

    @Override
    protected void registerMessageListeners() {
        super.registerMessageListeners();
    }

}
