package dev.matswuuu.simulator.beeswarm.item;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * An armour piece: the monolith's {@code ArmorItem}, which was an empty
 * {@code EquipableItem} subclass discriminated by nothing but its {@code part}.
 *
 * <h2>It is a distinct type from {@link BssTool}, for two reasons that are not "armour is
 * different"</h2>
 *
 * <ul>
 *   <li><b>It has no {@code pattern}.</b> {@code BssTool.pattern} is the client-side swing
 *       animation, and it is {@code @NotBlank} on {@code ToolDefinition} because a tool without
 *       one cannot animate. Armour has no swing. Giving {@code ArmorDefinition} an optional
 *       {@code pattern} so it could share the tool's class would have put a field on 34 entries
 *       that must all leave it empty — a fake empty field is worse than no field, because the
 *       next reader cannot tell which of the two it is looking at.</li>
 *   <li><b>Its slot is data.</b> {@code BssTool.slot} is a {@code final} constant, and that is
 *       right there: a tool <em>is</em> the tool slot, so the value is a property of the type.
 *       Armour is the opposite shape, so the field here is neither final nor constant and comes
 *       from the definition. See {@link #slot}.</li>
 * </ul>
 *
 * <h2>Why the slot is a field and not four subclasses</h2>
 *
 * <p>Four constant slots would mean {@code BssHat}, {@code BssBag}, {@code BssBelt} and
 * {@code BssBoots}, and that is a worse arrangement than it looks. {@code GameObject.REGISTRY}
 * is keyed by a type string, so four classes mean four strings — and nothing in the config could
 * choose between them, because {@link ArmorDefinition} is concrete and the prefix already says
 * {@code armor}. The four would differ by a single field, would each need a registration in two
 * registries for no benefit, and {@code SimulatorPlayerInventory.getSection} would see four
 * distinct types for one family. The monolith's own shape says the same thing: it shipped
 * <b>one</b> {@code ArmorItem} class for all 34 pieces.
 *
 * <h2>Why a data slot is not the weak version of the tool's constant</h2>
 *
 * <p>The tool's constant cannot be wrong, which is its whole advantage. A per-entry field can
 * be — so it is typed. {@link #slot} is an {@link EquipmentSlot}, so Jackson resolves
 * {@code slot: HAT} to the constant and a typo is a bind failure at {@code reload()}, which
 * throws before Mongo, before Wada and before the composition root. {@code slot: HEAD} does not
 * become a hat that equips nowhere; it stops the server from starting. The remaining hole — an
 * armour legitimately bound to {@code TOOL} — is closed by
 * {@code BssArmorConfig.getDefinitions()}, which throws by name.
 *
 * <p>The armour prefix is a <b>single</b> {@code simulator.beeswarm.item.shopItem.armor} rather
 * than one prefix per slot, and {@code configs/armor.yml} argues why at length: four prefixes
 * would move the slot into the file layout, which no Java code can see, and would need four
 * {@code ConfigSupplier}s plus an aggregating {@code GameObjectConfig} to join them.
 */
@ToString(callSuper = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class BssArmor extends BssItem {

    /**
     * The {@code GameObject} type string, and the key this class is registered under in both
     * {@code GameObject.REGISTRY} and {@code GameObjectDocument.REGISTRY}. It is the monolith's
     * {@code AbstractItem.TYPE_MAP} key, verbatim.
     *
     * <p>Like {@link BssTool#TYPE} it has no case in the platform's
     * {@code SimulatorPlayerInventory.getSection} switch, so armour shares the {@code OTHER}
     * section with tools and every other unregistered type — deliberately, since adding a section
     * means editing simulator-core and a section buys nothing a type filter does not.
     */
    public static final String TYPE = "armor";

    /**
     * Which of the four armour slots this piece occupies. <b>Not final</b>, unlike
     * {@link BssTool#getSlot()}: it is written by {@link ArmorItemFactory#normalize} from the
     * definition and re-written by {@code BssArmorDocument.bind} from a stored document.
     *
     * <p>Persisted, and that is the one place armour differs from the tool. A tool's document
     * stores the name and nothing else because everything else about it is config. Armour's slot
     * is config too, so the same argument would say "don't store it" — and it would be wrong,
     * for a reason the tool's case does not have: a tool's slot is a compile-time constant, so a
     * restored tool is never missing one, while a restored {@code BssArmor} with a null slot is
     * an object whose {@link #getSlot()} throws. {@code normalize} is what fills it in, and
     * normalize is reached on login, on a reload and on equip — so a null slot is reachable in
     * the window between a restore and the next of those, and it would surface as an NPE on an
     * equip rather than as an inert name. One enum constant, which cannot drift the way a balance
     * number can, is cheaper than a nullable field.
     */
    private EquipmentSlot slot;

}
