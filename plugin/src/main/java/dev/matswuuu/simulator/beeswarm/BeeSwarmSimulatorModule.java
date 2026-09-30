package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorModule;
import dev.matswuuu.simulator.beeswarm.ability.AbilityService;
import dev.matswuuu.simulator.beeswarm.badge.BssBadgeService;
import dev.matswuuu.simulator.beeswarm.battlepass.BssBattlePassProgression;
import dev.matswuuu.simulator.beeswarm.battlepass.BssBattlePassShopProgressListener;
import dev.matswuuu.simulator.beeswarm.bee.ServerBeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.UnportedBeeGatherAmount;
import dev.matswuuu.simulator.beeswarm.bee.UnportedBeeProduction;
import dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.bee.handler.ServerBeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.item.ArmorItemFactory;
import dev.matswuuu.simulator.beeswarm.item.AmuletItemFactory;
import dev.matswuuu.simulator.beeswarm.item.BssAmulet;
import dev.matswuuu.simulator.beeswarm.item.BssArmor;
import dev.matswuuu.simulator.beeswarm.item.BssEquipment;
import dev.matswuuu.simulator.beeswarm.item.BssTool;
import dev.matswuuu.simulator.beeswarm.item.ToolItemFactory;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssAmuletDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssArmorDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument;
import dev.matswuuu.simulator.beeswarm.perk.BssPerkDonateProcessor;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerFactory;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInitializer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge;
import dev.matswuuu.simulator.beeswarm.quest.StatisticLeaderboardWriter;
import dev.matswuuu.simulator.beeswarm.shop.BssShopHandler;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.SimulatorPlayerFactory;
import dev.matswuuu.simulator.player.SimulatorPlayerInitializer;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.statistic.IPlayerStatisticService;
import tools.jackson.databind.ObjectMapper;

import java.util.Objects;
import java.util.Random;
import java.util.UUID;

/**
 * The composition root. Everything the game owns is wired here and in
 * {@link #registerBeans()}, by hand — there is no DI framework in this project.
 *
 * <p>{@link SimulatorModule} does the platform-generic half of the wiring in
 * {@link #preInit()}, {@link #registerBeans()}, {@link #postInit()} and the three
 * {@code register*} hooks; this subclass supplies only what is beeswarm's.
 */
public class BeeSwarmSimulatorModule extends SimulatorModule<BeeSwarmConfigModule> {

    /**
     * Assigned in {@link #registerBeans()} and read by {@link #getPlayerInitializer()}. Not final
     * and not set in the constructor because nothing may be built before {@code registerBeans()} —
     * see the three overrides below for which hook runs when.
     */
    private GameServices gameServices;

    /**
     * {@link #getPlayerService()}'s return value, kept under its concrete type.
     *
     * <p>{@code SimulatorModule.playerService} is declared {@code SimulatorPlayerService<?>}, and
     * {@code addItem} is the one method a shop handler cannot do without — it is the only public
     * way to put an item in a player's inventory, {@code SimulatorPlayerInventory.addItem} being
     * package-private. So the game needs the type the base class erased, and the two ways to get it
     * are both bad: an unchecked cast at the call site, which is the {@code alien-simulator} shape
     * {@link GameServices} exists to avoid, or a field of the base class's type that this one
     * shadows, which leaves two fields of the same name meaning different things to two classes.
     *
     * <p>So the narrowing happens once, in the one method that constructs the service, and
     * {@link #getPlayerInitializer()} keeps reading the base class's wildcard field — it only needs
     * the platform type anyway.
     */
    private BeeSwarmPlayerService beeswarmPlayerService;

    public BeeSwarmSimulatorModule(Plugin plugin,
                                   ObjectMapper objectMapper,
                                   BeeSwarmConfigModule configModule) {
        super(plugin, objectMapper, configModule);
    }

