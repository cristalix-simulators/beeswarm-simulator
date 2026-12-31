package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.beeswarm.config.BeeSwarmEventConfigModule;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeMetadata;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeePlayerMetadata;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeProperties;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeSpikeData;
import dev.matswuuu.simulator.event.EventPlugin;
import dev.matswuuu.simulator.jackson.ObjectMapperModule;
import dev.matswuuu.simulator.wada.WadaModule;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.jsontype.NamedType;

public class BeeSwarmEventPlugin extends EventPlugin {

    @Override
    public void init() {
        ObjectMapperModule mapperModule = registerModule(new ObjectMapperModule())
                .configure(builder -> {
                    builder.registerSubtypes(
                            new NamedType(ViciousBeeProperties.class, ViciousBeeMetadata.TYPE),
                            new NamedType(ViciousBeePlayerMetadata.class, ViciousBeeMetadata.TYPE),
                            new NamedType(ViciousBeeSpikeData.class, ViciousBeeSpikeData.TYPE)
                    );
                });
        ObjectMapper objectMapper = mapperModule.buildMapper();

        BeeSwarmEventConfigModule configModule =
                registerModule(new BeeSwarmEventConfigModule(objectMapper));

        registerModule(new WadaModule(this, false));
        registerModule(new BeeSwarmEventModule(this, objectMapper, configModule));
    }

}
