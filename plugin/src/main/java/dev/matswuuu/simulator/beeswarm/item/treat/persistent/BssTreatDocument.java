package dev.matswuuu.simulator.beeswarm.item.treat.persistent;

import dev.matswuuu.simulator.beeswarm.item.treat.BssTreat;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The persisted form of a {@link BssTreat}, and this item family's half of the monolith's
 * {@code Map<String, AbstractItem> items}.
 *
 * <p>It stores the <b>name and the stack count</b>, and nothing else. {@link BssTreat#getBond()} and
 * the display fields are config, so persisting them would give a save file a second copy of the
 * balance and let a reload leave the two disagreeing — which is what
 * {@link dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument} argues for the tool family,
 * where even the armour slot is not stored.
 *
 * <p><b>The quantity is the reason this document exists rather than a shared one.</b> The tool, the
 * armour, the amulet and the egg documents store a name alone; this one stores a number too, and the
 * number is not recoverable from anywhere else — the definition says one and the inventory is the only
 * place the real count lives. {@code GameObjectDocument.from} reads the quantity to write it and
 * {@link #bind} puts it back, so a player with forty strawberry seeds logs in with forty.
 * {@link dev.matswuuu.simulator.beeswarm.item.special.persistent.BssSpecialItemDocument} is the
 * reference for the field's type, since a raw {@code BigNumber} does not survive a round trip through
 * a document map, and the platform's own {@code BoosterItemDocument} is the same shape.
 *
 * <h2>What the bond costs without it</h2>
 *
 * <p>A restored treat is a name and a count until something normalises it, and there are exactly two
 * things that do, both load-bearing:
 *
 * <ul>
 *   <li>{@code SimulatorPlayerInitializer.initializeData} calls {@code gameObjectService.normalize}
 *       over every inventory object on every login, which is what puts
 *       {@link BssTreat#getBond()} on. Without it {@link BssTreatFeedService} has no number to feed
 *       with — and {@code bond} is {@code @NotNull} on the bean, so the shape is a refusal rather
 *       than a silent zero.</li>
 *   <li>That is why {@link dev.matswuuu.simulator.beeswarm.item.treat.TreatItemFactory} copies the
 *       bond unconditionally, exactly as {@code BssSpecialItemFactory} copies the kind.</li>
 * </ul>
 *
 * <p>A definition that has since been <em>removed</em> from {@code treat.yml} leaves a treat that
 * stays a name forever, because {@code GameObjectService.normalize(T)} is
 * {@code getDefinition(name).ifPresent(...)}. That is the platform's behaviour for every config-driven
 * object, and a removed treat silently becoming inert is the intended reading — not a crash on
 * somebody's inventory.
 *
 * <p><b>Registering this class is mandatory and silent when forgotten.</b>
 * {@link GameObjectDocument#from} resolves a document class through
 * {@code GameObjectDocument.REGISTRY} and throws {@code "Unknown object type: "} for anything it does
 * not hold. Nothing throws at boot; the first player's save throws, on a live server, in production.
 * Two registrations are needed and they are not the same registry: this class in
 * {@code GameObjectDocument.REGISTRY}, and {@link BssTreat#TYPE} → {@code BssTreat.class} in
 * {@code GameObject.REGISTRY} (which {@code from} reads first, to learn the type string).
 * {@code BeeSwarmSimulatorModule.registerBeans()} does both, in that order, and
 * {@code BssTreatWiringTest} removes each in turn to prove it.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BssTreatDocument extends GameObjectDocument<BssTreat> {

    private BigNumberDocument quantity;

    @Override
    protected BssTreat read() {
        return new BssTreat();
    }

    @Override
    protected void write(BssTreat treat) {
        // The base write() puts the name on the document. The quantity is the only field this
        // document adds, and it is added because nothing else holds it.
        super.write(treat);
        this.quantity = BigNumberDocument.from(treat.getQuantity());
    }

    @Override
    protected void bind(BssTreat treat) {
        // GameObjectDocument.to() calls read() then bind(), which is why the object is constructed
        // empty rather than being populated in read(). The bond and the display fields arrive later,
        // from the config through normalize - see the class comment.
        treat.setName(getName());
        // Null-tolerant, and the reason is a document written before this field existed: it restores a
        // treat whose quantity stays at the field's one rather than throwing an NPE out of
        // BigNumberDocument.to(null) - a player whose save predates the stack count should load, not
        // fail. BssSpecialItemDocument has the identical guard for the identical reason.
        if (quantity != null) {
            treat.setQuantity(BigNumberDocument.to(quantity));
        }
    }

}