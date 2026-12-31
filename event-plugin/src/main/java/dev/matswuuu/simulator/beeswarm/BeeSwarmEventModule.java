package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.beeswarm.config.BeeSwarmEventConfigModule;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeArena;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeMetadata;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmGlobalPlayerInitializer;
import dev.matswuuu.simulator.event.EventModule;
import dev.matswuuu.simulator.event.EventPlugin;
import dev.matswuuu.simulator.event.player.GlobalPlayerInitializer;
import org.bukkit.plugin.Plugin;
import tools.jackson.databind.ObjectMapper;

public class BeeSwarmEventModule extends EventModule<BeeSwarmEventConfigModule> {

    public BeeSwarmEventModule(Plugin plugin,
                               ObjectMapper objectMapper,
                               BeeSwarmEventConfigModule configModule) {
        super(plugin, objectMapper, configModule);
    }

    @Override
    public GlobalPlayerInitializer getGlobalPlayerInitializer() {
        return new BeeSwarmGlobalPlayerInitializer(resourcePackService);
    }

    @Override
    protected void registerBeans() {
        super.registerBeans();
        eventService.registerArena(ViciousBeeMetadata.TYPE, arenaData ->
                new ViciousBeeArena(
                        (EventPlugin) plugin,
                        arenaData,
                        objectMapper,
                        configModule.requireConfigModule(ViciousBeeMetadata.TYPE)
                )
        );
    }

}
