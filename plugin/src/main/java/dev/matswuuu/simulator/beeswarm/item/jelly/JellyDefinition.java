package dev.matswuuu.simulator.beeswarm.item.jelly;

import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.util.Map;
import java.util.Set;

/**
 * One jelly as {@code jelly.yml} declares it: the monolith's {@code item.base.jelly.list} entry,
 * re-keyed.
 *
 * <p>It is a {@link GameObjectDefinition} rather than a {@link GameObject} on purpose — that is the
 * platform's split and it is what keeps a live jelly from aliasing a shared config bean. The
 * counterpart is {@link JellyItemFactory}.
 *
 * <h2>It is the fourth definition in this project with no {@code stats}, and the reason is upstream</h2>
 *
 * <p>The monolith's {@code Jelly} extended {@code InventoryItem} and declared no {@code buffs}, so
 * there is nothing to carry. This prefix therefore grants no stat and must stay out of
 * {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES}, which <em>fails</em> any listed
 * prefix that yields zero references — listing it would be a build failure, not coverage.
 *
 * <h2>{@link #chances} is validated per entry here and the whole-file invariant is checked by the
 * config bean</h2>
 *
 * <p>{@code @NotEmpty} and {@code @Positive} on the values are the bean-level half: a jelly with no
 * ladder, or a rung priced at zero, would make {@code (int)(1 / chance)} either meaningless or an
 * infinity. The <b>file-level</b> half — two rarities sharing one chance, which silently drops one of
 * them from the monolith's value-keyed {@code TreeMap} — is
 * {@link dev.matswuuu.simulator.beeswarm.item.jelly.config.BssJellyConfig}'s to throw on, because it
 * takes two entries to spot and no single entry can.
 */
@Data
public class JellyDefinition implements GameObjectDefinition<BssJelly> {

    @NotBlank
    private String name;

    /** Optional. Absent, a jelly's display name falls back to {@link #getName()}. */
    private String displayName;

    /** Optional. Absent, a jelly's description is blank; see {@link BssJelly}. */
    private String description;

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The chance a jelly produces a <b>gifted</b> bee. Carried and read by nothing on this platform;
     * see {@link BssJelly}'s class comment. {@code @PositiveOrZero} so {@code 0.004} binds and so a
     * deliberate {@code 0} is allowed rather than being a bind failure nobody can work around.
     */
    @PositiveOrZero
    private double giftedChance;

    /**
     * Rarity to chance. Four entries in both shipped jellies, verbatim: {@code RARE: 1}, then
     * {@code EPIC}, {@code LEGENDARY} and {@code MYTHIC} at the jelly's own prices.
     */
    @NotEmpty
    private Map<@NotNull BssBeeRarity, @Valid @NotNull @Positive Double> chances;

    /**
     * The rarities this jelly may be applied to at all. Five in both shipped jellies, verbatim, and
     * the exclusion of {@link BssBeeRarity#EVENT} and {@link BssBeeRarity#SECRET} is the mechanic.
     */
    @NotEmpty
    private Set<@NotNull BssBeeRarity> availableRarities;

    @Override
    public boolean supports(GameObject object) {
        // ToolDefinition's class check, and for ToolDefinition's reason: normalize() is called with
        // whatever the factory produced and the factory is chosen by definition type, so the only way
        // a wrong type arrives is a future sibling reusing this definition. Comparing names alone would
        // then re-apply a jelly's config to a treat.
        if (!(object instanceof BssJelly)) {
            return false;
        }
        return GameObjectDefinition.super.supports(object);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}