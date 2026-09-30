package dev.matswuuu.simulator.beeswarm.ability.vicious;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code impale}: stab one mob for a fraction of its health. Ported from the monolith's
 * {@code hive.bee.ability.vicious.Impale}.
 *
 * <p>{@link #getDamagePercent(int)} is the monolith's and it is the odd one out in this catalogue:
 * every other derived method here is {@code base + perLevel × level} or a floor, and this one is a
 * plain multiplication with nothing added. The monolith's own comment says "Per vicious bee level",
 * and the file gives {@code 0.005} — half a percent of the target's health per level, capped by
 * {@link #getMinDamage()}/{@link #getMaxDamage()}.
 *
 * <p>The capping is the listener's: {@code GamePlayerCollectImpaleTokenListener} read the target
 * mob's health, took {@code health × damagePercent(beeLevel)}, and clamped it into
 * {@code [minDamage, maxDamage]}. There are no mobs on this platform, so {@code minDamage}
 * ({@code 550}) and {@code maxDamage} ({@code 4000}) are the interesting pair: they are the only
 * reason {@code damagePercent} alone would be wrong to use.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Impale extends AbstractAbility {

    /** Fraction of the target's health, per bee level. {@code 0.005}. */
    private double damagePercent;

    /** Lower clamp on one stab. {@code 550}. */
    private int minDamage;

    /** Upper clamp on one stab. {@code 4000}. */
    private int maxDamage;

    /** {@code damagePercent * beeLevel}, verbatim — a multiplication, not a sum. */
    public double getDamagePercent(int beeLevel) {
        return damagePercent * beeLevel;
    }

    /**
     * One stab: {@code targetHealth × getDamagePercent(beeLevel)}, clamped to
     * {@code [minDamage, maxDamage]}. Written here rather than left to the listener so the three
     * numbers and the order they are used in stay one artefact.
     */
    public int damage(double targetHealth, int beeLevel) {
        double raw = targetHealth * getDamagePercent(beeLevel);
        return (int) Math.max(minDamage, Math.min(maxDamage, raw));
    }
}
