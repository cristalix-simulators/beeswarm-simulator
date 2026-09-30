package dev.matswuuu.simulator.beeswarm.item.persistent;

import dev.matswuuu.simulator.beeswarm.item.BssTool;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The persisted form of a {@link BssTool}, and the whole of the monolith's
 * {@code Map<String, AbstractItem> items} for this item family.
 *
 * <p><b>It stores the name and nothing else.</b> A tool has no runtime state: its pattern and its
 * buffs are config, so persisting them would give a save file a second copy of the balance
 * numbers and a reload would leave the two disagreeing. {@code OrePickaxeDocument} is the
 * platform's own version of the same decision, and it stores exactly one field too.
 *
 * <p>The consequence is that a tool read out of Mongo is a name until something normalises it, and
 * the two places that do are both load-bearing:
 *
 * <ul>
 *   <li>{@code SimulatorPlayerInitializer.initializeData} calls
 *       {@code gameObjectService.normalize} over every inventory object on every login, which is
 *       what refills {@link BssTool#getStats()} before anything reads it.</li>
 *   <li>{@link dev.matswuuu.simulator.beeswarm.item.BssEquipment#equip} normalises the tool it is
 *       about to equip, so a tool bought from the shop after login grants its buffs immediately
 *       rather than on the next join.</li>
 * </ul>
 *
 * <p>A definition that has since been <em>removed</em> from {@code item.yml} leaves a tool that
 * stays a name forever: {@code GameObjectService.normalize(T)} is
 * {@code getDefinition(name).ifPresent(...)}. That is the platform's behaviour for every config-
 * driven object, and a removed item silently becoming inert is the intended reading — not a crash
 * on someone's inventory.
 *
 * <p><b>Registering this class is mandatory and silent when forgotten.</b>
 * {@link GameObjectDocument#from} resolves a document class through
 * {@code GameObjectDocument.REGISTRY} and throws {@code "Unknown object type: "} for anything it
 * does not hold. Nothing throws at boot; the first player's save throws, on a live server, in
 * production. Two registrations are needed and they are not the same registry: this class in
 * {@code GameObjectDocument.REGISTRY}, and {@code BssTool.TYPE → BssTool.class} in
 * {@code GameObject.REGISTRY} (which {@code from} reads first, to learn the type string).
 * {@code BeeSwarmSimulatorModule.registerBeans()} does both, in that order, and
 * {@code BssItemWiringTest} mutates each in turn to prove it.
 *
 * <p>The name is also why the class is {@code BssItemDocument} and not
 * {@code BssToolDocument}: the armour, sprinkler and amulet slices will register their subtypes
 * against this same class.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BssItemDocument extends GameObjectDocument<BssTool> {

    @Override
    protected BssTool read() {
        return new BssTool();
    }

    @Override
    protected void bind(BssTool tool) {
        // The base write() has already put the name on the document, so this is the whole of the
        // restore. GameObjectDocument.to() calls read() then bind(), which is why the object is
        // constructed empty rather than being populated in read().
        tool.setName(getName());
    }

}