    /**
     * {@code AbstractModule.init()} runs {@code preInit()} → {@code registerBeans()} →
     * {@code postInit()}, in that order. Anything the game builds for its own services belongs
     * here, between the platform's two halves, so that both {@code getPlayer*} hooks that run in
     * {@code postInit()} can see it.
     *
     * <h2>The order of the statements below is load-bearing</h2>
     *
     * <p>{@link ServerBeeHiveHandler}'s constructor registers itself in the controller's handler
     * chain, and {@link PollenConversionService} reads that chain back through
     * {@code getHandler(BeeHiveHandler.class)} when a player runs dry. So the controller must exist
     * before the service, and the service before the handler that takes it — otherwise
     * {@code convert} takes the "no handler registered" branch of its own null check and warns on a
     * path that is in fact wired.
     *
     * <p>The gather half has the same shape for the same reason:
     * {@link ServerBeeGatherHandler} also registers itself, and it is the only production caller of
     * {@link PollenManager#collectPollen}, so without this {@code new} line the bee chain flies the
     * whole 36-arrival bob and banks nothing. {@link FieldService} and {@link PollenManager} are
     * built here and nowhere else, and in that order — the manager needs the service, and the
     * service needs the field config, which {@code configModule} has already registered by the time
     * {@code preInit()} has run.
     *
     * <p>The {@link Random} is production's own, because {@code PollenManager} takes one so that the
     * crit rolls are deterministic under test and genuinely random everywhere else. The two unported
     * seams — {@link UnportedBeeProduction} and {@link UnportedBeeGatherAmount} — are passed the same
     * way: they throw by name rather than paying a placeholder. Only the gather one is reachable
     * today, so only the gather one will be seen in a log; see its class comment.
     *
     * <p>{@code worldService} is readable here: {@code SimulatorModule} assigns it in
     * {@code preInit()}, which has already run. That is the whole reason this wiring is in
     * {@code registerBeans()} rather than in the constructor.
     *
     * <h2>The bridge is built first, and both pay sites take it as a required argument</h2>
     *
     * <p>{@link CollectionProgressBridge} is the first statement of the method, ahead of both
     * {@link PollenConversionService} and {@link PollenManager}, because neither has a constructor
     * that can build one. That is the point of them requiring it: a collection path that banked
     * pollen and honey and reported neither would be a green build, a green suite, and no income —
     * which is the defect class this port has been bitten by seven times, and the one the monolith's
     * Spring event bus made invisible rather than absent.
     *
     * <p>It needs {@code leaderboardService}, which is a {@code protected} field assigned in
     * {@code preInit()}, and {@code executor}, which is {@code AbstractModule}'s virtual-thread
     * pool. Both are the only handles this project has on the platform's statistic service:
     * {@code LeaderboardService} holds an {@code IPlayerStatisticService} privately and registers
     * it in the {@code CoreApi} registry, and it is read-only besides — it ranks by
     * {@code requestRating} and never writes, so the write goes to the statistic service directly
     * through {@link StatisticLeaderboardWriter}. Resolving that service through {@code CoreApi} in
     * the composition root is also what keeps the only {@code ru.cristalix.core} reference in the
     * game out of every test: {@code ru.cristalix.core:bukkit-api} may not be on the
     * {@code :plugin} test classpath.
     *
     * <h2>The twelve item registrations below are ordered, and every one of them is silent when wrong</h2>
     *
     * <p>{@code GameObject.REGISTRY} → {@code GameObjectDocument.REGISTRY} →
     * {@code gameObjectService.registerConfig} → {@code gameObjectService.registerFactory}, in that
     * order, mirroring {@code AlienSimulatorModule}. It is the same order for a different set of
     * reasons, and none of them is checked by the compiler:
     *
     * <ul>
     *   <li>{@code registerSubtype} first because {@code GameObjectDocument.from} reads
     *       {@code GameObject.REGISTRY} to learn a type string, and gets {@code null} — not a
     *       throw — for an unregistered class, so a missing first line surfaces as {@code
     *       "Unknown object type: null"}.</li>
     *   <li>The document subtype before the config, because the config is what makes items
     *       exist, and an item that exists with nowhere to be saved throws on the first player's
     *       save rather than at boot.</li>
     *   <li>The factory last because {@code GameObjectService.create} resolves it by the
     *       definition's class, and it is the only registration that can be made to work by
     *       accident if the order is wrong.</li>
     * </ul>
     *
     * <p><b>The tool's four registrations are followed by the armour's four and the amulet's four,
     * in the same order, and the three groups are not interleaved.</b> The order is not observable
     * from a unit test — the twelve write to independent structures, and no ordering of them changes
     * an outcome, which is itself why the order is a review-time invariant rather than a runtime
     * one. {@code BssItemWiringTest}, {@code BssArmorWiringTest} and {@code BssAmuletWiringTest}
     * therefore pin presence and order from this file's source, which is the only thing that can see a
     * composition root needing a live server, and pin each registration's <em>effect</em> by removing
     * it and asserting the specific failure it causes. Interleaving the three families would still
     * work; grouping them is what makes "the amulet is registered the same four steps, next to the
     * tool's and the mask's" a thing a reader can check with their eyes.
     */
    @Override
    protected void registerBeans() {
        super.registerBeans();

        // The collection->quest/leaderboard bridge, built before either pay site because both of
        // them take it as a required constructor argument. `leaderboardService` is readable here -
        // SimulatorModule assigned it in preInit() - and it is the only handle on the platform's
        // statistic service: LeaderboardService holds one privately and registers it in the CoreApi
        // registry, so this is where the lookup belongs. `executor` is AbstractModule's virtual-thread
        // pool, which is exactly what a Mongo write belongs on; calling addStatistic inline from
        // collectPollen would put a database round trip on the server tick.
        CollectionProgressBridge collectionProgress = new CollectionProgressBridge(
                new StatisticLeaderboardWriter(
                        CoreApi.get().getService(IPlayerStatisticService.class)),
                this.executor);

        ServerBeeEntityController beeController = new ServerBeeEntityController();
        PollenConversionService conversionService =
                new PollenConversionService(beeController, collectionProgress);
        new ServerBeeHiveHandler(
                beeController,
                new WorldHiveSlots(worldService),
                conversionService,
                new UnportedBeeProduction(),
                this::findPlayer);

        // The ability catalogue's index, and the only statement here with no assignment. It is
        // built for what its constructor does: AbilityService reads all eighteen ability suppliers
        // and throws if two kinds declare the same ability name, so a duplicated name in
        // ability.yml is a failure here - at boot, in the composition root - rather than an
        // ability no bee can ever reach, discovered in Wave 3.
        //
        // It is NOT a GameServices component, and that is the rule GameServices states: a
        // component nothing reads is a lie the compiler cannot catch. Nothing reads it today -
        // ServerBeeAbilityHandler is not ported (it needs Wave 3's TokenService, and
        // BeeAbilityHandler's javadoc explains why registering a subclass now would cost players
        // their swarm formation and pay nothing). The wave that registers that handler gives this
        // a reader and adds the component in the same commit.
        new AbilityService(configModule.getAbilityKinds());

        FieldService fieldService = new FieldService(configModule.getFieldConfig());
        new ServerBeeGatherHandler(
                beeController,
                fieldService,
                new PollenManager(fieldService, new Random(), collectionProgress),
                new UnportedBeeGatherAmount(),
                this::findPlayer);

        GameObject.REGISTRY.registerSubtype(BssTool.TYPE, BssTool.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssTool.TYPE, BssItemDocument.class);
        gameObjectService.registerConfig(configModule.getItemConfig());
        gameObjectService.registerFactory(new ToolItemFactory(statService));

        GameObject.REGISTRY.registerSubtype(BssArmor.TYPE, BssArmor.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssArmor.TYPE, BssArmorDocument.class);
        gameObjectService.registerConfig(configModule.getArmorConfig());
        gameObjectService.registerFactory(new ArmorItemFactory(statService));

        GameObject.REGISTRY.registerSubtype(BssAmulet.TYPE, BssAmulet.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssAmulet.TYPE, BssAmuletDocument.class);
        gameObjectService.registerConfig(configModule.getAmuletConfig());
        gameObjectService.registerFactory(new AmuletItemFactory(statService));

        // The perk donate processor, and the last of the three DonateProcessors this project owns
        // of a family the platform started. SimulatorModule registers eleven of them and none
        // claims a perk name, so buying `double_pollen` was billed, merged into purchasedDonate,
        // and then thrown out of DonateService.getDonateProcessor as
        // IllegalStateException("No donate processor found for %s") - the player charged and told
        // the item could not be issued, and the perk not arriving until they reconnected. This is
        // the same shape as the shop line below: the platform built the service and left one
        // registration for the game, and both are silent until money moves.
        //
        // `gameObjectService` is the same field the three item registrations above use, and
        // `perkService` is a `protected` SimulatorModule field assigned in preInit() - readable
        // here for the reason this method is where the wiring lives. NOT a GameServices component:
        // DonateService is the reader, and it holds the processor in its own set.
        donateService.registerProcessor(new BssPerkDonateProcessor(gameObjectService, perkService));

        // The one line the shop needs, and the whole of what this project owns of it.
        // SimulatorModule built ShopService, ShopMenu, the BuyShopProduct/OpenShopMenu payload
        // listeners and the NPC listener in preInit(), and ShopService.init() has already parsed
        // simulator.shop by postInit(). What it has is a Set<ShopHandler<?>> nobody filled:
        // registerShopHandler is called from nowhere in simulator-core, and ShopService.buy throws
        // IllegalStateException("No shop handler proceed purchase") when no handler claims a
        // product. So without this line the shop takes honey and hands over nothing.
        //
        // `playerService` is readable here: preInit() assigned it at line 482, and it is the only
        // public way to put an item in a player's inventory, because SimulatorPlayerInventory
        // .addItem is package-private. `gameObjectService` builds a fresh item per purchase rather
        // than handing every buyer the prototype ShopService.init created at boot - see
        // BssShopHandler for why.
        //
        // Nothing else about the shop is registered here, deliberately: ShopDefinition,
        // ShopCategory, ShopProduct, ShopMenu, PlayerShopStore and PlayerShopStoreDocument are all
        // simulator-core's, and BssShopTest asserts the absence of anything else so a later wave
        // does not re-register one of them.
        shopService.registerShopHandler(new BssShopHandler(gameObjectService,
                Objects.requireNonNull(beeswarmPlayerService,
                        "getPlayerService() runs inside preInit(), before registerBeans()")));

        // The battle pass progression, and the ONLY registration the battle pass needs. Not a
        // GameServices component: the platform owns every other half (BattlePassService,
        // BattlePassMenu, BattlePassCommand, the four listeners, the 1200-tick reset, and the
        // `simulator.battlePass` prefix that configModule.getBattlePassConfig() hands back), and
        // this is reached from RequirementService, which SimulatorModule already hands the
        // platform's own listeners. Adding a field to GameServices for it would be a component
        // whose reader is a service rather than this project's initializer - the lie GameServices
        // exists to avoid.
        //
        // What is missing is the one thing the platform does not have: a code path from a
        // completed quest to a tier. `PlayerBattlePassStore.setXp` has no caller in the resolved
        // simulator-core plugin jar (build 972) outside the persistence document, `setLevel` is only
        // reached by a premium PURCHASE, and `BattlePassQuest.xpReward` is read by BattlePassMenu
        // to draw a number and never granted. So a tier could not advance from progress at all.
        // BssBattlePassProgression is that roll, and BssBattlePassShopProgressListener is the write
        // that triggers it.
        //
        // `requirementService` and `battlePassService` are both `protected` SimulatorModule fields
        // assigned in preInit(), which has already run - the same reason the shop line above can
        // read `beeswarmPlayerService`.
        //
        // Registered rather than merely constructed because RequirementService.registerListener
        // is the only entry point, and ShopService.buy - the platform's, not this repository's -
        // is the pay site that fires BuyShopProductRequirement with a GuideRequirementContext. The
        // listener is a GuideShopRequirementListener so the criterion it honours is exactly the one
        // the platform fires; see its class comment for why the platform's own
        // BattlePassRequirementDelegateListener can never be reached, and for why the criterion is
        // a buy-shop-product and not the honey balance the monolith's placeholder asked for.
        requirementService.registerListener(new BssBattlePassShopProgressListener(
                configModule.getBattlePassConfig(),
                requirementService,
                new BssBattlePassProgression(configModule.getBattlePassConfig())));

        // The badge catalogue, and the one GameServices component whose reader is this module's own
        // initializer. It is built here rather than left as a statement like AbilityService above
        // because the badge BONUSES reach getStatValue through a per-player StatProvider, and the
        // platform's only per-player hook is SimulatorPlayerInitializer.initializeData - which is
        // constructed with GameServices. So a reader exists and the record is how it is reached.
        //
        // BssBadgeService's constructor is where configs/badge.yml's structural invariants are
        // checked: the two per-rank lists are indexed off by one against each other and a wrong
        // size binds, validates, and grants a NEIGHBOURING rank's bonus forever. A boot failure
        // naming the badge is the difference between a config defect and a balance bug.
        BssBadgeService badgeService = new BssBadgeService(configModule.getBadgeConfig());

        this.gameServices = new GameServices(beeController, new BssEquipment(gameObjectService),
                badgeService);
    }

