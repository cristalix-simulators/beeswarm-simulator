package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorPlugin;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.beeswarm.event.PlaceholderEventProperties;
import dev.matswuuu.simulator.beeswarm.stat.StatRegistry;
import dev.matswuuu.simulator.database.MongoModule;
import dev.matswuuu.simulator.jackson.ObjectMapperModule;
import dev.matswuuu.simulator.wada.WadaModule;
import tools.jackson.databind.jsontype.NamedType;

public class BeeSwarmSimulatorPlugin extends SimulatorPlugin {

    /**
     * The order of the five registrations below is load-bearing: {@link #registerModule} calls
     * {@code init()} eagerly, so each module must be fully initialised before the next one reads
     * it. The object mapper first (the config module binds through it), the config module second
     * ({@code MongoModule} needs its resolved {@code MongoConfig}), wada third, and the
     * composition root last — it consumes all three.
     */
    @Override
    public void init() {
        // The configure(...) call is load-bearing and not decoration: EventProperties is abstract
        // with an empty @JsonSubTypes, so the platform delegates event subtype registration to each
        // game. Without this, simulator.event fails to resolve its own type id and reload() throws
        // here, before Mongo, before Wada and before the composition root. Beeswarm has no events,
        // so the only subtype registered is the placeholder that satisfies @NotEmpty.
        var mapperModule = registerModule(new ObjectMapperModule())
                .configure(builder -> builder.registerSubtypes(
                        new NamedType(PlaceholderEventProperties.class, PlaceholderEventProperties.TYPE)
                ));
        var objectMapper = mapperModule.buildMapper();

        var configModule = registerModule(new BeeSwarmConfigModule(objectMapper));
        // The config module has already reloaded, so simulator.stat is bound. Validate it here,
        // before any module is registered: a name stat.yml does not declare throws from this
        // line, at boot, naming every missing stat at once. Without it the throw comes from
        // SimulatorPlayer.getStatValue instead - on whichever player's action read the stat
        // first, one name at a time.
        StatRegistry.register(configModule.getStatConfig().get());

        var mongoModule = registerModule(
                new MongoModule(this, objectMapper, configModule.getMongoConfig()));
        registerModule(new WadaModule(this, true));
        registerModule(new BeeSwarmSimulatorModule(this, objectMapper, configModule));
    }

}
