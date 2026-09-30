package dev.matswuuu.simulator.beeswarm.item.persistent;

import dev.matswuuu.simulator.beeswarm.item.BssArmor;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The persisted form of a {@link BssArmor}: its name and its slot, and nothing else.
 *
 * <p>A second document class rather than a second {@link BssItemDocument} subtype, because
 * {@code GameObjectDocument<T>} is typed and the two items are not related by a subtype — a hat
 * is not a tool, and pretending otherwise to save a class would put a cast on every read. The
 * platform already has one document per game object for the same reason
 * ({@code AuraDocument}, {@code PetDocument}, {@code StatBoosterItemDocument}), and
 * {@code BssItemDocument}'s own javadoc says as much: the name is shared with a family, the
 * class is not shared with a sibling.
 *
 * <h2>Why the slot IS stored, when a tool stores nothing but its name</h2>
 *
 * <p>{@link BssItemDocument}'s argument is that a tool's pattern and buffs are config, and
 * persisting them would give a save file a second copy of the balance numbers that a reload could
 * leave disagreeing. That argument does not transfer, because of what the slot is:
 *
 * <ul>
 *   <li>A tool's slot is a {@code final} constant, so a restored {@code BssTool} is never
 *       missing one and there is nothing to store. An armour's slot is a definition field, so a
 *       restored {@code BssArmor} would be {@code null} until something normalised it — and
 *       {@code getSlot()} on it would throw, from a stat read or an equip, rather than degrade
 *       to "grants nothing" the way a removed config entry does.</li>
 *   <li>The slot cannot drift the way a balance number can. {@code HAT} is {@code HAT} across
 *       every future balance pass, so "a second copy of the config" costs nothing here in the way
 *       it costs for 800.</li>
 *   <li>It is not redundant with the equipment map, either. The map says where a piece is
 *       <em>worn</em>; this says what the piece <em>is</em>. A hat in the inventory and unequipped
 *       has a slot and no map entry, and a player who somehow has a hat in the BAG slot has both
 *       facts and they disagree on purpose.</li>
 * </ul>
 *
 * <h2>Two registrations, and both are silent when missing</h2>
 *
 * <p>This class in {@code GameObjectDocument.REGISTRY}, and {@code BssArmor.TYPE → BssArmor.class}
 * in {@code GameObject.REGISTRY} — which {@code from} reads first, to learn the type string, and
 * where a missing entry answers {@code null} rather than throwing. Nothing throws at boot: the
 * first player's save throws {@code "Unknown object type: "}, on a live server, with a green
 * build and a booted plugin. {@code BeeSwarmSimulatorModule.registerBeans()} does both, in that
 * order, and {@code BssArmorWiringTest} removes each in turn to prove what it costs.
 *
 * <p>A third registration lives elsewhere: {@code new NamedType(BssArmorDocument.class,
 * BssArmor.TYPE)} on the plugin's {@code ObjectMapper}. {@code GameObjectDocument.REGISTRY} covers
 * the write direction and Jackson's own {@code @JsonTypeInfo} covers the read direction, and
 * neither implies the other — without the NamedType a stored mask throws
 * {@code InvalidTypeIdException} when the player is read back.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BssArmorDocument extends GameObjectDocument<BssArmor> {

    /**
     * Stored separately from {@code name} rather than folded into it, so an armour entry whose
     * slot is unparseable fails one field's binding with a message that names the field, instead
     * of failing {@code getName()} and looking like a corrupt name.
     */
    private EquipmentSlot slot;

    @Override
    protected BssArmor read() {
        return new BssArmor();
    }

    @Override
    protected void write(BssArmor armor) {
        // super.write() FIRST: GameObjectDocument.write is what puts the name on the document,
        // and overriding without delegating to it loses the name silently - the document still
        // serialises, still deserialises, and every read of the piece answers null. BssArmorWiring-
        // Test.aPieceOfArmourSurvivesTheInventoryDocumentRoundTrip caught exactly that.
        super.write(armor);
        // The whole of the addition. Called on the way out, so a piece always round-trips its own
        // slot even if the config has since been edited.
        setSlot(armor.getSlot());
    }

    @Override
    protected void bind(BssArmor armor) {
        // GameObjectDocument.to() calls read() then bind(), which is why the object is
        // constructed empty rather than being populated in read().
        armor.setName(getName());
        armor.setSlot(getSlot());
    }

}
