package dev.matswuuu.simulator.beeswarm.item.special.persistent;

import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The persisted form of a {@link BssSpecialItem}, and the whole of the monolith's
 * {@code Map<String, AbstractItem> items} entry for this family.
 *
 * <p>It stores the <b>name and the stack count</b>, and nothing else. The display fields and the
 * {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialKind kind} are config, so
 * persisting them would give a save file a second copy of them and let a reload leave the two
 * disagreeing — which is precisely what {@code BssItemDocument} argues for the tool family, where
 * even the slot is not stored.
 *
 * <p><b>The quantity is the reason this document exists rather than a shared one.</b> Three of the
 * five families in this project store a name alone; this one stores a number too, and the number is
 * not recoverable from anywhere else. {@code GameObjectDocument.from} reads the quantity to write
 * it and {@code bind} puts it back, so a player who had forty gumdrops logs in with forty. The
 * platform's own {@code BoosterItemDocument} is the same shape — a {@code BigNumberDocument}
 * alongside the name — and it is the reference for the field's type, since a raw {@code BigNumber}
 * does not survive a round trip through a document map.
 *
 * <h2>What the kind costs without it</h2>
 *
 * <p>A restored item is a name until something normalises it, and there are exactly two places that
 * do, both load-bearing:
 *
 * <ul>
 *   <li>{@code SimulatorPlayerInitializer.initializeData} calls
 *       {@code gameObjectService.normalize} over every inventory object on every login, which is
 *       what puts the kind on. Without it the use handler's switch sees {@code null} and no branch
 *       runs — an item that is in the inventory, counts correctly, and does nothing.</li>
 *   <li>{@link BssSpecialItemFactory#normalize} therefore cannot skip the kind, and that is why the
 *       factory copies it unconditionally while it leaves the quantity alone.</li>
 * </ul>
 *
 * <p>A definition that has since been <em>removed</em> from the config leaves a special item that
 * stays a name forever, because {@code GameObjectService.normalize(T)} is
 * {@code getDefinition(name).ifPresent(...)}. That is the platform's behaviour for every
 * config-driven object, and a removed item silently becoming inert is the intended reading — not a
 * crash on somebody's inventory.
 *
 * <p><b>Registering this class is mandatory and silent when forgotten.</b>
 * {@link GameObjectDocument#from} resolves a document class through
 * {@code GameObjectDocument.REGISTRY} and throws {@code "Unknown object type: "} for anything it
 * does not hold. Nothing throws at boot; the first player's save throws, on a live server, in
 * production. Two registrations are needed and they are not the same registry: this class in
 * {@code GameObjectDocument.REGISTRY}, and
 * {@link BssSpecialItem#TYPE} → {@code BssSpecialItem.class} in {@code GameObject.REGISTRY} (which
 * {@code from} reads first, to learn the type string).
 * {@code BeeSwarmSimulatorModule.registerBeans()} does both, in that order, and
 * {@code BssSpecialItemWiringTest} mutates each in turn to prove it.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BssSpecialItemDocument extends GameObjectDocument<BssSpecialItem> {

    private BigNumberDocument quantity;

    @Override
    protected BssSpecialItem read() {
        return new BssSpecialItem();
    }

    @Override
    protected void write(BssSpecialItem item) {
        // The base write() puts the name on the document, which is BoosterItemDocument's shape too.
        // The quantity is the only field this document adds, and it is added because nothing else
        // holds it: the definition says one and the inventory is the only place the real count lives.
        super.write(item);
        this.quantity = BigNumberDocument.from(item.getQuantity());
    }

    @Override
    protected void bind(BssSpecialItem item) {
        // GameObjectDocument.to() calls read() then bind(), which is why the object is constructed
        // empty rather than being populated in read(). The kind and the display fields arrive later,
        // from the config through normalize - see the class comment.
        item.setName(getName());
        // Null-tolerant, and the reason is a document written before this field existed: it restores
        // a BssSpecialItem whose quantity stays at the field's BigNumber.ONE default rather than
        // throwing an NPE out of BigNumberDocument.to(null) - a player whose save predates the
        // stack count should load, not fail. BoosterItemDocument has no such guard because a booster
        // has had a quantity since the platform shipped one.
        if (quantity != null) {
            item.setQuantity(BigNumberDocument.to(quantity));
        }
    }

}
