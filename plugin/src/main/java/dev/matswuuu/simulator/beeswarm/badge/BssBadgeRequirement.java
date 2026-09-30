package dev.matswuuu.simulator.beeswarm.badge;

/**
 * The things a badge counts, which is the nine values of the monolith's
 * {@code QuestRequirement} enum that {@code beeswarm/badge.yml} actually names.
 *
 * <h2>Not the monolith's twenty-seven, and not the platform's {@code Requirement} subtypes</h2>
 *
 * <p>The monolith's {@code badge.yml} names exactly nine: {@code MAKE_HONEY},
 * {@code COMPLETE_QUEST}, {@code DEFEAT_BOSS}, {@code ADD_BATTLEPOINT}, {@code COLLECT_ABILITY},
 * {@code COLLECT_GOO}, {@code PLAYTIME}, {@code DESTROY_SPROUT} and
 * {@code COLLECT_ANY_POLLEN_FROM_FIELD}. The other eighteen of its {@code QuestRequirement} —
 * {@code BUY_ITEM}, {@code EQUIP_ITEM}, {@code KILL_MOB}, {@code LOG_IN} and so on — are quest-tree
 * nodes that no badge asks for, and a constant nothing can name is a value nothing can check.
 * {@code simulator.quest} is still a placeholder, so porting the monolith's quest requirement enum
 * here would put twenty-seven names in a badge package for nine uses.
 *
 * <p>The platform's own {@code dev.matswuuu.simulator.requirement.config.Requirement} subtypes were
 * the other candidate and are worse: of the thirteen, only {@code ResourceRequirement} reads
 * anything a collection writes, and it reads a <b>balance</b> —
 * {@code ResourceRequirementHandler.getCompleted} is
 * {@code target.getResource(name).map(GameResource::getValue)}. Every one of these nine is a
 * monotonically accumulating <b>counter</b> in the monolith (see {@link BssBadgeService} for the
 * proof, which is one {@code new UserCompleteTaskEvent(...)} per event emission rather than a read
 * of a balance), so a balance-based reading would reopen a completed badge the moment the player
 * spent the thing. That is the same trap that made Task 4 declare {@code honey-earned} beside
 * {@code honey}, and the reason this enum exists instead.
 *
 * <h2>Each one names a counter that does not exist yet, and that is the honest state</h2>
 *
 * <p>Six of the nine have no producer on this platform: {@code DEFEAT_BOSS} and
 * {@code ADD_BATTLEPOINT} are the mob and ant-challenge systems (Wave 3), {@code COLLECT_ABILITY}
 * is the ability token that {@code AbilityService.createToken} does not have,
 * {@code DESTROY_SPROUT} is a deferred subsystem, {@code PLAYTIME} has no scheduler behind it and
 * {@code COMPLETE_QUEST} has no quest store that reports progress. Two have a real seam —
 * {@code MAKE_HONEY} and {@code COLLECT_ANY_POLLEN_FROM_FIELD} both reach
 * {@link dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge} — and the bridge is in a
 * frozen package, so this slice does not edit it. {@link BssBadgeService#record} is the one method
 * such a caller needs, and the two lines that would wire it are named in
 * {@code BssBadgeService}'s class comment.
 */
public enum BssBadgeRequirement {

    /**
     * Honey <b>earned</b>, not honey held. The monolith fired
     * {@code new UserCompleteTaskEvent(user, MAKE_HONEY, honey)} with the amount just banked, from
     * inside {@code PollenConversionService.instantConvert}, and {@code BadgeService.completeBadges}
     * did {@code completed = max(0, completed + value)} — so this is a delta against an accumulator.
     * The balance is a different number and is what the shop spends;
     * {@link dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge#HONEY_EARNED_RESOURCE} is
     * the platform's own counter for this same figure.
     */
    MAKE_HONEY,

    /** Quests finished. The monolith's {@code QuestService.completeQuests} listener. */
    COMPLETE_QUEST,

    /** Bosses defeated. The monolith's {@code PlayerKillBossMobEventListener}. */
    DEFEAT_BOSS,

    /** Battle points added, which is the ant challenge. The monolith's {@code AntChallengeEndRewardEventListener}. */
    ADD_BATTLEPOINT,

    /** Ability tokens collected, fired once per token in the monolith's {@code TokenService}. */
    COLLECT_ABILITY,

    /** Goo collected. A count of an amount, not a balance — the monolith's {@code UserCollectTokenEvent} pair. */
    COLLECT_GOO,

    /** Hours played, accumulated from {@code Statistic.PLAY_ONE_TICK} once a second in the monolith. */
    PLAYTIME,

    /** Sprouts destroyed. The monolith's {@code SproutPopListener}. */
    DESTROY_SPROUT,

    /**
     * Pollen collected from one named field.
     *
     * <p>The only requirement of the nine that is keyed by something other than
     * {@link #VALUE_KEY}: fifteen of the twenty-three badges use it, each naming a different field
     * ({@code sunflower}, {@code dandelion}, {@code mushroom}, …), and the key is what tells them
     * apart. It is a field <em>name</em>, matched against the key in
     * {@link BssBadgeDefinition#getProgressKey()}.
     */
    COLLECT_ANY_POLLEN_FROM_FIELD;

    /**
     * The key a badge uses when its requirement counts one thing rather than a named object — the
     * monolith's {@code QuestRequirement.EMPTY_KEY}, which is the literal string {@code "VALUE"} and
     * which appears in {@code badge.yml} on eight of the twenty-three entries.
     *
     * <p>It is a bare string and the eight badges that use it are the majority, so renaming it
     * would silently stop every non-field badge from matching. {@code BssBadgeWiringTest} asserts
     * that the shipped file uses exactly this value, and that exactly sixteen entries key on a
     * field name instead.
     */
    public static final String VALUE_KEY = "VALUE";

}
