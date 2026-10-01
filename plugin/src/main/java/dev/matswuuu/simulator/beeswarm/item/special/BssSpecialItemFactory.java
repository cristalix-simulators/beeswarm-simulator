package dev.matswuuu.simulator.beeswarm.item.special;

import dev.matswuuu.simulator.game.GameObjectFactory;

/**
 * Builds a {@link BssSpecialItem} from a {@link BssSpecialItemDefinition}, and re-applies a
 * definition to an item that already exists. The second half is the load-bearing half:
 * {@code SimulatorPlayerInitializer.initializeData} calls {@code gameObjectService.normalize} over
 * every inventory object on every login, which is what puts the {@link BssSpecialKind} on an item
 * read back out of Mongo — a document stores the name and the stack count and nothing else, so
 * without a normalize the kind is {@code null} and the use handler has nothing to switch on.
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.item.ToolItemFactory} and this differ in exactly two
 * lines and the differences are both forced:
 *
 * <ul>
 *   <li><b>No {@code StatService}.</b> There is no stat to {@code enrich}. Every buff in the tool,
 *       armour and amulet catalogues is enriched on the way in because
 *       {@code HasStats.getDisplayStats()} renders {@code Stat.getWithName()} and an unenriched stat
 *       prints the literal string {@code "null +800"}; a special item has no stats and therefore no
 *       such failure. Keeping the dependency would be a constructor argument nothing reads, which is
 *       the {@code GameServices} rule one class over.</li>
 *   <li><b>The quantity is preserved, not overwritten.</b> The other three factories copy every
 *       field from the definition. Copying the quantity here would reset a player's stack of forty
 *       gumdrops to one on every login and on every {@code /sim reload}, and it is the one field of
 *       the five that is not config at all — see {@link BssSpecialItemDefinition#initialQuantity()}
 *       for why it is one and why the definition does not hold it.</li>
 * </ul>
 */
public class BssSpecialItemFactory implements GameObjectFactory<BssSpecialItemDefinition, BssSpecialItem> {

    @Override
    public Class<?> getDefinitionType() {
        return BssSpecialItemDefinition.class;
    }

    @Override
    public BssSpecialItem create(BssSpecialItemDefinition definition) {
        BssSpecialItem item = new BssSpecialItem();
        item.setName(definition.getName());
        item.setQuantity(definition.initialQuantity());
        normalize(definition, item);
        return item;
    }

    @Override
    public void normalize(BssSpecialItemDefinition definition, BssSpecialItem item) {
        if (!definition.supports(item)) {
            return;
        }

        // The same display-name fallback as ToolItemFactory, for the same reason: the monolith
        // formatted it from the name through an i18n pattern (AbstractItem.getLocalizedName ->
        // I18NPattern.ITEM_LOCALIZED_NAME_PATTERN) and this project has no i18n layer, so a null
        // would leave the client with no name at all. The name is a slug; that is a text pass's
        // problem, not a binding failure's.
        String displayName = definition.getDisplayName();
        item.setDisplayName(displayName == null || displayName.isBlank()
                ? definition.getName()
                : displayName);
        // Coerced rather than copied: a missing description is the empty string, and a null would
        // have to be rendered by the client.
        String description = definition.getDescription();
        item.setDescription(description == null ? "" : description);
        item.setTextureDisplay(definition.getTextureDisplay());
        item.setItemDisplay(definition.getItemDisplay());
        // Not guarded by a null check. A definition whose kind is null failed @NotNull at reload()
        // and reload() throwing stops the boot, so an item in a running server has one - and
        // copyIfAbsent-style tolerance here would turn a config defect into a use handler that
        // silently does nothing, which is the failure this whole family is most at risk of.
        item.setKind(definition.getKind());

        // The quantity is deliberately NOT touched. See the class comment.
    }

}
