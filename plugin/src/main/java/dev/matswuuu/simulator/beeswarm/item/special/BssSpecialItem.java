package dev.matswuuu.simulator.beeswarm.item.special;

import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * The five {@code item.special} items as one {@link GameObject}: the monolith's
 * {@code Gumdrops}, {@code JellyBeans}, {@code MagicBean}, {@code MicroConverter} and
 * {@code NightBell}, each of which was an empty {@code AbstractItem implements UsableItem}.
 *
 * <p>It is a <b>sibling</b> of {@link dev.matswuuu.simulator.beeswarm.item.BssItem}, not a subtype,
 * and that is forced rather than chosen. {@code BssItem} is {@code abstract} over
 * {@link dev.matswuuu.simulator.beeswarm.item.EquipmentSlot} — a special item is not equippable, so
 * there is no slot for it and a subclass would have to invent one. It is also not
 * {@code HasStats}: a special item grants nothing while it is held, it does something when it is
 * used, and every one of the five monolith classes declared no {@code buffs} at all. See
 * {@code BssItem}'s own list of what it deliberately leaves out.
 *
 * <h2>{@link CountableItem} is the whole reason this class exists separately</h2>
 *
 * <p>The monolith's {@code AbstractItem} carried {@code long amount}, and
 * {@code UsableItemService.useItem} looped {@code Math.min(amount, 10)} times over it. On this
 * platform that loop is <b>already written</b>:
 * {@code UseItemHandler.useBoosterItems} is
 * {@code Math.min(amount, item.getQuantity().toInt())} and {@code UseItemHandler.takeItem} is
 * {@code if (amount >= item.getQuantity()) playerService.takeItem(...) else item.setQuantity(
 * getQuantity().subtract(amount))}. Both branches read {@link CountableItem}, and a class that does
 * not implement it takes the {@code else} of neither: {@code takeItem} would remove the whole
 * stack for any quantity at all. Read off the resolved
 * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar with {@code javap}.
 *
 * <p>So this is the item family where the stack count is load-bearing, and it is the mirror image
 * of {@code BssTool}, which deliberately is <b>not</b> countable. A tool is a singleton per name; a
 * gumdrop is a pile of them and using one must leave the other forty-nine.
 *
 * <h2>{@link #getQuantity()} defaults to one, and that default is load-bearing</h2>
 *
 * <p>{@code addItem} merges two {@code CountableItem}s with the same name by
 * {@code getQuantity().add(...)} — verified in the resolved jar, where the merge is
 * {@code lambda$addItem$2(CountableItem, CountableItem)} — so a quantity of {@code null} would throw
 * an NPE the moment a second gumdrop entered an inventory, and a quantity of zero would make the
 * first one vanish into a stack of nothing. {@link #one()} is the shop's own
 * {@code ShopProductDefinition} default quantity, asserted by
 * {@code BssShopTest.theDefaultLimitIsUnlimitedAndTheDefaultQuantityIsOne}.
 *
 * <h2>No {@code TYPE} of its own beyond the family's</h2>
 *
 * <p>{@link #TYPE} is the one section string, {@code "special"}, and the five names below it are
 * what everything else addresses. See {@link BssSpecialKind} for why the monolith's five
 * {@code TYPE_MAP} keys do not survive as five sections.
 */
@Data
public class BssSpecialItem implements GameObject, CountableItem {

    /**
     * The section string: {@code "special"}, the monolith's own
     * {@code AbstractItem.TYPE_MAP} directory for these five files.
     *
     * <p>{@code SimulatorPlayerInventory.getSection} answers {@code other} for it, like every
     * Beeswarm type, so it is not a limit the game reads — it is the string
     * {@code GameObject.REGISTRY} and {@code GameObjectDocument.REGISTRY} key on, and the one the
     * two persisted documents are written with.
     */
    public static final String TYPE = "special";

    /**
     * A fresh {@link BigNumber} of one.
     *
     * <p>{@code BigNumber} declares {@code ZERO} and <b>no {@code ONE}</b> — verified against the
     * resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar, where the only public
     * static field is {@code ZERO}. And it cannot be a {@code static final BigNumber} either, for
     * the reason {@code PollenManager} documents at length: {@code BigNumber}'s arithmetic mutates
     * its receiver, so a shared instance handed out by a getter would be corrupted by the first
     * caller that added to it. Hence the method, and hence the coercion in
     * {@link #getQuantity()}.
     */
    public static BigNumber one() {
        return new BigNumber(1);
    }

    private String name;
    private String displayName;
    private String description = "";
    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The behaviour discriminator, bound from the YAML. Not {@code null} on a live item because
     * {@link BssSpecialItemFactory#normalize} copies it from the definition on every login.
     */
    @NotNull
    private BssSpecialKind kind;

    /** The stack count. {@link #one()} unless a document or a definition says otherwise. */
    private BigNumber quantity = one();

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

    /**
     * Empty, and that is a claim rather than a default.
     *
     * <p>Every one of the five monolith classes inherited {@code AbstractItem}'s
     * {@code List<List<String>> characteristics} and every one of the five files declared none of
     * them, so the monolith's tooltip for a gumdrop was empty too. A special item's description is
     * whatever its config says and nothing else — the effect is server-side and the client learns it
     * from the use response, not from a stat line the way a tool's buffs are learned.
     */
    @Override
    public java.util.List<String> getExtraDescription() {
        return java.util.List.of();
    }

    @Override
    public BigNumber getQuantity() {
        return quantity == null ? one() : quantity;
    }

    /**
     * Coerces a null to {@link #one()} rather than storing it, because a stored null is an
     * NPE in {@code addItem}'s merge on the second copy of the same name and a stored zero makes the
     * first copy disappear. See the class comment.
     */
    @Override
    public void setQuantity(BigNumber quantity) {
        this.quantity = quantity == null ? one() : quantity;
    }

}
