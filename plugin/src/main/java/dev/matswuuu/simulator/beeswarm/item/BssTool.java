package dev.matswuuu.simulator.beeswarm.item;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * A tool: the monolith's {@code Tool}, which was {@code EquipableItem} plus a {@code String
 * pattern} and a constructor that fixed {@code part = EquipmentKey.TOOL}.
 *
 * <p>Both of those are properties of the <em>type</em>, not of the config entry, and both are
 * here as constants rather than as YAML keys for the same reason the monolith kept them there:
 * there is no such thing as a tool equipped in a hat slot, and a per-entry {@code slot:} would
 * be 20 chances to get that wrong.
 *
 * <p>{@code pattern} is one of six strings ({@code LINE}, {@code SURROUND}, {@code BUBBLE},
 * {@code HEART}, {@code INFINITY}, {@code QUANTUM}) that the monolith's client read to draw the
 * swing animation. It is <b>not</b> an enum here: the client owns the vocabulary, this server
 * does not interpret it, and a six-constant enum whose every value is a pass-through would be a
 * translation layer that has to be kept in step with a file it cannot see. It is carried as an
 * opaque string until the wave that actually renders it arrives.
 */
@ToString(callSuper = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class BssTool extends BssItem {

    /**
     * The {@code GameObject} type string, and the key this class is registered under in both
     * {@code GameObject.REGISTRY} and {@code GameObjectDocument.REGISTRY}. It is also what
     * {@code SimulatorPlayerInventory.getSection} reads, and the platform's switch has no case
     * for it — so tools live in the {@code OTHER} section, deliberately, rather than needing a
     * fourth section added to simulator-core.
     */
    public static final String TYPE = "tool";

    /**
     * Fixed, and the only value {@link EquipmentSlot} can currently take. Final so {@code @Data}
     * generates no setter: this is a property of the type, not data.
     */
    private final EquipmentSlot slot = EquipmentSlot.TOOL;

    private String pattern;

}
