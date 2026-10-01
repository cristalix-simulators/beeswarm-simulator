package dev.matswuuu.simulator.beeswarm.entity.mob;

/**
 * What kind of mob a definition is, all three constants and in the monolith's order. Ported from
 * {@code e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/entity/mob/MobType.java},
 * which was these three lines and no behaviour.
 *
 * <h2>Where the {@code ENEMY} default actually comes from, which is not here</h2>
 *
 * <p>{@link AbstractMob#DEFAULT_TYPE} is {@link #UNKNOWN} and {@link EnemyMob} overrides the
 * default to {@link #ENEMY}. That is the monolith's shape exactly and it is load-bearing in a small
 * way: six of the nine enemy definitions in {@code configs/mob.yml} declare no {@code type:} at
 * all — only {@code cavebear}, {@code kingbeetle} and {@code stumpsnail} say {@code type: BOSS} —
 * and they are {@code ENEMY}, not {@code UNKNOWN}, because the monolith's
 * {@code EnemyMobBuilder}'s constructor wrote {@code type(MobType.ENEMY)}. A default applied to the
 * wrong class would file every untyped enemy as {@code UNKNOWN}, which is what a non-enemy mob
 * (an {@code EventMob}, an ant) is.
 *
 * <h2>What reads it here: nothing, and that is a recorded gap</h2>
 *
 * <p>The monolith read it in three places, all of which are excluded from this slice and each for
 * its own reason: {@code MobGlossaryPageProvider} (a client glossary page), the boss-only reward
 * and honey paths, and {@code PlayerKillBossMobListener}. It is declared here because it is
 * <em>data</em> — one of the three values a shipped definition may carry — and because the nine
 * definitions carry the string {@code BOSS} verbatim and a config that keeps a word nothing can
 * parse is a config that has quietly lost a field.
 */
public enum MobType {

    /** An ordinary mob. The default for anything that extends {@link EnemyMob}. */
    ENEMY,

    /** A boss. Three of the nine shipped definitions: {@code cavebear}, {@code kingbeetle}, {@code stumpsnail}. */
    BOSS,

    /** Not an enemy at all, and the default for anything that extends {@link AbstractMob} directly. */
    UNKNOWN

}
