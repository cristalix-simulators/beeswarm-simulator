package dev.matswuuu.simulator.beeswarm.egg.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeConfig;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.game.GameObjectProvider;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Provides a specific bee egg for every bee type in {@link BeeConfig}, generated at runtime instead
 * of being hand-written in the egg config. Bees whose generated egg name is already defined in the
 * file egg config are skipped, so a curated definition (e.g. with a polished display name) wins
 * over the generated one.
 * <p>
 * The eggs are rebuilt lazily after either the bee config or the egg config reloads.
 */
public class SpecificBeeEggProvider extends GameObjectProvider {

    private static final String EGG_TEXTURE_PATH = "simulator:textures/item/egg/%s.png";

    private final ConfigSupplier<BeeConfig> beeConfig;
    private final ConfigSupplier<BeeEggConfig> eggConfig;

    public SpecificBeeEggProvider(ConfigSupplier<BeeConfig> beeConfig,
                                  ConfigSupplier<BeeEggConfig> eggConfig) {
        this.beeConfig = beeConfig;
        this.eggConfig = eggConfig;
        setDirty(true);
        beeConfig.onReload(_ -> setDirty(true));
        eggConfig.onReload(_ -> setDirty(true));
    }

    @Override
    protected Collection<? extends BeeEggDefinition> createDefinitions() {
        Set<String> curatedNames = eggConfig.get().getEggs().stream()
                .map(BeeEggDefinition::getName)
                .collect(Collectors.toSet());

        Set<BeeEggDefinition> eggs = new LinkedHashSet<>();
        for (BeeDefinition bee : beeConfig.get().getBees()) {
            String eggName = bee.getName() + "-egg";
            if (!curatedNames.contains(eggName)) {
                eggs.add(definition(bee, eggName));
            }
        }
        return eggs;
    }

    private static SpecificBeeEggDefinition definition(BeeDefinition bee, String eggName) {
        SpecificBeeEggDefinition definition = new SpecificBeeEggDefinition();
        definition.setName(eggName);
        definition.setBeeName(bee.getName());
        definition.setRarity(bee.getRarity());
        definition.setDisplayName("Яйцо «%s»".formatted(bee.getDisplayName()));
        definition.setDescription("Из него вылупится %s".formatted(bee.getDisplayName()));
        definition.setTextureDisplay(eggDisplay(eggName));
        return definition;
    }

    private static TextureDisplay eggDisplay(String eggName) {
        TextureDisplay display = new TextureDisplay();
        display.setPath(EGG_TEXTURE_PATH.formatted(eggName));
        return display;
    }

}
