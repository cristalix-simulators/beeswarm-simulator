package dev.matswuuu.simulator.beeswarm.quest;

import dev.matswuuu.simulator.beeswarm.stat.PollenColor;

/**
 * The leaderboard criteria Beeswarm writes, which are the monolith's {@code LeaderboardKey} values
 * verbatim. Ported from {@code dev.matswuuu.beeswarm.quest.LeaderboardKey} — the monolith's enum,
 * which held exactly these three shapes and was referenced from the two collection call sites this
 * slice re-wires.
 *
 * <h2>These are Mongo statistic keys, not stat names, and {@link #pollen} collides on purpose</h2>
 *
 * <p>A criterion is a key on a player's statistic document, and
 * {@code LeaderboardDefinition.criterion} is what a board ranks by. It is a
 * <b>different namespace</b> from {@code simulator.stat}: {@code WHITE_POLLEN} is simultaneously
 * a stat name — "how much white pollen one swing gives", a multiplier read bare by
 * {@code PollenManager} — and a criterion here, "how much white pollen this player has ever
 * banked". The two never meet, because stats live in {@code StatService} and criteria live in
 * Mongo, and the same string naming both is the monolith's naming rather than a mistake worth
 * renaming.
 *
 * <p><b>So do not "fix" this collision.</b> Composing the criterion from
 * {@link PollenColor#name()} is what makes {@code WHITE_POLLEN} come out identical to the stat
 * name the monolith used, and that identity is the only reason a reader can match a board's
 * criterion against {@code stat.yml} and find the same word. Renaming one side would make the two
 * look like a bug where there is none, and would break every board the monolith's config declared.
 *
 * <h2>What is not here: the boards themselves</h2>
 *
 * <p>A criterion is the data; a board is the presentation, and a board needs a
 * {@code boardKey} naming a Wada world object that does not exist yet.
 * {@code configs/leaderboard.yml} is frozen for this wave and its single placeholder board
 * declares {@code criterion: honey}, which is none of the three names here — so no shipped board
 * will light up until a later wave reconciles the two. That is a one-line config edit once
 * {@code leaderboard.yml} is unfrozen, and the <em>writes</em> below are the part that is not
 * trivially recoverable later, because a statistic nobody recorded cannot be reconstructed from
 * anything.
 *
 * @see CollectionProgressBridge
 * @see StatisticLeaderboardWriter
 */
public final class BssLeaderboardKey {

    /**
     * Every honey this player has ever been paid, in total.
     *
     * <p>The monolith's {@code LeaderboardKey.TOTAL_HONEY}, written by both honey pay sites:
     * {@code playerService.addHoney} and {@code PollenConversionService.convert}. It is an
     * accumulator and never decreases, which is what makes it a leaderboard rather than a
     * balance — the distinction matters because the <em>requirement</em> side of the same number
     * reads a resource, and that resource is a balance. See {@link CollectionProgressBridge} for
     * why there are two stores and what would collapse them.
     */
    public static final String TOTAL_HONEY = "TOTAL_HONEY";

    /**
     * Every pollen this player has ever banked, of any colour.
     *
     * <p>The monolith credited this alongside every per-colour credit, so a board on it ranks
     * overall collection rather than a player's favourite flower. Written for the same banked
     * amount as {@link #pollen(PollenColor)} and in the same call, so the two can never disagree
     * about how much a collection was worth.
     */
    public static final String ANY_POLLEN = "ANY_POLLEN";

    private BssLeaderboardKey() {
    }

    /**
     * The per-colour criterion: {@code WHITE_POLLEN}, {@code RED_POLLEN}, and so on over all
     * eight {@link PollenColor} values.
     *
     * <p>Composed rather than enumerated for the same reason {@code BeeStatNames.pollen} is: the
     * monolith declared only some of the eight in its leaderboard config, and a name that exists
     * only once a board needs it is a name no code can be compiled against.
     */
    public static String pollen(PollenColor color) {
        return color.name() + "_POLLEN";
    }

}
