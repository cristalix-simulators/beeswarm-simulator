package dev.matswuuu.simulator.beeswarm.effect;

import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * A {@link BssEffectContainer} for an effect that carries a stack cap. The monolith's
 * {@code StackableEffectContainer}.
 *
 * <p><b>It adds no field.</b> {@link BssEffectContainer#getMaxAmount()} is on the base — the
 * monolith had it here and not there, and moving it up is what lets a single cap expression in
 * {@link BssEffectService#start} serve every effect kind. All this class contributes is
 * {@link #classifier()}, so that a stored container is read back as the right type.
 *
 * <p>It is still a class rather than nothing, for two reasons that are both about the save file:
 * the classifier has to be a value <em>somewhere</em>, and
 * {@link BssFieldEffectContainer extends BssStackableEffectContainer} because the monolith's did —
 * so {@code instanceof BssStackableEffectContainer} keeps meaning what it meant there.
 */
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class BssStackableEffectContainer extends BssEffectContainer {

    @Override
    public String classifier() {
        return STACKABLE;
    }
}