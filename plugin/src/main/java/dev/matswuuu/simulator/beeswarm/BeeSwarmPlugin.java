package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorPlugin;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.database.MongoModule;
import dev.matswuuu.simulator.jackson.ObjectMapperModule;
import dev.matswuuu.simulator.wada.WadaModule;
import tools.jackson.databind.ObjectMapper;

public class BeeSwarmPlugin extends SimulatorPlugin {

    @Override
    public void init() {
        ObjectMapperModule mapperModule = registerModule(new ObjectMapperModule())
                .configure(builder -> {

                });
        ObjectMapper objectMapper = mapperModule.buildMapper();

        BeeSwarmConfigModule configModule = registerModule(new BeeSwarmConfigModule(objectMapper));

        registerModule(new MongoModule(this, objectMapper, configModule.getMongoConfig()));
        registerModule(new WadaModule(this, true));
        registerModule(new BeeSwarmModule(this, objectMapper, configModule));
    }

}
