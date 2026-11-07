package dev.matswuuu.simulator.beeswarm.egg.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.bukkit.itemstack.ItemStackProperties;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeConfig;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import org.bukkit.Material;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Supplies a specific bee egg for every bee type in {@link BeeConfig}, generated at runtime instead
 * of being hand-written in the egg config. Bees whose generated egg name is already defined in the
 * file egg config are skipped, so a curated definition (e.g. with a polished display name) wins
 * over the generated one.
 * <p>
 * The eggs never reload: they are derived once at startup. Bee names are stable identifiers, so a
 * reloaded bee config keeps the generated eggs valid.
 */
public class GeneratedSpecificBeeEggConfig implements ConfigSupplier<BeeEggConfig> {

    private static final String EGG_DISPLAY_NAME_PREFIX = "Яйцо ";
    private static final String EGG_DESCRIPTION_PREFIX = "Из него вылупится ";

    private final ConfigSupplier<BeeConfig> beeConfig;
    private final ConfigSupplier<BeeEggConfig> eggConfig;

    public GeneratedSpecificBeeEggConfig(ConfigSupplier<BeeConfig> beeConfig,
                                         ConfigSupplier<BeeEggConfig> eggConfig) {
        this.beeConfig = beeConfig;
        this.eggConfig = eggConfig;
    }

    @Override
    public BeeEggConfig get() {
        Set<BeeEggDefinition> eggs = new LinkedHashSet<>();
        for (BeeDefinition bee : beeConfig.get().getBees()) {
            String eggName = bee.getName() + "-egg";
            eggs.add(definition(bee, eggName));
        }

        BeeEggConfig config = new BeeEggConfig();
        config.setEggs(eggs);
        return config;
    }

    @Override
    public void onReload(Consumer<BeeEggConfig> oldConfig, Consumer<BeeEggConfig> newConfig) {

    }

    private static SpecificBeeEggDefinition definition(BeeDefinition bee, String eggName) {
        SpecificBeeEggDefinition definition = new SpecificBeeEggDefinition();
        definition.setName(eggName);
        definition.setBeeName(bee.getName());
        definition.setDisplayName(EGG_DISPLAY_NAME_PREFIX + bee.getDisplayName());
        definition.setDescription(EGG_DESCRIPTION_PREFIX + bee.getDisplayName());
        definition.setItemDisplay(eggDisplay());
        return definition;
    }

    private static BukkitItemDisplay eggDisplay() {
        ItemStackProperties itemStack = new ItemStackProperties();
        itemStack.setMaterial(Material.EGG);
        BukkitItemDisplay display = new BukkitItemDisplay();
        display.setItemStack(itemStack);
        return display;
    }

}
