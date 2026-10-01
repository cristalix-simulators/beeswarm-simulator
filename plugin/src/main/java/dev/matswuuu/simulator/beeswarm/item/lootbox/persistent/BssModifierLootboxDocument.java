package dev.matswuuu.simulator.beeswarm.item.lootbox.persistent;

import dev.matswuuu.simulator.beeswarm.item.lootbox.BssModifierLootbox;
import dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxRarity;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The persisted form of a {@link BssModifierLootbox}: its identity, its colour, its tier and its
 * stack count.
 *
 * <p>It stores <b>no drop table</b>, and that is the whole of its difference from the crate's
 * appearance. {@link BssTreatDocument} makes the same decision about {@code bond} and the same
 * argument applies: the table is config, so persisting it would give a save file a second copy of the
 * balance numbers and a {@code /sim reload} would leave the two disagreeing —
 * {@link dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxFactory#normalize} overwrites
 * what is here, and nothing reads a stored copy.
 *
 * <p><b>The consequence is a crate that is inert until something normalises it.</b> There are exactly
 * two things that do, both load-bearing:
 *
 * <ul>
 *   <li>{@code SimulatorPlayerInitializer.initializeData} calls {@code gameObjectService.normalize}
 *       over every inventory object on every login, which is what puts the table on.</li>
 *   <li>{@code ModifierLootboxFactory.normalize} copies it unconditionally, exactly as
 *       {@code TreatItemFactory} copies {@code bond}.</li>
 * </ul>
 *
 * <p>And {@link dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxHandler} refuses a crate
 * with an empty table rather than consuming it — so the window between a read and a normalize is a
 * logged refusal, not a lost crate. That refusal is the reason this document is safe where
 * {@link dev.matswuuu.simulator.beeswarm.item.modifier.persistent.BssStatItemModifierDocument}'s
 * counterpart is not: a modifier's <em>stats</em> cannot be refilled from config, so that document
 * stores them; a crate's table can.
 *
 * <p><b>The quantity is stored</b> for {@link BssTreatDocument}'s reason: a crate stacks, and the
 * real count lives only in the inventory.
 *
 * <p><b>Registering this class is mandatory and silent when forgotten.</b>
 * {@link GameObjectDocument#from} resolves a document class through
 * {@code GameObjectDocument.REGISTRY} and throws {@code "Unknown object type: "} for anything it does
 * not hold. Nothing throws at boot; the first player's save throws, on a live server, in production.
 * Two registrations are needed and they are not the same registry: this class in
 * {@code GameObjectDocument.REGISTRY}, and {@code BssModifierLootbox.TYPE →
 * BssModifierLootbox.class} in {@code GameObject.REGISTRY} (which {@code from} reads first, to learn
 * the type string).
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BssModifierLootboxDocument extends GameObjectDocument<BssModifierLootbox> {

    /**
     * The crate's colour, stored so the tooltip and a test can read it without the definition.
     * {@code @code modifierItemProvider} wrote it into the item's JSON and it is the crate's identity
     * alongside its name.
     */
    private String color;

    /**
     * Which crate tier this is. Stored because {@link ModifierLootboxRarity} is a persisted enum
     * whose names are also part of forty item names; and it is <b>overwritten</b> by
     * {@code normalize} rather than trusted, so it cannot disagree with the catalogue for long.
     */
    private ModifierLootboxRarity rarity;

    /**
     * The stack count. Nullable only for a document written before this field existed;
     * {@link #bind} leaves the field's own one in place rather than throwing an NPE out of
     * {@code BigNumberDocument.to(null)} — {@code BssSpecialItemDocument} has the identical guard for
     * the identical reason.
     */
    private BigNumberDocument quantity;

    @Override
    protected BssModifierLootbox read() {
        return new BssModifierLootbox();
    }

    @Override
    protected void write(BssModifierLootbox crate) {
        // The base write() puts the name on the document.
        super.write(crate);
        this.color = crate.getColor();
        this.rarity = crate.getRarity();
        this.quantity = BigNumberDocument.from(crate.getQuantity());
        // `rewards` is deliberately absent: it is config and ModifierLootboxFactory.normalize refills
        // it. See the class comment.
    }

    @Override
    protected void bind(BssModifierLootbox crate) {
        // GameObjectDocument.to() calls read() then bind(), which is why the object is constructed
        // empty rather than being populated in read(). The colour, the tier and the table arrive
        // later, from the config through normalize - see the class comment.
        crate.setName(getName());
        crate.setColor(color);
        crate.setRarity(rarity);
        if (quantity != null) {
            crate.setQuantity(BigNumberDocument.to(quantity));
        }
    }

}