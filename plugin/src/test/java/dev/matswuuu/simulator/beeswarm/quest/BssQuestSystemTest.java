package dev.matswuuu.simulator.beeswarm.quest;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.resource.GameResourceFactory;
import dev.matswuuu.simulator.number.BigNumber;

import dev.matswuuu.simulator.quest.QuestData;
import dev.matswuuu.simulator.quest.QuestRequirementContext;
import dev.matswuuu.simulator.quest.QuestRequirementDelegateListener;
import dev.matswuuu.simulator.quest.QuestService;
import dev.matswuuu.simulator.quest.config.QuestBranchDefinition;
import dev.matswuuu.simulator.quest.config.QuestConfig;
import dev.matswuuu.simulator.quest.config.QuestDefinition;
import dev.matswuuu.simulator.quest.persistent.PlayerQuestStoreDocument;
import dev.matswuuu.simulator.reward.RewardService;
import dev.matswuuu.simulator.reward.config.Reward;
import dev.matswuuu.simulator.reward.config.StatReward;
import dev.matswuuu.simulator.reward.handler.player.StatRewardHandler;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.config.CompleteQuestRequirement;
import dev.matswuuu.simulator.requirement.config.OpenLootBoxRequirement;
import dev.matswuuu.simulator.requirement.config.Requirement;
import dev.matswuuu.simulator.requirement.config.ResourceRequirement;
import dev.matswuuu.simulator.requirement.handler.CompleteQuestRequirementHandler;
import dev.matswuuu.simulator.requirement.handler.OpenLootBoxRequirementHandler;
import dev.matswuuu.simulator.requirement.handler.ResourceRequirementHandler;
import dev.matswuuu.simulator.requirement.listener.OpenLootBoxRequirementListener;
import dev.matswuuu.simulator.requirement.listener.RequirementListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The quest system, established against the jar rather than against the monolith's class names.
 *
 * <h2>The finding this class exists to pin</h2>
 *
 * <p>The brief for this slice expected thirty-eight files to be ported and four to exist. Read with
 * {@code javap} against the resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} — Gradle's
 * cache entry {@code 3483859aa623931e419eed4f541dda97eabd28f9}, the build that added
 * {@code QuestService} to {@code SimulatorPlayerInitializer}'s constructor mid-session — the truth is
 * that <b>thirty-five of the thirty-eight named files are the platform's own subsystem</b>, and that
 * the brief's own list sums to thirty-seven: it names {@code data/QuestData} once, while the monolith
 * carries <b>two</b> {@code QuestData} classes — {@code quest/data/QuestData.java}, the persisted
 * quest with its {@code QuestState}, and {@code data/quest/QuestData.java}, the payload's read-only
 * view. Both are listed in {@link #theWholeFamilyStaysAbsentFromThisRepository()}, which is where the
 * thirty-eight comes from. The monolith also carries two {@code QuestService} classes and two
 * {@code QuestMenu} classes across its plugin and mod-ui modules; the mod-ui pair is client-side and
 * the {@code mod} module here is a twelve-line entrypoint, so neither is counted.
 *
 * <p>The platform ships, under {@code dev.matswuuu.simulator.quest}: {@code QuestService},
 * {@code QuestMenu}, {@code QuestData}, {@code PlayerQuestStore}, {@code QuestHudProvider},
 * {@code QuestCommand}, {@code ClaimQuestPayloadListener},
 * {@code PlayerFlexibleNpcInteractQuestEventListener}, {@code QuestRequirementContext},
 * {@code QuestRequirementDelegateListener}, the persistent pair
 * {@code PlayerQuestStoreDocument}/{@code QuestDocument}, and the whole of {@code quest.config}
 * ({@code QuestConfig}, {@code QuestBranchDefinition}, {@code QuestDefinition}, {@code NodeSettings},
 * {@code QuestMenuSettings}). {@code SimulatorModule} builds the service, the menu, the claim
 * listener and the HUD provider, registers {@code QuestCommand} and
 * {@code PlayerFlexibleNpcInteractQuestEventListener}, and runs {@code hudService.updateHud()} every
 * twenty ticks — which is the monolith's {@code QuestUpdateProgressScheduled}, already scheduled.
 *
 * <p>{@link #theWholeFamilyStaysAbsentFromThisRepository()} asserts that stays true, so a later slice
 * cannot reintroduce one of these by judgement. That is the same pin
 * {@code BssRewardSystemTest} carries for the reward family, and it is what makes "superseded" a fact
 * in this repository rather than an opinion in a report.
 *
 * <h2>The claim about {@code QuestRewardDefinition} in the brief is false</h2>
 *
 * <p>The brief stated that {@code dev.matswuuu.simulator.quest.config.reward.QuestRewardDefinition}
 * and {@code GameObjectRewardDefinition} "are in the resolved jar". Neither name exists. What exists is
 * {@code dev.matswuuu.simulator.reward.config.Reward} with {@code StatReward} and
 * {@code GameObjectReward} — a different package, and the reward slice's finding rather than this
 * one's. Nothing here depends on the difference, but a slice that went looking for those two names
 * would have spent its budget on them.
 *
 * <h2>What is real, proven, and what is not</h2>
 *
 * <p><b>Offered</b>, <b>progress advances</b> and <b>completes</b> are three links that work, and the
 * three tests below drive them through the platform's own {@link QuestService} against the
 * <b>shipped</b> {@code configs/quest.yml}: nothing is mocked, no stub stands in for the engine, and
 * the player is a real {@link BeeSwarmPlayer} holding a real {@code honey} resource — the same number
 * the shop spends.
 *
 * <p><b>Rewards is the link that is missing, and it is missing twice over.</b> No code path anywhere
 * in the resolved platform jar pays a quest reward: scanning every class that references
 * {@code RewardService} and calls {@code reward(} finds exactly four — {@code GuideService},
 * {@code RebirthService}, {@code TalentService} and {@code BattlePassRewardEventListener} — and none
 * of them is a quest. {@code QuestService} has no {@code complete}, {@code finish} or {@code turnIn}:
 * {@link #thePlatformStillHasNoQuestTurnInForThisRepositoryToPortOnto()} pins its whole surface.
 * {@code QuestData} has no state field at all, so there is nowhere for a completed-but-unclaimed flag
 * to live. The monolith's counterpart was {@code QuestService.finishQuest}, and nothing here stands in
 * its place.
 *
 * <p>That is deliberately <b>not</b> filled in by this slice, and the reason is worth recording. The
 * monolith's trigger was the player right-clicking a quest-giver NPC, and
 * {@code PlayerFlexibleNpcInteractQuestEventListener} already owns that event and opens the menu for
 * it — so a second listener here would answer <em>every</em> NPC click, not just a quest giver's. A
 * scheduled sweep would be a different product again: the monolith paid on a click, or on a timer only
 * for a player holding the {@code AUTO_QUEST} perk. And the platform is <em>actively</em> building
 * this subsystem — it added {@code QuestService} to the initializer's constructor during this very
 * session — so a game-side finisher racing an upstream one is how a reward gets paid twice. The
 * trigger is a design decision the owner owns. It is reported, not guessed.
 *
 * <p>And even with a turn-in, the shipped tree would pay nothing:
 * {@link #theShippedTreeGrantsNothingBecauseBothOfItsRewardsAreStatRewards()} — the reward slice
 * escalated {@code StatRewardHandler.reward} disassembling to {@code 0: return}, and two of the six
 * affected rows are in {@code quest.yml}.
 *
 * <h2>The progress store got a writer during this session, and three files still said it had not</h2>
 *
 * <p>{@link #aProgressIncrementedRequirementNowMovesAQuest()} is the test for that, and it is the most
 * consequential change in this slice. {@code SimulatorModule.preInit()} builds
 * {@code new QuestRequirementDelegateListener()} and hands it to six listeners —
 * {@code GuideShopRequirementListener}, {@code OpenLootBoxRequirementListener},
 * {@code GuideAwakeRequirementListener}, {@code TeleportToWorldRequirementListener},
 * {@code JoinEventRequirementListener} and {@code RebornRequirementListener} — while also registering
 * {@code QuestRequirementContext.HANDLER} as the delegate of six handlers. So the eleven
 * progress-incremented requirement types are no longer inert for a quest: a pay site that calls
 * {@code RequirementService.callListeners} credits quest progress.
 *
 * <p>{@code CollectionProgressBridge}'s class comment, {@code CollectionProgressBridgeTest}'s class
 * comment and {@code configs/quest.yml}'s header all asserted the opposite — that there was no
 * {@code QuestRequirementDelegateListener} and that nothing anywhere wrote
 * {@code QuestData.requirementsProgress}. All three are corrected by this slice. The corrections do
 * not change a single assertion; they remove a claim that is no longer true.
 *
 * <h2>One requirement type is still a trap, and the monolith's own tree leaned on it</h2>
 *
 * <p>{@link #aCompleteQuestRequirementStillHasNoProducer()} is a {@code COMPLETE_QUEST} requirement
 * <em>inside a quest</em>, and it cannot be satisfied — no registered listener produces it, so
 * {@code QuestData.requirementsProgress} never gains its id and {@code getCompleted} answers
 * {@code BigNumber.ZERO} forever. Note what {@code CompleteQuestRequirementHandler} does and does not
 * do: it overrides {@code getRequired} and {@code getDescription} only, and inherits
 * {@code getCompleted} from {@code AbstractRequirementHandler}, which reads whichever store the
 * <em>context</em> names — so in a {@link QuestRequirementContext} it reads
 * {@code requirementsProgress}, which only a listener writes, and there is no
 * {@code CompleteQuestRequirementListener} anywhere in the jar. The handler being registered is not
 * the producer.
 *
 * <p>Of the monolith's twenty-six {@code QuestRequirement} values, exactly <b>two</b> have any
 * platform expression at all: {@code MAKE_HONEY}, as {@code type: resource} naming
 * {@link CollectionProgressBridge#HONEY_EARNED_RESOURCE} (Wave 2), and {@code COMPLETE_QUEST}, which
 * is the trap above. The other twenty-four — every {@code COLLECT_*_POLLEN}, {@code COLLECT_GOO},
 * {@code DESTROY_SPROUT}, {@code DISCOVER_BEE_TYPE}, {@code COLLECT_ABILITY},
 * {@code RAISE_BEE_LEVEL}, {@code USE_ITEM}, {@code CRAFT_ITEM}, {@code EQUIP_ITEM},
 * {@code FEED_TREAT_TO_BEE}, {@code LOG_IN}, {@code PLAYTIME}, {@code ADD_BATTLEPOINT},
 * {@code REACH_ANT_CHALLENGE_SCORE}, {@code KILL_MOB} and {@code DEFEAT_BOSS} — have no
 * {@code dev.matswuuu.simulator.requirement.config.Requirement} subtype, because the platform
 * declares thirteen and every one is named for a platform subsystem rather than for a bee. This is not
 * a gap code here could close: a {@code Requirement} is a {@code @JsonSubTypes} entry of the
 * platform's abstract base, and a {@code CollectRedPollenRequirement} declared in this plugin would
 * be a class the platform's own Jackson never names.
 *
 * <p>It is also why the monolith's quest tree was not transcribed. Its nine
 * {@code configs/beeswarm/quest/*.yml} files hold sixty-one quest nodes and use exactly five
 * requirement kinds between them — {@code COLLECT_ABILITY}, {@code COLLECT_ANY_POLLEN_FROM_FIELD},
 * {@code FEED_TREAT_TO_BEE}, {@code KILL_MOB} and {@code RAISE_BEE_LEVEL} — and <b>none of the five
 * is expressible</b> here. Porting them would have produced a tree whose every node is permanently
 * incomplete: the silent-failure class this repository has been bitten by four times over. The tree
 * stays deferred, and {@code configs/quest.yml} keeps its two-node shape.
 *
 * <h2>The question the brief asked about {@code challenge/ant}</h2>
 *
 * <p>A quest does not unlock the ant challenge; the link runs the other way. The monolith's only
 * connection is {@code AntChallengeEndRewardEventListener} firing
 * {@code UserCompleteTaskEvent(REACH_ANT_CHALLENGE_SCORE, score)}, feeding <em>into</em> the quest
 * system's counters. So the ant challenge is a producer the ant family will need, not a feature a quest
 * gates — and {@code REACH_ANT_CHALLENGE_SCORE} is one of the twenty-four with no platform
 * {@code Requirement}, so when the ant family lands it will have to drive a cumulative counter
 * resource on the {@link CollectionProgressBridge} pattern rather than a listener. Slice 37 refused
 * {@code challenge/ant} for want of a quest-progress notion; the notion exists, and it is not a gate.
 *
 * <h2>No stat fixture, deliberately</h2>
 *
 * <p>Nothing here reads a composed stat, so {@code BssTestConfigs.withRealStats} is not called — the
 * same reason {@code BssRewardSystemTest} gives, and the same {@code BigNumber.ZERO} trap it names.
 * {@code StatNormalizerClampTest} is the canary for that.
 */
class BssQuestSystemTest {

    private static final UUID PLAYER_ID = new UUID(51, 52);

    /** The branch and the two nodes {@code configs/quest.yml} ships. Read from the file, not invented. */
    private static final String BRANCH = "apiary";
    private static final String FIRST = "first-pollen";
    private static final String SECOND = "apiary-novice";

    private RequirementService requirements;
    private QuestService quests;
    private BeeSwarmPlayer player;

    @BeforeEach
    void setUp() {
        // The platform's real handler over a real GameObjectService holding the SHIPPED resource
        // catalogue. ResourceRequirementHandler takes that service for its getDescription and reads
        // the player for getCompleted, so nothing here stands in for the engine.
        GameObjectService gameObjects = new GameObjectService();
        gameObjects.registerFactory(new GameResourceFactory());
        gameObjects.registerConfig(BssTestConfigs.resourceConfig());

        this.requirements = new RequirementService();
        this.requirements.registerHandler(new ResourceRequirementHandler(gameObjects));

        // SimulatorModule's own quest wiring for the progress-incremented path, reproduced because
        // no unit test performs it: the listener carries the quest's progress writer and the handler
        // carries the quest's reader. See aProgressIncrementedRequirementNowMovesAQuest for what it
        // is worth, and the class comment for why it is worth it only as of this session's build.
        // `this.requirements` is passed rather than nothing because the platform's
        // `OpenLootBoxRequirementListener` gained a `RequirementService` constructor parameter in
        // `dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT` build 1028 (verified with `javap` against
        // three cached jars of it: 3483859a and two later ones declare a no-arg constructor and the
        // newest declares `OpenLootBoxRequirementListener(RequirementService)`). Nothing else in this
        // repository names the class, so this line is the whole of the adaptation — and it is the
        // adaptation the platform's own wiring would make, since the listener has to be registered on
        // the very service it is being given.
        OpenLootBoxRequirementListener listener =
                new OpenLootBoxRequirementListener(this.requirements);
        listener.addDelegate(new QuestRequirementDelegateListener());
        this.requirements.registerListener(listener);
        OpenLootBoxRequirementHandler lootBox = new OpenLootBoxRequirementHandler(null);
        lootBox.addDelegate(QuestRequirementContext.HANDLER);
        this.requirements.registerHandler(lootBox);

        this.quests = new QuestService(this.requirements, fixed(questConfig()));
        this.player = BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
    }

    // ------------------------------------------------------------------ offered, progress, completes

    /**
     * The acceptance claim, and the only one in this family that could have been written: a quest on
     * the shipped branch is offered, sits uncompleted while the player holds no honey, and completes
     * the moment the {@code honey} resource crosses the threshold {@code quest.yml} declares.
     *
     * <p>Every collaborator is the platform's own and the config is the <b>shipped</b> one, bound
     * through the same {@code ConfigurationService} {@code BaseConfigModule.init()} builds. The second
     * claim is what makes this a test rather than a demo: {@code claim} is the only entry point the
     * platform has, and it is idempotent by <em>refusing</em> — {@code ALREADY_ACCEPTED} — rather
     * than by replacing the store entry, so a re-offer cannot quietly reset a player's progress.
     */
    @Test
    void aShippedQuestIsOfferedThenCompletesWhenTheHoneyItAsksForIsHeld() {
        assertEquals(Set.of(BeeSwarmPlayer.HONEY_RESOURCE), shippedResourceNames(),
                "quest.yml names a resource this test knows nothing about, so the honey assertions "
                        + "below would pass for the wrong reason");
        assertEquals(QuestService.ClaimResult.ACCEPTED, claim(FIRST),
                "the shipped branch refused to offer its own first quest");

        QuestData first = quest(FIRST);
        assertFalse(this.quests.isCompleted(this.player, first),
                "a player holding no honey is not finished");

        // Just below the threshold, then exactly on it. 10 is the value quest.yml writes for
        // first-pollen. One collection pays 10 honey in
        // CollectionProgressBridgeTest.enoughHoneyCompletesTheRequirementRatherThanOnlyAdvancingIt,
        // so "not finished, then finished" is a claim about the boundary rather than about honey
        // arriving at all — which is the distinction a resource-reading requirement can blur.
        BssTestConfigs.withBalance(this.player, 9.0);
        assertFalse(this.quests.isCompleted(this.player, first),
                "nine of the ten honey the node asks for completed it, so the requirement is not "
                        + "reading quest.yml's value");
        BssTestConfigs.withBalance(this.player, 10.0);
        assertTrue(this.quests.isCompleted(this.player, first),
                "the player holds exactly the honey the shipped node asks for and the quest is still "
                        + "incomplete, so nothing is reading the resource");

        assertEquals(QuestService.ClaimResult.ALREADY_ACCEPTED, claim(FIRST),
                "a second offer must not replace the accepted quest, or a player's progress could be "
                        + "reset by opening the menu twice");
        assertTrue(this.quests.isCompleted(this.player, quest(FIRST)),
                "and the progress it had must have survived the second offer");
    }

    /**
     * The {@code parents} edge, which {@code configs/quest.yml} says of its own second node that it
     * exists so that "a one-node branch would leave that field unexercised by anything shipped".
     *
     * <p>That was true when the file was written and this test closes it. {@code
     * QuestService.areParentsCompleted} needs a parent to be both <em>accepted</em> and
     * <em>complete</em>, and those are two separate refusals with the same result value — so an
     * assertion that only watched "refused while locked" would pass on an engine that never checked
     * either condition.
     */
    @Test
    void aChildQuestIsRefusedUntilItsParentIsAcceptedAndComplete() {
        assertEquals(QuestService.ClaimResult.PARENT_INCOMPLETE, claim(SECOND),
                "the child was offered before its parent was even accepted");

        assertEquals(QuestService.ClaimResult.ACCEPTED, claim(FIRST));
        assertEquals(QuestService.ClaimResult.PARENT_INCOMPLETE, claim(SECOND),
                "the parent is accepted but incomplete, and that must not open the child");

        BssTestConfigs.withBalance(this.player, 10.0);
        assertTrue(this.quests.isCompleted(this.player, quest(FIRST)));
        assertEquals(QuestService.ClaimResult.ACCEPTED, claim(SECOND),
                "the parent is complete, so the child must now be offered");
    }

    // ------------------------------------------------------------------ the newly closed platform gap

    /**
     * The claim this slice corrects: {@code QuestData.requirementsProgress} has a writer.
     *
     * <p>{@code OpenLootBoxRequirementListener} is the shortest path to it because the platform's own
     * {@code LootBoxService} is the pay site — {@code javap -c} on it shows a
     * {@code callListeners(..., OpenLootBoxRequirement.class, ...)} carrying a {@code "lootBoxId"} and
     * a {@code "count"}, and this test reproduces exactly that call, so it is the platform's own
     * production shape rather than an invented one.
     *
     * <p>The wiring mirrors {@code SimulatorModule}'s anonymous subclass of the same listener: {@code
     * addDelegate(new QuestRequirementDelegateListener())} on the listener and {@code
     * addDelegate(QuestRequirementContext.HANDLER)} on the handler. The synthetic config is needed
     * because {@code quest.yml} ships no loot-box requirement — and that is itself part of the
     * finding, since before this session no such requirement could have worked at all.
     *
     * <p>{@code OpenLootBoxRequirementHandler} takes a {@code LootBoxService} and {@code null} is
     * passed because it is used only by {@code getDescription}, which this path never reaches: {@code
     * getRequired} is {@code count} and {@code getCompleted} comes from the delegate.
     */
    @Test
    void aProgressIncrementedRequirementNowMovesAQuest() {
        QuestService engine = new QuestService(this.requirements, fixed(lootBoxConfig()));
        assertEquals(QuestService.ClaimResult.ACCEPTED, engine.claim(this.player, BRANCH, "loot-box"),
                "the synthetic branch refused its own quest");

        QuestData data = this.player.getQuestStore().getQuest("loot-box").orElseThrow();
        QuestRequirementContext context = new QuestRequirementContext(this.player, data);
        Requirement requirement = data.getRequirements().iterator().next();
        assertFalse(engine.isCompleted(this.player, data), "nothing has opened the loot box yet");

        this.requirements.callListeners(context, OpenLootBoxRequirement.class,
                new RequirementListener.Context(Map.of(
                        OpenLootBoxRequirement.LOOT_BOX_ID, "silver-lootbox",
                        OpenLootBoxRequirement.COUNT, new BigNumber(3))));

        assertEquals(3.0, this.requirements.getCompleted(context, requirement).toDouble(),
                "the platform's own listener and delegate did not credit the quest's progress store, "
                        + "so a progress-incremented requirement is still inert for a quest");
        assertTrue(engine.isCompleted(this.player, data),
                "the requirement is met and the quest is still not complete, so nothing is reading "
                        + "the store");
        assertEquals(3.0, data.getRequirementsProgress().get(requirement.getId()).toDouble(),
                "the progress is in QuestData, which is what PlayerQuestStoreDocument persists");
    }

    /**
     * The trap the corrected javadoc must not talk past: a {@code COMPLETE_QUEST} requirement
     * <em>inside a quest</em> cannot be satisfied.
     *
     * <p>{@link CompleteQuestRequirementHandler} is registered, and this {@link QuestService} is
     * handed to it, and it still cannot move — see the class comment for why. The
     * {@code callListeners} below is therefore a no-op, and the test says so. If a producer is ever
     * registered this fails, which is the correct direction for it to fail.
     */
    @Test
    void aCompleteQuestRequirementStillHasNoProducer() {
        CompleteQuestRequirementHandler handler = new CompleteQuestRequirementHandler(this.quests);
        handler.addDelegate(QuestRequirementContext.HANDLER);
        this.requirements.registerHandler(handler);

        CompleteQuestRequirement requirement = new CompleteQuestRequirement();
        requirement.setId("complete-a-quest");
        requirement.setBranchId(BRANCH);
        requirement.setQuantity(1);

        QuestData data = new QuestData();
        data.setId("needs-a-completed-quest");
        // The setter, not the getter: getRequirements() is the HasRequirements Set view over a map
        // with no getter of its own. This is the call QuestService.normalizeQuests makes.
        data.setRequirements(Map.of(requirement.getId(), requirement));
        QuestRequirementContext context = new QuestRequirementContext(this.player, data);

        this.requirements.callListeners(context, CompleteQuestRequirement.class,
                new RequirementListener.Context(Map.of()));

        assertEquals(0.0, this.requirements.getCompleted(context, requirement).toDouble(),
                "a complete-quest requirement inside a quest moved. Either a producer has been "
                        + "registered for it - in which case a tree can name it - or the handler "
                        + "started reading the quest store itself, and this slice's claim that the "
                        + "requirement has no producer is out of date");
        assertFalse(this.quests.isCompleted(this.player, data),
                "so a quest asking for one completed quest is permanently incomplete, which is why "
                        + "quest.yml ships none");
    }

    // ------------------------------------------------------------------ the missing links

    /**
     * What a quest pays today: nothing, for a reason in the shipped file and a reason in the
     * platform.
     *
     * <p>The file half is asserted here: both rewards on the shipped tree are {@code StatReward}s,
     * and {@code StatRewardHandler} — the only handler the platform registers for them — has a
     * {@code reward} body of {@code 0: return}. It binds, validates, is described correctly by its
     * {@code getDescription}, and grants nothing. The reward slice escalated that against the two rows
     * in {@code battlePass.yml} and the two in {@code rebirth.yml}; these two are the rest of the six.
     *
     * <p>The dispatch half is asserted with the platform's own {@code RewardService}, so this is not
     * only a statement about types: {@code findHandler} really does resolve each shipped reward to a
     * handler, and the handler it resolves to is the no-op. The body itself is not observed, because
     * observing it needs real registered stats and {@code StatService.registerStats} installs a
     * JVM-wide normaliser — the repo's one {@code BigNumber.ZERO} trap. {@code javap} is where the
     * reward slice read it, and {@code StatNormalizerClampTest} is the canary for the trap.
     */
    @Test
    void theShippedTreeGrantsNothingBecauseBothOfItsRewardsAreStatRewards() {
        List<Reward> rewards = shippedRewards();
        assertEquals(2, rewards.size(), "quest.yml's reward count changed, so this slice's report "
                + "about how many of the six no-op stat rewards live here is stale");

        RewardService service = new RewardService();
        service.registerHandler(new StatRewardHandler());
        for (Reward reward : rewards) {
            assertInstanceOf(StatReward.class, reward,
                    "quest.yml grants a " + reward.getClass().getSimpleName() + ", which the "
                            + "platform's GameObjectRewardHandler could actually pay. This slice's "
                            + "claim that the shipped tree pays nothing is then wrong — and the fix "
                            + "is a config change, not this test");
            StatReward statReward = (StatReward) reward;
            assertNotNull(statReward.getStat(),
                    "a stat reward with no stat renders and pays nothing without naming which");
            assertEquals(StatRewardHandler.class, service.findHandler(this.player, reward).getClass(),
                    "the platform resolves a `type: stat` reward to the handler whose reward body is "
                            + "`0: return`, so the shipped tree renders its rewards and pays none");
        }
    }

    /**
     * The turn-in does not exist, and that is a statement about the platform's surface rather than
     * about this repository.
     *
     * <p>Pinned by name so the failure says what to look for: if a later platform build adds a
     * completion entry point, this slice's "missing link" report is out of date and someone should
     * decide whether the monolith's {@code finishQuest} behaviour belongs in this plugin or arrives
     * with the platform. It is deliberately <b>not</b> a refusal to write one — the class comment says
     * why the trigger is the owner's decision.
     */
    @Test
    void thePlatformStillHasNoQuestTurnInForThisRepositoryToPortOnto() {
        List<String> methods = Arrays.stream(QuestService.class.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .map(Method::getName)
                .distinct()
                .sorted()
                .toList();

        // `getQuestBranchByQuestId` joined this list in platform build 1028, alongside the
        // OpenLootBoxRequirementListener constructor change above - verified by javap against the
        // resolved jar, and the two are the same supersede. It is a READER (a branch lookup by id) and
        // not a completion entry point, so the claim this test exists for is unchanged: nothing here
        // finishes a quest, hands out its reward, or writes its progress. Adding the name is a
        // supersede accommodation, not a relaxation - remove it and this fails again the next time the
        // platform grows a method, which is the arrangement the test was written for.
        assertEquals(List.of("claim", "getMenuSettings", "getQuestBranchByQuestId",
                        "getQuestBranchDefinition", "getQuestBranches", "getQuestDefinition",
                        "isBranchAvailable", "isCompleted", "normalizeQuests",
                        "requireQuestBranchDefinition", "requireQuestDefinition"),
                methods,
                "QuestService's public surface changed. If a completion entry point appeared, the "
                        + "turn-in this slice reported as missing is no longer missing, and writing "
                        + "one here on top of the platform's would pay a reward twice: " + methods);
    }

    /**
     * The store is the platform's, and what survives a relog is <em>not</em> everything a quest
     * needs — which is why {@code SimulatorPlayerInitializer} takes a {@code QuestService}.
     *
     * <p>{@code PlayerQuestStoreDocument} persists an id and a {@code requirementsProgress} map and
     * nothing else. The requirement <em>set</em> is not in it: it comes from {@code QuestConfig},
     * re-applied on login by {@code QuestService.normalizeQuests}. So the honest shape of this is
     * three claims, in this order, and each is stronger than "the round trip works":
     *
     * <ul>
     *   <li><b>The progress number survives.</b> The loot-box quest carries a real
     *       {@code requirementsProgress} of 3, because a {@code resource} requirement is derived and
     *       stores nothing — so reading an empty map back would have proved nothing.</li>
     *   <li><b>The quest is NOT complete straight out of the document.</b> A reloaded
     *       {@code QuestData} has no requirements, and {@code QuestService.isCompleted} answers
     *       {@code false} for an empty set before it looks at a single resource. This is the
     *       assertion a naive round-trip test gets wrong, and it is the reason the initializer needs
     *       the service.</li>
     *   <li><b>{@code normalizeQuests} puts it back.</b> The platform's own login step re-applies
     *       every stored quest's definition, and the progress number is still there beside it.</li>
     * </ul>
     */
    @Test
    void theProgressSurvivesTheDocumentAndTheDefinitionsComeBackFromTheConfigOnLogin() {
        // A quest whose completion lives in the store, so the document has something to lose.
        QuestService engine = new QuestService(this.requirements, fixed(lootBoxConfig()));
        assertEquals(QuestService.ClaimResult.ACCEPTED, engine.claim(this.player, BRANCH, "loot-box"));
        QuestData stored = this.player.getQuestStore().getQuest("loot-box").orElseThrow();
        Requirement lootBox = stored.getRequirements().iterator().next();
        this.requirements.callListeners(new QuestRequirementContext(this.player, stored),
                OpenLootBoxRequirement.class,
                new RequirementListener.Context(Map.of(
                        OpenLootBoxRequirement.LOOT_BOX_ID, "silver-lootbox",
                        OpenLootBoxRequirement.COUNT, new BigNumber(3))));

        // And a quest whose completion is derived, so the document has nothing at all for it.
        assertEquals(QuestService.ClaimResult.ACCEPTED, claim(FIRST));
        BssTestConfigs.withBalance(this.player, 10.0);
        assertTrue(this.quests.isCompleted(this.player, quest(FIRST)));

        PlayerQuestStoreDocument document =
                PlayerQuestStoreDocument.from(this.player.getQuestStore());
        this.player.setQuestStore(PlayerQuestStoreDocument.to(document));

        assertEquals(Set.of(FIRST, "loot-box"), this.player.getQuestStore().getQuests().keySet());
        assertEquals(3.0, this.player.getQuestStore().getQuest("loot-box").orElseThrow()
                        .getRequirementsProgress().get(lootBox.getId()).toDouble(),
                "the progress number did not survive the document, so a quest's accumulated "
                        + "progress is lost on every relog");
        assertFalse(this.quests.isCompleted(this.player, quest(FIRST)),
                "a quest read straight out of its document is already complete, but its requirement "
                        + "set is not in the document at all - QuestService.isCompleted answers false "
                        + "for an empty set. If this passes, QuestDocument grew a requirements field "
                        + "and normalizeQuests may no longer be the only way a quest comes back");

        // The platform's own login step. Nothing in this repository calls it - SimulatorPlayerInitializer
        // does, which is why that class takes a QuestService - so without it a reloaded player has a
        // store full of permanently incomplete quests.
        this.quests.normalizeQuests(this.player);
        assertTrue(this.quests.isCompleted(this.player, quest(FIRST)),
                "normalizeQuests did not re-apply the config's requirements, so a reloaded player's "
                        + "quests can never complete");
        assertEquals(3.0, this.player.getQuestStore().getQuest("loot-box").orElseThrow()
                        .getRequirementsProgress().get(lootBox.getId()).toDouble(),
                "and it dropped the accumulated progress while doing so");
    }

    // ------------------------------------------------------------------ the family this slice refused

    /**
     * Thirty-five of the monolith's thirty-seven quest classes are the platform's subsystem and are
     * deliberately not here.
     *
     * <p>The two that are neither ported nor superseded are {@code CompleteQuestCommand} — an admin
     * {@code /quest complete <player> <quest>} whose whole body is a loop over a quest's
     * requirements, calling a {@code completeQuest} the platform has no equivalent of — and {@code
     * UserEndQuestEvent}, a Bukkit event whose only subscriber in the monolith was
     * {@code GamePlayerEndQuestListener}, whose only body is a switch on two quest names granting two
     * certain eggs plus the {@code COMPLETE_QUEST} task event. Both depend on the turn-in this slice
     * reports as missing, so porting either would be porting a call to nothing.
     *
     * <p>The monolith's two {@code QuestData} classes are counted once, as is its single
     * plugin-side {@code QuestService}: {@code quest/data/QuestData.java} is the persisted quest with
     * its {@code QuestState}, {@code data/quest/QuestData.java} is the payload's read-only view, and
     * {@code mod-ui/.../QuestService.java} and {@code mod-ui/.../QuestMenu.java} are client-side and
     * the {@code mod} module here is a twelve-line entrypoint. The platform's {@code QuestData} is
     * the persisted quest with {@code QuestState} dropped, because the platform derives completion
     * instead of storing it — see the class comment on the missing turn-in.
     */
    @Test
    void theWholeFamilyStaysAbsentFromThisRepository() {
        List<String> absent = List.of(
                // data
                "dev/matswuuu/simulator/beeswarm/quest/data/QuestData.java",
                "dev/matswuuu/simulator/beeswarm/quest/data/QuestMap.java",
                "dev/matswuuu/simulator/beeswarm/quest/data/QuestState.java",
                "dev/matswuuu/simulator/beeswarm/data/quest/QuestData.java",
                "dev/matswuuu/simulator/beeswarm/data/quest/QuestRequirement.java",
                // service
                "dev/matswuuu/simulator/beeswarm/quest/QuestService.java",
                "dev/matswuuu/simulator/beeswarm/quest/QuestMenu.java",
                "dev/matswuuu/simulator/beeswarm/quest/QuestUpdateProgressScheduled.java",
                // configuration
                "dev/matswuuu/simulator/beeswarm/quest/configuration/QuestConfiguration.java",
                "dev/matswuuu/simulator/beeswarm/quest/configuration/QuestGiver.java",
                "dev/matswuuu/simulator/beeswarm/quest/configuration/DefaultQuestGiver.java",
                "dev/matswuuu/simulator/beeswarm/quest/configuration/RandomQuestGiver.java",
                "dev/matswuuu/simulator/beeswarm/quest/configuration/SequencedQuestGiver.java",
                // provider
                "dev/matswuuu/simulator/beeswarm/quest/provider/QuestProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/DefaultQuestProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/RandomQuestProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/SequencedQuestProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/progress/QuestProgressProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/progress/"
                        + "DiscoverBeeTypeQuestProgressProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/progress/"
                        + "RaiseBeeLevelQuestProgressProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/requirement/"
                        + "QuestRequirementProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/requirement/"
                        + "AbilityQuestRequirementProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/requirement/"
                        + "DiscoverBeeTypeQuestRequirementProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/requirement/"
                        + "FieldPollenQuestRequirementProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/requirement/"
                        + "GooQuestRequirementProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/requirement/"
                        + "PollenQuestRequirementProvider.java",
                "dev/matswuuu/simulator/beeswarm/quest/provider/requirement/"
                        + "SproutQuestRequirementProvider.java",
                // listener
                "dev/matswuuu/simulator/beeswarm/quest/listener/"
                        + "BeeSwarmModLoadedQuestEventListener.java",
                "dev/matswuuu/simulator/beeswarm/quest/listener/GamePlayerEndQuestListener.java",
                "dev/matswuuu/simulator/beeswarm/quest/listener/"
                        + "PlayerRightClickNpcQuestEventListener.java",
                "dev/matswuuu/simulator/beeswarm/event/user/task/quest/UserEndQuestEvent.java",
                // command
                "dev/matswuuu/simulator/beeswarm/quest/command/QuestCommand.java",
                "dev/matswuuu/simulator/beeswarm/quest/command/CompleteQuestCommand.java",
                "dev/matswuuu/simulator/beeswarm/quest/command/OpenQuestScreenCommand.java",
                // payload
                "dev/matswuuu/simulator/beeswarm/quest/payload/AddQuestPayload.java",
                "dev/matswuuu/simulator/beeswarm/quest/payload/QuestMenuOpenPayload.java",
                "dev/matswuuu/simulator/beeswarm/quest/payload/RemoveQuestPayload.java",
                "dev/matswuuu/simulator/beeswarm/quest/payload/UpdateQuestPayload.java");

        assertEquals(38, absent.size(),
                "the brief called this family 38 files and its own list sums to 37, because it "
                        + "names data/QuestData once while the monolith has two - the persisted "
                        + "quest/data/QuestData.java with its QuestState, and the payload's "
                        + "data/quest/QuestData.java. Both are listed above. If this count moved, "
                        + "this slice's report disagrees with this list");
        for (String path : absent) {
            assertFalse(Files.exists(mainSources().resolve(path)),
                    path + " is one of the monolith's quest classes and is deliberately not ported: "
                            + "the platform's dev.matswuuu.simulator.quest owns that job. The two with "
                            + "no platform equivalent are CompleteQuestCommand and "
                            + "UserEndQuestEvent, and both are waiting on a quest turn-in that does "
                            + "not exist — see the class comment.");
        }
    }

    // ------------------------------------------------------------------ fixtures

    private QuestService.ClaimResult claim(String questId) {
        return this.quests.claim(this.player, BRANCH, questId);
    }

    private QuestData quest(String questId) {
        return this.player.getQuestStore().getQuest(questId).orElseThrow(
                () -> new AssertionError("the quest was offered but is not in the store: " + questId));
    }

    /** Every resource name the shipped tree names, across both nodes. */
    private Set<String> shippedResourceNames() {
        Set<String> names = new LinkedHashSet<>();
        for (QuestDefinition quest : questConfig().getBranches().stream()
                .flatMap(branch -> branch.getQuests().stream()).toList()) {
            for (Requirement requirement : quest.getRequirements()) {
                names.add(((ResourceRequirement) requirement).getResourceName());
            }
        }
        return names;
    }

    /** Every reward the shipped tree grants, in declaration order. */
    private List<Reward> shippedRewards() {
        List<Reward> rewards = new ArrayList<>();
        questConfig().getBranches().stream()
                .flatMap(branch -> branch.getQuests().stream())
                .forEach(quest -> rewards.addAll(quest.getRewards()));
        return rewards;
    }

    /** The shipped {@code configs/quest.yml}, bound the way {@code BaseConfigModule.init()} binds it. */
    private static QuestConfig questConfig() {
        return supplier(QuestConfig.class, "simulator.quest").get();
    }

    /**
     * A branch holding one quest whose single requirement is a loot box, because {@code quest.yml}
     * ships none and that is part of what the test above is about.
     *
     * <p>{@code nodeSettings} is left null on purpose. It is {@code @NotNull} with {@code @Size(2, 2)}
     * and it is a boot blocker when a shipped file omits it ({@code bab6c914}) — but it is read only
     * by {@code QuestMenu}, which {@code claim} and {@code isCompleted} never call, so setting it here
     * would be asserting a menu invariant in a test about the engine.
     */
    private static QuestConfig lootBoxConfig() {
        OpenLootBoxRequirement requirement = new OpenLootBoxRequirement();
        requirement.setId("silver-loot-box-requirement");
        requirement.setLootBoxId("silver-lootbox");
        requirement.setCount(new BigNumber(3));

        QuestDefinition quest = new QuestDefinition();
        quest.setId("loot-box");
        quest.setDisplayName("a loot box");
        quest.setRequirements(Set.of(requirement));

        QuestBranchDefinition branch = new QuestBranchDefinition();
        branch.setId(BRANCH);
        branch.setDisplayName("apiary");
        branch.setQuests(List.of(quest));

        QuestConfig config = new QuestConfig();
        config.setBranches(List.of(branch));
        return config;
    }

    /**
     * A supplier over one instance, because {@code QuestService} only ever calls {@code get()} and the
     * synthetic config above is not reloadable.
     */
    private static <T> ConfigSupplier<T> fixed(T value) {
        return new ConfigSupplier<>() {
            @Override
            public T get() {
                return value;
            }

            @Override
            public void onReload(Consumer<T> onReload, Consumer<T> onError) {
                throw new UnsupportedOperationException("a fixed supplier has nothing to reload");
            }
        };
    }

    /** A bound config supplier for one shipped prefix, built the way {@code BaseConfigModule.init()} builds one. */
    private static <T> ConfigSupplier<T> supplier(Class<T> configClass, String prefix) {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        ConfigurationService service = new ConfigurationService(
                ConfigResourcesTest.platformConfigMapper(), registry);
        service.registerProvider(new ClasspathConfigProvider("configs", registry));
        service.setProfiles("dev");
        ConfigSupplier<T> supplier = service.registerConfig(configClass, prefix);
        service.reload();
        return supplier;
    }

    /** module-relative rather than cwd-relative, because the tests run from :plugin. */
    private static Path mainSources() {
        return Path.of("src", "main", "java");
    }
}