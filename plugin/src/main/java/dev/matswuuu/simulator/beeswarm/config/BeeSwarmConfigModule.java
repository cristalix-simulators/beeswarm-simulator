package dev.matswuuu.simulator.beeswarm.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.config.provider.ConfigProvider;
import dev.matswuuu.simulator.beeswarm.field.FieldConfig;
import dev.matswuuu.simulator.beeswarm.item.config.BssArmorConfig;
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

    /**
     * The armour catalogue, on {@code simulator.beeswarm.item.shopItem.armor} — the prefix the
     * migration tool reserved for {@code beeswarm/item/equipable/armor/*.yml}, minus the
     * {@code bag} segment.
     *
     * <p><b>That {@code bag} was a monolith bug, not a scheme.</b> All four of the monolith's
     * armour files — {@code hat.yml}, {@code bag.yml}, {@code belt.yml} and {@code boots.yml} —
     * declared {@code item.shopItem.armor.bag.list}, so the merged tree kept whichever bound last
     * and three of the four families were unreachable. The tool inherited the collision
     * faithfully because it reads key paths rather than file names.
     *
     * <p><b>One prefix, and a {@code slot:} per entry, rather than four prefixes.</b> The slot is
     * data for armour — the monolith's {@code ArmorItem} was one class for 34 pieces across four
     * slots — so it cannot be a constant the way {@code BssTool}'s is. Four prefixes would move it
     * into the file layout, which no Java code can see, and would need four suppliers plus an
     * aggregating config. The guarantee four prefixes would buy, that {@code slot} cannot be
     * <em>wrong</em>, comes for free from typing the field as {@code EquipmentSlot}: Jackson
     * resolves {@code HAT} to the constant and anything else is a bind failure at
     * {@code reload()}. {@code configs/armor.yml} has the long form.
     */
    private ConfigSupplier<BssArmorConfig> armorConfig;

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
        // the first of Wave 1's, Task 17's tool prefix the first of Wave 2's, and Task 18's armour
        // prefix the second. Two beans rather than one with two lists, because the platform binds
        // one class per prefix - see BssArmorConfig.
        this.fieldConfig = service.registerConfig(FieldConfig.class, "simulator.beeswarm.field");
        this.itemConfig = service.registerConfig(BssItemConfig.class, "simulator.beeswarm.item.shopItem.tool");
        this.armorConfig = service.registerConfig(BssArmorConfig.class, "simulator.beeswarm.item.shopItem.armor");
    }

}
