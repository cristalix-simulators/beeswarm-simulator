package dev.matswuuu.simulator.beeswarm.item.treat;

import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

/**
 * One treat as {@code treat.yml} declares it: the monolith's {@code item.base.treat.list} entry,
 * re-keyed.
 *
 * <p>It is a {@link GameObjectDefinition} rather than a {@link GameObject} on purpose — that is the
 * platform's split ({@code AlienEggDefinition} → {@code AlienEgg},
 * {@code OrePickaxeDefinition} → {@code OrePickaxe}) and it is what keeps a live treat from aliasing a
 * shared config bean. The counterpart is {@link TreatItemFactory}.
 *
 * <h2>It is the fourth definition in this project with no {@code stats}, and that is not an
 * oversight</h2>
 *
 * <p>{@link ToolDefinition}, {@link ArmorDefinition} and {@link AmuletDefinition} all carry a
 * {@code List<Stat>}, and {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemDefinition}
 * carries a rolled {@code StatRangeSet} for its beans. A treat carries <b>nothing</b>, and the
 * monolith's reason is the strongest kind there is: {@code Treat} extended {@code InventoryItem}
 * directly and declared no {@code buffs} field, so there was nothing to carry.
 *
 * <p>The consequence is one test assertion rather than a config entry — this prefix grants no stat,
 * so it must stay out of {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES}, which
 * <em>fails</em> any listed prefix that yields zero references. Listing it would be a build failure,
 * not coverage. {@code BssTreatWiringTest} asserts the negative from both sides.
 *
 * <h2>{@link #bond} is boxed and {@code @PositiveOrZero}, and both are load-bearing</h2>
 *
 * <p>{@code @PositiveOrZero} rather than {@code @Positive}: the curve
 * ({@link dev.matswuuu.simulator.beeswarm.util.BeeUtil#BOND_PER_LEVEL}) starts at level 1 for bond
 * 0, so a treat worth nothing is a balance decision rather than a typo, and it is one the file's
 * author is entitled to make.
 *
 * <p>Boxed {@code Long} + {@code @NotNull} rather than a primitive {@code long}, for
 * {@link dev.matswuuu.simulator.beeswarm.bee.BssBeeType}'s reason in full: on a primitive an absent
 * key is indistinguishable from a literal zero, so a typo in a nine-entry file would quietly halve
 * every treat's worth. On {@code BssTreat} the consequence of a missing bond is worse still — the
 * feed service would throw from {@code getBond()} on the first bite — and {@code @NotNull} turns
 * that into a {@code reload()} failure naming the prefix, before Mongo, before Wada and before the
 * composition root.
 */
@Data
public class TreatDefinition implements GameObjectDefinition<BssTreat> {

    @NotBlank
    private String name;

    /** Optional. Absent, a treat's display name falls back to {@link #getName()}. */
    private String displayName;

    /** Optional. Absent, a treat's description is blank; see {@link BssTreat}. */
    private String description;

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The bond one of these is worth, before the favourite multiplier and before
     * {@link dev.matswuuu.simulator.beeswarm.stat.BeeStatNames#BOND_TREATS}.
     *
     * <p>The monolith's single family-specific key, and {@code configs/treat.yml} carries all nine
     * values verbatim — four of them 25, one 1, one 500 and one 1000.
     */
    @NotNull
    @PositiveOrZero
    private Long bond;

    @Override
    public boolean supports(GameObject object) {
        // ToolDefinition's class check, ArmorDefinition's, AmuletDefinition's and
        // BssEggDefinition's, and for the same reason: normalize() is called with whatever the
        // factory produced and the factory is chosen by definition type, so the only way a wrong type
        // arrives is a future sibling reusing this definition. Comparing names alone would then
        // re-apply a treat's config to a jelly.
        if (!(object instanceof BssTreat)) {
            return false;
        }
        return GameObjectDefinition.super.supports(object);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}