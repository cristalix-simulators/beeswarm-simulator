package dev.matswuuu.simulator.beeswarm.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.config.provider.ConfigProvider;
import dev.matswuuu.simulator.beeswarm.field.FieldConfig;
import dev.matswuuu.simulator.beeswarm.item.config.BssItemConfig;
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

    /**
     * The tool catalogue, on the prefix {@code tools/migrate-configs} had already reserved for
     * the monolith's {@code item/equipable/tool/tool.yml} ({@code item.shopItem.tool}). Using that
     * exact string rather than a shorter one is a choice: {@code simulator.beeswarm.item} is
     * already reserved for the monolith's {@code beeswarm.item.limit} caps, and binding a bean at
     * the parent of a path another bean binds would have the two overwrite each other's subtree on
     * every reload. The cost is a {@code ...tool.tools} key in the YAML, which is honest about
     * what the file holds.
     */
    private ConfigSupplier<BssItemConfig> itemConfig;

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
        // the first of Wave 1's, Task 17's tool prefix the first of Wave 2's.
        this.fieldConfig = service.registerConfig(FieldConfig.class, "simulator.beeswarm.field");
        this.itemConfig = service.registerConfig(BssItemConfig.class, "simulator.beeswarm.item.shopItem.tool");
    }

}
