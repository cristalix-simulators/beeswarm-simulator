package dev.matswuuu.simulator.beeswarm.item.other;

import dev.matswuuu.simulator.game.GameObjectFactory;

/**
 * Builds a {@link BssOtherItem} from a {@link BssOtherItemDefinition}, and re-applies a definition to
 * an item that already exists.
 *
 * <p>The second half is the load-bearing half and it is the same for every config-driven item family
 * here: {@code SimulatorPlayerInitializer.initializeData} calls {@code gameObjectService.normalize}
 * over every inventory object on every login, which is what puts an {@code other} item's display
 * fields on one read back out of Mongo — {@link BssOtherItemDocument} stores the name and the stack
 * count and nothing else, so without a normalize a restored {@code ant-pass} has a null display name
 * and no texture.
 *
 * <p><b>The quantity is deliberately not touched</b>, for
 * {@link dev.matswuuu.simulator.beeswarm.item.treat.TreatItemFactory}'s reason in full: it is the one
 * field that is not config at all, so copying it here would reset a player's three ant passes to one
 * on every login and on every {@code /sim reload}. It is set once, in {@link #create}, and thereafter
 * only the document writes it.
 *
 * <p><b>No {@code StatService},</b> and this is
 * {@link dev.matswuuu.simulator.beeswarm.item.treat.TreatItemFactory}'s argument rather than
 * {@code ToolItemFactory}'s: there is no stat in this family to {@code enrich}, because an
 * {@code other} item grants nothing while it is held — {@code InventoryItem} declared no {@code buffs}.
 * Keeping the dependency would be a constructor argument nothing reads, which is the composition
 * root's rule one class over.
 */
public class BssOtherItemFactory implements GameObjectFactory<BssOtherItemDefinition, BssOtherItem> {

    @Override
    public Class<?> getDefinitionType() {
        return BssOtherItemDefinition.class;
    }

    @Override
    public BssOtherItem create(BssOtherItemDefinition definition) {
        BssOtherItem item = new BssOtherItem();
        item.setName(definition.getName());
        // Here rather than in normalize, for TreatItemFactory's reason: normalize runs on every login
        // and every reload, and a stack that came back as one each time would quietly hand a player
        // free ant passes.
        item.setQuantity(BssOtherItem.one());
        normalize(definition, item);
        return item;
    }

    @Override
    public void normalize(BssOtherItemDefinition definition, BssOtherItem item) {
        if (!definition.supports(item)) {
            return;
        }

        // The same display-name fallback as ToolItemFactory, BssSpecialItemFactory and BssEggFactory,
        // for the same reason: the monolith formatted it from the name through an i18n pattern
        // (AbstractItem.getLocalizedName -> I18NPattern.ITEM_LOCALIZED_NAME_PATTERN) and this
        // project has no i18n layer, so a null would leave the client with no name at all. The name is
        // a slug; that is a text pass's problem, not a binding failure's.
        String displayName = definition.getDisplayName();
        item.setDisplayName(displayName == null || displayName.isBlank()
                ? definition.getName()
                : displayName);
        // Coerced rather than copied: neither of the four monolith entries declared a description, so
        // the absent case is the only case, and a client must never have to render a null.
        String description = definition.getDescription();
        item.setDescription(description == null ? "" : description);
        item.setTextureDisplay(definition.getTextureDisplay());
        item.setItemDisplay(definition.getItemDisplay());

        // The quantity is deliberately NOT touched. See the class comment.
    }

}
