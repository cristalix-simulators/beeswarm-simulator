package dev.matswuuu.simulator.beeswarm.item.lootbox;

import dev.matswuuu.simulator.game.GameObjectFactory;

import java.util.List;

/**
 * Builds a {@link BssModifierLootbox} from a {@link ModifierLootboxDefinition}, and re-applies a
 * definition to a crate that already exists.
 *
 * <p><b>The simplest factory in the family, and the reason is worth stating.</b> It takes no
 * {@link dev.matswuuu.simulator.stat.StatService} — there is no stat in a crate to enrich, which is
 * the same reason {@code BssSpecialItemFactory} and {@code TreatItemFactory} take none and the same
 * reason this crate's prefix is absent from
 * {@link dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest}'s
 * {@code STAT_REFERENCING_PREFIXES} (listing a prefix that grants no stat is a build failure, not
 * coverage).
 *
 * <p>It copies <b>everything</b>, drop table included, on every normalize — unlike
 * {@link dev.matswuuu.simulator.beeswarm.item.modifier.StatItemModifierFactory}, which must not
 * touch a modifier's rolled stats because they were rolled. A crate's table is config, so refilling
 * it is the same unconditional copy {@code TreatItemFactory} makes of {@code bond}: a balance change
 * reaches every crate in every inventory on the next login, and a crate whose definition has been
 * removed from the config is the platform's documented "silently inert" case rather than a stale
 * table from three months ago.
 */
public class ModifierLootboxFactory implements GameObjectFactory<ModifierLootboxDefinition, BssModifierLootbox> {

    @Override
    public Class<?> getDefinitionType() {
        return ModifierLootboxDefinition.class;
    }

    @Override
    public BssModifierLootbox create(ModifierLootboxDefinition definition) {
        BssModifierLootbox crate = new BssModifierLootbox();
        crate.setName(definition.getName());
        normalize(definition, crate);
        return crate;
    }

    @Override
    public void normalize(ModifierLootboxDefinition definition, BssModifierLootbox crate) {
        if (!definition.supports(crate)) {
            return;
        }

        // The display name falls back to the name, for ToolItemFactory's reason: the monolith
        // formatted it through an i18n pattern with the colour interpolated and this project has no
        // i18n layer, so a null would leave the client with no name at all.
        String displayName = definition.getDisplayName();
        crate.setDisplayName(displayName == null || displayName.isBlank()
                ? definition.getName()
                : displayName);
        // Coerced rather than copied, for both siblings' reason: a client must never have to render a
        // null.
        String description = definition.getDescription();
        crate.setDescription(description == null ? "" : description);
        crate.setTextureDisplay(definition.getTextureDisplay());
        crate.setItemDisplay(definition.getItemDisplay());
        crate.setColor(definition.getColor());
        crate.setRarity(definition.getRarity());
        // Copied into a fresh list, and the entries shared by reference rather than copied. The list
        // has to be fresh because ModifierLootboxHandler reads it while a player opens a crate and
        // nothing should be able to replace it under the read; the entries are safe to share because
        // nothing mutates a ModifierLootboxReward after the config binds it - the handler only reads
        // getGameObjectId() and getProbability() off the picked one. A per-instance deep copy would
        // have been forty crates' worth of sixteen entries per inventory for no gain.
        crate.setRewards(List.copyOf(definition.getRewards()));
    }

}