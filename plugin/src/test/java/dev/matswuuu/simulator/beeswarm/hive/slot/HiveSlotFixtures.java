package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggFactory;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEgg;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggHatchService;
import dev.matswuuu.simulator.beeswarm.item.egg.config.BssCertainEggConfig;
import dev.matswuuu.simulator.beeswarm.item.egg.config.DerivedConfigSupplier;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJellyTransformService;
import dev.matswuuu.simulator.beeswarm.item.jelly.JellyItemFactory;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreat;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreatFeedService;
import dev.matswuuu.simulator.beeswarm.item.treat.TreatItemFactory;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.item.egg.persistent.BssEggDocument;
import dev.matswuuu.simulator.beeswarm.item.jelly.persistent.BssJellyDocument;
import dev.matswuuu.simulator.beeswarm.item.treat.persistent.BssTreatDocument;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.number.BigNumber;

import java.util.Random;
import java.util.UUID;

/**
 * One binding recipe for the hive slot family, shared by its three tests.
 *
 * <p>Every service is the real one over the shipped configs, through
 * {@link BssTestConfigs} — the same recipe {@code BssJellyWiringTest} and
 * {@code BssEggWiringTest} use. Nothing here is a mock except where a test explicitly says so, and
 * that is the point of the family: {@link HiveSlotItemUseListener} is a dispatcher, and a dispatcher
 * proven against stubs proves that it calls its collaborators.
 *
 * <p><b>A {@link FixedRandom} of {@code 0.5} throughout</b>, for the monolith's own reason as
 * {@code CoreLoopIntegrationTest}'s: a roll that is a fixed number is what makes "which species came
 * out" assertable at all. {@code certain-egg-*} tests do not roll anyway — a CERTAIN egg resolves its
 * type by name — which is why the egg tests can assert the species exactly.
 *
 * <p>The three item services are built here rather than in each test because each takes four
 * collaborators and only the shape matters; a test that wants a different one passes it in.
 */
final class HiveSlotFixtures {

    /**
     * The one {@link dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity#COMMON} species in
     * {@code configs/bee.yml}, and the one this family uses throughout.
     *
     * <p><b>A real species name, which matters for three of the four branches.</b>
     * {@code CoreLoopIntegrationTest} seeds its roster with the string {@code "ordinary"}, which is
     * not in the catalogue — that test prices the hive through a {@code FixedProduction} seam and
     * never asks the catalogue anything. A treat does: {@code BssTreatFeedService.bondPerTreat}
     * resolves the bee's species to read its colour's favourite treats, and answers a refusal for a
     * name {@code bee.yml} does not declare. A first version of these tests used {@code "ordinary"}
     * and every treat assertion failed for that reason alone.
     */
    static final String BEE = "basic";

    /** The certain egg for {@link #BEE}, generated from the catalogue rather than declared. */
    static final String BEE_EGG = "certain-egg-basic";

    private HiveSlotFixtures() {
    }

