package dev.matswuuu.simulator.beeswarm.item.lootbox;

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
 * A modifier crate: the monolith's
 * {@code dev.matswuuu.beeswarm.data.item.usable.lootbox.ModifierLootboxItem}, which was a
 * {@code LootboxItem} — itself an {@code InventoryItem} plus {@code Set<? extends AbstractReward>} —
 * plus a {@code String color} and a {@code ModifierRarity modifierRarity}.
 *
 * <h2>It is the one item in this family whose subsystem is the platform's</h2>
 *
 * <p>{@code dev.matswuuu.simulator.lootbox.LootBoxService} is 289 lines of resolved bytecode and
 * {@link #roll} on it, {@link dev.matswuuu.simulator.lootbox.LootBoxReward} and
 * {@code WeightedRandomPicker} are all simulator-core's. <b>None of it is reimplemented here.</b>
 * {@link ModifierLootboxHandler} builds a {@code WeightedRandomPicker} over this crate's
 * {@link #rewards} and calls {@code gameObjectService.create} on the winner, which is exactly the
 * pair of operations {@code LootBoxService.roll} performs after its price and requirement checks —
 * checks that are <em>not</em> reproduced, because a crate is paid for by holding it rather than by a
 * currency and has no requirement.
 *
 * <p>So the gap the platform leaves is narrow and it is stated rather than papered over: the
 * platform's crate is a <b>block in the world</b> ({@code initializeLootBox} resolves a
 * {@code WorldPoint}, sets the block to {@code BARRIER}, spawns an invisible {@code ArmorStand} and
 * attaches a Wada {@code WorldText}), and the monolith's was an <b>item in an inventory</b> — its
 * only entry point was {@code PlayerUseLootboxEventListener}, a listener on
 * {@code UserActivateUsableItemEvent<LootboxItem>}. Nothing in this repository can declare a world
 * point (they live in the map files) or a Wada world text, so the world-shaped half is not portable
 * into {@code lootbox.yml} at all; see {@link #rewards}.
 *
 * <h2>{@link CountableItem} IS load-bearing here, for {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreat}'s reason</h2>
 *
 * <p>A crate is consumed one at a time and stacks: the monolith's {@code UsableItemService.useItem}
 * carried an {@code amount}, and {@code PlayerUseLootboxEventListener} rewarded once per unit. And
 * {@code UseItemHandler.takeItem} — read out of the resolved jar with {@code javap}, not from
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
 * <p>So a crate that were not countable would have a player's whole stack of them removed by one
 * press of one crate. That is the exact inverse of
 * {@link dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier}, which must <b>not</b> be
 * countable because it is a singleton per slot — and the pair is the clearest statement of the rule
 * in the family: <b>whether an item is countable is decided by whether it stacks, and here the two
 * halves of one subsystem disagree.</b>
 *
 * <h2>{@link #quantity} defaults to one, and that default is load-bearing</h2>
 *
 * <p>{@code addItem} merges two {@code CountableItem}s of the same name by
 * {@code getQuantity().add(...)} — {@code lambda$addItem$2(CountableItem, CountableItem)} in the same
 * jar — so a {@code null} quantity would throw an NPE the moment a second crate of one name entered an
 * inventory, and a stored zero would make the first copy vanish into a stack of nothing.
 * {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreat#one()} and
 * {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem#one()} are the same method and
 * the same reason, and this is a third copy for the same reason: {@code item/} has no shared
 * constants class, and a cross-family import for a two-line factory would be a coupling with no
 * benefit.
 *
 * <h2>{@link #color} and {@link #rarity} are on the instance and the table is not</h2>
 *
 * <p>The two are what {@link #getExtraDescription()} renders and what identifies the crate, and they
 * are two scalars. {@link #rewards} is a <b>config</b> table of up to sixteen entries, and it is on the
 * instance only because the handler needs it and reading it off the definition by name would be a
 * second lookup for a value the factory already copied — but it is <b>not persisted</b>, which is the
 * {@link dev.matswuuu.simulator.beeswarm.item.treat.persistent.BssTreatDocument} rule: a save file
 * carrying a second copy of the drop table would disagree with the config the moment a balance
 * changed. {@link dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxFactory#normalize}
 * refills it on every login, exactly as {@code TreatItemFactory} refills {@code bond}.
 */
@Data
public class BssModifierLootbox implements GameObject, CountableItem {

    /**
     * The {@code GameObject} type string, and the key this class is registered under in both
     * {@code GameObject.REGISTRY} and {@code GameObjectDocument.REGISTRY}. The monolith's
     * {@code AbstractItem.TYPE_MAP} entry for {@code ModifierLootboxItem}, verbatim.
     *
     * <p>Not {@code "lootbox"}: the monolith registered {@code LootboxItem} under that and
     * {@code ModifierLootboxItem} under this one, and this is the subclass. Like every type in this
     * family it has no case in the platform's {@code SimulatorPlayerInventory.getSection} switch, so
     * crates share the {@code OTHER} section with everything else.
     */
    public static final String TYPE = "lootbox-modifier";

    private String name;
    private String displayName;

    /** Empty unless the config says otherwise; {@code BssItem}'s rule, for its reason. */
    private String description = "";

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The colour every modifier this crate can grant is, and the crate's own identity: two crates of
     * different colours never share a reward. {@code @NotNull} because the handler and the tooltip
     * both read it.
     */
    @NotNull
    private String color;

    /**
     * Which crate tier this is, and which table decides its drops. <b>Not the modifier's rarity</b> —
     * see {@link ModifierLootboxRarity} for why the two enums are separate.
     */
    @NotNull
    private ModifierLootboxRarity rarity;

    /**
     * The crate's drop table. Up to sixteen entries — eight gems times up to two rarities — and
     * <b>config</b>: written by {@link ModifierLootboxFactory} on create and on every normalize, and
     * deliberately absent from
     * {@link dev.matswuuu.simulator.beeswarm.item.lootbox.persistent.BssModifierLootboxDocument}.
     */
    private List<ModifierLootboxReward> rewards = List.of();

    /** The stack count. {@link #one()} unless a document says otherwise. */
    private BigNumber quantity = one();

    /**
     * A fresh {@link BigNumber} of one, and why it is a method and not a shared constant:
     * {@code BigNumber}'s arithmetic <b>mutates its receiver</b>, so a shared instance handed out by a
     * getter would be corrupted by the first caller that added to it — which for a stack count means
     * one player's inventory total appearing in another's.
     */
    public static BigNumber one() {
        return new BigNumber(1);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

    /**
     * The crate's tooltip: what colour it grants and which tier it is.
     *
     * <p><b>Deliberately not the drop table.</b> The monolith's
     * {@code ModifierLootboxItem.getCharacteristics()} printed the colour and the
     * {@code modifierRarity}, and the rarities each reward could come out at were visible from the
     * inventory modal that opened the crate rather than from the crate's own tooltip. Rendering
     * sixteen entries with their weights here would be inventing a screen the monolith did not draw.
     *
     * <p>Hardcoded Russian, with no i18n layer to interpolate through — {@code BssTreat}'s convention
     * and its caveat: Russian text on a server that may not be, and a text pass owns it.
     */
    @Override
    public List<String> getExtraDescription() {
        List<String> characteristics = new java.util.ArrayList<>();
        characteristics.add("§7Цвет: §f" + color);
        characteristics.add("§7Уровень: §f" + (rarity == null ? "?" : rarity.name().toLowerCase(
                java.util.Locale.ROOT)));
        return characteristics;
    }

    @Override
    public BigNumber getQuantity() {
        return this.quantity == null ? one() : this.quantity;
    }

    /**
     * Coerces a null to one rather than storing it, for {@link BssSpecialItem#setQuantity}'s reason in
     * full: a stored null is an NPE in {@code addItem}'s merge on the second copy of the same name,
     * and a stored zero makes the first copy disappear.
     */
    @Override
    public void setQuantity(BigNumber quantity) {
        this.quantity = quantity == null ? one() : quantity;
    }

}