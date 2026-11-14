package dev.matswuuu.simulator.beeswarm.config;

import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeConfigModule;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeMetadata;
import dev.matswuuu.simulator.config.ConfigDirectory;
import dev.matswuuu.simulator.event.config.EventConfigModule;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.Map;
import java.util.function.Predicate;

@Getter
public class BeeSwarmEventConfigModule extends EventConfigModule {

    private final Predicate<Path> filter;

    public BeeSwarmEventConfigModule(ObjectMapper objectMapper) {
        super(
                objectMapper,
                Map.of(
                        ViciousBeeMetadata.TYPE, new ViciousBeeConfigModule()
                )
        );
        String configDir = ConfigDirectory.require();
        PathMatcher eventMatcher = ConfigDirectory.matcher(configDir, "event/**");
        PathMatcher eventJsonMatcher = ConfigDirectory.matcher(configDir, "event.json");
        this.filter = path -> ConfigDirectory.rootMatcher().matches(path)
                || eventMatcher.matches(path)
                || eventJsonMatcher.matches(path);
    }

    @Override
    public Predicate<Path> getConfigFilter() {
        return filter;
    }

}