    /**
     * The three type registrations, in the composition root's own order.
     *
     * <p><b>Not optional, and the failure names nothing.</b>
     * {@code SimulatorPlayerInventory.getSection} reads {@code GameObject.REGISTRY} and throws a
     * {@link NullPointerException} on a {@code String.hashCode()} of {@code null} for an unregistered
     * class — so without this the first {@code addItem} in a test dies inside the inventory rather
     * than inside the assertion meant to watch it. {@code BssJellyWiringTest} registers the same two
     * families for the same reason, and the third is here because this family puts all three kinds in
     * one bag.
     *
     * <p>The document subtypes are registered alongside, because the composition root does the same
     * four steps together and a test that registered only the object half would pass while a real
     * player could not be saved.
     *
     * <p>The tool is registered too, though it has no document subtype on this path: it exists only
     * as the one item the slot dispatcher must refuse, and an unregistered one would fail inside
     * {@code getSection} instead of inside the branch under test.
     *
     * <p><b>Called from each test class's own {@code @BeforeAll}, not from one here.</b> JUnit runs
     * {@code @BeforeAll} on the class that declares it, and a fixture class that is not itself a test
     * class never has one run — which was the first version of this file's arrangement, and every
     * test in the family failed on the resulting {@link NullPointerException} rather than on anything
     * about the hive.
     */
    static void registerTypes() {
        GameObject.REGISTRY.registerSubtype(BssEgg.TYPE, BssEgg.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssEgg.TYPE, BssEggDocument.class);
        GameObject.REGISTRY.registerSubtype(BssJelly.TYPE, BssJelly.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssJelly.TYPE, BssJellyDocument.class);
        GameObject.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreat.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreatDocument.class);
        GameObject.REGISTRY.registerSubtype(
                dev.matswuuu.simulator.beeswarm.item.BssTool.TYPE,
                dev.matswuuu.simulator.beeswarm.item.BssTool.class);
    }

    /**
     * The egg catalogue: the shipped config plus the thirty-seven derived certain eggs, through the
     * real {@link DerivedConfigSupplier} — a hand-built egg list would prove nothing about a
     * generated name.
     */
    static GameObjectService eggs() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.eggConfig());
        service.registerConfig(new DerivedConfigSupplier<>(new BssCertainEggConfig(
                BssTestConfigs.beeTypeConfig())));
        service.registerFactory(new BssEggFactory());
        return service;
    }

    static GameObjectService treats() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.treatConfig());
        service.registerFactory(new TreatItemFactory());
        return service;
    }

    /**
     * The tool catalogue, for the one item no hive slot accepts.
     *
     * <p>A real family rather than a hand-built stranger: the refusal branch needs an item that is a
     * {@code GameObject} and not an egg, a jelly or a treat, and {@code scooper} is the one every
     * player already holds. Its type is registered here for the same reason the other three are.
     */
    static GameObjectService tools() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.itemConfig());
        service.registerFactory(new dev.matswuuu.simulator.beeswarm.item.ToolItemFactory(
                BssTestConfigs.statService()));
        return service;
    }

    static GameObjectService jellies() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.jellyConfig());
        service.registerFactory(new JellyItemFactory());
        return service;
    }

    static BssEggHatchService hatchService() {
        return hatchService(new FixedRandom(0.5));
    }

    static BssEggHatchService hatchService(Random random) {
        // A real BeeSwarmPlayerService and not a mock, because the give-back for an overwritten EVENT
        // or SECRET bee is addItem against a per-section inventory limit: a mock answers true for
        // everything and the test would pass for a give-back that never reached an inventory.
        return new BssEggHatchService(BssTestConfigs.beeTypeConfig(), eggs(),
                new BeeSwarmPlayerService(null, null), random);
    }

    static BssTreatFeedService treatFeedService() {
        return new BssTreatFeedService(BssTestConfigs.beeTypeConfig(), BssTestConfigs.beeFeedConfig());
    }

    static BssJellyTransformService jellyTransformService(Random random) {
        return new BssJellyTransformService(BssTestConfigs.beeTypeConfig(), hatchService(), random);
    }

    static dev.matswuuu.config.ConfigSupplier<BssBeeTypeConfig> beeTypes() {
        return BssTestConfigs.beeTypeConfig();
    }

    /** A player with real registered stats, so a stat read is not the zero a bare player returns. */
    static BeeSwarmPlayer player(UUID id) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(id);
        BssTestConfigs.withRealStats(player);
        BssTestConfigs.withInventoryLimits(player);
        return player;
    }

    /**
     * Creates one item from a catalogue and puts it in the player's inventory.
     *
     * <p>Through {@code GameObjectService.create} and the inventory's own {@code addItem}, because
     * that is the route the shop and the certain-egg give-back take — a hand-built {@code BssEgg}
     * would skip the factory that fills its {@code kind} and {@code rarity}, which is exactly what a
     * hatch reads.
     *
     * <p>The quantity is left at one. A test that needs a stack sets it, because
     * {@code SimulatorPlayerInventory.addItem}'s {@code CountableItem} branch <em>merges</em> into an
     * existing stack and would leave a same-named item's quantity ambiguous.
     */
    static <T extends dev.matswuuu.simulator.game.GameObject> T give(BeeSwarmPlayer player,
                                                                     GameObjectService catalogue,
                                                                     String name, Class<T> type) {
        dev.matswuuu.simulator.game.GameObject created = catalogue.create(name);
        if (!type.isInstance(created)) {
            throw new IllegalStateException("The catalogue's '" + name + "' is a "
                    + created.getClass().getSimpleName() + ", not a " + type.getSimpleName());
        }
        // SimulatorPlayerService.addItem, not the inventory's own: the inventory's addItem is
        // package-private in dev.matswuuu.simulator.player and this is not that package. The boolean
        // is asserted because a false means the inventory section is at its limit, and a silently
        // dropped item would make every assertion below pass for the wrong reason.
        boolean added = new BeeSwarmPlayerService(null, null).addItem(player, created);
        if (!added) {
            throw new IllegalStateException("The fixture could not add '" + name + "': the player's "
                    + "inventory section is at its limit. HiveSlotFixtures.player applies the shipped "
                    + "limits, so this is the shipped limit rather than a missing fixture step.");
        }
        return type.cast(created);
    }

    /** Sets a stack size on a {@link dev.matswuuu.simulator.game.CountableItem}. */
    static void stack(dev.matswuuu.simulator.game.CountableItem item, long quantity) {
        item.setQuantity(new BigNumber(quantity));
    }

    /** An {@link Random} that answers one number forever, so a roll is assertable. */
    static final class FixedRandom extends Random {

        private final double value;

        FixedRandom(double value) {
            this.value = value;
        }

        @Override
        public double nextDouble() {
            return this.value;
        }

        @Override
        public int nextInt(int bound) {
            return 0;
        }

    }

}
