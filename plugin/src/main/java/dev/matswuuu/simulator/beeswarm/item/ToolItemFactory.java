package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;

/**
 * Builds a {@link BssTool} from a {@link ToolDefinition}, and re-applies a definition to a tool
 * that already exists. The second half is the load-bearing half: {@code SimulatorPlayerInitializer
 * .initializeData} calls {@code gameObjectService.normalize} over every inventory object on every
 * login, which is what refills a tool whose document only persisted its name, and what makes a
 * {@code /sim reload} reach equipped tools.
 *
 * <p>The {@link StatService} is not optional decoration. {@link #normalize} has to
 * {@linkplain StatService#enrich(Stat) enrich} every buff, because {@code Stat.getWithName()} —
 * which is what {@code HasStats.getDisplayStats()} and therefore
 * {@link BssItem#getExtraDescription()} render — is
 * {@code displayName + " " + color + value}. A buff that was never enriched has a null
 * {@code displayName} and renders the literal string {@code "null +800"}. {@code BoosterItemFactory}
 * is the reference, and it does exactly one thing beyond copying fields.
 *
 * <p>Every buff is {@link Stat#copy()}ed. The copy is not defensive style: {@code normalize} runs
 * on every login and again on every reload, so sharing the definition's own {@code Stat} would
 * mean the enrichment of run <i>n</i> is what run <i>n+1</i> starts from, and a hot reload that
 * dropped a stat would find a stale enriched one still in the list.
 */
public class ToolItemFactory implements GameObjectFactory<ToolDefinition, BssTool> {

    private final StatService statService;

    public ToolItemFactory(StatService statService) {
        this.statService = statService;
    }

    @Override
    public Class<?> getDefinitionType() {
        return ToolDefinition.class;
    }

    @Override
    public BssTool create(ToolDefinition definition) {
        BssTool tool = new BssTool();
        tool.setName(definition.getName());
        normalize(definition, tool);
        return tool;
    }

    @Override
    public void normalize(ToolDefinition definition, BssTool tool) {
        if (!definition.supports(tool)) {
            return;
        }

        // The display name falls back to the name because the monolith formatted it from the name
        // through an i18n pattern (AbstractItem.getLocalizedName -> I18NPattern
        // .ITEM_LOCALIZED_NAME_PATTERN) and this project has no i18n layer, so a null would leave
        // the client with no name at all. The name is a slug; that is a text pass's problem, not
        // a binding failure's.
        String displayName = definition.getDisplayName();
        tool.setDisplayName(displayName == null || displayName.isBlank()
                ? definition.getName()
                : displayName);
        // Coerced rather than copied: the monolith's EquipableItem.getDescription() returned ""
        // for every equipable, so a missing description is the empty string and not a null.
        String description = definition.getDescription();
        tool.setDescription(description == null ? "" : description);
        tool.setTextureDisplay(definition.getTextureDisplay());
        tool.setItemDisplay(definition.getItemDisplay());
        tool.setPattern(definition.getPattern());

        // Replaced wholesale rather than added to: normalize is idempotent, and a definition that
        // lost a buff between reloads must not leave the old one behind.
        tool.getStats().clear();
        for (Stat buff : definition.getStats()) {
            Stat copy = buff.copy();
            statService.enrich(copy);
            tool.getStats().add(copy);
        }
    }

}
