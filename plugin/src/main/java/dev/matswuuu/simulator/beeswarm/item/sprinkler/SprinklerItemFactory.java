package dev.matswuuu.simulator.beeswarm.item.sprinkler;

import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;

/**
 * Builds a {@link BssSprinkler} from a {@link SprinklerDefinition}, and re-applies a definition to
 * a sprinkler that already exists. The load-bearing half is the second: {@code
 * SimulatorPlayerInitializer.initializeData} calls {@code gameObjectService.normalize} over every
 * inventory object on every login, which is what refills a sprinkler whose document only persisted
 * its name.
 *
 * <p>The {@link StatService} is not decoration, for {@link ToolItemFactory}'s reason: every buff has
 * to be {@linkplain StatService#enrich(Stat) enriched} or {@code Stat.getWithName()} — which is
 * what {@code HasStats.getDisplayStats()} and therefore {@code BssItem#getExtraDescription()} render
 * — produces the literal string {@code "null +4"}.
 *
 * <p>Every buff is {@link Stat#copy()}ed, and for the sprinkler the reason is sharper than it is
 * for a tool: {@code normalize} runs on every login <em>and</em> on every {@code /sim reload}, and
 * the sweep reads {@code SPRINKLER_COUNT}, {@code SPRINKLER_RADIUS} and {@code SPRINKLER_RATE}
 * through {@code getStatValue} on <em>every tick</em>. Sharing the definition's own {@code Stat}
 * objects would make run <i>n</i> the starting point of run <i>n+1</i>'s enrichment.
 *
 * <p><b>Nothing here touches {@link BssSprinkler#getConstructions()}.</b> The construction list is
 * transient world state and not config; a {@code normalize} that cleared it would silently remove
 * every placement a player had made on every login.
 */
public class SprinklerItemFactory implements GameObjectFactory<SprinklerDefinition, BssSprinkler> {

    private final StatService statService;

    public SprinklerItemFactory(StatService statService) {
        this.statService = statService;
    }

    @Override
    public Class<?> getDefinitionType() {
        return SprinklerDefinition.class;
    }

    @Override
    public BssSprinkler create(SprinklerDefinition definition) {
        BssSprinkler sprinkler = new BssSprinkler();
        sprinkler.setName(definition.getName());
        normalize(definition, sprinkler);
        return sprinkler;
    }

    @Override
    public void normalize(SprinklerDefinition definition, BssSprinkler sprinkler) {
        if (!definition.supports(sprinkler)) {
            return;
        }

        // The same two coercions ToolItemFactory makes: the display name falls back to the name
        // (there is no i18n layer in this project, so a null would leave the client with nothing to
        // render) and a missing description is the empty string rather than a null, because the
        // monolith's EquipableItem.getDescription() returned "" for every equipable.
        String displayName = definition.getDisplayName();
        sprinkler.setDisplayName(displayName == null || displayName.isBlank()
                ? definition.getName()
                : displayName);
        String description = definition.getDescription();
        sprinkler.setDescription(description == null ? "" : description);
        sprinkler.setTextureDisplay(definition.getTextureDisplay());
        sprinkler.setItemDisplay(definition.getItemDisplay());

        // Replaced wholesale rather than added to, so normalize is idempotent and a definition that
        // lost a buff between reloads leaves nothing behind.
        sprinkler.getStats().clear();
        for (Stat buff : definition.getStats()) {
            Stat copy = buff.copy();
            statService.enrich(copy);
            sprinkler.getStats().add(copy);
        }
    }

}