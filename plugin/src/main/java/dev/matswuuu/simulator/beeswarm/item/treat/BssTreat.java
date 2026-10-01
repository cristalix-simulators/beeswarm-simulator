package dev.matswuuu.simulator.beeswarm.item.treat;

import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * A treat: the monolith's {@code dev.matswuuu.beeswarm.data.item.treat.Treat}, which was an
 * {@code InventoryItem} plus one {@code int bond}.
 *
 * <p>It is a <b>sibling</b> of {@link dev.matswuuu.simulator.beeswarm.item.BssItem}, not a subtype,
 * for the reason {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem} is one: a treat
 * is not equippable and it grants no stat while it is held. It is also not
 * {@code HasStats}, so there is no {@code stats} list, {@code HasStats.getDisplayStats()} plays no part
 * in its tooltip, and this prefix must stay out of {@code ConfigResourcesTest}'s
 * {@code STAT_REFERENCING_PREFIXES} — which fails any listed prefix yielding zero references.
 *
 * <h2>{@link CountableItem} is load-bearing here, for the reason it is on the special items</h2>
 *
 * <p>A treat is fed <b>by count</b>: the monolith's {@code UserUseSlotItemEvent} carried an
 * {@code amount} and {@code BeeService.feed(user, bee, treat, amount)} multiplied the bond by it, so a
 * player fed a bee four treats from one stack. {@code UseItemHandler.takeItem} — read out of the
 * resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar with {@code javap}, not from
 * simulator-core's source tree — branches on it:
 *
 * <pre>{@code
 *   if (item instanceof CountableItem countable)
 *       if (quantity >= countable.getQuantity()) playerService.takeItem(player, item);
 *       else countable.setQuantity(countable.getQuantity().subtract(quantity));
 *   else
 *       playerService.takeItem(player, item);
 * }</pre>
 *
 * <p>So a treat that were <b>not</b> countable would have the player's whole stack removed by one
 * feed of one treat. {@code BssTool} is deliberately not countable because a tool is a singleton per
 * name; a treat is a pile of them, exactly as a gumdrop is.
 *
 * <h2>{@link #getQuantity()} defaults to one, and that default is load-bearing</h2>
 *
 * <p>{@code addItem} merges two {@code CountableItem}s of the same name by
 * {@code getQuantity().add(...)} — {@code lambda$addItem$2(CountableItem, CountableItem)} in the same
 * jar — so a {@code null} quantity would throw an NPE the moment a second treat of one name entered
 * an inventory, and a stored zero would make the first copy vanish into a stack of nothing.
 * {@link BssSpecialItem#one()} is the same method and the same reason.
 *
 * <h2>{@link #bond} is config, and this is the file that makes it readable</h2>
 *
 * <p>It is a {@code long} where the monolith's was an {@code int}, and the reason is the arithmetic
 * downstream rather than the field: {@code bee.getBond() + bond * amount} is {@code long} here and
 * was {@code long} there too, because {@code Bee.bond} was already a {@code long}. The monolith's
 * {@code int} bond multiplied an {@code amount} that was a {@code long} and was widened by the
 * assignment, so a treat above 2 147 483 647 was unrepresentable there and is representable here.
 *
 * <p>{@link TreatItemFactory#normalize} overwrites it from the definition on every login and every
 * reload, which is what a config-driven field requires. {@link #getBond()} is <b>not</b> clamped,
 * not normalised to a level boundary and not derived from anything — see
 * {@link BssTreatFeedService}, which is where the decisions about it are recorded.
 */
@Data
public class BssTreat implements GameObject, CountableItem {

    /**
     * The section string, {@code "treat"}, and the key this class is registered under in both
     * {@code GameObject.REGISTRY} and {@code GameObjectDocument.REGISTRY}.
     *
     * <p>The monolith's {@code AbstractItem.TYPE_MAP} key verbatim. Like {@code BssTool.TYPE} and
     * {@code BssArmor.TYPE} it has no case in the platform's
     * {@code SimulatorPlayerInventory.getSection} switch, so treats share the {@code OTHER} section
     * with every other unregistered type — deliberately, since adding a section means editing
     * simulator-core and a section buys nothing a type filter does not.
     */
    public static final String TYPE = "treat";

    private String name;
    private String displayName;

    /** Empty unless the config says otherwise; see {@link #getExtraDescription()}. */
    private String description = "";

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The bond one of these is worth before the favourite multiplier and before
     * {@link dev.matswuuu.simulator.beeswarm.stat.BeeStatNames#BOND_TREATS}. The monolith's
     * {@code Treat.bond}, and {@code configs/treat.yml} declares all nine verbatim.
     *
     * <p>Not {@code null} on a live treat: {@link TreatItemFactory#normalize} copies it from the
     * definition on every login and every reload, which is the same contract
     * {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem#getKind()} has.
     */
    @NotNull
    private Long bond;

    /** The stack count. {@link #one()} unless a document says otherwise. */
    private BigNumber quantity = one();

    /**
     * A fresh {@link BigNumber} of one, and why this is a method and not a shared constant.
     *
     * <p>The monolith's {@code ShopProductDefinition} default, and the same method
     * {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem#one()} is. It cannot be a
     * {@code static final BigNumber} because {@code BigNumber}'s arithmetic <b>mutates its
     * receiver</b>: a shared instance handed out by a getter would be corrupted by the first caller
     * that added to it, which for a stack count means one player's inventory total appearing in
     * another's.
     *
     * <p>Deliberately declared here rather than borrowed from {@code BssSpecialItem}: {@code treat}
     * and {@code special} are sibling families and a dependency from one to the other for a two-line
     * factory would be a coupling with no benefit, and {@code item/} has no shared constants class to
     * put it in. {@link BssJelly} makes the same third copy for the same reason.
     */
    public static BigNumber one() {
        return new BigNumber(1);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

    /**
     * The treat's bond, formatted for a tooltip — the monolith's
     * {@code TreatJsonDescriptionHandler}, which rendered {@code I18n.of(I18N.BEESWARM_BOND,
     * Utils.formatNumber(bond))} as its only description line.
     *
     * <p><b>A line of Java, not an i18n string.</b> This project has no i18n layer, so the monolith's
     * interpolation key is gone and what is left is the label — {@code Связь}, which is the
     * {@code displayName} {@code stat-monolith.yml} gives {@code BOND_TREATS} — and the number. A
     * hardcoded literal is the convention here rather than an invention, but it is Russian text on a
     * server that may not be, and a text pass owns it.
     *
     * <p>It is a claim rather than a default: {@code bond} is the only thing about a treat a player
     * decides anything on — which treat to feed, and whether it is this one's favourite colour — and
     * {@link BssSpecialItem} chose the empty list because its five items' effects are server-side and
     * learned from the use response. A treat's is a number the client can read off the item it is
     * holding.
     */
    @Override
    public List<String> getExtraDescription() {
        return this.bond == null ? List.of() : List.of("§6Связь §7" + this.bond);
    }

    @Override
    public BigNumber getQuantity() {
        return this.quantity == null ? one() : this.quantity;
    }

    /**
     * Coerces a null to one rather than storing it, for {@link BssSpecialItem}'s reason in full: a
     * stored null is an NPE in {@code addItem}'s merge on the second copy of the same name, and a
     * stored zero makes the first copy disappear.
     */
    @Override
    public void setQuantity(BigNumber quantity) {
        this.quantity = quantity == null ? one() : quantity;
    }

}