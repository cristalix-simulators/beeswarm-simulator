package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;

/**
 * The jelly modal's two settings. The monolith's
 * {@code dev.matswuuu.beeswarm.payload.hive.jelly.JellyUsageSettings}, which lived in
 * {@code beeswarm-constants} — the module {@code :commons} is here.
 *
 * <h2>One of the two fields, and the other one could never be satisfied</h2>
 *
 * <p>The monolith's was {@code requiredRarity} plus {@code requireGifted}, and its {@code test} was
 * {@code bestRarity.ordinal() >= requiredRarity.ordinal() && (!requireGifted || gifted)}.
 * {@code requireGifted} is "keep rolling until it is gifted", and it is dropped here for the reason
 * {@link dev.matswuuu.simulator.beeswarm.item.jelly.BssJellyTransformService}'s class comment already
 * gives: {@code BeeSwarmPlayer.BeeEntry} has no {@code gifted} field, so nothing on this platform can
 * be gifted and the option would always exhaust the stack transforming to ungifted. A permanently
 * refusing option is a lie the compiler cannot catch.
 *
 * <p>{@code requiredRarity} <b>is</b> ported, and it is the reason this slice exists for the jelly at
 * all: it is decidable, it is the other half of the same modal, and dropping it would throw away a
 * working mechanic. {@link dev.matswuuu.simulator.beeswarm.item.jelly.BssJellyTransformService#transform}
 * already takes it as its {@code minimumRarity} argument, written by the jelly slice for exactly this
 * payload.
 *
 * <h2>A null {@code requiredRarity} means {@link BssBeeRarity#COMMON}, which is "no floor"</h2>
 *
 * <p>That default is the platform's, not a convenience: the no-floor overload of {@code transform}
 * passes {@code COMMON} and its own javadoc says why — {@code bestRarity.ordinal() >=
 * requiredRarity.ordinal()} with nothing below {@code COMMON} in the ladder. The monolith would have
 * thrown an {@link NullPointerException} on a null; a record with a canonical constructor that fills
 * it in answers instead, and a client that omits the field gets the same behaviour as one that asks
 * for no floor.
 */
public record JellyUsageSettings(BssBeeRarity requiredRarity) {

    public JellyUsageSettings {
        if (requiredRarity == null) {
            requiredRarity = BssBeeRarity.COMMON;
        }
    }

}
