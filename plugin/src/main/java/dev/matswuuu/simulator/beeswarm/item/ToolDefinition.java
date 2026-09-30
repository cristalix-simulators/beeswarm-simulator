package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * One tool as {@code item.yml} declares it: the monolith's {@code tool.yml} entry, re-keyed.
 *
 * <p>It is a {@link GameObjectDefinition} rather than a {@link GameObject} on purpose — that is
 * the platform's split ({@code AlienEggDefinition} → {@code AlienEgg},
 * {@code OrePickaxeDefinition} → {@code OrePickaxe}) and it is what keeps a live item from
 * aliasing a shared config bean. The counterpart is {@link ToolItemFactory}.
 *
 * <h2>Not a {@code StatRangeSet}, and the reason matters</h2>
 *
 * <p>{@link #stats} is a fixed {@code List<Stat>}, not a
 * {@link dev.matswuuu.simulator.stat.range.StatRangeSet}. A {@code StatRangeSet} is a
 * <em>roll</em>: {@code random()} shuffles its ranges and takes {@code count.random()} of them,
 * which is exactly what the monolith's {@code StatItemModifierDefinition} needed for a modifier
 * that grants a random subset of stats. A tool's buff is a fixed number —
 * {@code scooper}'s {@code TOOL_SPEED} is 800 on every server, every player, every swing — and
 * expressing it as a range would turn a balance constant into a dice roll. {@code StatRangeSet}
 * belongs to the modifier slice, not this one.
 *
 * <p>Consequently a tool's buffs are {@code Stat}s with the platform's {@code type:} already on
 * them, so {@code StatMixin} resolves them and {@code ConfigResourcesTest} can check them against
 * {@code simulator.stat}. See {@code configs/item.yml} for why twelve of the twenty tools' buffs
 * are declared {@code flat} where the monolith said {@code percentage}.
 */
@Data
public class ToolDefinition implements GameObjectDefinition<BssTool> {

    @NotBlank
    private String name;

    /** Optional. Absent, an item's display name falls back to {@link #getName()}. */
    private String displayName;

    /** Optional. Absent, an item's description is blank — see {@link BssItem#getDescription()}. */
    private String description;

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /** The client-side swing animation. Opaque to this server; see {@link BssTool}. */
    @NotBlank
    private String pattern;

    @NotEmpty
    private List<@Valid @NotNull Stat> stats;

    @Override
    public boolean supports(GameObject object) {
        // The class check is AlienEggDefinition's, and it is not decoration: normalize() is called
        // with whatever the factory produced, and the factory is chosen by definition type, so the
        // only way a wrong type arrives is a future sibling reusing this definition. Comparing
        // names alone would then re-apply a tool's config to a sprinkler.
        if (!(object instanceof BssTool)) {
            return false;
        }
        return GameObjectDefinition.super.supports(object);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}
