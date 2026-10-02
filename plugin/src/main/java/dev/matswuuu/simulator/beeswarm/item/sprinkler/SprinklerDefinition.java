package dev.matswuuu.simulator.beeswarm.item.sprinkler;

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
 * One sprinkler as {@code sprinkler.yml} declares it: the monolith's {@code sprinkler.yml} entry,
 * re-keyed.
 *
 * <p>A {@link GameObjectDefinition} rather than a {@link GameObject}, which is the platform's split
 * ({@link AlienEggDefinition} → {@code AlienEgg} is its example) and what keeps a live item from
 * aliasing a shared config bean. The counterpart is {@link SprinklerItemFactory}.
 *
 * <h2>{@link #stats} are three named amounts and nothing else</h2>
 *
 * <p>All five entries carry exactly {@code SPRINKLER_COUNT}, {@code SPRINKLER_RADIUS} and
 * {@code SPRINKLER_RATE} — how many sprinklers run at once, how many blocks each reaches, and how
 * often it fires. There is no fourth buff, no {@code pattern}, no per-tier special: the five
 * sprinklers differ <em>only</em> in those three numbers, which is why
 * {@link #supports(GameObject)} is the one-line class check every sibling definition writes and why
 * the file needs no {@code StatRangeSet} (that is a roll, and these are fixed — see
 * {@link dev.matswuuu.simulator.beeswarm.item.ToolDefinition} for the long argument).
 *
 * <p><b>All three are {@code type: flat}, and that is not the monolith's word.</b> The monolith
 * declared them {@code countable}, which maps to {@code flat} mechanically; had they been carried
 * as {@code percentage}, {@link Stat#canMerge(Stat)} — which compares {@code getClass()} before the
 * name, verified with {@code javap -c} against the resolved {@code commons} jar — would have
 * rejected all fifteen buffs and the sprinkler would have watered nothing, silently.
 * {@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} now covers this prefix so
 * that cannot come back.
 */
@Data
public class SprinklerDefinition implements GameObjectDefinition<BssSprinkler> {

    @NotBlank
    private String name;

    /** Optional. Absent, a sprinkler's display name falls back to {@link #getName()}. */
    private String displayName;

    /** Optional. Absent, a sprinkler's description is blank — see {@code BssItem#getDescription()}. */
    private String description;

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    @NotEmpty
    private List<@Valid @NotNull Stat> stats;

    @Override
    public boolean supports(GameObject object) {
        // The class check is every sibling definition's, and it is not decoration: `normalize` is
        // called with whatever the factory produced and the factory is chosen by definition type,
        // so the only way a wrong type arrives is a future sibling reusing this definition.
        // Comparing names alone would then re-apply a sprinkler's config to a tool — the exact
        // hazard `ToolDefinition.supports` names.
        if (!(object instanceof BssSprinkler)) {
            return false;
        }
        return GameObjectDefinition.super.supports(object);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}