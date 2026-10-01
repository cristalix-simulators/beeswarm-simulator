package dev.matswuuu.simulator.beeswarm.item.treat;

import dev.matswuuu.simulator.game.GameObjectFactory;

import java.util.Objects;

/**
 * Builds a {@link BssTreat} from a {@link TreatDefinition}, and re-applies a definition to a treat
 * that already exists.
 *
 * <p>The second half is the load-bearing half and it is the same for all five item families:
 * {@code SimulatorPlayerInitializer.initializeData} calls {@code gameObjectService.normalize} over
 * every inventory object on every login, which is what puts {@link BssTreat#getBond()} on a treat
 * read back out of Mongo — {@link BssTreatDocument} stores the name and the stack count and nothing
 * else, so without a normalize the bond is {@code null} and {@link BssTreatFeedService} cannot feed
 * with it. A treat that is in a player's inventory, saves and loads correctly, and cannot be fed is
 * precisely the silent shape this port keeps being bitten by.
 *
 * <p><b>The quantity is deliberately not touched</b>, for
 * {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemFactory}'s reason in full: it is
 * the one field of the six that is not config at all, so copying it here would reset a player's
 * stack of forty treats to one on every login and on every {@code /sim reload}. It is set once, in
 * {@link #create}, and thereafter only the document writes it.
 *
 * <p><b>No {@code StatService},</b> and this is the same argument
 * {@link dev.matswuuu.simulator.beeswarm.item.egg.BssEggFactory} makes rather than
 * {@link ToolItemFactory}'s: there is no stat in this family to {@code enrich}, because a treat
 * grants nothing while it is held. Keeping the dependency would be a constructor argument nothing
 * reads, which is the {@code GameServices} rule one class over.
 */
public class TreatItemFactory implements GameObjectFactory<TreatDefinition, BssTreat> {

    @Override
    public Class<?> getDefinitionType() {
        return TreatDefinition.class;
    }

    @Override
    public BssTreat create(TreatDefinition definition) {
        BssTreat treat = new BssTreat();
        treat.setName(definition.getName());
        // Here rather than in normalize, for BssSpecialItemFactory's reason: normalize runs on every
        // login and every reload, and a stack that came back as one each time would quietly refund a
        // player their treats.
        treat.setQuantity(BssTreat.one());
        normalize(definition, treat);
        return treat;
    }

    @Override
    public void normalize(TreatDefinition definition, BssTreat treat) {
        if (!definition.supports(treat)) {
            return;
        }

        // The same display-name fallback as ToolItemFactory, BssSpecialItemFactory and BssEggFactory,
        // for the same reason: the monolith formatted it from the name through an i18n pattern
        // (AbstractItem.getLocalizedName -> I18NPattern.ITEM_LOCALIZED_NAME_PATTERN) and this
        // project has no i18n layer, so a null would leave the client with no name at all. The name is
        // a slug; that is a text pass's problem, not a binding failure's.
        String displayName = definition.getDisplayName();
        treat.setDisplayName(displayName == null || displayName.isBlank()
                ? definition.getName()
                : displayName);
        // Coerced rather than copied: none of the nine shipped entries declares a description, so the
        // absent case is the only case, and a client must never have to render a null.
        String description = definition.getDescription();
        treat.setDescription(description == null ? "" : description);
        treat.setTextureDisplay(definition.getTextureDisplay());
        treat.setItemDisplay(definition.getItemDisplay());

        // Written unconditionally, unlike the quantity. A definition whose bond is null failed
        // @NotNull at reload() and reload() throwing stops the boot, so a treat on a running server
        // has one - and a null-tolerant `copyIfAbsent` here would turn a config defect into a feed
        // handler that throws from inside a player's use, which is the failure this whole family is
        // most at risk of.
        treat.setBond(Objects.requireNonNull(definition.getBond(), "bond"));

        // The quantity is deliberately NOT touched. See the class comment.
    }

}