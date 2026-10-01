package dev.matswuuu.simulator.beeswarm.bee.config;

import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

/**
 * The {@code simulator.beeswarm.bee.feed} config: the one feeding number of the monolith's
 * {@code beeswarm/bee/bee.yml} that this platform has a subsystem to read.
 *
 * <h2>Why a second bean and a second prefix, for one integer</h2>
 *
 * <p>{@code beeswarm/bee/bee.yml} and {@code beeswarm/bee/beeType.yml} <b>both</b> collapse onto
 * {@code beeswarm.bee}, because {@code tools/migrate-configs}' {@code document_keys} walks the
 * deepest single-child chain of a document's top-level key and both files sit one level under it.
 * {@link BssBeeTypeConfig} already binds at {@code simulator.beeswarm.bee}, and
 * {@code ConfigurationService.registerConfig} binds <b>one class at one prefix</b> with no provider
 * mechanism — so a second bean cannot sit there. {@code simulator.beeswarm.bee.feed} is a child
 * prefix rather than a sibling for the ordinary reason that a child reads as part of its parent: the
 * file is {@code configs/bee.yml} and the numbers are the bee tree's.
 *
 * <p><b>Nesting is safe in both directions, and that was checked rather than assumed.</b> Jackson 3
 * ignores unknown properties by default — the plugin's mapper is a plain
 * {@code JsonMapper.builder()} with modules and no {@code FAIL_ON_UNKNOWN_PROPERTIES}, and so is
 * {@code ConfigResourcesTest.platformConfigMapper()} — so {@code BssBeeTypeConfig} never sees the
 * {@code feed:} key it does not declare. A single-property bean under an existing prefix is the only
 * nesting this project has, and this is it.
 *
 * <h2>It grants no stat, and must stay out of {@code STAT_REFERENCING_PREFIXES}</h2>
 *
 * <p>There is nothing in it but one integer. Listing the prefix in
 * {@code ConfigResourcesTest}'s stat guard would be a build failure rather than coverage, because that
 * test fails any listed prefix yielding zero references — the same situation
 * {@code simulator.beeswarm.bee} itself is in, for the same reason.
 *
 * <p><b>The other four keys of the monolith's {@code bee.yml} are not here</b>, each for a stated
 * reason: {@code egg-returnable} is already {@code BssEggHatchService.RETURNABLE_RARITIES}, a Java
 * constant; {@code favourite-food} is dead in the monolith — nothing read it, and the authority is
 * {@link dev.matswuuu.simulator.beeswarm.bee.BssBeeColor#favoriteTreats()}; and {@code treat-giftable}
 * and {@code treat-gift-amount} gate a gifting path that cannot fire while
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry} has no {@code gifted} field.
 * {@code configs/bee.yml}'s header has the long form, and
 * {@code tools/migrate-configs}'s {@code bee-feed} rule records the same four exclusions.
 */
@Data
public class BssBeeFeedConfig {

    /**
     * The monolith's {@code favourite-treat-multiplier: 2}, and
     * {@code BeeService.getFeedXp}'s {@code bond *= beeConfiguration.getFavouriteTreatMultiplier()}.
     *
     * <p>A {@code long} rather than an {@code int} so that a feed's bond arithmetic is {@code long}
     * from the first step: {@code int × int} overflows at about 4.6e18 bond, which is inside the
     * range {@link dev.matswuuu.simulator.beeswarm.util.BeeUtil#MAX_LEVEL}'s curve already spans —
     * {@code star-treat} is 1000 bond and level 44's threshold is {@code Long.MAX_VALUE}.
     *
     * <p>{@code @PositiveOrZero} and not {@code @Positive} for the same reason {@code BssBeeType}'s
     * three numbers are {@code @PositiveOrZero}: a multiplier of {@code 0} is not nonsense, it is a
     * balance decision that makes a favourite worth nothing, and rejecting it would only move the
     * question to whoever wants that server.
     */
    @PositiveOrZero
    private long favouriteTreatMultiplier = 1L;

}