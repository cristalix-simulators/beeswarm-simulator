package dev.matswuuu.simulator.beeswarm.item.egg.persistent;

import dev.matswuuu.simulator.beeswarm.item.egg.BssEgg;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The persisted form of a {@link BssEgg}, and the whole of the monolith's
 * {@code Map<String, AbstractItem> items} entry for the egg family.
 *
 * <p><b>It stores the name and nothing else.</b> {@link BssItemDocument} argues the same for the tool
 * family and {@link dev.matswuuu.simulator.beeswarm.item.special.persistent.BssSpecialItemDocument}
 * for the special items — with one field more each, because the platform's own documents need one. An
 * egg's kind, rarity and bee type are all config, so persisting them would give a save file a second
 * copy of the balance and let a reload leave the two disagreeing.
 *
 * <p>The consequence is that an egg read out of Mongo is a name until something normalises it, and
 * exactly two things do, both load-bearing:
 *
 * <ul>
 *   <li>{@code SimulatorPlayerInitializer.initializeData} calls {@code gameObjectService.normalize}
 *       over every inventory object on every login, which is what refills
 *       {@link BssEgg#getKind()} before anything branches on it.</li>
 *   <li>{@link BssEggHatchService} therefore cannot assume the payload is there, and its refusal path
 *       exists for exactly this window — see its class comment.</li>
 * </ul>
 *
 * <p>A definition that has since been <em>removed</em> from {@code egg.yml} leaves an egg that stays a
 * name forever, because {@code GameObjectService.normalize(T)} is
 * {@code getDefinition(name).ifPresent(...)}. That is the platform's behaviour for every config-driven
 * object, and a removed egg silently becoming inert is the intended reading — not a crash on somebody's
 * inventory.
 *
 * <p><b>One document for both kinds.</b> {@link BssEgg} is one {@code GameObject} under one
 * {@link BssEgg#TYPE}, so one document class covers all forty-one eggs, and that is the platform's shape
 * too: {@code AuraDocument}, {@code PetDocument} and {@code StatBoosterItemDocument} are three classes,
 * not one with three subclasses. Had {@link BssEggKind} stayed two types, this would have been two
 * classes for the reason {@code BssArmorDocument} exists beside {@code BssItemDocument}.
 *
 * <p><b>Registering this class is mandatory and silent when forgotten.</b>
 * {@link GameObjectDocument#from} resolves a document class through
 * {@code GameObjectDocument.REGISTRY} and throws {@code "Unknown object type: "} for anything it does
 * not hold. Nothing throws at boot; the first player's save throws, on a live server, in production.
 * Two registrations are needed and they are not the same registry: this class in
 * {@code GameObjectDocument.REGISTRY}, and {@link BssEgg#TYPE} → {@code BssEgg.class} in
 * {@code GameObject.REGISTRY} (which {@code from} reads first, to learn the type string).
 * {@code BeeSwarmSimulatorModule.registerBeans()} does both, in that order, and
 * {@code BssEggWiringTest} removes each in turn to prove it.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BssEggDocument extends GameObjectDocument<BssEgg> {

    @Override
    protected BssEgg read() {
        return new BssEgg();
    }

    @Override
    protected void bind(BssEgg egg) {
        // The base write() has already put the name on the document, so this is the whole of the
        // restore. GameObjectDocument.to() calls read() then bind(), which is why the object is
        // constructed empty rather than being populated in read(). The kind and its payload arrive
        // later, from the config through normalize - see the class comment.
        egg.setName(getName());
    }

}