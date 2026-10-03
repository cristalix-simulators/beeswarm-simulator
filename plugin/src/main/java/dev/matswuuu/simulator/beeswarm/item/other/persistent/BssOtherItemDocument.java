package dev.matswuuu.simulator.beeswarm.item.other.persistent;

import dev.matswuuu.simulator.beeswarm.item.other.BssOtherItem;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The persisted form of a {@link BssOtherItem}, and this item family's half of the monolith's
 * {@code Map<String, AbstractItem> items}.
 *
 * <p>It stores the <b>name and the stack count</b>, and nothing else. The display fields are config,
 * so persisting them would give a save file a second copy of them and let a reload leave the two
 * disagreeing — which is what {@code dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument}
 * argues for the tool family, where even the armour slot is not stored.
 *
 * <p><b>The quantity is the reason this document exists rather than a shared one.</b> The tool, armour,
 * amulet and egg documents store a name alone; this one stores a number too, and the number is not
 * recoverable from anywhere else — the definition does not carry it and the inventory is the only place
 * the real count lives. {@code GameObjectDocument.from} reads the quantity to write it and
 * {@link #bind} puts it back, so a player with three ant passes logs in with three.
 * {@code BssTreatDocument} and {@code BssSpecialItemDocument} are the references for the field's type:
 * a raw {@code BigNumber} does not survive a round trip through a document map, and the platform's own
 * {@code BoosterItemDocument} is the same shape.
 *
 * <h2>What it costs without it, and the two things that put the display fields back</h2>
 *
 * <p>A restored {@code other} item is a name and a count until something normalises it, and there are
 * exactly two things that do, both load-bearing:
 *
 * <ul>
 *   <li>{@code SimulatorPlayerInitializer.initializeData} calls {@code gameObjectService.normalize}
 *       over every inventory object on every login, which is what puts
 *       {@link BssOtherItem#getDisplayName()} on. Without it a restored item renders under no name,
 *       which is a client symptom rather than a boot failure — the reason this document's javadoc is
 *       worth more than the three lines above it.</li>
 *   <li>that is why {@link dev.matswuuu.simulator.beeswarm.item.other.BssOtherItemFactory} copies the
 *       display fields unconditionally, exactly as {@code TreatItemFactory} copies the bond.</li>
 * </ul>
 *
 * <p>A definition that has since been <em>removed</em> from {@code otherItem.yml} leaves an item that
 * stays a name forever, because {@code GameObjectService.normalize(T)} is
 * {@code getDefinition(name).ifPresent(...)}. That is the platform's behaviour for every config-driven
 * object, and a removed item silently becoming inert is the intended reading — not a crash on somebody's
 * inventory.
 *
 * <p><b>Registering this class is mandatory and silent when forgotten.</b>
 * {@link GameObjectDocument#from} resolves a document class through {@code GameObjectDocument.REGISTRY}
 * and throws {@code "Unknown object type: "} for anything it does not hold. Nothing throws at boot; the
 * first player's save throws, on a live server, in production. Two registrations are needed and they are
 * not the same registry: this class in {@code GameObjectDocument.REGISTRY}, and
 * {@link BssOtherItem#TYPE} → {@code BssOtherItem.class} in {@code GameObject.REGISTRY} (which
 * {@code from} reads first, to learn the type string). {@code BeeSwarmSimulatorModule.registerBeans()}
 * does both, in that order, and {@code BssOtherItemWiringTest} removes each in turn to prove it.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BssOtherItemDocument extends GameObjectDocument<BssOtherItem> {

    private BigNumberDocument quantity;

    @Override
    protected BssOtherItem read() {
        return new BssOtherItem();
    }

    @Override
    protected void write(BssOtherItem item) {
        // The base write() puts the name on the document. The quantity is the only field this document
        // adds, and it is added because nothing else holds it.
        super.write(item);
        this.quantity = BigNumberDocument.from(item.getQuantity());
    }

    @Override
    protected void bind(BssOtherItem item) {
        // GameObjectDocument.to() calls read() then bind(), which is why the object is constructed
        // empty rather than being populated in read(). The display fields arrive later, from the config
        // through normalize - see the class comment.
        item.setName(getName());
        // Null-tolerant, and the reason is a document written before this field existed: it restores an
        // item whose quantity stays at the field's one rather than throwing an NPE out of
        // BigNumberDocument.to(null) - a player whose save predates the stack count should load, not
        // fail. BssTreatDocument has the identical guard for the identical reason.
        if (quantity != null) {
            item.setQuantity(BigNumberDocument.to(quantity));
        }
    }

}
