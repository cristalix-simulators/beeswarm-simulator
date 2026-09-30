package dev.matswuuu.simulator.beeswarm.badge;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The badge catalogue and the one rule that moves a badge forward. The monolith's
 * {@code dev.matswuuu.beeswarm.badge.BadgeService}, with the Spring event bus removed and the stat
 * arithmetic replaced by a provider.
 *
 * <h2>The key question this slice had to answer first: a badge counts, and nothing on this platform
 * can count for it</h2>
 *
 * <p>All twenty-three of the monolith's badges are <b>monotonically accumulating counters</b>, and
 * that is not an inference from the names — it is what every emit site did. The monolith had one
 * event, {@code UserCompleteTaskEvent(QuestRequirement, String key, double delta)}, and the badge
 * half of {@code CompleteTaskListener} did
 *
 * <pre>{@code
 *     badgeData.setCompleted(Math.max(0, badgeData.getCompleted() + e.getValue()));
 * }</pre>
 *
 * <p>on the <b>delta the event carried</b>. The emit sites are the proof that it was a delta and
 * never a balance:
 *
 * <ul>
 *   <li>{@code PollenConversionService.instantConvert} fires {@code (MAKE_HONEY, honey)} with the
 *       honey it is about to bank, <em>before</em> {@code setHoney(getHoney() + honey)} — so it is
 *       the amount earned, and a player who then spends it has not lost progress;</li>
 *   <li>{@code TokenService.onUserCollectToken} fires {@code (COLLECT_ABILITY, 1L)} — a count;</li>
 *   <li>{@code UserStatsUpdater.updatePlayTime} fires {@code (PLAYTIME, hours)} from a
 *       {@code PLAY_ONE_TICK} delta it has just zeroed — an accumulator;</li>
 *   <li>{@code GamePlayerCollectPollenEventListener} fires the per-colour pair with the pollen
 *       collected, keyed by field — again the amount, and the sixteen field badges count exactly
 *       that.</li>
 * </ul>
 *
 * <p>The platform's one state-derived mechanism reads the opposite thing:
 * {@code ResourceRequirementHandler.getCompleted} is
 * {@code target.getResource(name).map(GameResource::getValue)}, a <b>balance</b>. A badge driven
 * that way reopens the day the player spends the currency — precisely the defect Task 4 recorded
 * when "make ten honey" reopened at the shop, and the reason it declared {@code honey-earned}
 * beside {@code honey}.
 *
 * <p><b>So: no counter resource is added, and the badge store is the counter.</b> There is nothing
 * to add. {@link BssBadgeRequirement#MAKE_HONEY} already has its counter — it is
 * {@link dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge#HONEY_EARNED_RESOURCE}, the
 * same number the {@code makehoney} badge climbs, credited by the same call — and the other eight
 * requirements have no producer at all on this platform yet. Declaring twenty-three monotonic
 * resources that eight of them would never be credited would be a second number for the first and
 * twenty-three fields for the rest, which is the shape this project keeps being bitten by.
 *
 * <h2>Progress is consumed by a promotion, not accumulated across one</h2>
 *
 * <p>The monolith's {@code BadgeService.reward} replaced the player's entry with a brand new,
 * zeroed {@code BadgeData}:
 *
 * <pre>{@code
 *     private BadgeData nextBadge(BadgeData badgeData) { ... return new BadgeData(badgeData.getName(), nextType); }
 *     // and in reward():
 *     userBadges.replace(name, nextBadge);
 * }</pre>
 *
 * <p>so the amount that earned the promotion is spent. That is consistent with the shipped
 * thresholds <em>increasing</em> (1 000 000, then 10 000 000, then 100 000 000) and it is what the
 * badge menu drew: {@code completed} over {@code requirementValues[nextOrdinal]}, a fraction of one
 * rank's step, not a fraction of a total. A cumulative reading would make the first threshold free
 * and the last one out of reach. {@link #record} reproduces the zeroing, and
 * {@code BssBadgeWiringTest.progressIsConsumedByAPromotionRatherThanAccumulated} is that claim
 * executed.
 *
 * <h2>One promotion per qualifying call, which is the monolith's behaviour and looks like a bug</h2>
 *
 * <p>{@code completeBadges} called {@code updateBadgeState} once per event entry and
 * {@code updateBadgeState} returned after the first threshold crossed, so a single credit worth
 * three ranks' worth of honey promoted one rank and left the rest for the next event. It is
 * preserved rather than fixed: a leap is not a shape the game produces often enough to be worth
 * changing the rule for, and a rule change is a balance decision. The promotion is logged at
 * {@code info} either way, so a player asking why their badge did not move has an answer in the log.
 *
 * <h2>What is not here, and it is all of the reward</h2>
 *
 * <p>The monolith's {@code reward} did four things. This class does the second and the third:
 *
 * <ol>
 *   <li>{@code guideService.completeRequirement(user, "complete-badge", 1)} — <b>gone.</b>
 *       {@code GuideService} has no such method; the platform's guide is a stage machine with its
 *       own requirement handlers and no "complete an arbitrary named requirement" entry point. The
 *       monolith's {@code "complete-badge"} was a requirement id in its own guide config, and
 *       {@code guide.yml} here is a placeholder with no such node.</li>
 *   <li>the rank replacement — ported, {@link #record}.</li>
 *   <li>the buff arithmetic — <b>replaced</b>, not ported. See {@link BssBadgeStatProvider}: a
 *       provider is derived, so there is nothing to add or subtract.</li>
 *   <li>{@code playerService.addItem(user, ItemName.TICKET, 10)} — <b>gone.</b> {@code ticket} is
 *       not a registered {@code GameObject}: it is one of the thirty monolith items this platform
 *       has no definition for, already listed in {@code BssShopTest}'s omission list, so
 *       {@code GameObjectService.create("ticket")} throws. Granting it would throw on the
 *       promotion path — inside the collection funnel, where {@code SafeScheduler.guard} catches
 *       and logs, so a player would lose the whole tick for a badge and a ticket nobody could hold.
 *       The ticket belongs with the item subsystem;
 *       {@code BssBadgeWiringTest.theTicketRewardCannotBeGrantedBecauseTicketIsNotAGameObject}
 *       runs the throw rather than asserting it in a comment.</li>
 * </ol>
 *
 * <h2>What still has to call {@link #record}</h2>
 *
 * <p>Nothing in this repository does yet, and the seam is deliberately one method wide. Two of the
 * nine requirements have a real emit site already, both in
 * {@link dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge} — a <b>frozen package</b>,
 * so this slice does not touch it:
 *
 * <pre>{@code
 *     // CollectionProgressBridge.recordHoney, after the existing creditResource / write calls
 *     badgeService.record(player, BssBadgeRequirement.MAKE_HONEY, BssBadgeRequirement.VALUE_KEY, honey);
 *
 *     // CollectionProgressBridge.recordPollen, after the existing write calls
 *     badgeService.record(player, BssBadgeRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, color.name(), pollen);
 * }</pre>
 *
 * <p>That second line needs one thing this slice does not have: {@link BssBadgeRequirement}'s
 * {@code COLLECT_ANY_POLLEN_FROM_FIELD} is keyed by a <b>field name</b> in {@code badge.yml}
 * ({@code sunflower}, {@code dandelion}, …), and {@code recordPollen} is handed a
 * {@link dev.matswuuu.simulator.beeswarm.stat.PollenColor} for the flower, not the field the player
 * was standing in. Only four of the sixteen fields are in {@code field.yml} at all. So the
 * sixteen field badges need a field identity the bridge does not have, and inventing one is a Wave 3
 * decision.
 */
@Slf4j
public class BssBadgeService {

    private final ConfigSupplier<BssBadgeConfig> config;

    public BssBadgeService(ConfigSupplier<BssBadgeConfig> config) {
        this.config = Objects.requireNonNull(config, "config");
        // Fail at boot, naming the badge, rather than grant a neighbouring rank's bonus forever. See
        // BssBadgeConfig.validate() - the two per-rank lists are indexed off by one against each
        // other and nothing in the compiler can see it.
        config.get().validate();
    }

    /**
     * Reads the catalogue lazily, every time.
     *
     * <p>Not an optimisation, and not a convenience: it is {@code AbilityService}'s argument applied
     * to a second class. {@code ConfigSupplier.get()} is only safe after
     * {@code ConfigurationService.reload()}, which has run by the time {@code registerBeans()} is
     * reached; and reading it at <em>construction</em> into a field would break the
     * {@code onReload} contract the rest of this project's config surface relies on, so a
     * {@code /reload} would leave the badge catalogue stale until the next restart.
     */
    private Map<String, BssBadgeDefinition> byName() {
        return config.get().getBadgesByName();
    }

    /** The catalogue in declaration order, which is the order the badge menu would list them in. */
    public List<BssBadgeDefinition> badges() {
        return config.get().getBadges();
    }
    /**
     * Hands a player their badge bonuses and makes sure every configured badge has an entry.
     *
     * <p>Called once per player from {@code SimulatorPlayerInitializer.initializeData}, and it is the
     * only registration this subsystem makes. The seeding is not what the monolith did — its
     * {@code GamePlayerInitializeBadgeListener} seeded with {@code computeIfAbsent} and then applied
     * the buff, whereas {@link #record} seeds on demand — but it is what makes a stored document
     * complete for a player who has earned nothing, which is what a menu listing and a future
     * migration both want, and it costs one map entry per badge.
     *
     * <p>Registering twice is harmless: {@code SimulatorPlayer.statProviders} is a {@code Set}, and
     * the seeding is a {@code putIfAbsent}.
     */
    public void register(BeeSwarmPlayer player) {
        for (String name : byName().keySet()) {
            player.getBadges().putIfAbsent(name, new BssBadgeData(name, BssBadgeRank.JUNIOR));
        }
        player.registerStatProvider(new BssBadgeStatProvider(player, byName()));
    }

    /**
     * Credits progress against every badge that counts this thing, and promotes any that cross a
     * threshold. The one method a producer needs.
     *
     * <p>Iterates the <b>catalogue</b> rather than the player's entries, which is a deliberate
     * difference from the monolith's {@code completeBadges}: that walked
     * {@code user.getBadges().values()} and so skipped any badge the login listener had not yet
     * seeded. Here a badge with no entry gets one, so a badge added to {@code badge.yml} after a
     * player was last seen starts counting immediately instead of after their next login.
     *
     * <p>The {@code amount} is a <b>delta</b>, not a total. Passing a balance would be the one way to
     * get this wrong, and it is the wrongness the whole class comment is about: the same call with a
     * balance charges the player's entire honey again on every collection.
     *
     * @param requirement what was counted
     * @param key         {@link BssBadgeRequirement#VALUE_KEY}, or the field name for
     *                    {@code COLLECT_ANY_POLLEN_FROM_FIELD}
     * @param amount      how much of it, non-negative
     * @return every badge promoted by this call, in catalogue order — the reward hook a future
     * notification or menu listens on, and what makes the promotion observable in a test without
     * reading the buff
     */
    public List<BssBadgeData> record(BeeSwarmPlayer player,
                                     BssBadgeRequirement requirement,
                                     String key,
                                     double amount) {
        List<BssBadgeData> promoted = new ArrayList<>();
        if (amount <= 0) {
            return promoted;
        }
        for (BssBadgeDefinition definition : badges()) {
            if (definition.getRequirement() != requirement
                    || !definition.getProgressKey().equals(key)) {
                continue;
            }
            BssBadgeData data = player.getBadges().computeIfAbsent(definition.getName(),
                    name -> new BssBadgeData(name, BssBadgeRank.JUNIOR));
            data.setCompleted(data.getCompleted() + amount);

            int index = data.getRank().ordinal();
            // No threshold at the top rank, so a finished badge is finished by construction rather
            // than by a flag: the monolith's QuestState.FINISHED, which it set here and which
            // nothing ever cleared.
            if (index >= definition.getRequirementValues().size()) {
                continue;
            }
            if (data.getCompleted() < definition.getRequirementValues().get(index)) {
                continue;
            }
            // index < size == BssBadgeRank.PROMOTIONS, so a next rank exists. That equality is a
            // boot failure rather than a hope: BssBadgeConfig.validate() rejects any other size.
            data.setRank(BssBadgeRank.values()[index + 1]);
            // Consumed, not carried. See the class comment - the shipped thresholds increase, and
            // the menu drew a fraction of one rank's step.
            data.setCompleted(0.0);
            log.info("{} reached rank {} on badge {}", player.getId(), data.getRank(), data.getName());
            promoted.add(data);
        }
        return promoted;
    }

    /**
     * The badge a name resolves to, or {@code null} for a name {@code badge.yml} does not declare.
     *
     * <p>Null rather than a throw, for the same reason {@code BadgeService.getBadge} answered
     * {@code null} in the monolith: a menu listing badges should skip one it cannot resolve rather
     * than refuse to open.
     */
    public BssBadgeDefinition badge(String name) {
        return byName().get(name);
    }

}
