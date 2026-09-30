package dev.matswuuu.simulator.beeswarm.battlepass;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.battlepass.BattlePassRequirementContext;
import dev.matswuuu.simulator.battlepass.PlayerBattlePassStore;
import dev.matswuuu.simulator.battlepass.config.BattlePassConfig;
import dev.matswuuu.simulator.battlepass.config.BattlePassQuest;
import dev.matswuuu.simulator.battlepass.config.BattlePassQuestCategory;
import dev.matswuuu.simulator.guide.GuideRequirementContext;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.config.Requirement;
import dev.matswuuu.simulator.requirement.listener.AbstractRequirementListener;
import dev.matswuuu.simulator.requirement.listener.GuideShopRequirementListener;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Objects;

/**
 * The write half of a battle pass quest's counter, and the reason a tier can advance at all.
 *
 * <h2>The platform built the reader and the trigger, and left the store unwritten</h2>
 *
 * <p>A battle pass quest's completion number is read by
 * {@code BattlePassRequirementContext.HANDLER.getCompleted}, which is
 * {@code store.getProgress(categoryId, requirementId)} - the platform's own
 * {@code PlayerBattlePassStore.questProgress} table. The platform also registers
 * {@code BattlePassRequirementDelegateListener} and hangs it off six
 * {@code AbstractRequirementListener}s, which is the only writer in the jar. Neither half reaches
 * a battle pass quest, for two independent reasons, both verified against the resolved
 * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar (build 972):
 *
 * <ol>
 *   <li><b>The trigger never carries a battle pass context.</b> Every
 *       {@code RequirementService.callListeners} site in simulator-core passes a
 *       {@code GuideRequirementContext} - {@code ShopService.buy}, {@code LootBoxService.open},
 *       {@code EventService.join}, {@code AwakeningService.awake},
 *       {@code SimulatorWorldService.teleport}, {@code RebirthService.reborn}, and
 *       {@code TalkWithNpcRequirementListener}. {@code AbstractRequirementListener.findDelegate}
 *       then takes {@code findFirst()} over a {@code HashSet} of delegates filtered by
 *       {@code delegate.supports(context)}, and
 *       {@code BattlePassRequirementDelegateListener} is a
 *       {@code Delegate<BattlePassRequirementContext>} - which
 *       {@code GenericUtils.matchByGenericInterface} answers {@code false} for a
 *       {@code GuideRequirementContext}. So only the guide's delegate is ever selected. The
 *       battle pass's own delegate is registered on all six listeners and reached by none of
 *       them.</li>
 *   <li><b>Only the shop has a pay site this repository can reach at all.</b> Of the six, the
 *       other five are loot boxes, events, awakening, worlds and rebirth - subsystems that are
 *       Wave 3 and later, and whose pay sites are in frozen packages. The shop is the one the
 *       {@code shop} slice ported, and it is where the monolith's own
 *       {@code BUY_ITEM} battle pass mission pointed.</li>
 * </ol>
 *
 * <p>So this listener does the one write the platform leaves undone, at the one place a purchase
 * is observable, and it does it without touching a frozen file: it is a
 * {@link GuideShopRequirementListener} - so the criterion it honours is byte-for-byte the one the
 * platform fires - carrying a {@link Delegate} that writes the platform's table and then rolls the
 * tier through {@link BssBattlePassProgression}. No new channel, no Bukkit listener, no
 * {@code BssChannel} entry, and no edit to {@code BssShopHandler}.
 *
 * <h2>Why the delegate is {@code Delegate<GuideRequirementContext>} and not the platform's</h2>
 *
 * <p>It has to be, because that is the context {@code ShopService.buy} passes and
 * {@code Delegate.supports} is a generic-interface match on it. Writing the store directly from
 * here - rather than delegating to a {@code BattlePassRequirementDelegateListener} - also removes
 * a dependency on {@code resetPlayerQuests} having run: that method is the platform's only
 * seeder of {@code questProgress} rows, and it is called from a scheduled task whose
 * {@code resetPlayerQuests} loop uses {@code return} where {@code continue} was meant (offset 67
 * of the resolved jar's {@code BattlePassService.resetPlayerQuests}), so with more than one quest
 * category the later ones are frequently never seeded. {@code PlayerBattlePassStore.addProgress}
 * creates the row itself, so this path does not care.
 *
 * <h2>The award is on the crossing, which is what makes a repeatable quest safe</h2>
 *
 * <p>{@link #addProgress} compares the counter before and after its own write and awards
 * {@code BattlePassQuest.xpReward} only on the increment that takes it from below the requirement
 * to at or above it. That needs no "already awarded" bookkeeping, which is fortunate, because
 * there is nowhere to keep it: {@code PlayerBattlePassStore.claimedRewards} is the reward-claim set
 * and is not cleared by {@code resetPlayerQuests}, so a marker there would be once-per-player
 * rather than once-per-period. Because the counter is zeroed on a period boundary, the threshold
 * is crossed again next period, and a daily quest pays again - which is what the monolith's
 * {@code HOURLY}/{@code DAILY}/{@code SEASONAL} missions did. See
 * {@link BssBattlePassProgression} for why nothing here can lower a tier.
 *
 * <h2>And the counting-vs-balance answer, which is per requirement type</h2>
 *
 * <p>This is the question that decides whether a battle pass is safe at all, and the answer is not
 * uniform - it depends on which of the thirteen {@code Requirement} subtypes the criterion names.
 *
 * <p><b>A {@code resource} criterion reads a BALANCE, and it reopens.</b>
 * {@code ResourceRequirementHandler} extends {@code BigNumberRequirementHandler}, and
 * {@code BigNumberRequirementHandler} <em>overrides</em> {@code supports} with
 * {@code GenericUtils.matchByGenericSuperClass(getClass(), context, requirement)} - no delegate
 * requirement at all, unlike {@code AbstractRequirementHandler.supports}. So it answers for a
 * {@code BattlePassRequirementContext}, and its {@code getCompleted} is
 * {@code player.getResource(name).map(GameResource::getValue)}: the number in the player's pocket.
 * The previous revision of {@code configs/battlePass.yml} shipped exactly that, as
 * {@code bp-daily-collect} on {@code honey}, and the shop is ported - so the first purchase at
 * {@code noob-shop} would have made a completed daily quest incomplete again, and its tier
 * reachable to be re-earned. That is the live defect this slice fixed by retyping the criterion,
 * and {@code BssBattlePassWiringTest.aResourceBackedCriterionReadsTheBalanceAndReopensOnASpend}
 * is that failure executed rather than described.
 *
 * <p><b>A {@code buy-shop-product} criterion reads a COUNTER.</b>
 * {@code BuyShopProductRequirementHandler} extends {@code AbstractRequirementHandler}, whose
 * {@code supports} is {@code typeMatches && delegates.stream().anyMatch(...)} - and
 * {@code SimulatorModule} registers it with a {@code BattlePassRequirementContext.HANDLER} delegate.
 * So the read resolves to {@code store.getProgress(categoryId, requirementId)}: a table only
 * {@code PlayerBattlePassStore.addProgress} writes and only a period boundary clears. Nothing on
 * that path reads a {@code GameResource}, so this criterion <b>cannot</b> reopen, and the number it
 * is compared against is the requirement's own {@code quantity}, never a balance.
 *
 * <p>The general rule a later wave should carry: a battle pass criterion must name a requirement
 * type whose handler is an {@code AbstractRequirementHandler} with a
 * {@code BattlePassRequirementContext.HANDLER} delegate, and the seven that have one are
 * {@code buy-shop-product}, {@code open-loot-box}, {@code awake-object},
 * {@code teleport-to-world}, {@code join-event}, {@code reborn} and {@code talk-with-npc} - plus
 * {@code complete-quest} and {@code go-to-point}, which can be read but which no registered
 * listener ever writes. The two that must never appear in a battle pass quest are
 * {@code resource} and {@code rebirth}.
 */
