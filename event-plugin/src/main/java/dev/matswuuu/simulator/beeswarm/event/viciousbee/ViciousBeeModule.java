package dev.matswuuu.simulator.beeswarm.event.viciousbee;

import dev.matswuuu.simulator.beeswarm.event.viciousbee.player.ViciousBeePlayerInitializer;
import dev.matswuuu.simulator.event.ArenaModule;
import dev.matswuuu.simulator.event.player.EventPlayerInitializer;
import tools.jackson.databind.ObjectMapper;

public class ViciousBeeModule extends ArenaModule<ViciousBeeConfigModule, ViciousBeeArena> {

    public ViciousBeeModule(ViciousBeeArena arena,
                            ObjectMapper objectMapper,
                            ViciousBeeConfigModule configModule) {
        super(arena, objectMapper, configModule);
    }

    @Override
    protected EventPlayerInitializer<?> getPlayerInitializer() {
        return new ViciousBeePlayerInitializer(
                worldService,
                visualObjectService
        );
    }

}
