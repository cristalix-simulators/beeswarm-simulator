package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorModule;
import dev.matswuuu.simulator.beeswarm.ability.AbilityService;
import dev.matswuuu.simulator.beeswarm.badge.BssBadgeService;
import dev.matswuuu.simulator.beeswarm.bubble.BubbleCollectPollenListener;
import dev.matswuuu.simulator.beeswarm.bubble.BubbleGatherListener;
import dev.matswuuu.simulator.beeswarm.bubble.BubbleService;
import dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengePollenListener;
import dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService;
import dev.matswuuu.simulator.beeswarm.celebration.CelebrationService;
import dev.matswuuu.simulator.beeswarm.celebration.easter.CelebrationEasterManager;
import dev.matswuuu.simulator.beeswarm.celebration.easter.EasterBunnyPort;
import dev.matswuuu.simulator.beeswarm.structure.StructureNpcPlacer;
import dev.matswuuu.simulator.beeswarm.structure.StructureType;
import dev.matswuuu.simulator.beeswarm.structure.StructurePlacements;
import dev.matswuuu.simulator.beeswarm.structure.StructureService;
import dev.matswuuu.simulator.beeswarm.structure.sproutsummoner.SproutSummonerStructureService;
import dev.matswuuu.simulator.beeswarm.structure.antaccessor.AntAccessorStructureService;
import dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructureService;
import dev.matswuuu.simulator.beeswarm.structure.dispenser.DispenserStructureService;
import dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts;
import dev.matswuuu.simulator.beeswarm.bee.GatheredBee;
import dev.matswuuu.simulator.beeswarm.bee.ServerBeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.WorldHiveSlots;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.bee.handler.ServerBeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.beeswarm.donate.BssCertainEggDonateProcessor;
import dev.matswuuu.simulator.beeswarm.donate.BssHoneyDonateProcessor;
import dev.matswuuu.simulator.beeswarm.donate.BssItemDonateProcessor;
import dev.matswuuu.simulator.beeswarm.field.sprout.SproutCollectPollenListener;
import dev.matswuuu.simulator.beeswarm.field.sprout.SproutService;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.PollenBlocks;
import dev.matswuuu.simulator.beeswarm.flame.FlameCollectPollenListener;
import dev.matswuuu.simulator.beeswarm.flame.FlameGatherListener;
import dev.matswuuu.simulator.beeswarm.flame.FlameService;
import dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService;
import dev.matswuuu.simulator.beeswarm.phenomenon.WorldWeather;
import dev.matswuuu.simulator.beeswarm.phenomenon.natural.DraughtPhenomenonHandler;
import dev.matswuuu.simulator.beeswarm.phenomenon.natural.RainPhenomenonHandler;
import dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService;
import dev.matswuuu.simulator.beeswarm.hive.HiveManager;
import dev.matswuuu.simulator.beeswarm.hive.HiveZone;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.hive.slot.BeeFeedModalRequestListener;
import dev.matswuuu.simulator.beeswarm.hive.slot.HiveSlotItemUseListener;
import dev.matswuuu.simulator.beeswarm.hive.slot.HiveSlotMenu;
import dev.matswuuu.simulator.beeswarm.hive.slot.JellyModalRequestListener;
import dev.matswuuu.simulator.beeswarm.hive.slot.UseJellyListener;
import dev.matswuuu.simulator.beeswarm.item.ArmorItemFactory;
import dev.matswuuu.simulator.beeswarm.item.AmuletItemFactory;
import dev.matswuuu.simulator.beeswarm.item.BssAmulet;
import dev.matswuuu.simulator.beeswarm.item.BssArmor;
import dev.matswuuu.simulator.beeswarm.item.BssEquipment;
import dev.matswuuu.simulator.beeswarm.item.BssTool;
import dev.matswuuu.simulator.beeswarm.item.ToolItemFactory;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEgg;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggFactory;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggHatchService;
import dev.matswuuu.simulator.beeswarm.item.egg.config.BssCertainEggConfig;
import dev.matswuuu.simulator.beeswarm.item.egg.config.DerivedConfigSupplier;
import dev.matswuuu.simulator.beeswarm.item.egg.persistent.BssEggDocument;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJellyTransformService;
import dev.matswuuu.simulator.beeswarm.item.jelly.JellyItemFactory;
import dev.matswuuu.simulator.beeswarm.item.jelly.persistent.BssJellyDocument;
import dev.matswuuu.simulator.beeswarm.item.other.BssOtherItem;
import dev.matswuuu.simulator.beeswarm.item.other.BssOtherItemFactory;
import dev.matswuuu.simulator.beeswarm.item.other.persistent.BssOtherItemDocument;
import dev.matswuuu.simulator.beeswarm.item.lootbox.BssModifierLootbox;
import dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxFactory;
import dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxHandler;
import dev.matswuuu.simulator.beeswarm.item.lootbox.persistent.BssModifierLootboxDocument;
import dev.matswuuu.simulator.beeswarm.item.modifier.BssModifierService;
import dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier;
import dev.matswuuu.simulator.beeswarm.item.modifier.StatItemModifierFactory;
import dev.matswuuu.simulator.beeswarm.item.modifier.persistent.BssStatItemModifierDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssAmuletDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssArmorDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.BssSprinkler;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.SprinklerItemFactory;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.persistent.BssSprinklerDocument;
import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem;
import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemFactory;
import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemHandler;
import dev.matswuuu.simulator.beeswarm.item.special.persistent.BssSpecialItemDocument;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreat;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreatFeedService;
import dev.matswuuu.simulator.beeswarm.item.treat.TreatItemFactory;
import dev.matswuuu.simulator.beeswarm.item.treat.persistent.BssTreatDocument;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityService;
import dev.matswuuu.simulator.beeswarm.passive.WalkingPassiveService;
import dev.matswuuu.simulator.beeswarm.perk.BssPerkDonateProcessor;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerFactory;
import dev.matswuuu.simulator.beeswarm.effect.BssEffectService;
import dev.matswuuu.simulator.beeswarm.effect.BssFieldEffectService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInitializer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge;
import dev.matswuuu.simulator.beeswarm.quest.StatisticLeaderboardWriter;
import dev.matswuuu.simulator.beeswarm.shop.BssShopHandler;
import dev.matswuuu.simulator.beeswarm.token.TokenService;
import dev.matswuuu.simulator.beeswarm.user.PollenCollection;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.util.PlayerPosition;
import dev.matswuuu.simulator.beeswarm.util.PlayerPositions;
import dev.matswuuu.simulator.beeswarm.util.SafeScheduler;
import dev.matswuuu.simulator.beeswarm.util.TimeUtil;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.beeswarm.world.WorldChangeNotifier;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.SimulatorPlayerFactory;
import dev.matswuuu.simulator.player.SimulatorPlayerInitializer;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import dev.matswuuu.simulator.world.SimulatorWorld;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.alert.IAlertManager;
import gg.cristalix.wada.component.alert.data.HotBarMessage;
import gg.cristalix.wada.component.flexiblenpc.IFlexibleNPCManager;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.statistic.IPlayerStatisticService;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * The composition root. Everything the game owns is wired here and in
 * {@link #registerBeans()}, by hand — there is no DI framework in this project.
 *
 * <p>{@link SimulatorModule} does the platform-generic half of the wiring in
 * {@link #preInit()}, {@link #registerBeans()}, {@link #postInit()} and the three
 * {@code register*} hooks; this subclass supplies only what is beeswarm's.
 *
 * <h2>This class is the bundle. A service is only reachable if something reads it.</h2>
 *
 * <p>This used to be a separate three-component record, {@code GameServices}, whose class comment
 * stated the rule that twenty-odd files in this repository argue from: <b>a component nothing reads
 * is a lie the compiler cannot catch.</b> The record is gone and this class holds the three services
 * instead, so the rule has to live here — and it does, because nothing else in the tree is in a
 * position to enforce it.
 *
 * <p>It is enforced in four assertions, all in {@code BssItemWiringTest}, and three of them are
 * mechanical rather than textual:
 * <ul>
 *   <li>{@code theModuleIsTheBundleAndHoldsExactlyTheThreeServicesTheRecordHeld} — the block at the
 *       top of this class is the complete inventory of what the game hands out, and a fourth service
 *       has to be named in the test that says so;</li>
 *   <li>{@code exactlyOneServiceThePlayerInitializerReadsIsTheBadgeService} — the initializer is the
 *       only class in {@code src/main} holding a reference to this module, so "which services can
 *       the player reach" has an exact answer rather than a hopeful one;</li>
 *   <li>{@code theOnlyServiceTheModuleHoldsWithNoReaderIsTheEquipment} — every field this class
 *       declares is swept for a read, and one unread field is the named exception below;</li>
 *   <li>{@code thereIsNoGameServicesRecordLeftAndNoCodeNamesIt} — the carrier is gone, and a comment
 *       explaining that it is gone is not a reference to it.</li>
 * </ul>
 *
 * <p>None of that is available by reflection: {@code Class.forName} on this class throws
 * {@code NoClassDefFoundError: ru/cristalix/core/commander/Command} on the test classpath, because
 * the platform's module hierarchy reaches a {@code ru.cristalix.core} type that only
 * {@code ru.cristalix.core:bukkit-api} supplies and {@code AGENTS.md} forbids here. Every one of
 * those assertions reads this file's text instead, which is why so many of its statements are written
 * to be greppable.
 *
 * <p><b>A service the game builds but nothing reads is not a field</b>, and the shape it takes
 * instead is a bare {@code new} — {@link AbilityService}, {@link TokenService},
 * {@link BssTreatFeedService}, {@link BssJellyTransformService}, {@link PassiveAbilityService},
 * {@link BssFieldEffectService} and the two bee handlers that register themselves in the controller
 * chain — or a local consumed a few statements later, which is {@link BssEggHatchService}'s and
 * {@link BssModifierService}'s shape. A statement with no assignment is checkable; a field is
 * something a reader has to go looking for.
 *
 * <p>And a service whose reader is a platform registry is not a field either, for the same reason in
 * a different direction. {@link HiveManager} is held by {@code ZoneIntersectionService} and the
 * booster rule by {@code StructureService}, both of which keep their own maps: each is passed to the
 * thing that dispatches it, so a field here would be a second reference to something already
 * reachable and nothing else. The four donate processors are the same shape, held by
 * {@code DonateService}, and so are the two use handlers held by {@code MessageService}.
 *
 * <p><b>What is still not reachable is {@link #equipmentService}, and it is one named exception
 * rather than an open-ended list.</b> {@link BssEquipment}'s one production caller in the monolith was
 * {@code ChangeEquipmentPayloadListener} on {@code bss:change-equipment}, a client-payload slice this
 * wave does not reach, and inventing a second caller — a starter kit, a shop grant, a command — would
 * be inventing gameplay. <b>Delete it from that sentence when a caller appears.</b> A service that has
 * been reachable for two waves and still is not is a different failure from one that never was.
 *
 * <p>The {@link PollenConversionService} built beside the bee controller is deliberately <em>not</em> a
 * field for the third reason above: it is reachable through {@code beeController.getHandler}, so a
 * field here would be a second reference to something the chain already owns.
 *
 * <p><b>{@code @Slf4j} was added by the celebration slice and this class had no logger at all
 * before it.</b> The reason is narrow and worth stating, because "the composition root should not
 * log" would be the wrong lesson to take: the celebration wiring is the first thing in this file that
 * resolves a MAP annotation at boot, and the two facts an operator needs about it - that no world
 * declares the {@code easter-bunny} point, and that one that does has no Bukkit world behind it -
 * are otherwise unobservable. Every other boot-time warning in this repository lives in the class
 * that can see the failure ({@code StructurePlacements.resolve}, {@code StructureNpcPlacer}), and
 * the two lines here have no such class to move into.
 *
 * <p>It is invisible to {@code BssItemWiringTest.theOnlyServiceTheModuleHoldsWithNoReaderIsTheEquipment},
 * which is the reason to check rather than assume: that test's {@code declaredFields()} is a
 * <em>source-text</em> sweep, and a Lombok-generated {@code log} field appears in no source line, so
 * it is neither counted as an unread service nor able to hide one.
 */
@Slf4j
public class BeeSwarmSimulatorModule extends SimulatorModule<BeeSwarmConfigModule> {

    // ------------------------------------------------------------------------------------------
    // Constants. There were none before the celebration slice; these two are here because the wiring
    // below is long and both values belong to the subsystem rather than to a statement.
    // ------------------------------------------------------------------------------------------

    /**
     * The map point name an easter bunny stands on. The monolith's
     * {@code gameWorldService.getAllPoints("easter-bunny")} literal, verbatim.
     *
     * <p><b>It is a MAP name and not a config key, which is why no config file carries it and why
     * nothing here can prove a shipped map has one.</b> {@code configs/event.yml} records the same
     * class of unknown for its {@code event-text} and {@code event-portal} objects: whether a map
     * declares a point is a property of the map, not of this repository. The wiring below warns
     * once at boot when no world answers it.
     */
    public static final String EASTER_BUNNY_POINT = "easter-bunny";

    /**
     * A <b>fresh</b> {@code new V3(0.8, 0.8, 0.8)}, for
     * {@code FlexibleNPC.builder().entityScaleData(...)} — the easter bunny is rendered at 80% scale.
     *
     * <p><b>A method and not a constant, and that is not tidiness.</b> {@code gg.cristalix.wada.math.V3}
     * is <b>mutable</b>: verified with {@code javap} against the resolved {@code 4.18.1} jar, it
     * carries {@code set(double,double,double)} and {@code add(double,double,double)} alongside the
     * chaining arithmetic, so it is a builder-style value rather than an immutable point. A shared
     * {@code static final V3} handed to {@code entityScaleData} once per spawn would let anything
     * downstream mutate it and silently change the scale of every bunny spawned afterwards. One
     * instance per bunny is the only safe reading of a mutable value, and it costs one allocation per
     * easter bunny per celebration.
     *
     * <p>Public so the wiring test can assert the monolith's number is carried rather than a rounder
     * {@code 1.0}, which is the value that would look right and change every bunny's size.
     *
     * <p>Fully qualified because this file already single-type-imports the game's own
     * {@code dev.matswuuu.simulator.beeswarm.util.V3}, and a second bare {@code V3} import would be
     * an ambiguous-reference error at every use including the pre-existing ones.
     */
    public static gg.cristalix.wada.math.V3 easterBunnyScale() {
        return new gg.cristalix.wada.math.V3(0.8, 0.8, 0.8);
    }

    // ------------------------------------------------------------------------------------------
    // What this module hands OUT. Every other field in this class is built here and read here; these
    // three are the ones something else needs, so they are the ones with a reader outside this file.
    //
    // This block used to be one field, `private GameServices gameServices`, holding a record whose
    // own class comment stated the rule the rest of this repository argues from: a service is only
    // reachable if something reads it, because a field nothing reads is a lie the compiler cannot
    // catch. The record is gone and the rule is the class comment above, but the rule did not
    // change, so the three components it declared are three fields here instead. Keeping them in one
    // block, in the record's old declaration order, is what makes "the bee controller, the
    // equipment and the badge service, and nothing else" checkable with a person's eyes — which is
    // the property BssItemWiringTest asserts mechanically.
    //
    // All three are assigned in registerBeans() and none is set in the constructor, because nothing
    // may be built before registerBeans() — see the three overrides below for which hook runs when.
    // ------------------------------------------------------------------------------------------

    /**
     * The bee entity controller: the chain of bee handlers, and the one service whose lifetime is
     * not this module's own — it owns a scheduled Bukkit task, which {@link #postInit()} starts.
     *
     * <p>Built first in {@link #registerBeans()}, because {@link ServerBeeHiveHandler} and
     * {@link dev.matswuuu.simulator.beeswarm.bee.handler.ServerBeeGatherHandler} both register
     * themselves in the chain as a side effect of their own constructors and
     * {@link PollenConversionService} reads the chain back through
     * {@code getHandler(BeeHiveHandler.class)}. See the method comment for why that order is
     * load-bearing.
     */
    private ServerBeeEntityController beeController;

    /**
     * The equipment service, and the <b>only</b> thing in this class nothing reads. See the class
     * comment's "what is still not reachable" paragraph — the exception is named there and it is
     * not open-ended.
     *
     * <p>Named {@code equipmentService} rather than the record's {@code equipment} so it matches this
     * file's {@code xService()} convention and — because the reachability sweep is a source sweep —
     * so it cannot collide with {@code BeeSwarmPlayerDocument.equipment}, an unrelated field that is
     * an {@code EnumMap} of equipped slot names. A collision there would have made the sweep report
     * this service as read, which is the one answer that assertion cannot survive.
     *
     * @see BssEquipment
     */
    private BssEquipment equipmentService;

    /**
     * The badge catalogue, and the one service the player initializer reads.
     *
     * <p>It could have been built in the composition root and left there, the way
     * {@link AbilityService} is — a statement with no assignment. It could not: the badge
     * <em>bonuses</em> reach {@code getStatValue} through a per-player {@code StatProvider}, and the
     * platform's only per-player hook is {@code SimulatorPlayerInitializer.initializeData}, which
     * takes this module. So the service is reachable from exactly one place, exactly once, and this
     * field plus {@link #badgeService()} is how.
     *
     * @see #badgeService()
     * @see BssBadgeService
     */
    private BssBadgeService badgeService;

    /**
     * The badge catalogue, for the one caller outside this file.
     *
     * <p>{@link BeeSwarmPlayerInitializer} lives in the {@code player} package and calls this on
     * every login, which is what makes {@link #badgeService} a service rather than a field nothing
     * reads. {@code BssBadgeService.register} is called on every login, so a promotion on a player's
     * second session reaches their stat value.
     *
     * <p>Public because that caller is in another package, and a getter rather than a public field so
     * the field's mutability stays inside this class — the same split {@link #effectService()} makes,
     * one package down.
     */
    public BssBadgeService badgeService() {
        return this.badgeService;
    }

    /**
     * {@link #getPlayerService()}'s return value, kept under its concrete type.
     *
     * <p>{@code SimulatorModule.playerService} is declared {@code SimulatorPlayerService<?>}, and
     * {@code addItem} is the one method a shop handler cannot do without — it is the only public
     * way to put an item in a player's inventory, {@code SimulatorPlayerInventory.addItem} being
     * package-private. So the game needs the type the base class erased, and the two ways to get it
     * are both bad: an unchecked cast at the call site, which is the {@code alien-simulator} shape
     * this bundle exists to avoid, or a field of the base class's type that this one
     * shadows, which leaves two fields of the same name meaning different things to two classes.
     *
     * <p>So the narrowing happens once, in the one method that constructs the service, and
     * {@link #getPlayerInitializer()} keeps reading the base class's wildcard field — it only needs
     * the platform type anyway.
     */
    private BeeSwarmPlayerService beeswarmPlayerService;

    /**
     * The special-item use handler, built in {@link #registerBeans()} and <b>registered</b> in
     * {@link #registerMessageListeners()}.
     *
     * <p>Split across two methods because that is the order the platform runs them in:
     * {@code AbstractModule.init()} is {@code preInit() → registerBeans() → postInit() →
     * registerEventListeners() → registerMessageListeners() → registerCommands()}, verified against
     * the resolved {@code AbstractModule} in the plugin jar. The handler needs four things that
     * {@code registerBeans()} is where they exist — {@code beeswarmPlayerService},
     * {@code messageService}, a {@code FieldService} and the {@code CollectionProgressBridge} — and
     * the registration it exists for belongs on the hook the platform already registers its own
     * booster use handler on.
     *
     * <p>Not one of this class's handed-out services, and that is the rule its class comment states
     * rather than an oversight: nothing reaches this handler through the player initializer. Its reader is
     * {@code MessageService}, which holds every registered {@code PayloadListener} in a set it
     * dispatches from, so adding it to the bundle would be a component with no reader in this
     * repository — the same shape {@code AbilityService} declines and documents.
     *
     * <p>{@code null} between the two hooks, which is never observable: a payload can only arrive
     * once the message service is listening, and that is {@code registerMessageListeners()}.
     */
    private BssSpecialItemHandler specialItemHandler;

    /**
     * The special-item use handler, for the one thing that reads it before registration: the
     * wiring test that asserts the composition root registered it after the platform's own.
     *
     * <p>A getter rather than a public field so the field's mutability stays inside this class, and
     * package-visible so a test in this package can reach it without reflection — the same reason
     * {@code BssItemWiringTest.registerBeansBody()} exists rather than a reflection sweep. A test
     * cannot call {@code registerBeans()} at all (it needs a live {@code Plugin} and a completed
     * {@code preInit()}), so it asserts from the source and from the field.
     */
    BssSpecialItemHandler specialItemItemHandler() {
        return this.specialItemHandler;
    }

    /**
     * The modifier-crate use handler, built in {@link #registerBeans()} and <b>registered</b> in
     * {@link #registerMessageListeners()} beside {@link #specialItemHandler}.
     *
     * <p>Not one of this class's handed-out services, for this class's rule: its reader is the
     * platform's {@code MessageService}, which dispatches from a set of its own. And not a bare
     * {@code new}, for {@link #specialItemHandler}'s: it is read once — by the registration in a
     * later hook — and a local of {@code registerBeans()} is not visible there.
     *
     * <p>{@code null} between the two hooks, which is never observable for
     * {@link #specialItemHandler}'s reason: a payload can only arrive once the message service is
     * listening, and that is {@code registerMessageListeners()}.
     */
    private ModifierLootboxHandler modifierLootboxHandler;

    /**
     * The modifier-crate use handler, for the wiring test that asserts it was registered after the
     * platform's own listener and after the special item's — the third {@code UseItemHandler} on one
     * channel, and the order between the three is a review-time invariant no test can see.
     *
     * <p>Package-visible for {@code BssModifierLootboxWiringTest}, which cannot call
     * {@code registerBeans()} for {@link BssSpecialItemHandler}'s reason.
     */
    ModifierLootboxHandler modifierLootboxItemHandler() {
        return this.modifierLootboxHandler;
    }

    /**
     * The four hive slot payload listeners, built in {@link #registerBeans()} and <b>registered</b> in
     * {@link #registerMessageListeners()} beside the two use handlers.
     *
     * <p>Four fields rather than one for {@link #specialItemHandler}'s reason: a field is read once, by
     * the registration in a later hook, and a local of {@code registerBeans()} is not visible there.
     * They are <b>not</b> one collection field, because a {@code List<PayloadListener<?>>} would be a
     * field whose reads cannot be attributed — and this repository's rule is that a service is
     * reachable because something reads <em>it</em>, so four named fields keep
     * {@code BssItemWiringTest}'s unread sweep able to answer per listener.
     *
     * <p><b>No accessors, and that is a change from the six handlers above.</b> Those have one because
     * a wiring test reads the field — the module cannot be class-loaded on this module's test
     * classpath, so {@code BssSpecialItemWiringTest} reaches {@link #specialItemHandler} through
     * {@code specialItemItemHandler()} on a live instance. {@code HiveSlotWiringTest} asserts this
     * block from the source text instead, because a test cannot reach the field at all, so an
     * accessor here would have no reader — the same lie {@link #equipmentService} is, one level down.
     * An accessor exists to be called.
     *
     * <p>Not one of this class's handed-out services: the reader of each is the platform's
     * {@code MessageService}, which holds every registered {@code PayloadListener} in a set it
     * dispatches from.
     *
     * <p>{@code null} between the two hooks, which is never observable: a payload can only arrive once
     * the message service is listening, and that is {@link #registerMessageListeners()}.
     *
     * @see HiveSlotItemUseListener
     * @see UseJellyListener
     * @see BeeFeedModalRequestListener
     * @see JellyModalRequestListener
     */
    private HiveSlotItemUseListener hiveSlotItemUseListener;

    /** The jelly use on {@code bss:use-jelly}, and the only slot path that charges the player. */
    private UseJellyListener useJellyListener;

    /** The feed preview on {@code bss:feed-bee-modal-r}. */
    private BeeFeedModalRequestListener beeFeedModalRequestListener;

    /** The jelly preview on {@code bss:jelly-modal-r}. */
    private JellyModalRequestListener jellyModalRequestListener;

    /**
     * The effect service, built in {@link #registerBeans()} and <b>scheduled</b> in
     * {@link #postInit()}.
     *
     * <p>A field for the same reason {@link #specialItemHandler} is one: it is constructed where
     * {@code statService} and {@code beeswarmPlayerService} both exist, and it is consumed by a
     * later hook. {@code null} between the two, which is never observable — a repeating task cannot
     * fire before the plugin is enabled.
     *
     * <p><b>Not one of this class's handed-out services</b>, and that is the rule its class comment
     * states rather than an oversight: {@code initializeData} does not need it. The expiry sweep needs
     * no per-player hook at all — it walks the online players the scheduler hands it — and a service
     * the initializer never reads is the lie this class exists to prevent.
     *
     * @see dev.matswuuu.simulator.beeswarm.effect.BssEffectService
     */
    private BssEffectService effectService;

    /**
     * The effect service, for the wiring test that asserts {@code postInit()} scheduled it through
     * {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler} and with the monolith's one-second
     * period. Package-visible for the reason {@link #specialItemItemHandler()} is: nothing can call
     * {@code postInit()} in a test, so the claim is asserted from source and from this field.
     */
    BssEffectService effectService() {
        return this.effectService;
    }

    /**
     * The sprinkler service, built in {@link #registerBeans()} and <b>scheduled</b> in
     * {@link #postInit()}, beside the effect expiry sweep.
     *
     * <p>A field for {@link #effectService}'s reason and with the same reader shape: the sweep is a
     * Bukkit repeating task that walks the online players the scheduler hands it, so it needs no
     * per-player hook and is not one of this class's handed-out services.
     *
     * <p>{@code null} between the two hooks, which is never observable — a repeating task cannot
     * fire before the plugin is enabled.
     *
     * @see dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService
     */
    private SprinklerService sprinklerService;

    /**
     * The sprinkler service, for the wiring test that asserts {@code postInit()} scheduled its
     * sweep through {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler}. Package-visible for
     * {@link #effectService()}'s reason.
     */
    SprinklerService sprinklerService() {
        return this.sprinklerService;
    }

    /**
     * The flame service, built in {@link #registerBeans()} and <b>scheduled</b> in
     * {@link #postInit()}, beside the sprinkler sweep.
     *
     * <p>A field for {@link #sprinklerService}'s reason and with the same reader shape: the sweep is
     * a Bukkit repeating task over this service's own registry, so it needs no per-player hook and
     * is not one of this class's handed-out services. The <em>spawn</em> path reaches it the other way,
     * through the composed `Consumer<GatheredBee>` rather than through the initializer.
     *
     * <p>{@code null} between the two hooks, which is never observable.
     *
     * @see dev.matswuuu.simulator.beeswarm.flame.FlameService
     */
    private FlameService flameService;

    /** {@link #sprinklerService()}'s reason, for the wiring test. */
    FlameService flameService() {
        return this.flameService;
    }

    /**
     * The bubble service, for {@link #flameService()}'s reason.
     *
     * @see dev.matswuuu.simulator.beeswarm.bubble.BubbleService
     */
    private BubbleService bubbleService;

    /** {@link #sprinklerService()}'s reason, for the wiring test. */
    BubbleService bubbleService() {
        return this.bubbleService;
    }

    /**
     * The three walking passives, built in {@link #registerBeans()} and <b>scheduled</b> in
     * {@link #postInit()}, beside the phenomenon sweep.
     *
     * <p>A field for {@link #bubbleService()}'s reason and with the same reader shape: the sweep is a
     * Bukkit repeating task over the online players, so it needs no per-player hook and is not one of
     * this class's handed-out services. It is the <b>tenth</b> of the thirteen tasks this file
     * schedules.
     *
     * <p>{@code null} between the two hooks, which is never observable — a repeating task cannot fire
     * before the plugin is enabled.
     *
     * @see dev.matswuuu.simulator.beeswarm.passive.WalkingPassiveService
     */
    private WalkingPassiveService walkingPassiveService;

    /**
     * The walking-passive sweep, for the wiring test that asserts {@code postInit()} scheduled it
     * through {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler} and at the monolith's own
     * 100&nbsp;ms period. Package-visible for {@link #effectService()}'s reason.
     */
    WalkingPassiveService walkingPassiveService() {
        return this.walkingPassiveService;
    }

    /**
     * The field service, built in {@code registerBeans()} and <b>scheduled</b> in
     * {@code postInit()}, beside the walking-passive sweep.
     *
     * <p>A field for {@link #walkingPassiveService}'s reason and with the same reader shape: the
     * expiry sweep walks every flower in the game and needs no per-player hook, so it is not one of
     * this class's handed-out services. The initializer reaches flowers through
     * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager}, not through this.
     *
     * <p>{@code null} between the two hooks, which is never observable.
     *
     * @see dev.matswuuu.simulator.beeswarm.field.FieldService
     */
    private FieldService fieldService;

    /** {@link #walkingPassiveService()}'s reason, for the wiring test. */
    FieldService fieldService() {
        return this.fieldService;
    }

    /**
     * The phenomenon service, built in {@link #registerBeans()} and <b>scheduled</b> in
     * {@link #postInit()}, beside the bubble sweep.
     *
     * <p>A field for {@link #bubbleService}'s reason and with the same reader shape: the sweep is a
     * Bukkit repeating task over this service's own registry, so it needs no per-player hook and is not
     * one of this class's handed-out services. It is the <b>ninth</b> of the thirteen tasks this
     * file schedules.
     *
     * <p>{@code null} between the two hooks, which is never observable — a repeating task cannot
     * fire before the plugin is enabled.
     *
     * @see dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService
     */
    private PhenomenonService phenomenonService;

    /** {@link #bubbleService()}'s reason, for the wiring test. */
    PhenomenonService phenomenonService() {
        return this.phenomenonService;
    }

    /**
     * The sprout service, built in {@link #registerBeans()} and <b>scheduled</b> in
     * {@link #postInit()}, beside the phenomenon sweep.
     *
     * <p>A field for {@link #phenomenonService()}'s reason and with the same reader shape: the sweep
     * is a Bukkit repeating task that walks every field, so it needs no per-player hook and is not
     * one of this class's handed-out services. It is also read by the two other readers below — the
     * {@code SPROUT_SUMMONER} structure rule (held by {@code StructureService} in its own map) and
     * the composed {@code Consumer<PollenCollection>} — neither of which reaches it through this
     * field, because both are constructed here from the local below.
     *
     * <p>{@code null} between the two hooks, which is never observable — a repeating task cannot fire
     * before the plugin is enabled.
     *
     * @see dev.matswuuu.simulator.beeswarm.field.sprout.SproutService
     */
    private SproutService sproutService;

    /** {@link #phenomenonService()}'s reason, for the wiring test. */
    SproutService sproutService() {
        return this.sproutService;
    }

    /**
     * The ant challenge, built in {@code registerBeans()} and <b>scheduled</b> in
     * {@code postInit()}, beside the sprout sweep.
     *
     * <p>A field for {@link #sproutService}'s reason and with the same reader shape: the sweep is a
     * Bukkit repeating task over this service's own registry, so it needs no per-player hook and is not
     * one of this class's handed-out services. It is also read by the two readers below — the composed
     * {@code Consumer<PollenCollection>} and, through it, the round arithmetic — neither of which reaches
     * it through this field, because both are constructed here from the local below.
     *
     * <p>{@code null} between the two hooks, which is never observable — a repeating task cannot fire
     * before the plugin is enabled.
     *
     * @see dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService
     */
    private AntChallengeService antChallengeService;

    /** {@link #sproutService()}'s reason, for the wiring test. */
    AntChallengeService antChallengeService() {
        return this.antChallengeService;
    }

    /**
     * The celebration sweep and the easter bunny manager behind it, built in {@link #registerBeans()}
     * and <b>scheduled</b> in {@link #postInit()}, beside the phenomenon sweep.
     *
     * <p>A field for {@link #phenomenonService}'s reason and with the same reader shape: a Bukkit
     * repeating task over this service's own registry of active celebration names, so it needs no
     * per-player hook and is not one of this class's handed-out services. It is the <b>tenth</b>
     * {@code SafeScheduler} sweep in {@link #postInit()}, and the count {@code BssFlameWiringTest}
     * asserts — that test counts {@code scheduleRepeating} calls in this file, which is why it moved
     * from nine to ten on this slice.
     *
     * <p><b>A note on the ordinals in {@code postInit()}'s comments, and a pre-existing error.</b>
     * The eight older ones say "the ninth of the thirteen", "the twelfth of the thirteen" and so on,
     * and <b>the thirteen was already wrong before this slice</b>:
     * {@link SimulatorModule#preInit()} schedules <b>five</b> tasks (counted with {@code javap}
     * against the resolved platform jar) and this file scheduled nine, so the hierarchy ran fourteen.
     * They are left alone rather than renumbered on a guess about what they were counting — that is
     * an audit of eight comments and not this slice's job — and this note is the record of it. The
     * one this slice makes actively <em>false</em> is the ant challenge's "and last", which is gone
     * and which {@code BssAntChallengeWiringTest} now guards. What this repository actually asserts
     * is the {@code scheduleRepeating} count in {@code BssFlameWiringTest} and the
     * {@code TASK_NAME} enumeration beside it, and that is the ten this field's comment names.
     *
     * <p><b>Both halves live in one field because only the service is scheduled.</b> The manager is
     * reached through the service's two seams ({@code onStart}, {@code onEnd}) and is held by those
     * lambdas, which the {@link org.bukkit.scheduler.BukkitTask} keeps alive — so it is deliberately
     * NOT a field of its own. Handing a locally-constructed manager to a constructor and letting the
     * task reference it is what keeps this file from growing a field whose only reader is a lambda.
     *
     * <p>{@code null} between the two hooks, which is never observable — a repeating task cannot
     * fire before the plugin is enabled.
     *
     * @see dev.matswuuu.simulator.beeswarm.celebration.CelebrationService
     */
    private CelebrationService celebrationService;

    /** {@link #phenomenonService()}'s reason, for the wiring test. */
    CelebrationService celebrationService() {
        return this.celebrationService;
    }

    /**
     * The structure registry and its cooldown rule, built in {@link #registerBeans()} and used by
     * {@link #postInit()} to place the NPCs.
     *
     * <p>A field for {@link #sprinklerService}'s reason and with a different reader: the placer in
     * {@code postInit()} is the only thing that reaches it, and it is a boot path rather than a
     * repeating task. Not one of this class's handed-out services — the NPC's right-click callback is the
     * reader, it is reached from inside Wada, and there is exactly one of them per structure.
     *
     * @see dev.matswuuu.simulator.beeswarm.structure.StructureService
     */
    private StructureService structureService;

    /** The structure registry, for the wiring test. {@link #sprinklerService()}'s reason. */
    StructureService structureService() {
        return this.structureService;
    }

    /**
     * The NPC placer, for the same reason {@link #structureService()} exists — so a wiring test can
     * assert the composition root built one and handed it the two lookups it needs.
     */
    StructureNpcPlacer structureNpcPlacer() {
        return this.structureNpcPlacer;
    }

    private StructureNpcPlacer structureNpcPlacer;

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
     * crit rolls are deterministic under test and genuinely random everywhere else, and because
     * {@code BssEggHatchService} takes one for the same reason.
     *
     * <p><b>The two bee-amount seams are {@link BeeTypeAmounts} and they no longer refuse.</b> They
     * were {@code UnportedBeeProduction} and {@code UnportedBeeGatherAmount}, both of which threw
     * because {@code beeType.yml} was not ported; {@code configs/bee.yml} now carries all thirty-seven
     * of its entries, and one class answers both interfaces because the monolith read both numbers off
     * one {@code BeeType} record through one curve. This is the single functional win of this slice:
     * {@code PollenConversionService} is untouched and the amount arriving at it is finally real.
     *
     * <p><b>What is still not reachable is the TRIGGER, and it is worth being exact about.</b>
     * {@code BeeProductionSource} is called from exactly one place,
     * {@code ServerBeeHiveHandler.makeHoney}, which {@code BeeHiveHandler.handle} reaches only after a
     * full 720&deg; spin of a bee that belongs to a player {@code setConverting(playerId, true)} put in
     * {@code convertingBeeMap} — and the only caller of that is now {@link HiveManager}, built four
     * statements below. What changed in this slice is that the last link exists: a player who steps
     * onto the map's {@code hiveconvert} zone with pollen in the bank starts converting, and the
     * spin pays honey. The trigger is the platform's {@code ZoneIntersectionService} — see
     * {@link HiveManager} for what the platform owns and what it does not — so nothing here
     * schedules a task, and a map without the point is a no-op rather than a boot failure.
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
     * <h2>The item registrations below are ordered, and every one of them is silent when wrong</h2>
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
     * <p><b>Each family contributes its four steps as a block, and the blocks are not interleaved.</b>
     * The order is not observable from a unit test — the registrations write to independent
     * structures, and no ordering of them changes an outcome, which is itself why the order is a
     * review-time invariant rather than a runtime one. {@code BssItemWiringTest},
     * {@code BssArmorWiringTest}, {@code BssAmuletWiringTest}, {@code BssSpecialItemWiringTest},
     * {@code BssEggWiringTest}, {@code BssTreatWiringTest} and {@code BssJellyWiringTest} therefore
     * pin presence and order from this file's source, which is the only thing that can see a
     * composition root needing a live server, and pin each registration's <em>effect</em> by removing
     * it and asserting the specific failure it causes. Interleaving the families would still work;
     * grouping them is what makes "the jelly is registered the same four steps, next to the treat's"
     * a thing a reader can check with their eyes.
     *
     * <p><b>Two families break the "four steps and nothing else" pattern and say so at their
     * blocks.</b> The eggs take five, because the monolith generated thirty-seven certain eggs at
     * config time and those arrive through a second {@code registerConfig}; and the jelly's block sits
     * <em>after</em> the hatch service's construction rather than beside the treat's, because the jelly
     * transform takes that service as a constructor argument — the monolith's {@code JellyManager}
     * called {@code EggManager.transform}, and the placement rule has to exist once.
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

        // Assigned to a FIELD rather than left a local, because it is the one service in this file
        // whose lifetime is not this class's: postInit() starts its scheduled task. It is also the
        // first of the three fields in the block at the top of this file, and the same three that
        // made up the GameServices record this replaced.
        this.beeController = new ServerBeeEntityController();
        PollenConversionService conversionService =
                new PollenConversionService(this.beeController, collectionProgress);

        // The two per-bee-type amounts, one class answering both seams, and the SUPPLIER rather than
        // a bound bean: a /sim reload rebinds `simulator.beeswarm.bee` into a fresh instance, so a
        // captured bean would freeze every production amount at boot.
        new ServerBeeHiveHandler(
                this.beeController,
                new WorldHiveSlots(worldService),
                conversionService,
                new BeeTypeAmounts(configModule.getBeeTypeConfig()),
                this::findPlayer);

        // The hive's TRIGGER, and the fourth and last link: it is the only caller of setConverting in
        // the whole repository, so before this line a proven payout could not be started on a live
        // server no matter how much pollen a player banked. Everything downstream of it already
        // worked as of the bee-type slice, which is what makes this the whole remaining gap.
        //
        // It is a ZoneIntersectionListener, so the platform owns the four-tick tick, the JOIN/LEAVE
        // diff and the quit path - the monolith's Wada Zone and its Spring quit listener both. All
        // this line does is hand the platform a predicate and two callbacks, which is why the class
        // is thirty lines rather than the monolith's Spring component.
        //
        // ORDER IS LOAD-BEARING and it is the same constraint the two statements above record:
        // HiveManager reads the chain back through getHandler(BeeHiveHandler.class) from onEnter and
        // onExit, and the chain is populated as a side effect of ServerBeeHiveHandler's constructor.
        // Built before the handler, a player who walked onto the zone in the first four ticks after
        // this method ran would find no handler, warn, and stay unconverted until they left and came
        // back.
        //
        // `this::findPosition` is the platform's position read, in the same seam shape as the
        // `this::findPlayer` above: the composition root is the only place that knows how a player is
        // resolved from a Bukkit entity. Main thread only, and it is - ZoneIntersectionService's
        // updateStates is a Bukkit repeating task.
        //
        // NOT one of this class's handed-out services: its only reader is the platform's
        // ZoneIntersectionService, which holds registered listeners in a set of its own, exactly as
        // PollenConversionService above is reachable only through beeController.getHandler.
        zoneIntersectionService.addListener(new HiveManager(
                this.beeController,
                // The zone resolves from an Optional, not requireLocation("hiveconvert"). The
                // platform's requireLocation throws IllegalStateException on a missing point, and
                // this line runs inside registerBeans() - so a map that does not declare the point
                // would take the plugin down before postInit() starts the bee tick. A missing point
                // logs one WARN naming the scanned world ids and makes every predicate answer false,
                // which is the same contract WorldHiveSlots has for hiveslot. See HiveZone.
                new HiveZone(worldService),
                this::findPosition));

        // The ability catalogue's index, and a statement here with no assignment. It is
        // built for what its constructor does: AbilityService reads all eighteen ability suppliers
        // and throws if two kinds declare the same ability name, so a duplicated name in
        // ability.yml is a failure here - at boot, in the composition root - rather than an
        // ability no bee can ever reach, discovered later.
        //
        // It is NOT one of this class's handed-out services, and that is the rule its class comment
        // states: a service nothing reads is a lie the compiler cannot catch. Nothing reads it today,
        // and
        // TokenService below is NOT what unblocks it: four of the seven steps of
        // ServerBeeAbilityHandler.getToken still have no input on this platform - the AbilityType
        // derivation needs User.getTargetMobs() and "which field is the player standing in", the
        // passability scan needs the NMS World, and the ability slots come from beeType.yml. The
        // wave that ports those registers the handler, gives this a reader, and adds the component
        // in the same commit; BssAbilityHandler's javadoc says what registering it early would cost.
        new AbilityService(configModule.getAbilityKinds());

        // The token registry, and the second statement here with no assignment, for the same reason.
        // It owns the whole lifecycle of a BssToken - spawn, the proximity sweep that collects one,
        // expiry, the triangulation-style bulk collection, and the bss:tokens-remove the client needs
        // when a token was consumed by something other than standing in it - and nothing on this
        // platform produces the first token. See TokenService's class comment for the four missing
        // inputs and for why the 1.25Hz sweep is NOT scheduled here: a sweep over an always-empty
        // registry is a Bukkit task that can never do anything, and SafeScheduler exists because a
        // task that dies silently is this project's signature failure.
        //
        // `messageService` is a protected SimulatorModule field assigned in preInit(), which has run.
        // `Bukkit::getPlayer` and `this::findPlayer` are the third and fourth seams of this shape in
        // this file, after this::findPosition and this::findPlayer itself, and for the same reason:
        // the platform's SimulatorPlayerService has no online-player accessor and SimulatorPlayer.get
        // is a static that goes through Bukkit, so the composition root is the only place that knows
        // how a player is resolved. Main thread only when they are used - both are read from inside a
        // collection path.
        new TokenService(messageService, Bukkit::getPlayer, this::findPlayer);

        // findWorld is the id -> Bukkit World direction of the one world translation, and it is a NAMED
        // local rather than a second inline lambda because two consumers need it and a world
        // identity resolved two ways is the hazard this whole change exists to remove: the NPC
        // placer (below) and the bubble sweep's WorldFlowers lambda. SimulatorWorldService has no
        // Bukkit-world accessor, so this file is the only place that knows how an id becomes a World.
        //
        // `.orElse(null)` for a world that resolves to nothing is the same answer the placer already
        // gave: getWorlds() is loaded state and getMap() is its pasted map, so a world whose map has
        // not finished pasting answers null, and neither consumer wants a throw for it.
        java.util.function.Function<String, World> findWorld =
                worldId -> worldService.getWorld(worldId).map(SimulatorWorld::getMap)
                        .map(dev.matswuuu.world.BaseWorld::getWorld)
                        .orElse(null);

        // Wada's NPC manager and alert manager, resolved per call rather than once here. Two reasons,
        // and the first is the load-bearing one: Wada's module is registered before this one in
        // BeeSwarmSimulatorPlugin.init() and registerModule calls init() eagerly, so `Wada.get()`
        // succeeds - but resolving once at registerBeans() and caching it would freeze a manager
        // reference across a Wada reload, and the guard has nowhere to live. Per call is what lets
        // StructureNpcPlacer's existing "a missing NPC manager is a warning, not a throw" behaviour
        // be reused instead of reinvented.
        //
        // The guards are RuntimeException and LinkageError together, and the pair is not
        // interchangeable: a Wada whose component is absent throws NoClassDefFoundError, which is an
        // Error, so catching RuntimeException alone would take the plugin down over a cosmetic
        // rabbit. This is the same catch pair StructureNpcPlacer uses.
        java.util.function.Supplier<IFlexibleNPCManager> wadaNpcManager =
                () -> {
                    try {
                        return Wada.get().getFlexibleNPCManager();
                    } catch (RuntimeException | LinkageError e) {
                        throw new IllegalStateException("Wada's NPC manager is unavailable: " + e, e);
                    }
                };
        java.util.function.Supplier<IAlertManager> wadaAlerts =
                () -> {
                    try {
                        return Wada.get().getAlertManager();
                    } catch (RuntimeException | LinkageError e) {
                        throw new IllegalStateException("Wada's alert manager is unavailable: " + e, e);
                    }
                };

        // FieldService, and `worldIds` is the seventh seam of this file's function-reference seams —
        // after this::findPosition, this::findPlayer, this::findPlayer(UUID), this::findBukkitPosition,
        // the WorldFlowers lambda below and the StructureNpcPlacer lookup at
        // `worldId -> worldService.getWorld(worldId)…`. It is the mirror of that last one: the placer
        // turns an id INTO a Bukkit World, this turns a Bukkit World INTO an id, and both are this
        // file because SimulatorWorldService exposes the two calls and nothing else in the
        // repository can reach them.
        //
        // WHY THE LOOKUP IS NOT `world.getName()`, and why this line is the fix rather than a
        // rename: `configs/field.yml` declares every field as `world: 'apiary'`, which is this
        // platform's world id, while FieldService used to key its flower map on whatever Bukkit
        // called the loaded world. Both are Strings, nothing threw, and getFlowerBlock(Location)
        // answered null for every block of every field. The platform's own
        // getWorld(org.bukkit.World) compares through SimulatorWorld.getMap().getWorld() — Bukkit
        // identity, not a name — so it is the right resolution and there is nothing to reimplement.
        //
        // `orElse(null)` is a real answer, not a failure: a Bukkit world the world config does not
        // declare cannot name a field, so a lookup in one finds nothing, which is what the Location
        // overload reports for a block that is not in a field anyway. Main thread only, and it is —
        // every caller is an event handler or a Bukkit repeating task.
        FieldService fieldService = new FieldService(
                world -> worldService.getWorld(world).map(SimulatorWorld::getId).orElse(null),
                configModule.getFieldConfig());
        PollenManager pollenManager = new PollenManager(fieldService, new Random(), collectionProgress);

        // The field service is a FIELD, and for `sprinklerService`'s reason and with the same reader
        // shape: the state-expiry sweep postInit() schedules walks every flower in the game, and a
        // scheduled task is not something registerBeans() can hand to postInit() as an argument. The
        // seven statements below pass the LOCAL `fieldService` to their own constructors, so there
        // is exactly one instance and the sweep waters the very same field set the bees gather from.
        //
        // It is still not one of this class's handed-out services: no per-player hook needs it, the
        // initializer reaches the flowers through PollenManager. `null` between the two hooks, which
        // is never observable - a repeating task cannot fire before the plugin is enabled.
        this.fieldService = fieldService;

        // The ten structures and the one press rule that is ported, and the NPC placer that makes
        // them reachable. See the four statements below for what each is and why none of them is one
        // of this class's handed-out services.
        this.structureService = new StructureService(
                configModule.getStructureConfig().get().getStructuresById(),
                System::currentTimeMillis);

        // The booster rule, and the FIRST production caller of BssFieldEffectService in this
        // repository. That service's own javadoc names its monolith callers and says nothing reads
        // it here; the third of them was PlayerPressBoosterListener, and it is this line.
        //
        // Registered through StructureService.register rather than reached from a listener: the
        // monolith published a cancellable UserPressStructureEvent<Structure> that six listeners
        // typed on, and there is no application event bus on this platform - EventService is a
        // registry of timed WORLD events, not pub/sub, and adding one would be a container, which
        // AGENTS.md forbids. The five kinds with no rule are refused by name rather than silently
        // doing nothing; StructureService.missingRule(type) says what each one is waiting on.
        //
        // NOT one of this class's handed-out services: StructureService holds the rule in its own map,
        // which is exactly the shape the battle-pass and perk registrations below are described as.
        this.structureService.register(StructureType.BOOSTER, new BoosterStructureService(
                fieldService,
                // fieldEffectService is built above from effectService, which is assigned there from
                // statService. Nothing new is needed for it - the booster needed a PRODUCER, not
                // another service.
                new dev.matswuuu.simulator.beeswarm.effect.BssFieldEffectService(effectService)));

        // The dispenser rule, and the SECOND production reader of the platform's reward service.
        // `rewardService` is a protected SimulatorModule field assigned in preInit(), so it is
        // readable here by bare name, and it is NOT this repository's class: SimulatorModule builds
        // it (`new RewardService()`) and hands it its own StatRewardHandler and
        // GameObjectRewardHandler(gameObjectService, playerService). Task 37's refusal said that
        // service "does not exist here"; it existed under another name in another package, and this
        // line is what that refusal cost. It was FIVE slices of "we cannot hand out ant-pass: 1"
        // even after this line landed, because the shipped table names an item nothing declared -
        // `simulator.beeswarm.item.base.other` closes that half too, so the shipped press pays.
        //
        // gameObjectService is the second argument for ONE reason and not for the payout: the rule
        // validates every `items:` name through getDefinition before handing the row over, because
        // GameObjectRewardHandler calls create(name) and create(String) THROWS for an unknown name -
        // inside a Bukkit right-click callback, after the cooldown was charged. Validating by
        // creating would also spend a modifier roll on the way to finding out the name was unknown.
        //
        // The rule hands the platform's own handler a GameObjectReward and adds no payout path of its
        // own; GameObjectRewardHandler's body is the monolith's ItemRewardHandler line for line.
        //
        // NOT one of this class's handed-out services: StructureService holds the rule in its own map,
        // which is exactly the shape the booster registration above is described as.
        this.structureService.register(StructureType.DISPENSER, new DispenserStructureService(
                rewardService,
                gameObjectService));

        // The sprout service, and the FOURTH and last of this file's readers of the platform's
        // reward service (after the booster's field effect, the dispenser's table and the hive's
        // honey). `rewardService` is a protected SimulatorModule field assigned in preInit(), so it
        // is readable here by bare name, and it is NOT this repository's class: a sprout's pop hands
        // the platform's RewardService a list of GameObjectRewards and its own GameObjectRewardHandler
        // creates and adds each one.
        //
        // Task 37 refused the SPROUT_SUMMONER press by name - "there is no SproutService on this
        // platform at all" - and five slices inherited that sentence. Both of its causes are gone:
        // `field/` was unfrozen and the reward system landed. The rule below is registered and a
        // press summons a real sprout.
        //
        // `gameObjectService` is the second argument for ONE reason and not for the payout: every
        // row of a sprout's drop table is validated through getDefinition before anything is handed
        // over, because GameObjectRewardHandler calls create(name) and create(String) THROWS for an
        // unknown name - and a pop runs from inside a Bukkit repeating task, where an uncaught throw
        // takes the whole sweep with it and, because Bukkit permanently cancels a repeating task the
        // first time it throws, takes every later sweep too. Twelve of the twenty-six item names in
        // the shipped tables are not GameObjects in this build, so this is not hypothetical.
        //
        // `configModule.getSproutConfig()` is a SUPPLIER and the service reads `get()` per draw and
        // per pop, for BeeTypeAmounts's reason: a captured bean would freeze the weights, the two
        // durations and all seven drop tables at boot, and a `/sim reload` that rebalanced one would
        // not take effect until the next restart.
        //
        // `fieldService.getFields()` rather than the service itself: the sweep walks the fields, the
        // spawn path is handed a Field by its two callers, and nothing here needs to resolve a
        // flower. The list is copied by the constructor.
        //
        // `() -> Bukkit.getWorlds().getFirst().getTime()` is the monolith's own clock for its moon
        // rule, unchanged, and a seam because it is a Bukkit read a unit test cannot make. It is NOT
        // a world-identity comparison and is not the hazard four slices spent time on: nothing here
        // compares world names.
        //
        // `Bukkit::getPlayer` is the third of this file's player seams and for the same reason as
        // `this::findBukkitPosition`: SimulatorPlayer.getPlayer() goes through Bukkit, so the
        // service takes the resolution rather than making it. It is what lets BssSproutSystemTest
        // drive a whole spawn-grow-pop cycle and read the payloads the sweep sent.
        //
        // ORDER IS LOAD-BEARING for the reason the bee chain's is: this line comes before the
        // SPROUT_SUMMONER registration three statements below, which constructs a rule over it, and
        // long before the composed Consumer<PollenCollection> that takes a listener over it.
        //
        // NOT one of this class's handed-out services: StructureService holds the rule in its own
        // map, PollenManager holds the composed consumer, and postInit() holds the sweep.
        //
        // This is a FIELD rather than the bare `new` the ability, token, treat, jelly, passive and
        // field-effect services take, for `sprinklerService`'s reason: postInit() schedules its
        // sweep from here and a local of registerBeans() is not visible in postInit().
        this.sproutService = new SproutService(
                configModule.getSproutConfig(),
                fieldService.getFields(),
                new Random(),
                System::currentTimeMillis,
                () -> Bukkit.getWorlds().getFirst().getTime(),
                rewardService,
                gameObjectService,
                messageService,
                this::onlineBeeswarmPlayers,
                Bukkit::getPlayer,
                this::announceSprout,
                this::notifySproutPlayer);

        // The sprout summoner rule, and the THIRD registered structure kind. Its weights are the
        // monolith's five, none of them the common sprout - pressing this NPC is the way to get a
        // good sprout on purpose, where the fifteen-minute random spawn draws the common one 62% of
        // the time. See SproutSummonerStructureService for the table and for why the draw is never
        // the moon substitution.
        //
        // `fieldService` is the LOCAL declared a dozen statements above this one, so the rule asks the
        // very same catalogue the bees gather from and the sweep walks.
        this.structureService.register(StructureType.SPROUT_SUMMONER,
                new SproutSummonerStructureService(fieldService, this.sproutService));

        // Where the NPCs stand. Resolved here, in registerBeans(), because it reads the maps and the
        // worlds are platform state that exists from preInit() onward.
        //
        // The PointLookup is the one seam into dev.matswuuu.world.BaseWorld, which cannot be mocked
        // on this module's test classpath: BaseWorld's signature needs ru.cristalix.core:bukkit-api
        // and a Mockito mock of it fails with NoClassDefFoundError:
        // ru/cristalix/core/build/BuildWorldState. So the walk behind the seam - first world in id
        // order wins, an absent point is absent rather than a throw - is StructurePlacements'
        // and is tested there; these four lines are the part that cannot be. Same split, same
        // reason, as WorldHiveSlots and HiveZone.
        //
        // Deliberately NOT the platform's SimulatorWorldService.requireLocation(String): that is the
        // direct descendant of the monolith's GameWorldService.getUniquePointLocation and it THROWS
        // IllegalStateException when no world declares the name. This line runs inside
        // registerBeans(), before postInit() has started the bee tick, so a map missing one of ten
        // NPC points would take the plugin down over a map annotation. StructurePlacements.resolve
        // warns once and leaves that NPC unplaced instead.
        StructurePlacements placements = StructurePlacements.resolve(
                this.structureService.getStructures(),
                StructurePlacements.sorted(worldService.getWorlds()),
                (worldId, point) -> {
                    // getWorld(String) is Optional, deliberately: this is the platform's own answer
                    // for "is there such a world", and an empty one is not a throw.
                    Optional<SimulatorWorld> world = worldService.getWorld(worldId);
                    if (world.isEmpty()) {
                        return null;
                    }
                    Optional<dev.matswuuu.world.WorldPoint> found = world.get().getMap().getPoint(point);
                    if (found.isEmpty()) {
                        return null;
                    }
                    // getLocation(), not getAdjustedLocation(): the platform's requireLocation
                    // applies the point's tag as up to five whitespace-separated offsets and throws
                    // MalformedTagException on a non-numeric one. A map annotation must not be able to
                    // take boot down, and WorldHiveSlots reads getLocation() for this same reason
                    // and says so.
                    // The three coordinate reads live in StructurePlacements.ofLocation so they can
                    // be asserted; WorldPoint cannot be mocked here but a Bukkit Location can.
                    return StructurePlacements.ofLocation(worldId, found.get().getLocation());
                });

        // The placer, and the fourth and fifth of this file's function-reference seams after
        // this::findPosition, this::findPlayer and this::findPlayer(UUID). findWorld is the new
        // shape of the same problem: SimulatorWorldService has no Bukkit-world accessor, so the
        // composition root is the only place that knows how a world id becomes a World.
        //
        // It is built here and USED in postInit(), not called here, because placeAll() does Bukkit
        // entity work and Wada's own module is registered before this one - which is enough for
        // registerBeans(), and postInit() is the hook this file already schedules its tasks from.
        this.structureNpcPlacer = new StructureNpcPlacer(
                this.structureService,
                placements,
                this::findPlayer,
                findWorld);

        // The easter celebration. The monolith's Spring graph for it was four beans -
        // CelebrationService, EasterCelebrationProperties, CelebrationEasterManager and the two
        // event listeners - and this is the same wiring in the same order, with the listeners
        // inlined into the service's two seams because this platform has no custom-event surface.
        //
        // WHERE THE BUNNIES STAND, resolved here for the same reason the ten structure points are a
        // dozen statements above: it reads the maps, and the worlds are platform state that exists
        // from preInit() onward.
        //
        // The monolith's `gameWorldService.getAllPoints("easter-bunny")` returned every point of that
        // name across every game world, so the walk is over `worldService.getWorlds()` and takes a
        // match from EACH world rather than stopping at the first - a single point per world, which
        // is the shape getAllPoints had. StructurePlacements.resolve cannot do this: it is
        // first-match-wins over world id order, because a structure declares ONE point and a
        // celebration declares a NAME that several worlds may each answer. So this loop is its own
        // and is not folded into StructurePlacements.
        //
        // `getLocation()`, not `getAdjustedLocation()`, for the reason the PointLookup seam above
        // states: the platform's requireLocation applies the point's tag as up to five
        // whitespace-separated offsets and throws MalformedTagException on a non-numeric one, and a
        // map annotation must not be able to take boot down. WorldHiveSlots reads getLocation() for
        // this same reason.
        //
        // The `.add(0.5, 0, 0.5)` centring is the monolith's `UtilV3.toLocation(point.getV3(), world)
        // .add(0.5, 0, 0.5)` and it belongs HERE rather than in CelebrationEasterManager: the
        // manager receives block centres as data and its unit test does not need a world to make
        // one. It is a point's own centring, not a rule the celebration has.
        // `findWorld.apply(worldId)`, and deliberately the NAMED local rather than a third
        // world-id-to-Bukkit-World resolution in this file: that local's own comment calls a world
        // identity resolved two ways the hazard this change exists to remove, and three live bugs
        // came from the old `World.getName()` mismatch. This block is a fourth consumer of it.
        List<Location> bunnyLocations = new ArrayList<>();
        for (String worldId : StructurePlacements.sorted(worldService.getWorlds())) {
            Optional<SimulatorWorld> world = worldService.getWorld(worldId);
            if (world.isEmpty() || world.get().getMap() == null) {
                continue;
            }
            Optional<dev.matswuuu.world.WorldPoint> point = world.get().getMap().getPoint(EASTER_BUNNY_POINT);
            if (point.isEmpty()) {
                continue;
            }
            World bukkitWorld = findWorld.apply(worldId);
            if (bukkitWorld == null) {
                log.warn("The '{}' world declares a '{}' point but this server has no Bukkit world "
                                + "for it, so no easter bunny is placed there.", worldId,
                        EASTER_BUNNY_POINT);
                continue;
            }
            // The `.clone()` is load-bearing. WorldPoint.getLocation() hands back an object the map
            // owns, and `setWorld` + `add` on it would mutate the map's own instance - so every
            // world that declared this point would share one Location and every bunny would stand in
            // the last world resolved. `add` alone would not alias, but the clone is what makes the
            // setWorld below safe.
            Location centre = point.get().getLocation().clone();
            centre.setWorld(bukkitWorld);
            bunnyLocations.add(centre.add(0.5, 0, 0.5));
        }
        if (bunnyLocations.isEmpty()) {
            // A warning rather than a failure, and the same call StructureNpcPlacer's missing-NPC-
            // manager branch makes. `easter-bunny` is a MAP point name with no config key behind it,
            // so this is the only place the absence can be noticed - and it is exactly the
            // map-level unknown configs/event.yml records for its `event-text` and `event-portal`
            // objects. A celebration that starts, announces and stands no bunnies is a dead easter,
            // not a broken server, so nothing here throws.
            log.warn("No game world declares a '{}' point, so the easter celebration will start and "
                    + "stand no bunnies. The name lives in the MAP files, not in any config; see "
                    + "configs/celebration.yml.", EASTER_BUNNY_POINT);
        }

        // The Wada seam, and deliberately a LOCAL rather than a field. Its only reader is the
        // CelebrationEasterManager constructor two statements down, and AGENTS.md's rule is that a
        // service with no reader is a bare `new` - never a field. The three calls are the monolith's
        // three Wada calls verbatim; see EasterBunnyPort for the javap evidence and the method table.
        //
        // `Wada.get()` is guarded exactly as StructureNpcPlacer guards it, for the same reason:
        // Wada's module is registered before this one, so its absence is a wiring bug, but it is
        // some cosmetic rabbits and taking the plugin down over it would cost every other subsystem.
        // The guards live per call rather than once at construction so a Wada that appears later
        // (it cannot - registration is by module init order) still finds the calls working.
        EasterBunnyPort bunnies = new EasterBunnyPort() {
            @Override
            public int spawn(Location location, Consumer<Player> onFound) {
                FlexibleNPC npc = FlexibleNPC.builder()
                        .entityType(EntityType.RABBIT)
                        .entityScaleData(easterBunnyScale())
                        .customName(CelebrationEasterManager.CUSTOM_NAME)
                        .location(location)
                        .shouldLookAtPlayer(true)
                        .onPlayerRightClick((player, _) -> onFound.accept(player))
                        .build();
                wadaNpcManager.get().add(npc);
                return npc.getNpcData().getEntityId();
            }

            @Override
            public boolean remove(int npcId) {
                IFlexibleNPCManager manager = wadaNpcManager.get();
                FlexibleNPC npc = manager.getNpc(npcId);
                if (npc == null) {
                    // The case the monolith crashed on: remove(npcManager.getNpc(id)) with no null
                    // check. See CelebrationEasterManager.removeBunnies.
                    return false;
                }
                manager.remove(npc);
                return true;
            }

            @Override
            public void hotBarMessage(Player player, String message) {
                wadaAlerts.get().sendHotBarMessage(
                        HotBarMessage.builder().message(message).build(), player);
            }
        };

        // The manager, and the monolith's CelebrationEasterManager with the Wada field replaced by
        // the seam above and `MessageUtil.sendMessage(gamePlayer, Palette.GREEN, ...)` replaced by
        // `this::notifySproutPlayer` - REUSED rather than a new copy, for the reason the structure
        // wiring reuses it: it is already `Player#sendMessage(String)` with the logged-out race
        // handled, and it is what makes the monolith's two "notification" lines visible at all.
        // Palette.GREEN is gone with the Wada palette the rest of this file cannot put on a test
        // classpath, and the lines carry their own leading section sign anyway.
        //
        // this::findPlayer is a Function<UUID, BeeSwarmPlayer> and the manager wants
        // Function<Player, BeeSwarmPlayer>, so the Bukkit->UUID hop is a lambda here rather than a
        // seventh function-reference seam: the manager's own javadoc records that findPlayer may
        // answer null and that the click is then skipped.
        //
        // `this::grantEasterReward` rather than handing the manager the two services it needs, and
        // CelebrationEasterManager.grantReward has the long reason: a Mockito mock of
        // BeeSwarmPlayerService fails with NoClassDefFoundError on this module's test classpath, so a
        // manager holding it would have had an untestable reward branch. The reward itself is the
        // two lines of grantEasterReward below.
        CelebrationEasterManager easterBunnies = new CelebrationEasterManager(
                bunnyLocations,
                bunnies,
                player -> findPlayer(player.getUniqueId()),
                this::grantEasterReward,
                this::notifySproutPlayer);

        // The service, with the monolith's two listeners inlined into its two seams:
        // `celebration -> easterBunnies.spawnBunnies()` is
        // CelebrationStartEasterEventListener.onEvent, and `celebration -> easterBunnies.removeBunnies()`
        // is CelebrationEndEasterEventListener.onEvent. Both were one line each and neither read the
        // payload, so a direct call is behaviourally identical for the one celebration that exists.
        // `List.of(...)` plays the role Spring's collection injection into the service's constructor
        // played; CelebrationService's javadoc names the one semantic that gives up (the listeners
        // were typed to EasterCelebrationProperties, so they were filtered by celebration kind and a
        // single Consumer is not).
        //
        // `LocalDate::now` is the monolith's `LocalDate.now()` and it is passed as a seam for the
        // reason the shipped window closed in May 2025: with the real calendar no branch of this
        // sweep is reachable. CelebrationServiceTest drives every one of them through this.
        this.celebrationService = new CelebrationService(
                List.of(configModule.getCelebrationConfig().get()),
                celebration -> easterBunnies.spawnBunnies(),
                celebration -> easterBunnies.removeBunnies(),
                LocalDate::now);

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

        // The sprinklers, and the fifth family registered with the same four steps in the same
        // order as the three above. It is NOT CountableItem and the `other` section is right for
        // it - a sprinkler is a singleton per player that never stacks, so addItem's merge branch
        // has nothing to do with one - and it is the only one of the five whose document exists to
        // make something transient (BssSprinkler.getConstructions()) unreachable across a reload.
        // See BssSprinklerDocument for why that is the monolith's behaviour reached structurally
        // rather than by the monolith's quit listener.
        GameObject.REGISTRY.registerSubtype(BssSprinkler.TYPE, BssSprinkler.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssSprinkler.TYPE, BssSprinklerDocument.class);
        gameObjectService.registerConfig(configModule.getSprinklerConfig());
        gameObjectService.registerFactory(new SprinklerItemFactory(statService));

        // The sprinkler service and its sweep, and NOT one of this class's handed-out services for
        // the reason its class comment states: the only reader is the Bukkit task registered at the
        // bottom of postInit() below, and a field nothing outside this class reads is the lie the
        // bundle exists to prevent. It is a LOCAL rather than a bare `new` because postInit needs it -
        // and the shape is the same one the effect slice uses, a `protected` field assigned here and
        // read there.
        //
        // `fieldService` is the local declared a dozen statements above this one, so the sweep
        // waters the very same FieldService the bees gather from. `this::onlineBeeswarmPlayers` is
        // the module's existing enumeration seam - the SAME method BssEffectService already takes -
        // which is why it becomes a second reader of it rather than a second copy of it.
        // `System::currentTimeMillis` is the clock the WET state's deadline is written from.
        this.sprinklerService = new SprinklerService(fieldService, this::onlineBeeswarmPlayers,
                System::currentTimeMillis);

        // The special items, and the four registrations in the same order as the three families
        // above. `BssSpecialItem` is CountableItem where the other three are not, and that is the
        // one structural difference: UseItemHandler.takeItem subtracts from a stack when the object
        // is countable and removes the whole entry when it is not, so a special item that were not
        // countable would be spent entirely by a single use of one unit. See BssSpecialItem.
        GameObject.REGISTRY.registerSubtype(BssSpecialItem.TYPE, BssSpecialItem.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssSpecialItem.TYPE, BssSpecialItemDocument.class);
        gameObjectService.registerConfig(configModule.getSpecialItemConfig());
        gameObjectService.registerFactory(new BssSpecialItemFactory());

        // The eggs, and the first family registered in FIVE registrations rather than four, because
        // the monolith declared four eggs in a file and generated thirty-seven more from the bee types
        // at config time (`CertainEggConfiguration`, an ItemProvider). Both land in the same
        // `GameObjectService.allDefinitions` map keyed by name, so they are one namespace and one
        // extra `registerConfig` over the usual four covers all forty-one.
        //
        // `registerSubtype` and `registerConfig` come first, exactly as for the three families above,
        // and the order is the one `BssItemDocument` documents: `GameObjectDocument.from` reads
        // `GameObject.REGISTRY` to learn a type string and gets null - not a throw - for a class
        // nothing registered, so a missing first line surfaces as "Unknown object type: null" on the
        // first player's save.
        //
        // The SECOND registerConfig is the generated catalogue, and `DerivedConfigSupplier` is what
        // lets a computed GameObjectConfig reach `registerConfig(ConfigSupplier)` at all - ConfigSupplier
        // has two abstract methods and there is no provider mechanism on this platform. Its
        // `onReload` fires both halves against the same instance, which is what makes a `/sim reload`
        // that adds a bee type add its certain egg in the same pass; see that class.
        GameObject.REGISTRY.registerSubtype(BssEgg.TYPE, BssEgg.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssEgg.TYPE, BssEggDocument.class);
        gameObjectService.registerConfig(configModule.getEggConfig());
        gameObjectService.registerConfig(new DerivedConfigSupplier<>(
                new BssCertainEggConfig(configModule.getBeeTypeConfig())));
        gameObjectService.registerFactory(new BssEggFactory());

        // The treats and the jellies, and the two families in FIVE registrations each rather than
        // four - the same shape the eggs took, for a different reason: a jelly's transform delegates
        // its placement to the hatch service below, so the jelly block has to come AFTER it, and the
        // treat block has nothing to say on the subject and is grouped with the egg family instead.
        //
        // `BssTreat` and `BssJelly` are CountableItem where the tool, the armour, the amulet and the
        // egg are not, and that is the one structural difference: UseItemHandler.takeItem subtracts
        // from a stack when the object is countable and removes the whole entry when it is not, so a
        // treat or a jelly that were not countable would be spent entirely by a single use of one
        // unit. See BssTreat and BssJelly for the bytecode.
        GameObject.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreat.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreatDocument.class);
        gameObjectService.registerConfig(configModule.getTreatConfig());
        gameObjectService.registerFactory(new TreatItemFactory());

        // The hatch service, and NOT one of this class's handed-out services: nothing reaches it
        // through the player
        // initializer. Its reader in the monolith was `UserUseSlotItemEvent`, a client payload on
        // `bss:slot_item_use`, and this project builds no UI - the mod module is a twelve-line stub
        // and sends nothing either way. So it is a statement with no assignment, which is the same
        // shape `AbilityService` above takes and the same reason: a component nothing reads is the lie
        // this bundle exists to prevent. It is built HERE rather than in
        // `registerMessageListeners()` because it needs `gameObjectService`, which is a `protected`
        // SimulatorModule field assigned in preInit() - the hook that owns the payload listener does
        // not run until after registerBeans().
        //
        // What it IS for today is being reachable at all: it is the only producer of a
        // `BeeSwarmPlayer.BeeEntry`, so without it the roster is always empty, the tick has nothing to
        // move and `BeeProductionSource` is never asked about anything. BssEggWiringTest drives it
        // directly, which is how the chain is exercised while the trigger is still missing.
        //
        // It is a LOCAL from this slice rather than a bare `new`, and that is the whole reason: the
        // jelly transform service below takes it, because the monolith's JellyManager called
        // EggManager.transform and the placement rule - replace in place, carry the bond, hand back a
        // certain egg for an overwritten EVENT or SECRET - must exist once and not twice. A local
        // rather than one of this class's handed-out services, because nothing outside this class
        // reads it.
        BssEggHatchService hatchService = new BssEggHatchService(
                configModule.getBeeTypeConfig(),
                gameObjectService,
                Objects.requireNonNull(beeswarmPlayerService,
                        "getPlayerService() runs inside preInit(), before registerBeans()"),
                new Random());

        GameObject.REGISTRY.registerSubtype(BssJelly.TYPE, BssJelly.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssJelly.TYPE, BssJellyDocument.class);
        gameObjectService.registerConfig(configModule.getJellyConfig());
        gameObjectService.registerFactory(new JellyItemFactory());

        // The `item.base.other` family, and the SIXTH item family registered with the same four steps
        // in the same order as the five above. It exists for ONE name, `ant-pass`, and that name is
        // the last door on the ant challenge: Task 53 could not make the dispenser's shipped table pay
        // because it named `ant-pass`, Task 56 could not register the ANT_ACCESSOR rule because the
        // rule spends `ant-pass`, and BssShopTest listed `ant-pass` NOT_REGISTERED for the same reason.
        // Three refusals, one missing item, and this is the item.
        //
        // `BssOtherItem` is a CountableItem for the same structural reason BssTreat and BssJelly are:
        // the monolith's `AbstractItem.amount` was a long and the ant accessor spent one with
        // `addItem(user, ANT_PASS, -1)`, so a pass is a pile. See BssOtherItem and
        // AntAccessorStructureService for the stack arithmetic, which is the part that cannot be
        // delegated to the platform.
        //
        // Unlike the tool, the armour, the amulet and the sprinkler, NOTHING here takes a
        // StatService: the monolith's `InventoryItem` declared no `buffs` at all, so there is no stat
        // in this family to enrich. And the prefix must stay OUT of
        // ConfigResourcesTest.STAT_REFERENCING_PREFIXES, which fails a listed prefix that yields zero
        // references.
        GameObject.REGISTRY.registerSubtype(BssOtherItem.TYPE, BssOtherItem.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssOtherItem.TYPE, BssOtherItemDocument.class);
        gameObjectService.registerConfig(configModule.getOtherItemConfig());
        gameObjectService.registerFactory(new BssOtherItemFactory());

        // The treat feeder, and the functional point of the slice that wrote it: `BeeEntry.bond` had
        // been READ and never WRITTEN since Task 8, so every bee on this platform was level 1 - and
        // level is what BeeUtil.getSpeed turns into a step size, so the arrival rate and the whole
        // `rate x t x step` economy were constant. This is the writer.
        //
        // It is a LOCAL now rather than a bare `new`, and the hive slot item-use listener below takes
        // it: its reader in the monolith was `UserUseSlotItemEvent` on `bss:slot_item_use`, and that
        // listener is what this slice adds. A local, because nothing outside this file reads it - the
        // same reason the hatch service above is one.
        //
        // `configModule.getBeeFeedConfig()` is a SUPPLIER, for BeeTypeAmounts's reason: a captured
        // bean would freeze the favourite-treat multiplier at boot and a `/sim reload` that changed it
        // would not take effect until the next restart.
        BssTreatFeedService treatFeedService =
                new BssTreatFeedService(configModule.getBeeTypeConfig(), configModule.getBeeFeedConfig());

        // The jelly transform, and a LOCAL for the hatch service's reason: the item-use listener takes
        // this one too, on `bss:use-jelly`. It takes the hatch service as a LOCAL declared above,
        // which is why the eggs' registration block is above the jellies' and not beside them.
        BssJellyTransformService jellyTransformService =
                new BssJellyTransformService(configModule.getBeeTypeConfig(), hatchService, new Random());

        // The hive slot's view, and a LOCAL for the same reason: it is the refresh step at the end of
        // all three listeners below. `configModule.getBeeTypeConfig()` is read once here and handed
        // over as a bound config rather than a supplier - see HiveSlotMenu's constructor comment for
        // why that one is the exception to this file's supplier rule.
        HiveSlotMenu hiveSlotMenu = new HiveSlotMenu(messageService, configModule.getBeeTypeConfig());

        // THE HIVE SLOT PAYLOAD LISTENERS, and the fourth and last piece of the core loop's input side.
        //
        // All three services above were constructed with no production caller, and each said so in its
        // own class comment for the same reason: in the monolith an item was used by putting it in a
        // hive slot, which fired a client payload on `bss:slot_item_use`, and no payload listener
        // existed. That sentence is now false, and these four lines are what made it false.
        //
        // Before them, `BeeSwarmPlayer.getBees()` had exactly one way to become non-empty - a test
        // seeding it by hand - so no player's bee chain could spin and the hive could never pay a
        // real player. CoreLoopIntegrationTest proves the loop from a seeded roster; the roster itself
        // had no producer.
        //
        // FIELDS rather than locals, for `specialItemHandler`'s reason: they are read once, by the
        // registration in a later hook, and a local of registerBeans() is not visible there. And NOT
        // one of this class's handed-out services - the readers are the platform's MessageService,
        // which dispatches from a set of its own, exactly as PollenConversionService is reachable
        // only through beeController.getHandler.
        //
        // `null` between the two hooks, which is never observable: a payload can only arrive once the
        // message service is listening, and that is registerMessageListeners().
        this.hiveSlotItemUseListener = new HiveSlotItemUseListener(
                hatchService, treatFeedService, hiveSlotMenu);
        this.useJellyListener = new UseJellyListener(
                jellyTransformService, beeswarmPlayerService, hiveSlotMenu);
        this.beeFeedModalRequestListener = new BeeFeedModalRequestListener(
                messageService, treatFeedService, configModule.getBeeTypeConfig());
        this.jellyModalRequestListener = new JellyModalRequestListener(messageService);

        // The modifiers and the modifier crates, and the last two Wave 2 item families. Each takes
        // the same four registrations as the tool, the armour and the amulet above, in the same
        // order, and both blocks sit after the jellies' rather than beside the tool's - grouping is
        // what makes "the modifier is registered the same four ways" checkable with one's eyes.
        //
        // `BssStatItemModifier` is deliberately NOT CountableItem where every treat, jelly, special
        // item and crate in this file is: a modifier is a singleton per modifier slot, and
        // addItem's merge would collapse two rolls of one definition into one stack - destroying the
        // second roll's stats and its level. That is the same trap slice 11 recorded for eggs, and
        // `BssStatItemModifier`'s class comment is where the argument lives.
        GameObject.REGISTRY.registerSubtype(BssStatItemModifier.TYPE, BssStatItemModifier.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssStatItemModifier.TYPE, BssStatItemModifierDocument.class);
        gameObjectService.registerConfig(configModule.getModifierConfig());
        gameObjectService.registerFactory(new StatItemModifierFactory(statService));

        GameObject.REGISTRY.registerSubtype(BssModifierLootbox.TYPE, BssModifierLootbox.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssModifierLootbox.TYPE, BssModifierLootboxDocument.class);
        gameObjectService.registerConfig(configModule.getModifierLootboxConfig());
        gameObjectService.registerFactory(new ModifierLootboxFactory());

        // The modifier service, and NOT one of this class's handed-out services. Its readers in the
        // monolith were
        // five payload listeners on bss: channels this project has no client for, so the crate is the
        // one path that can reach it - and the crate reaches it from a UseItemHandler registered two
        // methods below, not through the player initializer. A field here would be a service whose
        // only reader is a message service.
        //
        // It is a LOCAL rather than a bare `new` because the crate handler below takes it, and the
        // same placement rule the jelly transform has: built here, where `gameObjectService` and
        // `beeswarmPlayerService` both exist, consumed below.
        //
        // `configModule.getModifierConfig()` is a SUPPLIER, for BeeTypeAmounts's reason: a captured
        // bean would freeze every upgrade cost at boot and a /sim reload changing them would not take
        // effect until the next restart.
        BssModifierService modifierService = new BssModifierService(
                gameObjectService,
                Objects.requireNonNull(beeswarmPlayerService,
                        "getPlayerService() runs inside preInit(), before registerBeans()"),
                configModule.getModifierConfig());

        // The crate handler, and NOT one of this class's handed-out services: its reader is the
        // platform's
        // MessageService, like the special item handler's, and its REGISTRATION is what exists for -
        // see registerMessageListeners(). Built here because it needs the modifier service three
        // statements above, and `messageService` is a protected field assigned in preInit().
        this.modifierLootboxHandler = new ModifierLootboxHandler(
                Objects.requireNonNull(beeswarmPlayerService,
                        "getPlayerService() runs inside preInit(), before registerBeans()"),
                messageService,
                modifierService);

        // The use handler, and NOT one of this class's handed-out services: its reader is the
        // platform's
        // MessageService, which holds every registered PayloadListener in a set it dispatches from,
        // and it is reached from registerMessageListeners() below rather than from the player
        // initializer. The platform owns this registration and does it for its own
        // booster use handler at the same hook - see the override below.
        //
        // `fieldService` and `collectionProgress` are the two locals declared earlier in this
        // method, so the handler is built here rather than in registerMessageListeners(); only the
        // REGISTRATION moves, and the field exists to carry it there. `messageService` is a
        // `protected` SimulatorModule field assigned in preInit(), which has run.
        this.specialItemHandler = new BssSpecialItemHandler(
                Objects.requireNonNull(beeswarmPlayerService,
                        "getPlayerService() runs inside preInit(), before registerBeans()"),
                messageService,
                fieldService,
                collectionProgress,
                new Random(),
                Bukkit::getPlayer);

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
        // here for the reason this method is where the wiring lives. NOT one of this class's handed-out
        // services: DonateService is the reader, and it holds the processor in its own set.
        donateService.registerProcessor(new BssPerkDonateProcessor(gameObjectService, perkService));

        // The item and certain-egg donate processors, and the second and third of the four
        // DonateProcessors this project owns. SimulatorModule's eleven claim nothing that is a
        // special item, a modifier crate or a certain egg: only two of them resolve by definition
        // lookup and both claim one narrow product type each (the platform's booster and its
        // awakening catalyst), so `magic-bean`, `red-modifier-legendary-lootbox` and
        // `certain-egg-bear` had no claimant.
        //
        // The comment above deliberately does not name those two classes, and this is why:
        // BssBoosterWiringTest.theCompositionRootRegistersNoBoosterBecauseThePlatformDoes reads
        // THIS FILE'S RAW SOURCE - comments included - and fails on the substring of either booster
        // class's name. Its guard is right and this prose has to live with it; see that test.
        //
        // That is loud and free rather than a charge with no goods, which is worth being exact
        // about: DonateService.proceedPurchase calls getDonateProcessor BEFORE invoiceService.bill,
        // so an unclaimed product throws out of BuyDonateProductPayloadListener.onMessage with
        // nothing billed and nothing recorded. (The perk slice recorded this hole as "billed,
        // recorded, then thrown away"; against the resolved 4212c715 jar that is no longer what
        // happens, and this comment is the correction.)
        //
        // The two are separate REGISTRATIONS and not one processor with two branches, because
        // getDonateProcessor is findFirst() over a HashSet: BssItemDonateProcessor excludes
        // BssEggKind.CERTAIN explicitly so the two never both claim a certain egg and dispatch
        // becomes dispatch order. `getDonateProcessor` and `processPurchase` bytecode, resolved jar.
        //
        // `beeswarmPlayerService` rather than the base class's wildcard `playerService`, for
        // BssShopHandler's reason: addItem is the only public way into an inventory and its
        // parameter is the service's own type parameter, so a `SimulatorPlayerService<?>` would not
        // compile at the call site. The narrowing happens once, in getPlayerService().
        //
        // NOT one of this class's handed-out services: DonateService is the reader, and it holds
        // registered processors in its own Set.
        donateService.registerProcessor(new BssItemDonateProcessor(
                gameObjectService,
                Objects.requireNonNull(beeswarmPlayerService,
                        "getPlayerService() runs inside preInit(), before registerBeans()")));
        donateService.registerProcessor(new BssCertainEggDonateProcessor(
                gameObjectService,
                Objects.requireNonNull(beeswarmPlayerService,
                        "getPlayerService() runs inside preInit(), before registerBeans()")));

        // The honey donate processor, and the fourth. The monolith's
        // PlayerSucceedDonateHoneyEventListener was one line, `addHoney(gamePlayer, amount)`, and
        // its `addHoney` did THREE things: banked the balance, fired
        // `UserCompleteTaskEvent(MAKE_HONEY, honey)` and wrote the total-honey leaderboard. The
        // balance is the `honey` GameResource; the other two are `collectionProgress.recordHoney`,
        // the same local declared at the top of this method and the bridge the funnel and the hive
        // already pay through. Crediting only the balance would be real money no quest and no
        // leaderboard ever sees.
        //
        // It takes the bridge rather than building a new one because CollectionProgressBridge has no
        // constructor a second one could be built from that would not be a second thing to keep in
        // step - it wraps the platform's IPlayerStatisticService and AbstractModule's executor,
        // which only preInit() and this method respectively have.
        donateService.registerProcessor(new BssHoneyDonateProcessor(
                Objects.requireNonNull(beeswarmPlayerService,
                        "getPlayerService() runs inside preInit(), before registerBeans()"),
                collectionProgress));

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

        // The effect system, and the fourth hand whose stat provider BeeSwarmPlayer's constructor
        // registers. `statService` is needed because an effect's buffs are enriched when they start
        // - `StatService.enrich` writes displayName and textureDisplay, and an un-enriched stat
        // renders as the literal string "null +800" on a stat screen. `System::currentTimeMillis` is
        // the clock, injected so a test can drive expiry without waiting out a 900-second dice; see
        // BssEffectService's class comment, which is the long version of that.
        //
        // `this::onlineBeeswarmPlayers` is the third seam of this shape in this file, after
        // `this::findPlayer` and `this::findPosition`, and for the same reason: the platform's
        // SimulatorPlayerService has NO online-player accessor (javap against the resolved
        // 20261001.214404-998 jar - its whole public surface is addItem/takeItem/takeItemsByIds/
        // hasEnoughItems/addItems/takeItems/getResources/initializeInventory), so the composition
        // root is the only place that knows how a player is enumerated. Main thread only, and it is:
        // the only caller is BssEffectService.expireAllOnline, from inside a Bukkit repeating task.
        this.effectService = new BssEffectService(
                statService,
                System::currentTimeMillis,
                this::onlineBeeswarmPlayers);

        // The flame and the bubble, and the FOURTH and FIFTH consumers of `pollenManager`. Both are
        // spawned by a bee that finishes a gathering trip, they both pay back through
        // PollenManager, and both are read from a config prefix that was `deferred | later` until
        // this slice. `effectService` is read here because it is a `protected SimulatorModule` field
        // assigned in preInit() - the flame's heat container is the only game caller of
        // BssEffectService.start outside the ability and booster waves.
        //
        // Neither is one of this class's handed-out services: the readers are the two sweeps this
        // file schedules in postInit() below, and a field nothing outside this class reads is the lie
        // the bundle exists to prevent. They
        // are `protected` FIELDS rather than locals because postInit() needs both, and that is the
        // same shape the effect and sprinkler slices use.
        //
        // `this::findPlayer` is the seam ServerBeeGatherHandler already documents and `this::findBukkitPosition`
        // is a fifth of this file's function-reference seams, for the same reason: SimulatorPlayer.get
        // is a static that goes through Bukkit and SimulatorPlayerService has no online-player
        // accessor, so the composition root is the only place that knows how a player is resolved or
        // where they are. Both are main-thread-only reads and both are only reached from a Bukkit
        // repeating task or from the bee tick.
        this.flameService = new FlameService(
                fieldService,
                pollenManager,
                this.effectService,
                configModule.getFlameConfig(),
                configModule.getBeeTypeConfig(),
                this::findPlayer,
                this::findBukkitPosition,
                System::currentTimeMillis);

        // `worldFlowers` is the sixth seam and the only one that takes a world rather than a
        // player: BubbleService asks the WORLD whether a block is still a flower, which is a
        // Block#getTypeId() read. Its argument is a `SimulatorWorld` id — the same identity a
        // FieldPosition carries — so it is resolved with `findWorld` below, which is the id ->
        // Bukkit World direction, and NOT with `Bukkit.getWorld(id)`, which would look a Bukkit
        // world name up under a platform id and answer null for every world the platform manages.
        // That resolution is null for an unloaded world, which is the right answer here: a bubble in
        // an unloaded world pays nothing and stays until it expires, where the monolith would have
        // paid out of a block the world no longer held.
        this.bubbleService = new BubbleService(
                fieldService,
                pollenManager,
                configModule.getBubbleConfig(),
                (world, x, y, z) -> {
                    World bukkitWorld = findWorld.apply(world);
                    return bukkitWorld != null && PollenBlocks.isPollen(bukkitWorld.getBlockAt(x, y, z));
                },
                this::findPlayer,
                this::findBukkitPosition,
                System::currentTimeMillis);

        // The phenomenon system, and the FIRST producers of the two multiplier fields the flame and
        // bubble slices carried at their defaults and named as missing. `DraughtPhenomenonHandler`
        // writes FlameService.setLifetimeMultiplier and `RainPhenomenonHandler` writes
        // BubbleService.setSpawnProbabilityMultiplier - the two lines each of those classes' javadoc
        // pointed at and refused to invent.
        //
        // ORDER IS LOAD-BEARING for the same reason the bee chain's is: both handlers take
        // `this.flameService` and `this.bubbleService`, which are assigned six statements above, and
        // the phenomenon service must exist before postInit() schedules its sweep. A phenomenon would
        // otherwise start with a null multiplier to write into.
        //
        // `System::currentTimeMillis` is handed to the service AND to both handlers, and it must be
        // the same one: the service compares deadlines the handlers wrote against its own clock, so
        // two clocks disagreeing by a millisecond would expire a phenomenon a millisecond early or
        // late. That is the reason each handler takes a LongSupplier rather than reading the wall
        // clock itself.
        //
        // The TWO-HANDLER list is deliberate and PhenomenonService's javadoc is the argument: two of
        // the monolith's four phenomena have no handler here at all - `snow` needs a flower-freeze
        // data class in the frozen `field/` package, and `goo-slime` needs NMS slimes and a
        // GooService - and registering an empty handler for either would announce a phenomenon that
        // cannot happen. PhenomenonService filters the ids it has no handler for out of its picker
        // and warns once naming them; `configs/phenomenon.yml` says so beside the numbers.
        //
        // `this::stormEverywhere` is the seventh seam of this file's function-reference seams and
        // the first one that takes NO argument but a boolean: the monolith's three handlers all
        // looped over `gameWorldService.getGameWorlds().values()`, so "every world" is the shape of
        // the operation rather than a decision a phenomenon makes.
        this.phenomenonService = new PhenomenonService(
                configModule.getPhenomenonConfig(),
                List.of(
                        new DraughtPhenomenonHandler(
                                configModule.getDraughtPhenomenonConfig().get(),
                                this.flameService,
                                System::currentTimeMillis),
                        new RainPhenomenonHandler(
                                configModule.getRainPhenomenonConfig().get(),
                                this.bubbleService,
                                fieldService,
                                this::stormEverywhere,
                                System::currentTimeMillis)),
                System::currentTimeMillis,
                this::announcePhenomenon);

        // The two gathering passives, composed into the ONE Consumer the gather handler takes.
        //
        // The monolith's ServerBeeGatherHandler fired a Bukkit event and these were two of its
        // listeners; this platform has no event bus and this repository flattens an event into a
        // direct call - CollectedToken, SprinklerService.place, StructureService.press and now this.
        // So the composition happens HERE, in one lambda, rather than as a listener list the
        // handler would have to iterate: a registry would be the second invisible place behaviour
        // could appear from, and this file already has enough wiring to read.
        //
        // Each listener is handed the SAME `new Random()` pattern rather than its own. That is not
        // a shared-dice decision: `Random` is not thread-safe, every caller here is the bee tick on
        // the main thread, and one instance means one stream of rolls rather than two correlated
        // ones. The Crit rolls inside PollenManager are on a separate Random for the same reason
        // PollenFixtures.FixedRoll exists: a test that has to fix a roll needs to fix it in one
        // place.
        FlameGatherListener flameGather =
                new FlameGatherListener(this.flameService, configModule.getBeeTypeConfig(), new Random());
        BubbleGatherListener bubbleGather =
                new BubbleGatherListener(this.bubbleService, configModule.getBeeTypeConfig(), new Random());
        Consumer<GatheredBee> onGathered = gathered -> {
            flameGather.accept(gathered);
            bubbleGather.accept(gathered);
        };

        new ServerBeeGatherHandler(
                this.beeController,
                fieldService,
                pollenManager,
                new BeeTypeAmounts(configModule.getBeeTypeConfig()),
                this::findPlayer,
                onGathered);

        // The three WALKING passives, the player-side sibling of the two gathering ones above, and
        // the other consumer of `pollenManager` in this file besides the bees.
        //
        // NOT one of this class's handed-out services, for this class's reason: its reader is the
        // Bukkit task registered in postInit() below, and a field nothing outside this class reads
        // is the lie the bundle exists to prevent. It is a FIELD rather than a local for the reason
        // effectService and sprinklerService are: postInit() needs it.
        //
        // `this::onlineBeeswarmPlayers` is the FOURTH reader of the module's enumeration seam - the
        // same method reference BssEffectService and SprinklerService already take - rather than a
        // second copy of the Bukkit.getOnlinePlayers() walk, and `this::findBukkitPosition` is the
        // same seam the flame and bubble sweeps take for the same player position. Neither is a new
        // seam in this file; both are the reason this is four lines rather than eight.
        //
        // ORDER IS LOAD-BEARING for the reason the statements above record: the sweep takes the
        // `fieldService` and `pollenManager` LOCALS declared a dozen statements earlier, so it has
        // to be built after them, and it waters and freezes the very same blocks the bees gather
        // from. Built here rather than in postInit() because postInit() may only schedule.
        this.walkingPassiveService = new WalkingPassiveService(
                fieldService,
                pollenManager,
                this::onlineBeeswarmPlayers,
                this::findBukkitPosition);

        // The two pollen-collection passives, and the second consumer of `pollenManager` in this
        // file besides the walking sweep above.
        //
        // These are two of the monolith listeners that three consecutive slices refused and this one
        // ports: PlayerCollectPollenGathering{Flame,Bubble}EventListener. Both hung off
        // PlayerCollectPollenEvent, which the monolith's PollenManager fired from INSIDE
        // collectPollen - between the second capacity clamp and the pollen payout, on the
        // pollen-and-money path, in the frozen `user/` package. That is why they were refused and why
        // the refusal was correct: writing a second copy of a money-paying path to get round a freeze
        // is duplication, and PollenManager's own javadoc recorded the omission as this wave's
        // business.
        //
        // PollenManager now fires the notification as a flattened Consumer<PollenCollection> on that
        // exact line - the same answer GatheredBee gave BeeGatherEvent - and no payout arithmetic,
        // no clamp and no ordering moved. The cancellation hook is still gone: the composed consumer
        // has no verdict to read, so a collection cannot be vetoed, and a listener that throws is
        // logged rather than propagated (Bukkit's callEvent semantics), which is what makes the
        // notification incapable of changing whether a player is paid.
        //
        // The composition is HERE, in one lambda, for the same reason `onGathered` above is: a
        // listener list inside PollenManager would be the second invisible place behaviour could
        // appear from, and this file already has enough wiring to read. It is a SETTER and not a
        // fourth constructor argument for the reason PollenManager's own field comment gives - the
        // flame and bubble services both take `pollenManager`, so the funnel cannot be handed a
        // consumer built from them at its own construction point. Same shape as
        // FlameService.setLifetimeMultiplier for a collaborator wired further down this same method.
        //
        // `new Random()` per listener, for `onGathered`'s reason: main thread only, and a test that
        // has to fix a roll fixes it in one place (PollenFixtures.FixedRoll / the listener tests'
        // AlwaysLowest).
        //
        // THE THIRD LISTENER IS THE SPROUT, and it is why PollenCollection grew a third component.
        // PlayerCollectPollenSproutListener was refused by name for the same reason these two were -
        // it hangs off the same event on the same money path - and SproutCollectPollenListener is
        // the same four statements as a Consumer<PollenCollection>. It reads PollenCollection#pollen(),
        // which the record deliberately did not carry until a reader needed it, and it writes nothing
        // but the field's Sprout, so PollenManagerNotificationTest's payout proof covers it unchanged:
        // the sprout service is built here and handed to it, and the payout comparison runs with this
        // composed consumer attached.

        // THE FOURTH LISTENER IS THE ANT CHALLENGE, and it is the one whose cancelled half is already
        // here. PlayerCollectPollenAntChallengeEventListener is the third of the seven monolith
        // listeners this seam refused by name, and it is now four statements as a
        // Consumer<PollenCollection>: resolve the field off the flower, and if it is `ant`, bank the
        // trip toward the round requirement.
        //
        // Its `event.setCancelled(true)` does NOT come across, and does not need to: `ant` is the one
        // INFINITIVE field in configs/field.yml, its flowers are InfinitiveFlowerBlocks, and
        // PollenManager's `remaining >= 1 && !infinitive` guard already means pollen taken on the
        // arena is never the player's - challenge or no challenge. That has been true since slice 9.
        // What the cancellation also did, and what did not survive, was make collectPollen return the
        // empty CollectedPollenData, whose `source()` is null, and ServerBeeGatherHandler fires
        // `onGathered` only when source is non-null - so a bee gathering on the arena no longer
        // declines to spawn a flame or a bubble. AntChallengeService's class comment names that
        // divergence, and closing it would mean giving a collection listener a veto over the funnel,
        // which PollenManager's own contract forbids.
        //
        // The service is a FIELD, not the bare `new` the ability, token, treat, jelly, passive and
        // field-effect services take, for sproutService's reason: postInit() schedules its sweep from
        // here, and a local of registerBeans() is not visible in postInit(). Its sweep is the
        // monolith's AntChallengeInfoUpdateScheduled, folded onto the service that owns the registry
        // for the reason FieldService.removeExpiredStates was folded onto FieldService - there is no
        // handler registry to fill, because the whole of that task is "for each active challenge, is it
        // still running and still in the arena, and if so tell the client".
        //
        // `this::findBukkitPosition` is the SAME seam the flame and bubble sweeps and the walking
        // passive take, not a tenth copy of the Bukkit.getOnlinePlayers walk - the arena test needs the
        // world as this platform's id and the player's exact position, which is exactly what
        // PlayerPosition carries and what a Bukkit Location would answer wrongly for.
        //
        // The two teleports are seams because AntChallengeService holds no org.bukkit.World: the
        // monolith's `player.teleport(fieldBB.getMid().add(0,1,0))` and its
        // `gameWorldService.teleportToSpawn(player, challengeWorld)`. The spawn one is the platform's
        // OWN `SimulatorWorldService.teleport(player, world)`, whose bytecode resolves a map point named
        // `spawn` and calls setCurrentWorld - so it is the descendant of the monolith's call rather
        // than a reimplementation. `getWorld(id)` is an Optional and NOT `requireWorld(id)`, which
        // throws: this line is inside registerBeans() and the platform's requireLocation throws on a
        // missing point, which would take boot down over a map annotation. Same contract HiveZone and
        // StructurePlacements have.
        //
        // NOT one of this class's handed-out services: postInit() holds the sweep and the composed
        // consumer holds the pollen half.
        this.antChallengeService = new AntChallengeService(
                fieldService,
                configModule.getAntChallengeConfig(),
                System::currentTimeMillis,
                Bukkit::getPlayer,
                this::findBukkitPosition,
                this::findPlayer,
                rewardService,
                gameObjectService,
                new Random(),
                messageService,
                (player, mid) -> {
                    Player bukkit = player == null ? null : player.getPlayer();
                    Field arenaField = fieldService.getField(AntChallengeService.ARENA_FIELD_NAME);
                    World arenaWorld = arenaField == null ? null
                            : findWorld.apply(arenaField.getArea().world());
                    if (bukkit != null && arenaWorld != null) {
                        bukkit.teleport(new Location(arenaWorld, mid.getX(), mid.getY(), mid.getZ()));
                    }
                },
                player -> {
                    Field arenaField = fieldService.getField(AntChallengeService.ARENA_FIELD_NAME);
                    if (player == null || arenaField == null) {
                        return;
                    }
                    worldService.getWorld(arenaField.getArea().world())
                            .ifPresent(arenaWorld -> worldService.teleport(player, arenaWorld));
                });

        // The ant accessor rule, and the FOURTH registered structure kind. It is the monolith's
        // `UserPressAntAccessorListener` whole - four statements - and it is the one production caller
        // `AntChallengeService.startChallenge` has ever had. Slice 56 named two causes for its having
        // none: the item it spends, and this rule. The item is the family registered twenty statements
        // above; the rule is this one.
        //
        // ORDER IS LOAD-BEARING and it is why this registration sits HERE rather than beside the other
        // three: `antChallengeService` is a FIELD assigned by the statement above, and a rule built
        // over a field that has not been assigned yet would start challenges against null.
        //
        // `this.antChallengeService` and not a lambda, for SproutSummonerStructureService's reason: the
        // wiring test asserts the rule holds the SERVICE, and a lambda would satisfy every other
        // assertion while hiding that.
        //
        // `playerService` is the platform's own, and the rule needs it for exactly one thing - removing
        // a whole entry when the player was down to their last pass. `takeItem` takes no quantity, and
        // its entire body is `getInventory().removeItem(item)` (javap on the resolved jar), so a
        // partial spend is arithmetic on the object itself.
        //
        // `this::notifySproutPlayer` is the chat-line seam, reused rather than a tenth copy of it: it is
        // already `Player#sendMessage(String)` with the logged-out race handled, and it is what makes
        // the monolith's "no pass" refusal visible to the player at all. The string is a hardcoded
        // English literal because AGENTS.md says user-facing strings are literals and this project has
        // no i18n layer - the same decision announceSprout and PhenomenonService made.
        //
        // `beeswarmPlayerService` rather than the base class's wildcard `playerService`, for
        // BssShopHandler's reason: `takeItem`'s parameter is the service's own type parameter, so a
        // `SimulatorPlayerService<?>` would not compile at the call site. The narrowing happens once,
        // in `getPlayerService()`, which runs inside preInit() and so assigns it before this.
        //
        // NOT one of this class's handed-out services: StructureService holds the rule in its own map.
        this.structureService.register(StructureType.ANT_ACCESSOR,
                new AntAccessorStructureService(this.antChallengeService,
                        Objects.requireNonNull(beeswarmPlayerService,
                                "getPlayerService() runs inside preInit(), before registerBeans()"),
                        this::notifySproutPlayer));

        FlameCollectPollenListener flameOnCollect =
                new FlameCollectPollenListener(this.flameService, new Random());
        BubbleCollectPollenListener bubbleOnCollect =
                new BubbleCollectPollenListener(this.bubbleService, new Random());
        SproutCollectPollenListener sproutOnCollect =
                new SproutCollectPollenListener(fieldService, sproutService);
        AntChallengePollenListener antOnCollect =
                new AntChallengePollenListener(fieldService, antChallengeService);
        pollenManager.setCollectionListeners(collected -> {
            flameOnCollect.accept(collected);
            bubbleOnCollect.accept(collected);
            sproutOnCollect.accept(collected);
            antOnCollect.accept(collected);
        });

        // The passive subsystem's client half, and a statement here with no assignment, the shape
        // AbilityService and TokenService above take and for their reason. Its two methods send
        // `bss:psv-update`, the frozen BssChannel constant that has been in commons
        // since before this file's first line was written, and its only two callers in the monolith
        // were client listeners - the equip-shop payload listener and the mod-loaded listener -
        // neither of which exists without a client. See PassiveAbilityService for why that is the
        // TokenService shape rather than the bundled one, and what has to become reachable
        // before it has a caller.
        new PassiveAbilityService(messageService, Bukkit::getPlayer);

        // The badge catalogue, and the ONE service in this file whose reader is another class:
        // BeeSwarmPlayerInitializer.initializeData. It is assigned to a field here rather than left as
        // a statement like AbilityService above because the badge BONUSES reach getStatValue through
        // a per-player StatProvider, and the platform's only per-player hook is that initializer -
        // which is constructed with THIS module. So a reader exists and the field is how it is
        // reached. See the class comment for what makes this one a component and the other eight
        // statements in this method not one.
        //
        // BssBadgeService's constructor is where configs/badge.yml's structural invariants are
        // checked: the two per-rank lists are indexed off by one against each other and a wrong
        // size binds, validates, and grants a NEIGHBOURING rank's bonus forever. A boot failure
        // naming the badge is the difference between a config defect and a balance bug.
        this.badgeService = new BssBadgeService(configModule.getBadgeConfig());

        // The field-effect executor, FieldEffectManager, and a statement with no assignment for this
        // class's reason: its three callers in the monolith were the dice and glitter use handlers,
        // and neither item family is ported (`item/` is frozen for this wave and
        // `item/usable/{boostItem,diceItem,glitter}.yml` have no prefix here). See
        // BssFieldEffectService's class comment for the whole argument, and for the two client
        // payloads it deliberately does not send.
        new BssFieldEffectService(this.effectService);

        // The equipment service, and the third and last field in the block at the top of this class.
        // It has NO reader, which is the class comment's one named exception and not an oversight:
        // its one production caller in the monolith was ChangeEquipmentPayloadListener on
        // bss:change-equipment, a client payload this wave does not build, and inventing a second
        // caller would be inventing gameplay. Assigned LAST so it is the last thing this method does,
        // which is the same position it held inside the GameServices record it replaces.
        this.equipmentService = new BssEquipment(gameObjectService);
    }

    @Override
    protected SimulatorPlayerFactory<?> getPlayerFactory() {
        return new BeeSwarmPlayerFactory();
    }

    /**
     * Runs from {@code postInit()}, after {@link #registerBeans()}, so this class's own service
     * fields are set.
     *
     * <p>The nineteen platform services are read by bare name: they are {@code protected} fields of
     * {@code SimulatorModule} and this class is its subclass. Passing them one by one is what the
     * base constructor takes; the only game-specific argument is {@code this}, kept first so later
     * waves do not disturb the platform block.
     *
     * <p>That first argument <b>is</b> the bundle: the initializer used to take a {@code GameServices}
     * record, and the record used to be this class's job, so the initializer now takes the module
     * itself and reads the one service it needs off {@link #badgeService()}. Nothing else about the
     * call changed — the arity is the same twenty-one, the game-specific argument is still first,
     * and the platform block is untouched.
     *
     * <p><b>No {@code requireNonNull} here any more, and that is the one deliberate loss.</b> The
     * bundle used to be a handoff between two methods and {@code Objects.requireNonNull} on it turned
     * "someone moved the assignment out of {@code registerBeans()}" into a failure at boot. Passing
     * {@code this} cannot be null — the hook is an instance method — so the initializer receives a
     * module whose fields may be unset and calls {@code badgeService()} during a login instead. The
     * ordering is not weakened: {@code postInit()} still refuses to schedule against a null
     * {@link #effectService}, and {@link BssBadgeWiringTest} asserts the initializer reads the field
     * rather than a copy it was handed at construction.
     */
    @Override
    protected SimulatorPlayerInitializer<?> getPlayerInitializer() {
        return new BeeSwarmPlayerInitializer(
                this,
                worldService, playerService, resourcePackService,
                statService, gameObjectService, auraService, petService, perkService,
                eventService, settingsService, notificationService, visualObjectService,
                configModule.getGameResourceConfig(), guideService, battlePassService,
                questService, boosterService, rebirthService, vipService, chatService,
                leaderboardService);
    }

    /**
     * <b>The one hook that runs too early.</b> {@code SimulatorModule} calls this at the top of its
     * {@code preInit()}, which {@code AbstractModule.init()} runs <em>before</em>
     * {@link #registerBeans()}. So this method may only touch what the base class has already
     * assigned: {@code donateService} and {@code configModule} are both set by then, while
     * {@code statService}, {@code gameObjectService} and {@code guideService} are not — which is
     * why no field of this class can be read here, and why {@link BeeSwarmPlayerService} takes only
     * the two the base constructor needs. It is also why {@link #getPlayerInitializer()} hands this
     * module over whole instead of a service it built: nothing in this class exists yet at this point
     * in the boot, so the only thing the initializer could be given is the object that will own them.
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
     * Registers {@link WorldChangeNotifier}, and the one line this family owns of the platform's
     * Bukkit-listener hook.
     *
     * <p>{@code SimulatorModule.registerEventListeners()} registers <b>28</b> listeners of its own —
     * verified in the resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar, where the
     * method is 28 {@code registerEvents} calls against
     * {@code plugin.getServer().getPluginManager()}. Two of them matter to this repository directly:
     * {@code ZoneIntersectionService}, which holds {@link HiveManager}, and
     * {@code PlayerJoinEventListener}, which runs the player initializer that teleports to the
     * starting world. A {@code WorldListener} is in there too, and it is the reason this family is
     * one class rather than three — see {@link WorldChangeNotifier}.
     *
     * <p><b>{@code super.registerEventListeners()} first, always</b>, for
     * {@link #registerMessageListeners()}'s reason one hook over: dropping it would unregister the
     * zone service, so {@code HiveManager} would never be polled and no player could ever start a
     * conversion — a silently dead hive rather than an error. {@code BssWorldWiringTest} asserts the
     * ordering from source, because nothing at runtime can.
     *
     * <p><b>A bare {@code new}, not a field</b>, and for this class's own rule: the reader is
     * {@code PluginManager.registerEvents}, a registry that keeps its own list, so a field here would
     * be a second reference to something already reachable. The same shape as
     * {@link AbilityService} and {@link TokenService}, and for the same reason.
     *
     * <p><b>The two lambdas are this file's tenth and eleventh seams</b>, and the reasons are
     * {@link #findWorld(String)}'s and {@link #findPosition(SimulatorPlayer)}'s:
     * {@link WorldChangeNotifier} must not name a {@code World}, and the only place that can translate
     * a Bukkit world into a {@link SimulatorWorld} id is here, where {@code worldService} is
     * reachable. Written out rather than delegated to the existing {@link #findWorld(String)} local
     * because that one resolves id&rarr;Bukkit and this one resolves Bukkit&rarr;id — the two
     * directions of the same translation, and {@link #findBukkitPosition(UUID)} already shows the
     * second direction spelled the same way.
     */
    @Override
    protected void registerEventListeners() {
        super.registerEventListeners();
        plugin.getServer().getPluginManager().registerEvents(
                new WorldChangeNotifier(
                        () -> worldService.getStartingWorld().getId(),
                        world -> worldService.getWorld(world).map(SimulatorWorld::getId).orElse(null)),
                plugin);
    }

    /**
     * Registers the special-item use handler, and the one line this family owns of a hook the
     * platform already has.
     *
     * <p>{@code SimulatorModule.registerMessageListeners()} is where the platform registers its own
     * booster use handler — verified in the resolved
     * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar, where the last statement of the
     * method is a {@code messageService.registerListener(...)} for it. It is also the only
     * {@code registerListener} call in the whole of simulator-core, so there is no other door.
     *
     * <p>The handler's type name is not written out here because
     * {@code BssBoosterWiringTest.theCompositionRootRegistersNoBoosterBecauseThePlatformDoes}
     * asserts that this file does not contain it at all — that booster registration is the
     * platform's alone. Naming it would break that assertion for a mention that registers nothing.
     *
     * <p><b>{@code super.registerMessageListeners()} first, always.</b> Dropping it would silently
     * unregister the platform's booster use path, and nothing in this repository would fail: a
     * player pressing "use" on a purchased booster would get no response and no error. That is the
     * class of defect this project keeps being bitten by — a registration that is silent when
     * missing — so the ordering is asserted from source by
     * {@code BssSpecialItemWiringTest.theSpecialItemHandlerIsRegisteredAfterThePlatformsOwn}.
     *
     * <p>Why the handler is built in {@link #registerBeans()} and registered here rather than both
     * happening here: it needs a {@link FieldService} and a {@code CollectionProgressBridge}, and
     * both are constructed in {@code registerBeans()} — which runs earlier, from
     * {@code AbstractModule.init()}'s {@code preInit() → registerBeans() → postInit() →
     * registerEventListeners() → registerMessageListeners()} order. See
     * {@link #specialItemItemHandler()} and {@link #specialItemHandler}.
     *
     * <p><b>No channel was added.</b> {@code UseItemHandler.getChannel()} is the hard-coded
     * {@code "sim:use-item"} — a {@code ldc} in the resolved jar, not a method a subclass can
     * influence — so registering a subclass of it is a listener on the <b>platform's</b> channel.
     * The frozen {@code BssChannel.USE_ITEMS = "bss:use-items"} has no server-side listener and is
     * not what this listens on; the mod module is a twelve-line entrypoint and sends nothing either
     * way, so what a client presses is still Wave 3.
     */
    @Override
    protected void registerMessageListeners() {
        super.registerMessageListeners();
        messageService.registerListener(Objects.requireNonNull(specialItemHandler,
                "registerBeans() must run before registerMessageListeners()"));
        // The crate handler, on the SAME channel as the special item handler and the platform's own
        // booster handler - `UseItemHandler.getChannel()` is the hard-coded "sim:use-item", so all
        // three are listeners on one channel and none of them added one. Order matters only in that
        // MessageService dispatches from a set, and the three dispatch on disjoint item types
        // (`matchByGenericSuperClass`), so the order between them is a review-time invariant;
        // `BssModifierLootboxWiringTest` asserts it from source because nothing at runtime can.
        messageService.registerListener(Objects.requireNonNull(modifierLootboxHandler,
                "registerBeans() must run before registerMessageListeners()"));

        // The four hive slot listeners, on four frozen channels of their own - so unlike the two use
        // handlers above, none of them shares a channel with the platform or with each other, and
        // there is no dispatch-order invariant between them to record. `bss:slot_item_use` and
        // `bss:use-jelly` mutate a roster and are the only two that do; the two modal requests only
        // read and answer.
        //
        // `HiveSlotItemUseListener` is FIRST of the four because it is the only one that can produce a
        // bee, and a client that has just hatched one redraws the slot through it. That is a
        // readability ordering rather than a behavioural one: each of the four dispatches on its own
        // channel and MessageService never delivers two of them for one packet.
        messageService.registerListener(Objects.requireNonNull(hiveSlotItemUseListener,
                "registerBeans() must run before registerMessageListeners()"));
        messageService.registerListener(Objects.requireNonNull(useJellyListener,
                "registerBeans() must run before registerMessageListeners()"));
        messageService.registerListener(Objects.requireNonNull(beeFeedModalRequestListener,
                "registerBeans() must run before registerMessageListeners()"));
        messageService.registerListener(Objects.requireNonNull(jellyModalRequestListener,
                "registerBeans() must run before registerMessageListeners()"));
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

    /**
     * Where a player is, for the hive zone's predicate.
     *
     * <p>A function rather than a direct call for the same reason {@link #findPlayer(UUID)} is one:
     * {@link HiveManager} must be unit-testable and {@code SimulatorPlayer.getPlayer()} is a static
     * that goes through {@code Bukkit.getPlayer}, which a test cannot call. The composition root is
     * the only place that knows how a player is resolved from a Bukkit entity, so the seam lives
     * here.
     *
     * <p><b>Returns {@code null} for a player Bukkit cannot name</b>, and {@code null} is a real
     * answer rather than a failure: the platform's {@code ZoneIntersectionListener.getPlayers()}
     * walks {@code Bukkit.getOnlinePlayers()} and a player can quit between that snapshot and this
     * call, which is the same logged-out race {@code ServerBeeHiveHandler.makeHoney} drops. The
     * predicate reads {@code null} as "not in the zone".
     *
     * <p>Main thread only, and it is: the sole caller is {@code HiveManager.isIntersecting}, from
     * inside {@code ZoneIntersectionService.updateStates}, which is a Bukkit repeating task.
     */
    /**
     * Where a player is, for the flame and the bubble sweeps.
     *
     * <p>The <b>fifth</b> seam of this shape in this file, after {@link #findPlayer(UUID)},
     * {@link #findPosition(SimulatorPlayer)}, {@link #onlineBeeswarmPlayers()} and
     * {@link #findWorld(String)}, and for the same reason: {@code SimulatorPlayer.getPlayer()} is a
     * Bukkit read a test cannot make and the platform's {@code SimulatorPlayerService} has no
     * accessor at all, so the composition root is the only place that knows how a player id becomes
     * a position.
     *
     * <p><b>Returns {@code null} for a player Bukkit cannot name</b>, and {@code null} is a real
     * answer rather than a failure: a quit can land between a spawn and the sweep that services it,
     * which is the same logged-out race {@link #findPlayer(UUID)} documents and the same one
     * {@code GamePlayerUtil.getGamePlayer} returning nothing covered in the monolith. Both sweeps
     * treat it as "drop it and pay nothing".
     *
     * <p>Main thread only, and it is: the two callers are the flame and bubble sweeps, which are
     * Bukkit repeating tasks.
     */
    private PlayerPosition findBukkitPosition(UUID playerId) {
        Player bukkit = Bukkit.getPlayer(playerId);
        if (bukkit == null) {
            return null;
        }
        Location location = bukkit.getLocation();
        // The world is this platform's id, NOT `location.getWorld().getName()`, and it is
        // translated here rather than in PlayerPosition because this file is where
        // SimulatorWorldService is reachable. It has to be the SAME identity a FieldPosition
        // carries: the flame and bubble sweeps compare the two with String#equals and nothing
        // throws when they disagree, which is exactly how a guard silently turns into a match. The
        // empty string is PlayerPosition.detached's own sentinel and keeps "a world this platform
        // does not manage" unequal to every real world rather than a match for one of them.
        return new PlayerPosition(
                location.getWorld() == null ? ""
                        : worldService.getWorld(location.getWorld()).map(SimulatorWorld::getId)
                                .orElse(""),
                location.getX(), location.getY(), location.getZ());
    }

    /**
     * Turns the storm on, or off, across every game world this server has loaded.
     *
     * <p>{@link WorldWeather}'s only production implementation, and the seventh seam of this file's
     * function-reference seams — see the field for why it takes no world argument.
     *
     * <p><b>Why the resolution is here and not in the handler.</b> {@code SimulatorWorldService}
     * exposes {@code Collection<SimulatorWorld>}, a {@code SimulatorWorld} names its id, and turning
     * that into the Bukkit {@code World} {@code setStorm} lives on means
     * {@code SimulatorWorld.getMap().getWorld()} — whose return type is {@code dev.matswuuu.world.BaseWorld},
     * a class that cannot be mocked on this module's test classpath (its signature needs
     * {@code ru.cristalix.core:bukkit-api}, and a Mockito mock fails with
     * {@code NoClassDefFoundError}). {@code StructureNpcPlacer} already takes the same resolution as
     * a {@code Function<String, World>} and its own javadoc records the same split.
     *
     * <p><b>A world that resolves to no Bukkit world is skipped, not fatal.</b> {@code getWorlds()}
     * is loaded state and {@code getMap()} is its pasted map; a world whose map has not finished
     * pasting answers {@code null}, and one un-pasted map is not a reason to take every phenomenon
     * down. The monolith's loop had no such case because {@code getGameWorlds()} returned worlds that
     * were already Bukkit {@code World} objects.
     *
     * <p>Main thread only, and it is: the sole caller is the phenomenon sweep, a Bukkit repeating
     * task. Never from the injected {@code executor}.
     */
    private void stormEverywhere(boolean storm) {
        for (SimulatorWorld world : worldService.getWorlds()) {
            dev.matswuuu.world.BaseWorld map = world.getMap();
            if (map == null) {
                continue;
            }
            World bukkitWorld = map.getWorld();
            if (bukkitWorld != null) {
                bukkitWorld.setStorm(storm);
            }
        }
    }

    /**
     * Delivers one phenomenon announcement to every online Beeswarm player, in vanilla chat.
     *
     * <p>{@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService}'s {@code broadcast}
     * seam, and the eighth of this file's function-reference seams for
     * {@link #onlineBeeswarmPlayers()}'s reason: the platform's {@code SimulatorPlayerService} has no
     * online-player accessor and {@code SimulatorPlayer.getPlayer()} goes through Bukkit, so the
     * composition root is the only place that knows how a player is enumerated and how a chat line
     * reaches one.
     *
     * <p><b>Vanilla chat and not a Wada notification or a payload</b>, which is a deliberate
     * simplification with a reason. The monolith's announcement was
     * {@code MessageUtil.sendAll(Palette.GREEN_LIGHT, true, I18N.BEESWARM_PHENOMENON_STARTED, name)}
     * — a Wada palette, which is not on a test classpath, and an i18n key this project does not have
     * ({@code AGENTS.md}: user-facing strings are hardcoded literals). The line itself is already
     * formatted by the service. {@code Player#sendMessage(String)} is the narrowest thing that puts a
     * sentence in front of a player with no mod, no channel and no new string, and it is what makes
     * "a phenomenon starts, is announced, and stops" observable in this build at all.
     *
     * <p>A bungee player Bukkit cannot name is skipped, which is the same logged-out race
     * {@link #findPlayer(UUID)} records and which neither branch treats as an error.
     *
     * <p>Main thread only, and it is: the sole caller is the phenomenon sweep.
     */
    private void announcePhenomenon(String message) {
        for (BeeSwarmPlayer player : onlineBeeswarmPlayers()) {
            Player bukkit = player.getPlayer();
            if (bukkit != null) {
                bukkit.sendMessage(message);
            }
        }
    }

    /**
     * Delivers one sprout announcement to every online Beeswarm player, in vanilla chat.
     *
     * <p>{@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService}'s {@code announce} seam,
     * and the ninth of this file's function-reference seams for
     * {@link #onlineBeeswarmPlayers()}'s reason.
     *
     * <p><b>This is the monolith's {@code SproutSpawnMessageListener}, which the slice brief
     * described as "client-side". It is not — it is a chat line.</b> The monolith's body was
     * {@code MessageUtil.sendAll(Palette.GREEN_LIGHT, I18N.BEESWARM_SPROUT_SPAWNED, sproutName,
     * fieldName)}, a Wada palette colour and a Russian localization key with two arguments, and
     * {@code AGENTS.md} says user-facing strings are hardcoded literals. So the two branches survive
     * as literals — a wild spawn and a summoned one are announced differently, which was the whole
     * of the {@code ..._SPAWNED} versus {@code ..._PLAYERSPAWNED} split — and the Wada palette has no
     * reader here.
     *
     * <p>{@link #announcePhenomenon(String)} is the identical decision made six months of commits
     * earlier for the weather, and this is the second reader of it in spirit and the second
     * <em>literal</em> in the file.
     *
     * <p>A bungee player Bukkit cannot name is skipped, which is the logged-out race
     * {@link #findPlayer(UUID)} records.
     *
     * <p>Main thread only, and it is: the sole callers are {@code SproutService.spawnSprout}, from a
     * structure NPC's right-click callback and from the once-a-second sweep.
     */
    private void announceSprout(String message) {
        for (BeeSwarmPlayer player : onlineBeeswarmPlayers()) {
            Player bukkit = player.getPlayer();
            if (bukkit != null) {
                bukkit.sendMessage(message);
            }
        }
    }

    /**
     * Delivers one line to one player, for a sprout's pop.
     *
     * <p>{@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService}'s {@code message} seam:
     * the monolith's {@code SproutPopListener} sent three lines per contributor through
     * {@code MessageUtil.sendMessage(gamePlayer, <palette>, <i18n key>, …)} — how much damage they
     * did, that they were not paid, and the summoner bonus. All three become hardcoded literals here,
     * and a player Bukkit cannot name is dropped rather than throwing out of a Bukkit repeating
     * task — which is the one place this seam is reached from, since a pop only happens on the sweep.
     *
     * <p><b>It is a second method rather than a third reader of {@link #announcePhenomenon(String)}</b>
     * because a sprout's pop lines are per contributor: there are up to {@code n} of them and they
     * are addressed to one player each. Broadening the phenomenon method into "send to one" would
     * have made its name a lie for its four existing callers.
     *
     * <p>Main thread only, and it is: the sole caller is {@code SproutService.pop}, from inside the
     * sweep.
     */
    private void notifySproutPlayer(BeeSwarmPlayer player, String message) {
        Player bukkit = player == null ? null : player.getPlayer();
        if (bukkit != null) {
            bukkit.sendMessage(message);
        }
    }

    /**
     * Gives a player the easter reward, {@code certain-egg-easter}. The monolith's
     * {@code playerService.addItem(gamePlayer, ItemName.CERTAIN_EGG_EASTER, 1)}.
     *
     * <p><b>Two lines, and the platform's {@code addItem} is a different signature</b> — verified
     * against the resolved {@code SimulatorPlayerService}: {@code addItem(T, GameObject)}, so the
     * monolith's name-and-count pair becomes {@code create(name)} then {@code addItem}. This is
     * {@code BssDonateItems.grant}'s non-countable branch and the right one: {@code BssEgg}
     * implements {@code GameObject} and deliberately not {@code CountableItem}, so two rolled certain
     * eggs of one species must stay two objects and a certain egg can never be a stack of one.
     *
     * <p>Not {@code BssDonateItems.grant} itself — that is a package-private class in
     * {@code beeswarm.donate} whose own class comment calls it "the one place a <em>bought</em> item
     * becomes an item", and widening a class and a method to serve a reward nobody bought would be
     * the wrong direction. {@code BssShopHandler.proceedPurchase} is the same loop and is also not
     * reusable: it wants a {@code ShopProduct} this subsystem has none of.
     *
     * <p><b>The throw is deliberately not caught here.</b>
     * {@code gameObjectService.create} refuses a definition no catalogue declares, and
     * {@code CelebrationEasterManager.grantReward} catches it, names it and says which config edit
     * invalidates the reward — so a warning reaches the log rather than a stack trace vanishing into
     * a Wada packet handler. {@code addItem} returning {@code false} needs no handling for the same
     * reason {@code BssShopHandler} needs no handling for the shop's own: the platform has already
     * sent the player "no room in the inventory".
     */
    private void grantEasterReward(BeeSwarmPlayer player) {
        Objects.requireNonNull(beeswarmPlayerService,
                "getPlayerService() runs inside preInit(), before registerBeans()")
                .addItem(player, gameObjectService.create(
                        dev.matswuuu.simulator.beeswarm.celebration.easter.CelebrationEasterManager
                                .REWARD_ITEM));
    }

    private V3 findPosition(SimulatorPlayer player) {
        Player bukkit = player.getPlayer();
        if (bukkit == null) {
            return null;
        }
        Location location = bukkit.getLocation();
        return new V3(location.getX(), location.getY(), location.getZ());
    }

    @Override
    public void postInit() {
        super.postInit();
        // Scheduled here rather than in registerBeans, and the reason is ordering, not
        // availability: SimulatorModule.preInit() already schedules eight Bukkit tasks, so this is
        // NOT the first hook to run inside a live server and should not be described as one. What
        // makes postInit the right place is that the controller is assigned in registerBeans(), and
        // registerBeans is also where the controller's world hooks become resolvable. Starting any
        // earlier would find a null controller.
        Objects.requireNonNull(beeController, "registerBeans() must run before postInit()")
                .start(plugin);

        // The effect expiry sweep, and the fourth task this file schedules. It goes through
        // SafeScheduler because an effect loop that dies silently is this project's signature
        // failure: Bukkit PERMANENTLY cancels a repeating task the first time it throws, with no
        // warning, so an unguarded expiry loop would leave every buff in the game frozen at whatever
        // it was when it died and nothing would say so.
        //
        // Scheduled from the main thread here and never from the injected `executor`, which is a
        // virtual-thread pool for I/O and database writes.
        //
        // EXPIRY_PERIOD_TICKS is 20 - one second - which is the monolith's
        // `@Scheduled(fixedRate = 1, TimeUnit.SECONDS)`. It is also the size of the window in which a
        // container that has just ended still contributes, because the effect StatProvider has no
        // clock to filter with; BssEffectService records that trade in full.
        SafeScheduler.scheduleRepeating(plugin,
                Objects.requireNonNull(effectService,
                        "registerBeans() must run before postInit()")::expireAllOnline,
                BssEffectService.TASK_NAME,
                BssEffectService.EXPIRY_PERIOD_TICKS,
                BssEffectService.EXPIRY_PERIOD_TICKS);

        // The sprinkler sweep, and the FIFTH task this file schedules. It goes through SafeScheduler
        // for the reason every task here does: Bukkit PERMANENTLY cancels a repeating task the first
        // time it throws, with no warning, so an unguarded sweep would leave every placed sprinkler
        // frozen forever with nothing saying so. SprinklerService.tick is the one scheduled method
        // in this repository that divides by a value read from a stat - `tick % SPRINKLER_RATE` -
        // which is precisely the shape of bug that takes the task down with it, and precisely why
        // the divisor is a double (NaN, no exception) rather than an int. See the class comment.
        //
        // Scheduled from the main thread here and never from the injected `executor`, which is a
        // virtual-thread pool for I/O and database writes: the sweep writes FlowerBlock.value and
        // lastIncrease, which the collection side also writes from here.
        //
        // PERIOD_TICKS is 20 - one second - which is the monolith's
        // `@Scheduled(fixedRate = 1, TimeUnit.SECONDS)` on SprinklerScheduled, unchanged. A player's
        // SPRINKLER_RATE then divides that period, so a rate of 5 fires every five sweeps.
        SafeScheduler.scheduleRepeating(plugin,
                Objects.requireNonNull(sprinklerService,
                        "registerBeans() must run before postInit()")::tick,
                SprinklerService.TASK_NAME,
                SprinklerService.PERIOD_TICKS,
                SprinklerService.PERIOD_TICKS);

        // The flame sweep, and the SEVENTH task this file schedules. SafeScheduler for the reason
        // every task here does: Bukkit PERMANENTLY cancels a repeating task the first time it
        // throws, with no warning, and FlameService.tick is the one scheduled method in this
        // repository that reads a Map of live objects and reaches PollenManager, BssEffectService
        // and a Bukkit player position in the same pass. An unguarded flame loop that died would
        // leave every flame in the game frozen at whatever it was collecting when it stopped.
        //
        // Scheduled from the main thread here and never from the injected `executor`: the sweep
        // writes FlowerBlock.value, the owner's pollen and the owner's effect map.
        //
        // PERIOD_TICKS is 20 - one second - which is the monolith's
        // `@Scheduled(fixedRate = 1, TimeUnit.SECONDS)` on FlameService.tick, unchanged. Four seconds
        // of lifetime is four of these and then a fifth that pays once more and retires the flame.
        SafeScheduler.scheduleRepeating(plugin,
                Objects.requireNonNull(flameService,
                        "registerBeans() must run before postInit()")::tick,
                FlameService.TASK_NAME,
                FlameService.PERIOD_TICKS,
                FlameService.PERIOD_TICKS);

        // The bubble sweep, and the EIGHTH. SafeScheduler for the same reason, and with more reason
        // than the flame's: BubbleService.tick is the fastest task in this file - ten ticks, so five
        // times a second - and it also reaches the WORLD through the WorldFlowers seam, where a
        // block read on an unloaded chunk is exactly the failure PollenBlocks' guard exists to
        // absorb. The guard absorbs it; an unguarded loop would not have survived the second one.
        //
        // PERIOD_TICKS is 10 - half a second - which is the monolith's
        // `@Scheduled(fixedRate = 500, TimeUnit.MILLISECONDS)`, unchanged. A bubble is popped by its
        // owner walking onto it, so this is the resolution at which "did they get there" is asked.
        SafeScheduler.scheduleRepeating(plugin,
                Objects.requireNonNull(bubbleService,
                        "registerBeans() must run before postInit()")::tick,
                BubbleService.TASK_NAME,
                BubbleService.PERIOD_TICKS,
                BubbleService.PERIOD_TICKS);

        // The phenomenon sweep, and the ninth of the thirteen this file schedules. SafeScheduler for
        // the reason every task here does, and with more reason than any of the other eight: this one
        // calls out into two OTHER services' state (FlameService's lifetime multiplier,
        // BubbleService's spawn multiplier), walks every flower in the game, turns the weather on,
        // and sends a chat line to every online player. A phenomenon loop that died silently would
        // leave whichever phenomenon was running stuck at its multipliers forever - flames living
        // twice as long, or bubbles appearing twice as often, with nothing in the server output saying
        // so - and the expiry half is the only thing that would ever have cleared them.
        //
        // Scheduled from the main thread here and never from the injected `executor`: the sweep
        // writes FlowerBlock states and the two multipliers other subsystems read.
        //
        // PERIOD_TICKS is 100 - five seconds - which is the monolith's
        // `@Scheduled(fixedRate = 5, TimeUnit.SECONDS)` on PhenomenonService.update, unchanged. It is
        // both the resolution of "is a phenomenon due" and the resolution of "has this one expired",
        // so a phenomenon can run up to five seconds past its declared end.
        SafeScheduler.scheduleRepeating(plugin,
                Objects.requireNonNull(phenomenonService,
                        "registerBeans() must run before postInit()")::update,
                PhenomenonService.TASK_NAME,
                PhenomenonService.PERIOD_TICKS,
                PhenomenonService.PERIOD_TICKS);

        // The walking-passive sweep, and the tenth of the thirteen this file schedules. SafeScheduler
        // for the reason every task here does, and with more reason than any of the other nine: this
        // one is the fastest (two ticks - the monolith's own 100ms - so ten passes a second over
        // EVERY online player) and the only one that reaches all three of a flower's mutable parts in
        // a single pass: its state map (frost and goo), its value (the gathering walk's decrease)
        // and the owner's pollen.
        //
        // It is also the only task whose body is NOT a single delegated method: WalkingPassiveService
        // guards each player internally, because SafeScheduler's guard would otherwise cost one bad
        // player the pass for every other player too. See its class comment.
        //
        // Scheduled from the main thread here and never from the injected `executor`: the sweep
        // writes FlowerBlock states and values and the owner's pollen.
        SafeScheduler.scheduleRepeating(plugin,
                Objects.requireNonNull(walkingPassiveService,
                        "registerBeans() must run before postInit()")::tick,
                WalkingPassiveService.TASK_NAME,
                WalkingPassiveService.PERIOD_TICKS,
                WalkingPassiveService.PERIOD_TICKS);

        // The flower-state expiry sweep, and the eleventh of the thirteen this file schedules. It is the
        // monolith's FlowerStateUpdateScheduled, which was its own @Scheduled(fixedRate = 1, SECONDS)
        // component and is here folded onto the service that owns the flowers - there is no handler
        // registry to fill, because the only thing the monolith's handler did was restore the block
        // under the flower and nothing on this platform writes a block.
        //
        // SafeScheduler for the reason every task here does, and this is the one where a silent death
        // is hardest to notice: the sweep only DROPS things, so a task that died leaves every wet
        // flower in the game regrowing 43% more often forever and logs nothing about regrowth at all.
        // Before this task existed there was no sweep at all, which is the defect it closes - see
        // FieldService.removeExpiredStates.
        //
        // Scheduled from the main thread here and never from the injected `executor`: the sweep
        // mutates a per-flower EnumMap, and a concurrent put/remove on an EnumMap loses entries
        // rather than going stale.
        //
        // STATE_SWEEP_PERIOD_TICKS is 20 - one second - which is the monolith's own period, so a
        // state is spent on the first sweep at or after its deadline and at worst one second late.
        // The clock is TimeUtil::millis rather than a field on the service, because the sweep's own
        // signature takes `now` - see FieldService.regrow for why that is the whole clock story.
        SafeScheduler.scheduleRepeating(plugin,
                () -> Objects.requireNonNull(fieldService,
                        "registerBeans() must run before postInit()")
                        .removeExpiredStates(TimeUtil.millis()),
                FieldService.STATE_SWEEP_TASK_NAME,
                FieldService.STATE_SWEEP_PERIOD_TICKS,
                FieldService.STATE_SWEEP_PERIOD_TICKS);

        // The sprout sweep, and the twelfth of the thirteen this file schedules. It is the monolith's
        // SproutUpdaterTask, folded onto the service that owns the sprouts for the same reason
        // FieldService.removeExpiredStates was folded onto FieldService: there is no handler
        // registry to fill because the only thing the monolith's listeners did was tell a client and
        // pay a pop, and both are now methods on the service.
        //
        // SafeScheduler for the reason every task here does, and with the most to lose: this is the
        // task that grows nothing and pays everything. It walks every field, sends a payload per
        // online player per sprout, and on a pop it rolls the whole drop table and hands it to the
        // platform's reward service. Bukkit permanently cancels a repeating task the first time it
        // throws, so an unguarded sweep that died on one unknown item name would leave every sprout
        // in the game frozen at whatever it had grown, with nothing in the server output saying so.
        // The service guards each field internally as well, because the guard's granularity is the
        // whole task - see SproutService#tick.
        //
        // Scheduled from the main thread here and never from the injected `executor`: the sweep
        // writes Field.sprout, Sprout's contribution map, the players' inventories through the reward
        // service and every online player's connection.
        //
        // PERIOD_TICKS is 20 - one second - which is the monolith's
        // `@Scheduled(fixedRate = 1, TimeUnit.SECONDS)` on SproutUpdaterTask, unchanged. It is also
        // the resolution at which a sprout's removeTime is honoured and at which its information
        // update reaches a client.
        SafeScheduler.scheduleRepeating(plugin,
                Objects.requireNonNull(sproutService,
                        "registerBeans() must run before postInit()")::tick,
                SproutService.TASK_NAME,
                SproutService.PERIOD_TICKS,
                SproutService.PERIOD_TICKS);

        // The ant challenge sweep. (Its comment read "the THIRTEENTH and last of the thirteen this
        // file schedules" until the celebration slice, which makes "and last" false; the ordinal goes
        // with it. Both numbers were already wrong before that - the celebrationService field's
        // comment has the arithmetic and names what the tests actually assert.)
        // It is the monolith's AntChallengeInfoUpdateScheduled, folded onto the service that owns the
        // challenge registry - twenty ticks, which is its own @Scheduled(fixedRate = 1,
        // TimeUnit.SECONDS), unchanged, and both the resolution at which a challenge's deadline is
        // honoured and the one at which a player who walked out of the arena is noticed.
        //
        // SafeScheduler for the reason every task here does, and with the most awkward consequence:
        // Bukkit permanently cancels a repeating task the first time it throws, and this task only
        // DROPS things, so a task that died silently would leave every expired challenge in its
        // PlayerAntChallengeData state forever - no reward, no teleport back to spawn, no end packet,
        // and nothing at all in the server output saying the challenge is stuck. The guard also cannot
        // be per-player for the reason WalkingPassiveService guards its own pass: the granularity is
        // the whole task.
        //
        // It also reaches the platform's RewardService through AntChallengeService.pay, which validates
        // every band name before handing anything over precisely because an uncaught throw here is
        // permanent. Three of the five shipped bands name `stinger`, which is not a GameObject in this
        // build, so that validation is not hypothetical.
        //
        // Scheduled from the main thread here and never from the injected `executor`: the sweep writes
        // the challenge registry, resolves a Bukkit player and their position, and sends packets.
        SafeScheduler.scheduleRepeating(plugin,
                Objects.requireNonNull(antChallengeService,
                        "registerBeans() must run before postInit()")::tick,
                AntChallengeService.TASK_NAME,
                AntChallengeService.PERIOD_TICKS,
                AntChallengeService.PERIOD_TICKS);

        // The celebration sweep, and the TENTH and last of the ten this file schedules. It is the
        // monolith's CelebrationService.updateCelebrations, whose @Scheduled(fixedRate = 1,
        // TimeUnit.MINUTES) is 1200 ticks, unchanged. The ten is the count of scheduleRepeating calls
        // in THIS file, which is what BssFlameWiringTest asserts - see the ordinal note on the
        // celebrationService field.
        //
        // SafeScheduler for the reason every task here does, and the consequence is the mirror image
        // of the ant challenge's: this task only ADDS and REMOVES, so a task that died silently would
        // leave the bunnies standing forever after their window closed - and the removal sweep is
        // the only thing that would ever take them down. One dead task, permanent NPCs, nothing in the
        // server output. The guard is not per-celebration for the reason WalkingPassiveService guards
        // its own pass: the granularity is the whole task.
        //
        // It also reaches the item grant through CelebrationEasterManager.onFound, which calls
        // BeeSwarmPlayerService.addItem - and the reward names certain-egg-easter, a GameObject that
        // BssCertainEggConfig generates from simulator.beeswarm.bee rather than from any file, so
        // removing the `easter` bee type from configs/bee.yml would turn the grant into a name no
        // catalogue declares. That is a config hazard, not a throw this guard has to survive: the
        // click runs on the packet handler, not here.
        //
        // 1200 ticks buys almost nothing, and CelebrationService's javadoc is explicit about why:
        // every comparison in the sweep is against a LocalDate, so there are two possible
        // transitions per day and this decides within sixty seconds of local midnight which day it is.
        // Preserved anyway, because a per-date timer would be a rewrite of the monolith's rule rather
        // than a port of it.
        //
        // Scheduled from the main thread here and never from the injected `executor`: the sweep's
        // start and end seams spawn and remove Bukkit NPC entities.
        SafeScheduler.scheduleRepeating(plugin,
                Objects.requireNonNull(celebrationService,
                        "registerBeans() must run before postInit()")::updateCelebrations,
                CelebrationService.TASK_NAME,
                CelebrationService.PERIOD_TICKS,
                CelebrationService.PERIOD_TICKS);

        // The ten structure NPCs, and the sixth thing this file does in postInit(). Not a
        // SafeScheduler task: it is a one-shot boot step, not a sweep, so there is nothing for the
        // guard to protect and nothing to reschedule if it dies.
        //
        // HERE and not in registerBeans() for the same ordering reason as the two sweeps above -
        // this file's service fields and the controller's world hooks are assigned in
        // registerBeans() - plus one
        // of its own: placeAll() reaches Wada's NPC manager, and Wada's module is registered before
        // this one in BeeSwarmSimulatorPlugin.init(), so it is available either way. What postInit()
        // buys is that a structure point which resolves to nothing has already been warned about by
        // StructurePlacements.resolve before any entity is spawned.
        //
        // Main thread, and it is: this is a Bukkit entity operation on the enable path.
        Objects.requireNonNull(structureNpcPlacer,
                "registerBeans() must run before postInit()").placeAll();
    }

    /**
     * Every online player, narrowed to Beeswarm's.
     *
     * <p><b>Package-private since the sprinkler slice, and it now has two readers.</b> It was
     * {@code private} while {@code BssEffectService} was its only consumer; {@code SprinklerService}
     * takes the same method reference rather than a second copy of the {@code Bukkit.getOnlinePlayers
     * () … filter … map} chain, because a second copy is a second thing to keep in step with a
     * filter that silently decides who a scheduled task skips. A reader count is not a reason to
     * widen a seam — this is, because the alternative was duplication rather than a call.
     *
     * <p>The third seam of this shape in this file — see {@link #findPlayer(UUID)} and
     * {@link #findPosition(SimulatorPlayer)} for the first two — and the reason is that
     * {@code SimulatorPlayerService} has no online-player accessor. Verified with {@code javap -p}
     * against the resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} build
     * {@code 20261001.214404-998}, where its declared public methods are {@code initializeInventory},
     * {@code addItem}, {@code takeItem}, {@code takeItemsByIds}, {@code getResources},
     * {@code hasEnoughItems} (twice), {@code addItems} and {@code takeItems} and nothing else.
     *
     * <p>Filters a non-{@link BeeSwarmPlayer} bungee player out rather than throwing a
     * {@code ClassCastException} from inside the expiry task — where {@link SafeScheduler} would
     * catch it and <em>every</em> effect would stop expiring for the rest of the server's life.
     *
     * <p>Main thread only, and it is: {@link Bukkit#getOnlinePlayers()} is Bukkit API and the sole
     * caller is a Bukkit repeating task.
     */
    Collection<BeeSwarmPlayer> onlineBeeswarmPlayers() {
        return Bukkit.getOnlinePlayers().stream()
                .map(player -> player.getBungeePlayer())
                .filter(BeeSwarmPlayer.class::isInstance)
                .map(BeeSwarmPlayer.class::cast)
                .toList();
    }

}