@Slf4j
public final class BssBattlePassShopProgressListener extends GuideShopRequirementListener {

    private final ConfigSupplier<BattlePassConfig> config;
    private final RequirementService requirementService;
    private final BssBattlePassProgression progression;

    /**
     * @param config            the platform's {@code simulator.battlePass} supplier
     * @param requirementService used only to ask what a requirement's threshold is, which for a
     *                          {@code buy-shop-product} is its own {@code quantity}
     * @param progression       the tier roll, called once per threshold crossing
     */
    public BssBattlePassShopProgressListener(ConfigSupplier<BattlePassConfig> config,
                                             RequirementService requirementService,
                                             BssBattlePassProgression progression) {
        this.config = Objects.requireNonNull(config, "config");
        this.requirementService = Objects.requireNonNull(requirementService, "requirementService");
        this.progression = Objects.requireNonNull(progression, "progression");
        // One delegate, added in the constructor rather than by an anonymous subclass at the
        // registration site. `AbstractRequirementListener.findDelegate` takes findFirst() over a
        // HashSet, so a second delegate would be a coin toss rather than a decision; and the
        // listener is useless without one - `supports(context)` is `findDelegate(..).isPresent()`
        // and `onCompleted` is `findDelegate(context).orElseThrow()`.
        this.addDelegate(new ShopProgressDelegate());
    }