    @Override
    protected SimulatorPlayerFactory<?> getPlayerFactory() {
        return new BeeSwarmPlayerFactory();
    }

    /**
     * Runs from {@code postInit()}, after {@link #registerBeans()}, so {@link #gameServices} is set.
     *
     * <p>The nineteen platform services are read by bare name: they are {@code protected} fields of
     * {@code SimulatorModule} and this class is its subclass. Passing them one by one is what the
     * base constructor takes; the only game-specific argument is {@code gameServices}, kept first
     * so later waves do not disturb the platform block.
     *
     * <p>The {@code requireNonNull} is the whole point of the ordering. {@code gameServices} is a
     * handoff between two methods, so a future edit that moves the assignment out of
     * {@code registerBeans()} — or overrides the hook and forgets to call {@code super} — would
     * otherwise surface as an initializer carrying a null bundle, discovered by the first player
     * who logs in rather than at boot.
     */    @Override
    protected SimulatorPlayerInitializer<?> getPlayerInitializer() {
        return new BeeSwarmPlayerInitializer(
                Objects.requireNonNull(gameServices, "registerBeans() must run before postInit()"),
                worldService, playerService, resourcePackService,
                statService, gameObjectService, auraService, petService, perkService,
                eventService, settingsService, notificationService, visualObjectService,
                configModule.getGameResourceConfig(), guideService, battlePassService,
                boosterService, rebirthService, vipService, chatService, leaderboardService);
    }

