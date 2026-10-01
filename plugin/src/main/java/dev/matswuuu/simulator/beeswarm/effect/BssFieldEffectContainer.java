package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.stat.Stat;
import jakarta.validation.constraints.NotBlank;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A {@link BssStackableEffectContainer} bound to one field, holding its bonus in
 * {@link #getFieldBuffs()} rather than in {@link BssEffectContainer#getBuffs()}. The monolith's
 * {@code FieldEffectContainer}.
 *
 * <p>The subclass relation is the monolith's: {@code FieldEffectContainer extends
 * StackableEffectContainer}, so {@code maxAmount} arrives by inheritance and
 * {@code instanceof BssStackableEffectContainer} answers {@code true} for a field container exactly
 * as it did there.
 *
 * <h2>{@link BssEffectContainer#getBuffs()} stays empty and {@link #getStats()} stays empty</h2>
 *
 * <p>This is the single most consequential line in the effect port, so it is worth being precise
 * about what it prevents. {@link BssEffectContainer#getStats()} is what
 * {@link BssEffectStatProvider} hands to {@code getStatValue}. Leaving it empty means a field
 * effect contributes <b>nothing</b> to any player-wide stat — which is correct, because the bonus
 * is scoped to one field and a player-wide stat has no notion of a field. Filling it would make a
 * dice rolled on the sunflower field double that player's pollen on the clover too, permanently, for
 * as long as the container lived.
 *
 * <p>The number is read instead by {@link BssEffectMap#fieldBoost(String, String)}, which is the
 * monolith's {@code PollenManager.collectPollen} line transcribed. See {@link BssFieldEffect} for
 * why that line's consumer is still not in this slice.
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class BssFieldEffectContainer extends BssStackableEffectContainer {

    /**
     * The field this boost is scoped to, by name — the key {@code field.yml} uses, matched against
     * {@link dev.matswuuu.simulator.beeswarm.field.Field#getName()}.
     *
     * <p>A name and not a {@code Field} reference on purpose: a container is persisted, and a
     * {@code Field} is rebuilt from config on every reload, so storing the object would store a
     * snapshot of a config that a reload can invalidate.
     */
    @NotBlank
    private String field;

    /**
     * The per-field bonuses. The counterpart of {@link BssEffectContainer#getBuffs()}, which this
     * container leaves empty.
     *
     * <p>Both are copies taken by {@link BssFieldEffect#toContainer(String)}, for
     * {@link BssEffect}'s reason: {@code StatService.enrich} writes onto them and the per-field
     * reader hands them to a consumer for the life of the container.
     */
    private Map<@NotBlank String, Stat> fieldBuffs = new LinkedHashMap<>();

    @Override
    public String classifier() {
        return FIELD;
    }

    /**
     * The field's buffs <em>and</em> the base's, for {@link BssEffectContainer#allStats()} — so
     * enrichment reaches the per-field stats too.
     */
    @Override
    public Collection<Stat> allStats() {
        Collection<Stat> all = new ArrayList<>(super.allStats());
        all.addAll(fieldBuffs.values());
        return all;
    }

    /**
     * Whether this container boosts {@code fieldName}.
     *
     * <p>{@link String#equals} and not a case-insensitive compare: {@link
     * dev.matswuuu.simulator.beeswarm.field.Field#getName()} is the YAML key verbatim and the
     * monolith compared with {@code equals}.
     */
    public boolean isOnField(String fieldName) {
        return field.equals(fieldName);
    }
}