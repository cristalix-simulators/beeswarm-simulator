package dev.matswuuu.simulator.beeswarm.item.sprinkler;

import dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerConstruction;
import dev.matswuuu.simulator.beeswarm.item.BssItem;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * A sprinkler: the monolith's {@code ServerSprinkler}, which was {@code Sprinkler} (a constants
 * class in {@code beeswarm-constants} whose only body was {@code part = EquipmentKey.SPRINKLER})
 * plus a {@code List<SprinklerConstruction> constructions}.
 *
 * <p>Those two classes are one here, for the same reason {@link dev.matswuuu.simulator.beeswarm.item.BssTool}
 * is one class rather than the monolith's {@code Tool} plus a constants subclass: the split existed
 * to separate {@code @JsonIgnore} runtime state from the serialised definition, and this platform
 * separates them with {@link dev.matswuuu.simulator.beeswarm.item.sprinkler.SprinklerDefinition}
 * and {@link dev.matswuuu.simulator.beeswarm.item.sprinkler.persistent.BssSprinklerDocument}
 * instead. So {@code Sprinkler} is {@link #TYPE} + {@link #getSlot()} and
 * {@code ServerSprinkler} is {@link #getConstructions()}.
 *
 * <h2>The construction list is the whole of the sprinkler, and it is deliberately not persisted</h2>
 *
 * <p>A sprinkler is a <em>marker in the world</em>: it grants nothing by being owned and nothing by
 * being equipped, and it exists only so that the
 * {@link dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService} sweep has somewhere to
 * spray from. That is why the monolith marked the field {@code @JsonIgnore}, and why
 * {@link BssSprinklerDocument} stores the name and nothing else — the same decision
 * {@link dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument} makes for a tool.
 *
 * <p><b>The consequence is that a sprinkler cannot survive a logout, and that is the monolith's
 * behaviour reached structurally rather than by a listener.</b> The monolith had
 * {@code GamePlayerQuitSprinklerListener} calling {@code SprinklerService.removeAll} on quit,
 * because its {@code User} was a live object that could have carried the list across a reconnect.
 * Here the inventory document restores a name and {@code GameObjectService.normalize} rebuilds a
 * fresh {@code BssSprinkler} with an empty list, so the constructions are gone on login whether or
 * not anything ran at quit. What the monolith's listener also did was fire
 * {@code ConstructionRemovedEvent}, which existed to tell the client to delete the particle
 * sprinkler; {@link dev.matswuuu.simulator.beeswarm.BssChannel#DESTROY_SPRINKLER} is not sent by
 * this project because the mod module is a twelve-line entrypoint and sends nothing either way.
 *
 * <p><b>Live list, mutated in place.</b> {@link #getConstructions()} hands out the field itself and
 * {@code @Data} generates no setter for a {@code final} one, so
 * {@link dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService} adds and removes
 * constructions on the very object the equipment map resolves to. That is deliberate and it is the
 * same contract {@link BssItem#getStats()} states — the sweep reads it from the tick and nothing
 * writes it from anywhere else.
 *
 * <h2>Why the constructions are the only item state in the family</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.item.BssAmulet} needs per-instance identity and a
 * persisted stat list because its buffs are <em>rolled</em>; a tool and a piece of armour are
 * singletons per name whose every property is config. A sprinkler is the third shape: a singleton
 * per name, config-only properties, and one piece of transient world state that is <em>not</em>
 * part of the saved value. So it does not implement
 * {@link dev.matswuuu.simulator.game.IdentifiableGameObject}, and
 * {@code getItems(name)} resolving to the live instance is exactly what the sweep needs.
 *
 * @see SprinklerConstruction
 * @see dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService
 */
@ToString(callSuper = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class BssSprinkler extends BssItem {

    /**
     * The {@code GameObject} type string, and the key this class is registered under in both
     * {@code GameObject.REGISTRY} and {@code GameObjectDocument.REGISTRY}.
     *
     * <p>It is also what {@code SimulatorPlayerInventory.getSection} reads, and — like
     * {@link dev.matswuuu.simulator.beeswarm.item.BssTool#TYPE} — the platform's switch has no case
     * for it, so sprinklers live in the {@code OTHER} section. That is correct rather than a gap:
     * a sprinkler is a singleton per player and never stacks, so the {@code CountableItem} merge
     * branch in {@code addItem} has nothing to do with it.
     */
    public static final String TYPE = "sprinkler";

    /**
     * Fixed, and the only value {@link EquipmentSlot} can take for a sprinkler. Final so
     * {@code @Data} generates no setter: the monolith's {@code Sprinkler} constructor set
     * {@code part = EquipmentKey.SPRINKLER} and this is that line, for
     * {@link dev.matswuuu.simulator.beeswarm.item.BssTool}'s reason.
     */
    private final EquipmentSlot slot = EquipmentSlot.SPRINKLER;

    /**
     * Where this sprinkler is currently placed, oldest first — the monolith's
     * {@code ServerSprinkler.constructions}, which {@code @JsonIgnore} and which the ordering is
     * load-bearing for: {@code SprinklerService.place} evicts from the <em>front</em> when the
     * count is exceeded, so the oldest placement is the one that disappears.
     *
     * <p>Not copied on read, and never replaced. See the class javadoc.
     */
    private final List<SprinklerConstruction> constructions = new ArrayList<>();

}