    private final class ShopProgressDelegate
            implements AbstractRequirementListener.Delegate<GuideRequirementContext> {

        /**
         * Every configured battle pass requirement, across every category.
         *
         * <p>Not the rows already in {@code questProgress}, which is what the platform's own
         * delegate returns. The difference matters: a quest with no row yet would be invisible to
         * a row-driven list, so the first purchase of a season could never be the one that
         * completes a quest, and the award would come a purchase late. {@code onCompleted} then
         * narrows this by requirement type and by shop and product, both through the inherited
         * {@code supports(requirement, context)}, so returning everything is not a wide filter -
         * it is the input the filter was designed for.
         */
        @Override
        public Collection<Requirement> getRequirements(GuideRequirementContext context) {
            return BssBattlePassShopProgressListener.this.config.get().getQuestCategories().stream()
                    .flatMap(category -> category.getQuests().stream())
                    .map(BattlePassQuest::getRequirement)
                    .toList();
        }

        @Override
        public void addProgress(GuideRequirementContext context, Requirement requirement,
                                BigNumber count) {
            SimulatorPlayer player = context.getSimulatorPlayer();
            PlayerBattlePassStore store = player.getBattlePassStore();

            for (BattlePassQuestCategory category : BssBattlePassShopProgressListener.this.config.get().getQuestCategories()) {
                for (BattlePassQuest quest : category.getQuests()) {
                    // Matched by id, because the row key IS the configured requirement's id -
                    // `BattlePassRequirementContext.HANDLER.getCompleted` reads
                    // `store.getProgress(category.getId(), requirement.getId())` with the quest's own
                    // requirement. Two quests sharing a requirement id would share a row, and
                    // `BssBattlePassWiringTest.questRequirementIdsAreUniqueWithinTheirCategory`
                    // is what holds that shut.
                    if (!quest.getRequirement().getId().equals(requirement.getId())) {
                        continue;
                    }
                    this.record(player, store, category, quest, count);
                }
            }
        }

        /**
         * One quest's row, and the tier roll if this increment completed it.
         *
         * <p>Guarded rather than bare, because this runs inside {@code ShopService.buy}'s
         * {@code CompletableFuture} chain on the main thread: a throw here would abort the chain
         * that notifies the player the purchase succeeded, after the honey has already been taken.
         * The battle pass is not worth a player losing the confirmation for their purchase, so a
         * defect here is a log line naming the requirement and the amount.
         */
        private void record(SimulatorPlayer player, PlayerBattlePassStore store,
                            BattlePassQuestCategory category, BattlePassQuest quest,
                            BigNumber count) {
            try {
                String categoryId = category.getId();
                String requirementId = quest.getRequirement().getId();
                // .copy(), and it is load-bearing rather than tidy. PlayerBattlePassStore.addProgress
                // adds IN PLACE - `existing.add(value)` on the very BigNumber the table holds - so a
                // `before` that aliased the stored value would be mutated by the very line below it
                // and would then read as equal to `after`. The crossing test `before < required &&
                // after >= required` would be `25 < 25` on the increment that reached 25, so it
                // would never fire and no quest would ever pay. getProgress also answers
                // BigNumber.ZERO - a shared constant - for a row that does not exist yet, and
                // copy() keeps the comparison from ever handing that constant to addProgress's
                // in-place add. A test that bought until the store moved is what caught this; see
                // crossTheThreshold in BssBattlePassWiringTest.
                BigNumber before = store.getProgress(categoryId, requirementId).copy();

                store.addProgress(categoryId, requirementId, count);

                BigNumber required = BssBattlePassShopProgressListener.this.requirementService
                        .getRequired(new BattlePassRequirementContext(player, category, quest),
                                quest.getRequirement());
                BigNumber after = store.getProgress(categoryId, requirementId);
                if (before.compareTo(required) < 0 && after.compareTo(required) >= 0) {
                    int gained = BssBattlePassShopProgressListener.this.progression
                            .awardXp(player, quest.getXpReward());
                    log.debug("Battle pass quest '{}' completed for player {}: {} xp, {} tier(s) gained",
                            requirementId, player.getId(), quest.getXpReward(), gained);
                }
            } catch (RuntimeException e) {
                log.error("Battle pass progress for requirement '{}' (category '{}') was not recorded "
                                + "for player {}; the purchase itself is unaffected",
                        quest.getRequirement().getId(), category.getId(), player.getId(), e);
            }
        }
    }
}
