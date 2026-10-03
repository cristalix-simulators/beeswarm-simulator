package dev.matswuuu.simulator.beeswarm.item.other;

import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import lombok.Data;

import java.util.List;

/**
 * An {@code item.base.other} entry: the monolith's
 * {@code dev.matswuuu.beeswarm.data.item.inventoriable.InventoryItem}.
 *
 * <h2>The monolith's class was empty, and that is the whole specification</h2>
 *
 * <pre>{@code
 * @ToString(callSuper = true) @Setter @Getter
 * @FieldDefaults(level = AccessLevel.PRIVATE)
 * public class InventoryItem extends AbstractItem implements Inventoriable {
 * }
 * }</pre>
 *
 * <p>Not one field and not one method. {@code Inventoriable}'s only content is
 * {@code default ItemCategory getCategory() { return OTHER; }}, and {@link ItemCategory} has no
 * reader outside the mod's inventory screen. So the whole of this family is
 * {@link GameObject} — a name, a display name, a description and a display — plus a stack count.
 * {@link BssOtherItem} therefore declares exactly what {@code BssTreat} declares minus the one field
 * a treat is: {@code bond}.
 *
 * <h2>{@link CountableItem} is load-bearing, and it is the monolith's {@code AbstractItem.amount}</h2>
 *
 * <p>{@code AbstractItem} carried {@code long amount}, and {@code UserPressAntAccessorListener} spent
 * one with {@code playerService.addItem(user, ItemName.ANT_PASS, -1)} — so an ant pass is a pile and
 * a second press takes a second pass out of it rather than the whole thing.
 * {@code UseItemHandler.takeItem}, read out of the resolved
 * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar with {@code javap}, branches on exactly
 * this interface:
 *
 * <pre>{@code
 *   if (item instanceof CountableItem countable)
 *       if (quantity >= countable.getQuantity()) playerService.takeItem(player, item);
 *       else countable.setQuantity(countable.getQuantity().subtract(quantity));
 *   else
 *       playerService.takeItem(player, item);
 * }</pre>
 *
 * <p>and so does {@link dev.matswuuu.simulator.beeswarm.structure.antaccessor.AntAccessorStructureService},
 * which is this family's one production reader today. An {@code other} item that were <b>not</b>
 * countable would have a player's whole stack removed by one press — the exact shape
 * {@code BssTreat}'s javadoc and {@code BssSpecialItem}'s describe.
 *
 * <h2>{@link #getQuantity()} defaults to one, for {@code BssTreat}'s reason in full</h2>
 *
 * <p>{@code addItem} merges two {@code CountableItem}s of one name by {@code getQuantity().add(...)}
 * ({@code lambda$addItem$2(CountableItem, CountableItem)} in the same jar), so a {@code null}
 * quantity is an NPE the moment a second copy of one name enters an inventory, and a stored zero
 * makes the first copy vanish into a stack of nothing. A third copy of {@link #one()} is deliberate:
 * {@code BssTreat} and {@code BssJelly} each made one, and it cannot be a {@code static final} because
 * {@code BigNumber}'s arithmetic <b>mutates its receiver</b> — a shared instance handed out by a
 * getter would put one player's stack total in another's inventory.
 *
 * <h2>What is NOT here, and it is not an omission</h2>
 *
 * <p>No stats, no buffs, no duration, no {@code unusable} list and no effect of its own.
 * {@code InventoryItem} declared none of those, which is the difference between this family and
 * {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem} (a {@code kind} and a use
 * handler) and the {@code stinger} of {@code item.craftable.usable.boost}, which is a
 * {@code StatBoosterItem} carrying {@code duration: 30} and a {@code BEE_ATTACK} {@code percentage}
 * buff and belongs to a different file entirely. Two consequences, both asserted:
 *
 * <ul>
 *   <li>this prefix grants no stat, so it must stay <b>out</b> of
 *       {@code ConfigResourcesTest.STAT_REFERENCING_PREFIXES}, which <em>fails</em> any listed prefix
 *       yielding zero references — see {@code BssOtherItemWiringTest};</li>
 *   <li>the stack count is the only number on the object, so
 *       {@link BssOtherItemDocument} is the one document in the family that stores a quantity
 *       besides {@code BssTreat}'s.</li>
 * </ul>
 *
 * <h2>No display metadata here either, and that is the whole of the file's content</h2>
 *
 * <p>Neither {@code displayName} nor {@code description} is written in {@code configs/otherItem.yml},
 * because the monolith's {@code item.base.other} entries declared neither: its
 * {@code ItemConfiguration} set two keys per entry ({@code type} and {@code name}), drew the picture
 * from the item-name convention and formatted the name through {@code I18NPattern}. The localized
 * strings do exist — {@code localization/item/default/en_US.json} holds
 * {@code "ant-pass": {"localized-name": "Муравьиный пропуск", ...}} — and they are <b>not</b> carried,
 * which is the same decision {@code treat.yml}, {@code egg.yml} and {@code specialItem.yml} record:
 * this project has no i18n layer, and a Russian literal written into a config file would be inventing
 * a translation surface rather than porting one. {@link BssOtherItemFactory} applies the same
 * fallbacks those three files document.
 */