    /**
     * <b>The one hook that runs too early.</b> {@code SimulatorModule} calls this at the top of its
     * {@code preInit()}, which {@code AbstractModule.init()} runs <em>before</em>
     * {@link #registerBeans()}. So this method may only touch what the base class has already
     * assigned: {@code donateService} and {@code configModule} are both set by then, while
     * {@code statService}, {@code gameObjectService} and {@code guideService} are not — which is
     * why {@link #gameServices} cannot be an argument here, and why {@link BeeSwarmPlayerService}
     * takes only the two the base constructor needs.
     *
     * <p>The result is also stored under its concrete type, because the base class erases it to
     * {@code SimulatorPlayerService<?>} and the shop handler needs {@code addItem}. See
     * {@link #beeswarmPlayerService} for why the narrowing is here and not at the call site. It
     * runs before {@link #registerBeans()}, which is what makes the field readable there.
     *
     * @see SimulatorPlayerService
     */
    @Override
    protected SimulatorPlayerService<?> getPlayerService() {
        this.beeswarmPlayerService =
                new BeeSwarmPlayerService(donateService, configModule.getPlayerConfig());
        return this.beeswarmPlayerService;
    }

    /**
     * Resolves a player id for a handler's payout — the hive's honey and the bee's pollen.
     *
     * <p>A function rather than a direct call, because
     * {@code dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler} and
     * {@code dev.matswuuu.simulator.beeswarm.bee.handler.ServerBeeGatherHandler} must stay
     * unit-testable and {@link SimulatorPlayer#get(UUID)} is a static that goes through
     * {@code Bukkit}, which a test cannot call. The composition root is the only place that knows
     * how a player is resolved, so the seam lives here and both handlers take the same method
     * reference.
     *
     * <p>Main thread only, and it is: the sole callers are {@code makeHoney} and {@code gather},
     * from inside the tick. Answers {@code null} for an absent player, which both handlers treat as
     * a logged-out race.
     */
    private BeeSwarmPlayer findPlayer(UUID playerId) {
        return SimulatorPlayer.get(playerId);
    }

    @Override
    public void postInit() {
        super.postInit();
        // Scheduled here rather than in registerBeans, and the reason is ordering, not
        // availability: SimulatorModule.preInit() already schedules eight Bukkit tasks, so this is
        // NOT the first hook to run inside a live server and should not be described as one. What
        // makes postInit the right place is that gameServices is assigned in registerBeans(), and
        // registerBeans is also where the controller's world hooks become resolvable. Starting any
        // earlier would find a null controller.
        Objects.requireNonNull(gameServices, "registerBeans() must run before postInit()")
                .beeController()
                .start(plugin);
    }

}
