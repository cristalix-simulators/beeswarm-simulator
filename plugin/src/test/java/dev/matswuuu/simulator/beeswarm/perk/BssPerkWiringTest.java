package dev.matswuuu.simulator.beeswarm.perk;

import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.bee.handler.ServerBeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.donate.PurchaseData;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.perk.Perk;
import dev.matswuuu.simulator.game.perk.PerkFactory;
import dev.matswuuu.simulator.game.perk.PerkService;
import dev.matswuuu.simulator.game.perk.VipPerkFactory;
import dev.matswuuu.simulator.game.perk.config.PerkConfig;
import dev.matswuuu.simulator.game.perk.config.PerkDefinition;
import dev.matswuuu.simulator.game.perk.config.VipPerkDefinition;
import dev.matswuuu.simulator.player.donate.CargoModuleDonateProcessor;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.range.StatRange;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The perk catalogue and the one place a perk becomes real.
 *
 * <p>Everything binds through {@link BssTestConfigs#perkConfig()}, the eighth recipe in that class
 * and the same {@link dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest#platformConfigMapper()}
 * every other config test binds through — so a perk that binds here binds on the server.
 *
 * <h2>What "a perk is real" means for this subsystem, and why it is not a stat</h2>
 *
 * <p>It does not mean a number reaches {@code getStatValue}, because it cannot. The platform's
 * {@code PerkDefinition} has four fields and no stat, so a perk grants nothing to
 * {@code getStatValue} at all; and the monolith's own perks were not buffs — each was a boolean
 * tested at a call site that then chose a multiplier in Java. A perk is real when
 * {@code SimulatorPlayer.hasPerk(name)} answers true for a player who bought it, and the two
 * multipliers that the monolith applied at a call site read {@code 4} for that player.
 *
 * <p>{@link #aBoughtPerkReachesTheRealPlayerThroughThePlatformsOwnPerkService()} is the test that
 * claims it, and it uses the platform's {@code PerkService} and the shipped {@code perk.yml}, not a
 * hand-built perk. {@link #aBoughtPerksMultiplierReachesTheGatherAndTheHive()} then drives both
 * call sites with a perk the platform granted.
 */
class BssPerkWiringTest {

    private static final double EPSILON = 1e-9;
    private static final UUID PLAYER_ID = new UUID(31, 31);

    /**
     * The monolith's seven, from
     * {@code e08774ee:beeswarm-plugin/src/main/resources/configs/beeswarm/perks.yml}, in its order.
     * Transcribed rather than derived, because the names are the contract with the Wave 3 donate
     * menu, which will sell all seven by id out of {@code donate.yml}.
     */
    private static final List<String> MONOLITH = List.of(
            "honey_speed",
            "double_pollen",
            "fast-mob-respawn-perk",
            "speed-walk",
            "auto-quest",
            "amulet-storage",
            "modifier-storage");

    /**
     * The two the PLATFORM requires, which the monolith never had. See {@code configs/perk.yml}'s
     * header: {@code vip-perk} is a NAME lookup in {@code PerkService}'s VIP provider and throws
     * without it; {@code cargo-module} is {@code CargoModuleDonateProcessor.ID}, read by
     * {@code SimulatorPlayerService.initializeInventory}, and is silently never true without it.
     */
    private static final String VIP_PERK = "vip-perk";
    private static final String CARGO_MODULE = "cargo-module";

    /**
     * Every entry's three display fields, transcribed from the monolith's own
     * {@code e08774ee:localization/item/perk/en_US.json} for the seven and written here for the two
     * the platform added.
     *
     * <p><b>Pinning the text is the point, and it was missing.</b> The first version of this class
     * asserted only that each field was non-null, which is what {@code @NotBlank} and {@code @NotNull}
     * already give — and a mutation run caught the consequence: renaming {@code double_pollen}'s
     * display name to any other non-blank string and mistyping its texture path both left the whole
     * suite green. For a prefix whose entire payload is display text and a name, that made the
     * migration's own claim ("the monolith's text, verbatim") untested.
     *
     * <p>The bargain is the one {@code BssBoosterWiringTest} makes for twelve booster values: a
     * deliberate copy change edits this table in the same commit, so it is visible as a change to the
     * migration claim rather than a silent edit to a file. That matters more than usual here, because
     * two of these strings are the <em>record</em> of a known contradiction — {@code honey_speed}
     * says "2 times" and {@code double_pollen} is named "double" while the code multiplies both by
     * four — and quietly correcting either would erase the flag that the contradiction exists.
     */
    private static final Map<String, String[]> DISPLAY = new LinkedHashMap<>() {{
        put("honey_speed", new String[]{
                "§bДвойная конвертация",
                "§7Ускоряет конвертацию меда в улье каждой пчелы в 2 раза",
                "simulator:textures/perk/honey_speed.png"});
        put("double_pollen", new String[]{
                "§bДвойная пыльца",
                "§7Удваивает всю пыльцу, которая добыта с помощью пчел. Действует на все способности пчел",
                "simulator:textures/perk/double_pollen.png"});
        put("fast-mob-respawn-perk", new String[]{
                "§bУскоренное возрождение",
                "§7Ускоряет возрождение всех враждебных мобов на 15%",
                "simulator:textures/perk/fast-mob-respawn-perk.png"});
        put("speed-walk", new String[]{
                "§bБыстрая ходьба",
                "§7Увеличивает скорость ходьбы на 15%. Переумножается на характеристику \"Скорость\"",
                "simulator:textures/perk/speed-walk.png"});
        put("auto-quest", new String[]{
                "§bАвто-сдача/получение заданий",
                "§7Автоматически сдает все выполненные задания и получает новые. Работает со всеми квестовиками",
                "simulator:textures/perk/auto-quest.png"});
        put("amulet-storage", new String[]{
                "§bХранилище амулетов",
                "§7Добавляет дополнительные 50 слотов к максимальному количеству амулетов в инвентаре",
                "simulator:textures/perk/amulet-storage.png"});
        put("modifier-storage", new String[]{
                "§bХранилище модификаторов",
                "§7Добавляет дополнительные 300 слотов к максимальному количеству модификаторов в инвентаре",
                "simulator:textures/perk/modifier-storage.png"});
        put(VIP_PERK, new String[]{
                "§bVIP подписка",
                "§7Быстрый заход из очереди, стильный тег в чате и табе, +10% к опыту за задания Боевого "
                        + "пропуска, команда /hive, отсутствие перезарядки у команды /realm",
                "simulator:textures/perk/vip.png"});
        put(CARGO_MODULE, new String[]{
                "§bДополнительные слоты",
                "§7Добавляет дополнительные слоты к максимальному количеству предметов в инвентаре",
                "simulator:textures/perk/cargo-module.png"});
    }};

    /**
     * The display text, verbatim, entry by entry — and the texture path, which is the one field a
     * typo in is completely invisible: the perk still binds, still grants, and simply draws no icon.
     *
     * <p>Asserted as one message per entry per field rather than as a set comparison, so a failure
     * says which entry and which of the three moved.
     */
    @Test
    void theDisplayFieldsAreTheMonolithsOwnText() {
        Map<String, PerkDefinition> shipped = byName();

        for (Map.Entry<String, String[]> expected : DISPLAY.entrySet()) {
            PerkDefinition definition = shipped.get(expected.getKey());
            assertNotNull(definition, expected.getKey() + " is missing");
            assertEquals(expected.getValue()[0], definition.getDisplayName(),
                    expected.getKey() + ": displayName, the monolith's localization/item/perk/en_US.json "
                            + "localized-name verbatim");
            assertEquals(expected.getValue()[1], definition.getDescription(),
                    expected.getKey() + ": description, likewise. The dropped second line is the only "
                            + "thing the monolith had that this does not: a platform Perk has one "
                            + "description String and no per-perk expiry field");
            assertEquals(expected.getValue()[2], definition.getTextureDisplay().getPath(),
                    expected.getKey() + ": textureDisplay.path. A typo here is invisible everywhere "
                            + "else - the perk binds, grants and draws no icon");
        }
        assertEquals(DISPLAY.keySet(), shipped.keySet(),
                "the table and the shipped file must describe the same nine entries, or one of the "
                        + "two loops above is only half-covering the catalogue");
    }

    /**
     * {@code speed-walk} is declared and inert, and that is the claim — with the reason next to it.
     *
     * <p>The monolith applied its {@code 1.15} in {@code User.getWalkSpeed()}, a per-tick walk-speed
     * override on its own {@code User}. This port has no such override and no listener that would
     * want one. The alternative — declaring {@code SPEED_WALK_MULTIPLIER = 1.15} in
     * {@link BssPerk} — is a number nothing reads, which is the same lie the composition root
     * states a rule about in a smaller package. Asserted so a later wave that DOES wire a walk-speed
     * override knows this constant is the one to add, and so nobody adds it twice.
     */
    @Test
    void speedWalkIsDeclaredAndInertAndSaysWhy() {
        for (var field : BssPerk.class.getDeclaredFields()) {
            assertFalse(field.getType() == double.class && field.getName().contains("SPEED_WALK"),
                    "BssPerk gained a " + field.getName() + " multiplier. The monolith's 1.15 was "
                            + "applied in a User.getWalkSpeed() override this port has no counterpart "
                            + "for, so the constant would be read by nothing. If a walk-speed "
                            + "override has been wired, delete this assertion and say in the class "
                            + "comment what reads it - do not leave the constant silent");
        }
        assertTrue(byName().containsKey(BssPerk.SPEED_WALK),
                "and the perk is still declared: the monolith sold it and the Wave 3 donate menu "
                        + "will reference it by id");
    }

    // ------------------------------------------------------------------ the catalogue

    /**
     * All nine, by name, against the monolith. One assertion per field rather than a set
     * comparison, so a failure says which entry and which field moved.
     *
     * <p>Compared as a set: {@code PerkConfig.perks} is declared {@code Set<PerkDefinition>} and the
     * config layer hands back a {@code HashSet}, so iteration order is not the file order — the
     * seven came back shuffled on a first run of an earlier draft of this class, which is why the
     * assertion says set. Order carries no meaning anywhere: {@code GameObjectService} keys
     * definitions by name in its own map, so two perks that swapped places in the YAML would be
     * indistinguishable. The migration claim is "the same entries with the same fields".
     */
    @Test
    void theCatalogueIsTheMonolithsSevenPlusTheTwoThePlatformNeeds() {
        Map<String, PerkDefinition> shipped = byName();

        assertEquals(9, shipped.size(),
                "the monolith's perks.yml held exactly seven entries and the platform needs two more "
                        + "of its own. Found: " + shipped.keySet());
        assertEquals(Set.copyOf(MONOLITH), allButPlatform(shipped.keySet()),
                "the seven names, from configs/perk.yml - the Wave 3 donate menu will sell all seven "
                        + "by id");
        assertTrue(shipped.containsKey(VIP_PERK),
                "PerkService's VIP provider does gameObjectService.create(\"vip-perk\") and "
                        + "GameObjectService keys definitions by NAME, so a VIP login throws "
                        + "IllegalStateException(\"No definition for name: vip-perk\") without this");
        assertTrue(shipped.containsKey(CARGO_MODULE),
                "SimulatorPlayerService.initializeInventory reads hasPerk("
                        + CargoModuleDonateProcessor.ID + ") to decide whether to merge "
                        + "simulator.player.cargoModuleLimits into the inventory. A missing definition "
                        + "is not an error - the branch is simply never true, so the extra slots are "
                        + "never granted and nothing logs. That is why the constant here is compared to "
                        + "the platform's own: " + CargoModuleDonateProcessor.ID);

        for (String name : MONOLITH) {
            PerkDefinition definition = shipped.get(name);
            assertNotNull(definition, name + " is missing");
            assertNotNull(definition.getDisplayName(), name + ": @NotBlank, and the platform's mod "
                    + "InventoryMenu renders it in its perkLayout");
            assertNotNull(definition.getDescription(), name + ": @NotBlank");
            assertNotNull(definition.getTextureDisplay(), name + ": @NotNull");
            assertNotNull(definition.getTextureDisplay().getPath(), name + ": the perk's icon");
        }
    }

    /**
     * The one entry that is not a plain {@link PerkDefinition}, and the reason it is not.
     *
     * <p>{@code PerkDefinition}'s own {@code @JsonTypeInfo} declares {@code vip-perk} as the one
     * {@code @JsonSubTypes} entry, so {@code type: vip-perk} is the discriminator that selects
     * {@link VipPerkDefinition}. That subtype is what makes {@code PerkService}'s VIP provider work
     * at all — it calls {@code VipPerk#setEndTime}, which only the subclass declares — and it is
     * what renders the expiry line through {@code getExtraDescription()}.
     *
     * <p>The other eight are asserted to be the BASE class exactly, not a subclass: that is the
     * same filter {@code PerkService}'s purchased-donate provider applies
     * ({@code definition.getClass() == PerkDefinition.class}), and it is what stops a
     * {@code vip-perk} purchase being granted twice.
     */
    @Test
    void theVipEntryIsTheOnlySubtypedOne() {
        Map<String, PerkDefinition> shipped = byName();

        assertInstanceOf(VipPerkDefinition.class, shipped.get(VIP_PERK),
                "PerkDefinition's @JsonSubTypes maps the 'vip-perk' id here, and PerkService's VIP "
                        + "provider sets endTime on the result, which only VipPerk declares");
        for (String name : MONOLITH) {
            assertSame(PerkDefinition.class, shipped.get(name).getClass(),
                    name + " is a plain PerkDefinition. A second PerkDefinition subtype under a name "
                            + "PerkService does not also own would need its own test here.");
        }
        assertSame(PerkDefinition.class, shipped.get(CARGO_MODULE).getClass(),
                "and cargo-module is a plain one: it is a donate product like the seven, and the "
                        + "purchased-donate provider has to see it");
    }

    /**
     * The name is the field the whole subsystem turns on, so it is pinned against
     * {@code BssPerk}'s constants rather than against a second transcription of the same list.
     *
     * <p>Two literals in this class could disagree — the fixture above and the constants — and
     * either disagreement is a dangling perk: a bought {@code double_pollen} the gather side never
     * multiplies, or a {@code BssPerk.DOUBLE_POLLEN} that matches no shipped definition.
     */
    @Test
    void theConstantsAreTheShippedNames() {
        assertEquals(Set.of("honey_speed", "double_pollen", "auto-quest", "fast-mob-respawn-perk",
                        "speed-walk", "amulet-storage", "modifier-storage", "cargo-module", "vip-perk"),
                Set.of(BssPerk.HONEY_SPEED, BssPerk.DOUBLE_POLLEN, BssPerk.AUTO_QUEST,
                        BssPerk.FAST_MOB_RESPAWN, BssPerk.SPEED_WALK, BssPerk.AMULET_STORAGE,
                        BssPerk.MODIFIER_STORAGE, BssPerk.CARGO_MODULE, BssPerk.VIP_PERK),
                "every BssPerk name is a shipped definition name, and the nine of them are the "
                        + "catalogue");
        assertEquals(Set.of(CARGO_MODULE), Set.of(CargoModuleDonateProcessor.ID),
                "and the one the platform reads is the platform's literal, character for character");
    }

    /**
     * What a perk is <b>not</b>: a stat, and therefore invisible to
     * {@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes}.
     *
     * <p>Verified independently of the existing sweep in {@code BssShopTest}, which uses
     * {@code getDeclaredFields()} and so would miss a stat held on a superclass. This one walks
     * the hierarchy the same way {@code ConfigResourcesTest}'s collector does — up, not just the
     * node's own class, which is the second vacuity Task 23 found in that walk — and then asserts
     * the practical consequence: the prefix is absent from the guard's list, and adding it would
     * fail that guard's zero-references assertion rather than strengthen it.
     */
    @Test
    void aPerkGrantsNoStatEvenThroughItsSuperclass() {
        List<String> statFields = new ArrayList<>();
        for (Class<?> type = PerkDefinition.class; type != null; type = type.getSuperclass()) {
            for (var field : type.getDeclaredFields()) {
                if (Stat.class.isAssignableFrom(field.getType())
                        || StatRange.class.isAssignableFrom(field.getType())) {
                    statFields.add(type.getSimpleName() + "." + field.getName());
                }
            }
        }
        assertEquals(List.of(), statFields,
                "PerkDefinition (or a superclass it gained) carries a Stat/StatRange field (" + statFields
                        + "), so simulator.perk IS now a stat-referencing prefix and belongs in "
                        + "ConfigResourcesTest.STAT_REFERENCING_PREFIXES - with a type that matches "
                        + "simulator.stat, or the grant is dropped silently by Stat.canMerge");

        assertFalse(statReferencingPrefixes().contains("simulator.perk"),
                "simulator.perk has appeared in ConfigResourcesTest.STAT_REFERENCING_PREFIXES. It "
                        + "must not: that test fails any listed prefix from which it collects zero "
                        + "references, so listing a prefix that grants no stat BREAKS the guard "
                        + "rather than strengthening it. The two changes belong in one commit, and "
                        + "the perk one comes first");
    }

    /**
     * {@code ConfigResourcesTest}'s list, read as a value rather than as source text.
     *
     * <p>Reflection rather than a {@code readSource}: the list is a {@code private static final
     * field} of a TEST class, and {@code BssItemWiringTest.readSource} only looks under
     * {@code src/main/java}. The value is also the better thing to assert — it is what the guard
     * iterates, so a text edit that did not compile would be a different failure entirely.
     */
    @SuppressWarnings("unchecked")
    private static List<String> statReferencingPrefixes() {
        try {
            var field = dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest.class
                    .getDeclaredField("STAT_REFERENCING_PREFIXES");
            field.setAccessible(true);
            return (List<String>) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read "
                    + "ConfigResourcesTest.STAT_REFERENCING_PREFIXES. If it was renamed, fix the "
                    + "reference here rather than skipping the assertion - the point of this test "
                    + "is that simulator.perk is absent from a list it must stay absent from.", e);
        }
    }

    // -------------------------------------------------- does a perk reach a real player?

    /**
     * <b>The test this slice exists for.</b>
     *
     * <p>A player whose {@code purchasedDonate} holds {@code double_pollen}, the platform's own
     * {@link PerkService}, and the shipped {@code perk.yml} through the platform's own
     * {@link GameObjectService}. Nothing is hand-built: {@code PerkService}'s first built-in
     * provider is what turns the purchased id into a {@link Perk}, which is the whole of the
     * monolith's {@code PerkService.addPerk} on this platform.
     *
     * <p>Before {@code perks.yml} had the name, this read false forever and nothing logged — a
     * player who paid for {@code double_pollen} and never got it. That is the same defect class
     * as the missing {@code ShopHandler} the shop slice found, and it is why the catalogue above
     * is a test and not a file.
     */
    @Test
    void aBoughtPerkReachesTheRealPlayerThroughThePlatformsOwnPerkService() {
        GameObjectService objects = wiredObjects();
        PerkService perks = new PerkService(objects);
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);

        perks.initializePerks(player);
        assertFalse(player.hasPerk(BssPerk.DOUBLE_POLLEN),
                "nothing bought, nothing granted - and the assertion before the purchase is what "
                        + "makes the one after it mean something");

        player.getPurchasedDonate().put(BssPerk.DOUBLE_POLLEN, 1);
        perks.initializePerks(player);

        assertTrue(player.hasPerk(BssPerk.DOUBLE_POLLEN),
                "a player who bought double_pollen has it, through PerkService's own provider and "
                        + "the shipped definition. Without the name in perk.yml this is false forever "
                        + "and nothing logs.");
        assertNotNull(player.getPerks().iterator().next().getDisplayName(),
                "and the granted Perk carries the definition's display fields, not just its name - "
                        + "PerkFactory.normalize copies all three");
    }

    /**
     * Every one of the seven, granted the same way, so a name that binds but is unreachable is
     * caught here rather than by the first player who buys it.
     *
     * <p>The asymmetry to notice: {@code vip-perk} is NOT in this list, and is not a defect. The
     * purchased-donate provider filters
     * {@code definition.getClass() == PerkDefinition.class}, so a {@code VipPerkDefinition} is
     * granted by the platform's separate VIP provider instead. Buying {@code vip-perk} is
     * {@code VipDonateProcessor}'s business, not this file's.
     */
    @Test
    void everyMonolithPerkIsReachableFromAPurchase() {
        GameObjectService objects = wiredObjects();
        PerkService perks = new PerkService(objects);
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);

        for (String name : MONOLITH) {
            player.getPurchasedDonate().put(name, 1);
            perks.initializePerks(player);
            assertTrue(player.hasPerk(name),
                    name + " is in the shipped catalogue and in a player's purchasedDonate, so "
                            + "hasPerk must be true. A definition that binds and is unreachable is "
                            + "the silent half of this subsystem.");
        }
        assertEquals(MONOLITH.size(), player.getPerks().size(),
                "and exactly the seven: one grant each, no duplicates from the two built-in "
                        + "providers");
    }

    /**
     * The platform's own two providers, and the one this slice's config change exists for.
     *
     * <p>{@code PerkService}'s VIP provider does {@code gameObjectService.create("vip-perk")} — a
     * NAME lookup — and {@code GameObjectService.requireDefinition} throws
     * {@code IllegalStateException} for an unknown name. So a {@code vip-perk} definition is not a
     * nicety: without it, {@code initializePerks} takes down the data load of the first player who
     * is VIP, and {@code SimulatorPlayerInitializer} calls it on EVERY login.
     */
    @Test
    void theVipProviderResolvesByNameAndTheCargoBranchIsReachable() {
        GameObjectService objects = wiredObjects();
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        player.setVipEndTime(System.currentTimeMillis() + 60_000L);

        new PerkService(objects).initializePerks(player);

        assertTrue(player.hasPerk(VIP_PERK),
                "PerkService grants a VipPerk by creating the definition NAMED 'vip-perk'. Without "
                        + "that entry, requireDefinition throws and every VIP login fails.");
        assertFalse(player.hasPerk(CARGO_MODULE),
                "a player who has not bought cargo-module does not have it, which is the branch "
                        + "SimulatorPlayerService.initializeInventory tests before merging the extra "
                        + "inventory limits");
    }

    // ------------------------------------------------------ does the perk do anything?

    /**
     * Both of the monolith's call-site multipliers, driven by a perk the PLATFORM granted.
     *
     * <p>The gather side is {@code ServerBeeGatherHandler}, the hive side
     * {@code PollenConversionService.convert}. Both were documented placeholders for two waves: the
     * gather one shipped a constant {@code 1D} with a comment saying perks were Wave 2 and nothing
     * could hold {@code "double_pollen"}, and the conversion one dropped its {@code honey_speed}
     * line entirely. Both multipliers are the monolith's {@code 4D} literals.
     *
     * <p>The conversion case is also where the order matters and is therefore asserted: the
     * monolith multiplied BEFORE clamping to the bank, so a perked player is still capped by what
     * they hold. {@link #theHiveMultiplierIsClampedByTheBankNotByTheRate()} is that half.
     */
    @Test
    void aBoughtPerksMultiplierReachesTheGatherAndTheHive() {
        assertEquals(1.0, ServerBeeGatherHandler.pollenPerkMultiplier(player(0.0)), 0.0,
                "the monolith's no-perk branch, kept as an explicit 1 rather than a skipped "
                        + "multiplication");
        assertEquals(4.0, ServerBeeGatherHandler.pollenPerkMultiplier(player(1e6, BssPerk.DOUBLE_POLLEN)),
                0.0, "and the monolith's DOUBLE_POLLEN 4D for a player who holds it");

        assertEquals(10.0, convert(player(1e6), 10.0), EPSILON,
                "no honey_speed: production 10 at rate 1 converts 10");
        assertEquals(40.0, convert(player(1e6, BssPerk.HONEY_SPEED), 10.0), EPSILON,
                "honey_speed: the same 10 production converts 40 - the monolith's 4D, applied to the "
                        + "amount about to be converted, which is where CalculationUtil.calculate put "
                        + "it");
    }

    /**
     * The clamp, which is the half that would be wrong if the multiplier were folded into the rate.
     *
     * <p>10 production at {@code x4} is 40, and the bank holds 25, so a perked player converts 25 —
     * not 100 and not 10. The monolith's {@code Math.min(pollen, getPollen())} came after the
     * multiplier, and that ordering is what keeps a perk from converting pollen the player does not
     * have.
     */
    @Test
    void theHiveMultiplierIsClampedByTheBankNotByTheRate() {
        assertEquals(25.0, convert(player(25.0, BssPerk.HONEY_SPEED), 10.0), EPSILON,
                "40 wanted, 25 held, 25 converted - the monolith clamped the PERKED result, not the "
                        + "unperked one");
        assertEquals(10.0, convert(player(25.0), 10.0), EPSILON,
                "and the same bank converts 10 without the perk, which is what makes the 25 above "
                        + "the perk doing something rather than the clamp doing something");
    }

    // --------------------------------------------------------- the donate processor

    /**
     * The monolith's {@code perkService.getPerkProperties(itemKey) != null}, on the platform.
     *
     * <p>It matters more than it looks: {@code DonateService.getDonateProcessor} throws
     * {@code IllegalStateException("No donate processor found for %s")} when nothing claims a
     * product, and {@code SimulatorModule} registers eleven processors of which <b>none</b> claims a
     * perk name. So without this class a purchase of {@code double_pollen} is billed, merged into
     * {@code purchasedDonate}, and then thrown — the player is charged and told the item could not
     * be issued.
     */
    @Test
    void theProcessorClaimsTheSevenAndNothingElse() {
        GameObjectService objects = wiredObjects();
        BssPerkDonateProcessor processor = new BssPerkDonateProcessor(objects, new PerkService(objects));
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);

        for (String name : MONOLITH) {
            assertTrue(processor.supports(player, purchase(name)),
                    name + " is a configured perk, so this is the monolith's true branch");
        }
        assertFalse(processor.supports(player, purchase("no-such-perk")),
                "an id no config declares is nobody's");
        assertFalse(processor.supports(player, purchase(VIP_PERK)),
                "and vip-perk is NOT claimed: the definition is a VipPerkDefinition, so "
                        + "PerkService's purchased-donate provider skips it by the same exact-class "
                        + "test. VipDonateProcessor owns that purchase. The processors are a HashSet "
                        + "and getDonateProcessor takes the first match, so two claimants would be "
                        + "dispatch order rather than intent.");
        assertFalse(processor.supports(player, purchase("white-global-booster")),
                "a booster id resolves through the same GameObjectService and is a "
                        + "BoosterItemDefinition, not a PerkDefinition. BoosterDonateProcessor owns "
                        + "it.");
    }

    /**
     * The grant, and the half that makes this processor worth having: the player does not have to
     * log out and back in.
     *
     * <p>{@code PerkService}'s provider would pick the bought perk up on the next
     * {@code initializePerks} either way, so a test that only re-ran it would pass with an empty
     * {@code process}. The negative case below is what distinguishes them.
     */
    @Test
    void theProcessorGrantsThePerkToTheBuyerImmediately() {
        GameObjectService objects = wiredObjects();
        BssPerkDonateProcessor processor = new BssPerkDonateProcessor(objects, new PerkService(objects));
        BeeSwarmPlayer buyer = new BeeSwarmPlayer(PLAYER_ID);

        // What DonateService.processPurchase does before it calls process: the id is in the map.
        buyer.getPurchasedDonate().put(BssPerk.DOUBLE_POLLEN, 1);
        assertFalse(buyer.hasPerk(BssPerk.DOUBLE_POLLEN),
                "the purchase is recorded but the perk set has not been rebuilt yet, which is "
                        + "exactly the window the processor closes");

        processor.process(buyer, purchase(BssPerk.DOUBLE_POLLEN));

        assertTrue(buyer.hasPerk(BssPerk.DOUBLE_POLLEN),
                "and after it, without a reconnect");
    }

    /**
     * The registration, read from the composition root's source because nothing can run
     * {@code registerBeans()} without a live {@code Plugin}.
     *
     * <p>Follows {@code BssBoosterWiringTest} and {@code BssShopTest} rather than inventing a
     * third way. Comments are stripped first, for the reason {@code BssShopTest} gives: the
     * surrounding paragraph names the eleven platform processors precisely to say this one is
     * ours, and an assertion that read comments would fail on its own documentation.
     */
    @Test
    void theCompositionRootRegistersTheProcessorBecauseNoPlatformOneClaimsAPerk() {
        String code = withoutComments(readSource("BeeSwarmSimulatorModule.java"));

        assertTrue(code.contains("new BssPerkDonateProcessor(gameObjectService, perkService)"),
                "BeeSwarmSimulatorModule.registerBeans() no longer registers the perk processor. "
                        + "SimulatorModule's eleven DonateProcessors claim nothing that is a "
                        + "PerkDefinition, so a perk purchase is billed and then thrown out of "
                        + "getDonateProcessor.\n" + code);
        assertTrue(code.contains("donateService.registerProcessor("),
                "and the call is the registration: DonateService.registerProcessor is the only way "
                        + "a processor is ever seen, and it is called from nowhere in simulator-core "
                        + "for a perk");
    }

    /**
     * What this project does NOT own of the perk system, and the assertion is that these names stay
     * out of the composition root.
     *
     * <p>All four registrations live in {@code SimulatorModule}: the two {@code GameObject.REGISTRY}
     * subtypes (lines 440-441), the two factories (494-495) and the config (502), plus the
     * {@code PerkService} itself (506). {@code ConfigModule} line 105 registers the prefix.
     * {@code SimulatorPlayerInitializer} line 127 calls {@code initializePerks} on every login.
     * Re-registering any of it here is a duplicate that a hot reload would double.
     */
    @Test
    void theCompositionRootRegistersNoPerkSubsystemBecauseThePlatformDoes() {
        String code = withoutComments(readSource("BeeSwarmSimulatorModule.java"));

        for (String forbidden : List.of("PerkFactory", "VipPerkFactory", "PerkConfig",
                "PerkDefinition", "VipPerkDefinition", "getPerkConfig",
                "new PerkService", "GameObject.REGISTRY.registerSubtype(\"perk\"")) {
            assertFalse(code.contains(forbidden),
                    "BeeSwarmSimulatorModule.registerBeans() now mentions " + forbidden + ". Every "
                            + "perk registration belongs to SimulatorModule or ConfigModule, which "
                            + "run before this method. If this is a genuinely new Beeswarm perk type "
                            + "under its own name, this assertion is what should be reconsidered - "
                            + "not deleted:\n" + code);
        }
    }

    // ------------------------------------------------------------------ helpers

    /**
     * The definitions, keyed by name.
     *
     * <p>{@code PerkConfig.getPerks()} is {@code Set<PerkDefinition>}, so iterating the base type is
     * the only shape that compiles and this test cannot accidentally be reading a subclass's own
     * accessor.
     */
    private static Map<String, PerkDefinition> byName() {
        Map<String, PerkDefinition> byName = new LinkedHashMap<>();
        for (PerkDefinition definition : BssTestConfigs.perkConfig().get().getPerks()) {
            byName.put(definition.getName(), definition);
        }
        return byName;
    }

    /** The catalogue minus the two the platform owns, so the fixture claim is about the seven. */
    private static Set<String> allButPlatform(Set<String> names) {
        Set<String> seven = new java.util.LinkedHashSet<>(names);
        seven.remove(VIP_PERK);
        seven.remove(CARGO_MODULE);
        return seven;
    }

    /**
     * A {@code GameObjectService} with the platform's own perk wiring: the shipped config and both
     * factories. This is {@code SimulatorModule} lines 494-495 and 502, transcribed — no
     * {@code GameObject.REGISTRY} line, because none of these tests creates a document.
     */
    private static GameObjectService wiredObjects() {
        GameObjectService objects = new GameObjectService();
        objects.registerConfig(BssTestConfigs.perkConfig());
        objects.registerFactory(new PerkFactory());
        objects.registerFactory(new VipPerkFactory());
        return objects;
    }

    /**
     * A {@link PurchaseData} for a product id.
     *
     * <p>The {@code invoice} is {@code null}: {@code BssPerkDonateProcessor} never reads it, and
     * {@code ru.cristalix.core:bukkit-api} — which is where {@code Invoice} lives — may not be on
     * the {@code :plugin} test classpath. Building the real record rather than a hand-rolled stand-in
     * is what makes {@code supports}' signature honest.
     */
    private static PurchaseData<Void> purchase(String id) {
        return new PurchaseData<>(id, 1, null);
    }

    /**
     * A player holding the named perks — and granted them the way the platform grants them: through
     * {@link PerkService}, so {@link BeeSwarmPlayer#hasPerk(String)} is answered from the real perk
     * set rather than from a hand-added {@link Perk}.
     *
     * <p>The first argument is the pollen to bank, because {@code convert} clamps to it and a player
     * holding none converts nothing regardless of the multiplier. The stats are {@code CONVERT_RATE}
     * and {@code HONEY_PER_POLLEN} at {@code 1}, the shipped values, so a conversion is exactly the
     * production it was handed.
     */
    private static BeeSwarmPlayer player(double pollen, String... perks) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        if (perks.length > 0) {
            GameObjectService objects = wiredObjects();
            for (String perk : perks) {
                player.getPurchasedDonate().put(perk, 1);
            }
            new PerkService(objects).initializePerks(player);
            for (String perk : perks) {
                assertTrue(player.hasPerk(perk),
                        "the fixture must actually hold " + perk + ", or the multiplier assertions "
                                + "would pass on the no-perk branch");
            }
        }
        player.registerStat(percent(BeeStatNames.CONVERT_RATE, 1.0));
        player.registerStat(flat(BeeStatNames.HONEY_PER_POLLEN, 1.0));
        BssTestConfigs.withBalance(player, 0.0);
        player.setPollen(pollen);
        return player;
    }

    /**
     * One conversion through a real {@link PollenConversionService}, with {@code honey_speed} on the
     * player it was built for.
     */
    private static double convert(BeeSwarmPlayer player, double production) {
        return new PollenConversionService(new TestBees.StubController(), TestBridges.recording())
                .convert(player, production);
    }

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    private static PercentStat percent(String name, double value) {
        PercentStat stat = new PercentStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    /** {@code BssItemWiringTest.readSource}, reused rather than copied. */
    private static String readSource(String fileName) {
        return BssItemWiringTest.readSource(fileName);
    }

    /**
     * The code of a source file, comments and javadoc removed.
     *
     * <p>Needed because this file's own assertions would otherwise fail on the paragraphs that
     * explain what the platform owns. A test that reads a composition root has to read its code.
     */
    private static String withoutComments(String source) {
        StringBuilder out = new StringBuilder(source.length());
        for (String line : source.split("\n", -1)) {
            String trimmed = line.strip();
            if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
                continue;
            }
            out.append(line).append('\n');
        }
        return out.toString();
    }

}