@Data
public class BssOtherItem implements GameObject, CountableItem {

    /**
     * The monolith's {@code AbstractItem.TYPE_MAP} key for {@code InventoryItem}, verbatim:
     * {@code TYPE_MAP.put("inventory", InventoryItem.class)}.
     *
     * <p><b>Not {@code "other"}.</b> {@code other} is the migration prefix's last path segment, not the
     * type string: the monolith keyed its class map on the {@code type: inventory} its YAML declared,
     * and {@code BssTreat.TYPE} ({@code "treat"}) and {@code BssSpecialItem.TYPE} ({@code "special"})
     * are each their own family key rather than their prefix's tail. This string is what both
     * registries key on and what {@code GameObjectDocument.from} writes into a stored document, so it
     * is frozen the moment a player saves one.
     *
     * <p>It has no case in the platform's {@code SimulatorPlayerInventory.getSection} switch, so these
     * items land in the {@code other} inventory section — which is the right answer and is not the
     * same string. That switch is a two-entry lookupswitch on {@code "aura"} and {@code "pet"} with
     * {@code default: "other"} (javap, resolved plugin jar), so the monolith's four {@code OTHER}
     * {@code ItemCategory} entries and this one land in the same section they always did, and
     * {@code simulator.player} ships only {@code defaultItemLimit: 50} with no per-type table.
     */
    public static final String TYPE = "inventory";

    private String name;
    private String displayName;

    /** Empty unless the config says otherwise; see {@link #getExtraDescription()}. */
    private String description = "";

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /** The stack count. {@link #one()} unless a document says otherwise. */
    private BigNumber quantity = one();

    /**
     * A fresh {@link BigNumber} of one. {@code BssTreat}'s method and {@code BssTreat}'s reason, and
     * a third copy on purpose — see the class comment's section on why it is not a shared constant.
     */
    public static BigNumber one() {
        return new BigNumber(1);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

    /**
     * The empty list, and it is a <b>claim</b> rather than a default.
     *
     * <p>{@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreat} chose a list because its bond is a
     * number a client reads off the item and a player decides on, and
     * {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem} chose the empty list because
     * its five items' effects are server-side and learned from the use response. An {@code other} item
     * is in the second position and neither: the one that has a reader today, {@code ant-pass}, has an
     * effect that happens at the NPC press rather than on the item, and its stack count is already in
     * {@link #getQuantity()} where a client can read it. So there is nothing to add and a line here
     * would be prose in a tooltip.
     */
    @Override
    public List<String> getExtraDescription() {
        return List.of();
    }

    @Override
    public BigNumber getQuantity() {
        return this.quantity == null ? one() : this.quantity;
    }

    /**
     * Coerces a null to one rather than storing it, for {@code BssTreat}'s reason in full: a stored
     * null is an NPE in {@code addItem}'s merge on the second copy of the same name, and a stored zero
     * makes the first copy disappear.
     */
    @Override
    public void setQuantity(BigNumber quantity) {
        this.quantity = quantity == null ? one() : quantity;
    }

}
