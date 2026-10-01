package dev.matswuuu.simulator.beeswarm.item.jelly.persistent;

import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.game.BigNumberDocument;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The persisted form of a {@link BssJelly}, and the jelly family's half of the monolith's
 * {@code Map<String, AbstractItem> items}.
 *
 * <p>It stores the <b>name and the stack count</b>, and nothing else. {@link BssJelly#getChances()},
 * {@link BssJelly#getAvailableRarities()} and {@link BssJelly#getGiftedChance()} are all config, so
 * persisting them would give a save file a second copy of the balance and let a reload leave the two
 * disagreeing — which is what {@link dev.matswuuu.simulator.beeswarm.item.treat.persistent.BssTreatDocument}
 * argues for its sibling, where the item's only payload field is a single integer.
 *
 * <p>The quantity is here for {@link BssTreatDocument}'s reason: a jelly's {@code usedAmount} can be
 * <em>fewer</em> than the units requested, so the remainder has to be a real stack, and the stack is
 * the inventory's. {@code BigNumberDocument} rather than a raw {@code BigNumber}, which does not
 * survive a round trip through a document map, is the platform's own {@code BoosterItemDocument} shape.
 *
 * <h2>What the chances cost without them</h2>
 *
 * <p>A restored jelly is a name and a count until something normalises it, and the only thing that does
 * is {@code SimulatorPlayerInitializer.initializeData}, which calls {@code gameObjectService.normalize}
 * over every inventory object on every login. Without it {@link BssJelly#chanceLadder()} is empty and
 * {@link dev.matswuuu.simulator.beeswarm.item.jelly.BssJellyTransformService} refuses the jelly by
 * name. That is the right failure — but it is a failure, and it is why {@link JellyItemFactory} copies
 * all three payload fields unconditionally rather than skipping the ones that are usually empty.
 *
 * <p>A definition that has since been <em>removed</em> from {@code jelly.yml} leaves a jelly that
 * stays a name forever, because {@code GameObjectService.normalize(T)} is
 * {@code getDefinition(name).ifPresent(...)}. That is the platform's behaviour for every config-driven
 * object, and a removed jelly silently becoming inert is the intended reading — not a crash on
 * somebody's inventory.
 *
 * <p><b>Registering this class is mandatory and silent when forgotten.</b>
 * {@link GameObjectDocument#from} resolves a document class through
 * {@code GameObjectDocument.REGISTRY} and throws {@code "Unknown object type: "} for anything it does
 * not hold. Nothing throws at boot; the first player's save throws, on a live server, in production.
 * Two registrations are needed and they are not the same registry: this class in
 * {@code GameObjectDocument.REGISTRY}, and {@link BssJelly#TYPE} → {@code BssJelly.class} in
 * {@code GameObject.REGISTRY} (which {@code from} reads first, to learn the type string).
 * {@code BeeSwarmSimulatorModule.registerBeans()} does both, in that order, and
 * {@code BssJellyWiringTest} removes each in turn to prove it.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BssJellyDocument extends GameObjectDocument<BssJelly> {

    private BigNumberDocument quantity;

    @Override
    protected BssJelly read() {
        return new BssJelly();
    }

    @Override
    protected void write(BssJelly jelly) {
        // The base write() puts the name on the document. The quantity is the only field this
        // document adds, and it is added because nothing else holds it.
        super.write(jelly);
        this.quantity = BigNumberDocument.from(jelly.getQuantity());
    }

    @Override
    protected void bind(BssJelly jelly) {
        // GameObjectDocument.to() calls read() then bind(), which is why the object is constructed
        // empty rather than being populated in read(). The chances, the rarity gate and the display
        // fields arrive later, from the config through normalize - see the class comment.
        jelly.setName(getName());
        // Null-tolerant, for BssTreatDocument's reason: a document written before this field existed
        // restores a jelly whose quantity stays at the field's one rather than throwing an NPE out of
        // BigNumberDocument.to(null) - a player whose save predates the stack count should load, not
        // fail.
        if (quantity != null) {
            jelly.setQuantity(BigNumberDocument.to(quantity));
        }
    }

}