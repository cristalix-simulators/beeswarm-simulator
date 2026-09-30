package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;

/**
 * Builds a {@link BssArmor} from an {@link ArmorDefinition}, and re-applies a definition to a
 * piece that already exists. The second half is the load-bearing half, for exactly the reason it
 * is on {@link ToolItemFactory}: {@code SimulatorPlayerInitializer.initializeData} calls
 * {@code gameObjectService.normalize} over every inventory object on every login, which is what
 * refills a piece whose document only persisted its name and slot, and what makes a
 * {@code /sim reload} reach equipped armour.
 *
 * <p>Every statement here is {@link ToolItemFactory}'s, and that is deliberate rather than
 * convenient: the two factories differ in one line — the slot, which the tool's is a constant
 * and armour's is a definition field — and a copy is a copy that can be diffed. A shared
 * abstract base would have been the tidier-looking answer and would have put the slot question
 * ("whose field is this?") in front of both.
 *
 * <p>So the two things {@link ToolItemFactory} argues for apply here unchanged:
 *
 * <ul>
 *   <li><b>{@link StatService} is not decoration.</b> {@link #normalize} has to
 *       {@linkplain StatService#enrich(Stat) enrich} every buff, because
 *       {@code Stat.getWithName()} — which is what {@code HasStats.getDisplayStats()} and
 *       therefore {@link BssItem#getExtraDescription()} render — is
 *       {@code displayName + " " + color + value}. An un-enriched buff renders the literal string
 *       {@code "null +800"}. A mask's DEFENSE is the stat a player looks at, so this is the
 *       difference between a tooltip and a blank row.</li>
 *   <li><b>Every buff is {@link Stat#copy()}ed</b>, so a live piece never aliases the
 *       definition's own {@code Stat} and {@code normalize} stays idempotent across logins and
 *       reloads.</li>
 * </ul>
 */
public class ArmorItemFactory implements GameObjectFactory<ArmorDefinition, BssArmor> {

    private final StatService statService;

    public ArmorItemFactory(StatService statService) {
        this.statService = statService;
    }

    @Override
    public Class<?> getDefinitionType() {
        return ArmorDefinition.class;
    }

    @Override
    public BssArmor create(ArmorDefinition definition) {
        BssArmor armor = new BssArmor();
        armor.setName(definition.getName());
        normalize(definition, armor);
        return armor;
    }

    @Override
    public void normalize(ArmorDefinition definition, BssArmor armor) {
        if (!definition.supports(armor)) {
            return;
        }

        // The display name falls back to the name, for ToolItemFactory's reason: the monolith
        // formatted it from the name through an i18n pattern and this project has no i18n layer, so
        // a null would leave the client with no name at all.
        String displayName = definition.getDisplayName();
        armor.setDisplayName(displayName == null || displayName.isBlank()
                ? definition.getName()
                : displayName);
        // Coerced rather than copied: the monolith's EquipableItem.getDescription() returned ""
        // for every equipable, and a client must never have to render a null.
        String description = definition.getDescription();
        armor.setDescription(description == null ? "" : description);
        armor.setTextureDisplay(definition.getTextureDisplay());
        armor.setItemDisplay(definition.getItemDisplay());
        // The one line that is not ToolItemFactory's. Written on every normalize rather than
        // only on create, so a slot that was edited in the config reaches an equipped piece
        // through the same reload path that reaches its buffs.
        armor.setSlot(definition.getSlot());

        // Replaced wholesale rather than added to: normalize is idempotent, and a definition that
        // lost a buff between reloads must not leave the old one behind.
        armor.getStats().clear();
        for (Stat buff : definition.getStats()) {
            Stat copy = buff.copy();
            statService.enrich(copy);
            armor.getStats().add(copy);
        }
    }

}
