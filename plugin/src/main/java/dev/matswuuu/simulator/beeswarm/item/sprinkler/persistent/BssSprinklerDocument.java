package dev.matswuuu.simulator.beeswarm.item.sprinkler.persistent;

import dev.matswuuu.simulator.beeswarm.item.sprinkler.BssSprinkler;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The persisted form of a {@link BssSprinkler}, and it stores <b>the name and nothing else</b> —
 * {@link dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument}'s decision for the fourth
 * item family.
 *
 * <p>The reason is different here, and it is not "a sprinkler's properties are config". A sprinkler
 * does have per-instance state — {@link BssSprinkler#getConstructions()} — and this document
 * deliberately drops it. The monolith's {@code ServerSprinkler} marked the same field
 * {@code @JsonIgnore}, and the monolith additionally had {@code GamePlayerQuitSprinklerListener}
 * clear it on quit. Here the state is unreachable across a logout by construction: the document
 * restores a name, {@code GameObjectService.normalize} rebuilds a fresh {@code BssSprinkler}, and
 * a fresh one has an empty list. Persisting it would have made placements survive a reconnect,
 * which is a behaviour the monolith did not have and which no client would be able to draw.
 *
 * <p>So a stored sprinkler is a name until something normalises it, and the two places that do are
 * the same two the tool slice named: {@code SimulatorPlayerInitializer.initializeData}'s sweep, and
 * {@link dev.matswuuu.simulator.beeswarm.item.BssEquipment#equip}.
 *
 * <p><b>It is the sprinkler's document, not the family's.</b> {@link GameObjectDocument} is generic
 * in the item type and a sprinkler is not a {@code BssTool}, so it needs its own class registered
 * under its own type string — {@code BssSprinklerDocument} in {@code GameObjectDocument.REGISTRY},
 * {@code BssSprinkler.TYPE → BssSprinkler.class} in {@code GameObject.REGISTRY} (which
 * {@code GameObjectDocument.from} reads first, and answers {@code null} for when it is missing), and
 * a {@code NamedType} on the plugin's {@code ObjectMapper} for the read direction.
 * {@code BeeSwarmSimulatorModule.registerBeans()} does the first two in that order and
 * {@code BeeSwarmSimulatorPlugin.init()} the third; {@code BssSprinklerWiringTest} mutates each in
 * turn to prove it is what it claims.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BssSprinklerDocument extends GameObjectDocument<BssSprinkler> {

    @Override
    protected BssSprinkler read() {
        return new BssSprinkler();
    }

    @Override
    protected void bind(BssSprinkler sprinkler) {
        // The base write() has already put the name on the document, so this is the whole of the
        // restore. GameObjectDocument.to() calls read() then bind(), which is why the object is
        // constructed empty rather than being populated in read().
        sprinkler.setName(getName());
    }

}