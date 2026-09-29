package dev.matswuuu.simulator.beeswarm.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.config.provider.ConfigProvider;
import dev.matswuuu.simulator.beeswarm.field.FieldConfig;
import dev.matswuuu.simulator.config.ConfigModule;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.function.Predicate;

@Getter
public class BeeSwarmConfigModule extends ConfigModule {

    private static final PathMatcher ROOT_MATCHER =
            FileSystems.getDefault().getPathMatcher("glob:**/*");

    private ConfigSupplier<FieldConfig> fieldConfig;

    public BeeSwarmConfigModule(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    protected ConfigProvider createConfigProvider(ConfigFormatRegistry formatRegistry) {
        return new ClasspathConfigProvider("configs", formatRegistry).filter(getConfigFilter());
    }

    @Override
    public Predicate<Path> getConfigFilter() {
        return ROOT_MATCHER::matches;
    }

    @Override
    protected void registerConfigs(ConfigurationService service) {
        super.registerConfigs(service);
        // The platform's own 27 prefixes are registered by ConfigModule; Task 9's field prefix is
        // the first of Wave 1's, and Tasks 10 and 11 add theirs.
        this.fieldConfig = service.registerConfig(FieldConfig.class, "simulator.beeswarm.field");
    }

}
