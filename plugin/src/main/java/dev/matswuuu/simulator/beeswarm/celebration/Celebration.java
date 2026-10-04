package dev.matswuuu.simulator.beeswarm.celebration;

import java.time.LocalDate;

/**
 * What a celebration declares: a name to log and key on, and the two dates it runs between. The
 * monolith's {@code dev.matswuuu.beeswarm.celebration.Celebration}, verbatim — three getters, no
 * body, and nothing added.
 *
 * <p>It is still an interface here, and that is the load-bearing part of the port rather than
 * leftover Spring shape. The monolith bound
 * {@code dev.matswuuu.beeswarm.celebration.easter.configuration.EasterCelebrationProperties}
 * through {@code @ConfigurationProperties("beeswarm.celebration.easter")} and Spring collected
 * every {@code Celebration} bean into {@code CelebrationService}'s constructor, which is how one
 * sixty-line sweep drove N celebrations without knowing any of them.
 *
 * <p>On this platform {@code ConfigurationService.registerConfig(Class, String)} binds one class at
 * one prefix and returns no collection, so <b>the composition root is what plays the role Spring's
 * collection injection played</b>: it hands
 * {@link CelebrationService} the list of bound celebrations it registered. One celebration today,
 * {@link dev.matswuuu.simulator.beeswarm.celebration.configuration.EasterCelebrationConfiguration},
 * so a second is a second line in
 * {@code BeeSwarmSimulatorModule.registerBeans()} and no change to anything below.
 *
 * @see CelebrationService
 */
public interface Celebration {

    /**
     * The celebration's id. {@code "easter"} in the shipped config.
     *
     * <p>It is the key in {@link CelebrationService}'s active set, so two celebrations sharing a name
     * would shadow each other's start and end: the second would find the name already active and
     * never announce a start of its own. The service is documented on that.
     */
    String getName();

    /**
     * The first day the celebration may start. {@code 2025-04-19} in the shipped config.
     *
     * <p><b>Exclusive.</b> The sweep tests {@code startDate.isBefore(today)}, so the celebration does
     * <em>not</em> begin on this date — it begins on the day after. That is the monolith's
     * {@code isBefore} and it is not corrected here.
     */
    LocalDate getStartDate();

    /**
     * The last day the celebration runs. {@code 2025-05-04} in the shipped config.
     *
     * <p><b>Inclusive for staying up, and the sweep ends it the day after.</b> A celebration that
     * started is ended on the first sweep where {@code endDate.isBefore(today)}, so it runs through
     * the whole of {@code endDate} and is ended on the day following. See
     * {@link CelebrationService} for why that asymmetry is the monolith's and this port's.
     */
    LocalDate getEndDate();
}
