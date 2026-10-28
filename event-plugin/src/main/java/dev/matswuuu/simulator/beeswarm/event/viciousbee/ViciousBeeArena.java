package dev.matswuuu.simulator.beeswarm.event.viciousbee;

import dev.matswuuu.simulator.event.EventPlugin;
import dev.matswuuu.simulator.event.arena.EventArena;
import ru.cristalix.core.multiarena.ArenaData;
import tools.jackson.databind.ObjectMapper;

public class ViciousBeeArena extends EventArena<ViciousBeeMetadata> {

    private final ViciousBeeConfigModule configModule;

    public ViciousBeeArena(EventPlugin plugin,
                           ArenaData data,
                           ObjectMapper objectMapper,
                           ViciousBeeConfigModule configModule) {
        super(plugin, data, objectMapper);
        this.configModule = configModule;
    }

    @Override
    public void init() {
        registerModule(new ViciousBeeModule(this, objectMapper, configModule));
    }

}
