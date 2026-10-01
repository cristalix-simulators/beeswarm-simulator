package dev.matswuuu.simulator.beeswarm.item.egg;

import dev.matswuuu.simulator.game.GameObjectFactory;

import java.util.Objects;

/**
 * Builds a {@link BssEgg} from a {@link BssEggDefinition}, and re-applies a definition to an egg that
 * already exists.
 *
 * <p>The second half is the load-bearing half and it is the same for all four item families:
 * {@code SimulatorPlayerInitializer.initializeData} calls {@code gameObjectService.normalize} over
 * every inventory object on every login, which is what puts the {@link BssEggKind} and its payload on
 * an egg read back out of Mongo — {@link BssEggDocument} stores the name and nothing else, so without
 * a normalize the kind is {@code null} and {@link BssEggHatchService} has nothing to branch on. An egg
 * that is in a player's inventory, saves and loads correctly, and cannot be hatched is precisely the
 * silent shape this port keeps being bitten by.
 *
 * <p><b>No {@code StatService}.</b> That is {@code ToolItemFactory}'s argument against
 * {@code BssSpecialItemFactory}'s: every buff in the tool, armour and amulet catalogues is enriched on
 * the way in because {@code HasStats.getDisplayStats()} renders {@code Stat.getWithName()} and an
 * unenriched stat prints the literal string {@code "null +800"}. An egg is not {@code HasStats} and
 * grants nothing while it is held, so there is no stat to enrich and no such failure. Keeping the
 * dependency would be a constructor argument nothing reads, which is the {@code GameServices} rule one
 * class over.
 *
 * <h2>The two payload fields are copied unconditionally, and their nullability is the hatch's problem</h2>
 *
 * <p>{@code rarity} and {@code beeType} are mutually exclusive and neither is {@code @NotNull} — see
 * {@link BssEgg} for why the bean cannot express that. So a mis-declared egg has a {@code null} here
 * rather than a wrong value, and {@link BssEggHatchService} refuses it by name.
 *
 * <p>The alternative — throwing from {@code normalize} — was rejected on the same grounds
 * {@code PollenConversionService.stopConverting} logs rather than throws: {@code normalize} runs on
 * every login for every inventory object, so a config defect there would be a player who cannot log
 * in. A mis-declared egg is a defect {@code egg.yml} and this suite both gate on, and the failure it
 * causes is one refused egg rather than one unreachable account.
 */
public class BssEggFactory implements GameObjectFactory<BssEggDefinition, BssEgg> {

    @Override
    public Class<?> getDefinitionType() {
        return BssEggDefinition.class;
    }

    @Override
    public BssEgg create(BssEggDefinition definition) {
        BssEgg egg = new BssEgg();
        egg.setName(definition.getName());
        normalize(definition, egg);
        return egg;
    }

    @Override
    public void normalize(BssEggDefinition definition, BssEgg egg) {
        if (!definition.supports(egg)) {
            return;
        }

        // The same display-name fallback as ToolItemFactory and BssSpecialItemFactory, for the same
        // reason: the monolith formatted it from the name through an i18n pattern
        // (AbstractItem.getLocalizedName -> I18NPattern.ITEM_LOCALIZED_NAME_PATTERN) and this
        // project has no i18n layer, so a null would leave the client with no name at all. The name is
        // a slug; that is a text pass's problem, not a binding failure's.
        String displayName = definition.getDisplayName();
        egg.setDisplayName(displayName == null || displayName.isBlank()
                ? definition.getName()
                : displayName);
        // Coerced rather than copied: all four shipped entries declare no description and no certain
        // egg generates one, so the absent case is the only case, and a null would have to be rendered
        // by the client.
        String description = definition.getDescription();
        egg.setDescription(description == null ? "" : description);
        egg.setTextureDisplay(definition.getTextureDisplay());
        egg.setItemDisplay(definition.getItemDisplay());

        // Not guarded by a null check, for BssSpecialItemFactory's reason: a definition whose kind
        // is null failed @NotNull at reload(), and reload() throwing stops the boot, so an egg on a
        // running server has one. copyIfAbsent-style tolerance here would turn a config defect into a
        // hatch handler that silently does nothing.
        egg.setKind(Objects.requireNonNull(definition.getKind(), "kind"));

        // Copied rather than defaulted, and null is a real value here: a certain egg carries a
        // beeType and no rarity, a random egg a rarity and no beeType. Writing `null` over the
        // definition's value would make normalize idempotent in the wrong direction — a reload that
        // turned a random egg into a certain one would leave the stale rarity behind.
        egg.setRarity(definition.getRarity());
        egg.setBeeType(definition.getBeeType());
    }

}