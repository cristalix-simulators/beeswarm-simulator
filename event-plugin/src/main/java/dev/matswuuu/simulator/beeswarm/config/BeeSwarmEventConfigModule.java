package dev.matswuuu.simulator.beeswarm.config;

import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeConfigModule;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeMetadata;
import dev.matswuuu.simulator.event.config.EventConfigModule;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.Map;
import java.util.function.Predicate;

@Getter
public class BeeSwarmEventConfigModule extends EventConfigModule {

    private static final PathMatcher ROOT_MATCHER =
            FileSystems.getDefault().getPathMatcher("glob:git/*/*");
    private static final PathMatcher EVENT_MATCHER =
            FileSystems.getDefault().getPathMatcher("glob:git/*/beeswarm/event/**");
    private static final PathMatcher EVENT_JSON_MATCHER =
            FileSystems.getDefault().getPathMatcher("glob:git/*/beeswarm/event.json");

    public BeeSwarmEventConfigModule(ObjectMapper objectMapper) {
        super(
                objectMapper,
                Map.of(
                        ViciousBeeMetadata.TYPE, new ViciousBeeConfigModule()
                )
        );
    }

    @Override
    public Predicate<Path> getConfigFilter() {
        return path -> ROOT_MATCHER.matches(path)
                || EVENT_MATCHER.matches(path)
                || EVENT_JSON_MATCHER.matches(path);
    }

}
