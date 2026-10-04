package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.persistent.StatDocument;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The four claims a port can get wrong with a green build and a green suite: the
 * {@code StatProvider} is registered <b>once</b>, the composition root schedules the expiry, the
 * effect survives a save round trip, and a stat restored from a save is still the right class.
 *
 * <h2>The single-provider rule, asserted from the source</h2>
 *
 * <p>{@code SimulatorPlayer.statProviders} is a {@code Set<StatProvider>} and there is <b>no
 * {@code unregisterStatProvider}</b> — read off the resolved
 * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} build {@code 20261001.214404-998} with
 * {@code javap -p}, whose {@code SimulatorPlayer} declares {@code registerStatProvider},
 * {@code invalidateStatCache()} and {@code invalidateStatCache(Collection)} and nothing that undoes
 * it. A provider registered per effect would therefore accumulate for the life of the player.
 *
 * <p>The rule is therefore <b>"no {@code registerStatProvider} call anywhere outside
 * {@code BeeSwarmPlayer}'s constructor"</b>, and it is a source sweep over the whole game package
 * because nothing at runtime can see it: the constructor is reached from
 * {@code BeeSwarmPlayerDocument.createPlayer} with nothing but a UUID and cannot be driven from a
 * test with a distinguishable provider set.
 */
class BssEffectWiringTest {

    private static final UUID PLAYER_ID = new UUID(33, 7);

    /**
     * The monolith's {@code tropical-drink} bonus stat. Taken as a literal rather than through
     * {@link BeeStatNames} because {@code stat.yml} declares {@code *_POLLEN} names that the enum
     * does not carry — and one of them not carrying it is why this file's own
     * {@link BeeStatNames} reference stays on {@code CRITICAL_CHANCE}.
     */
    private static final String WHITE_POLLEN = "WHITE_POLLEN";
    /**
     * A fixed instant for the injected-clock tests. It is deliberately NOT used by the document tests,
     * which need real time: {@code read()} prunes anything whose window has closed.
     */
    private static final long T0 = 1_700_000_000_000L;

    // ------------------------------------------------------------------ the single provider

    /**
     * The rule, whole. Two registrations in the player, none anywhere else.
     *
     * <p>Mutation direction: delete either {@code registerStatProvider} line from the constructor and
     * the count assertion fails; add one to {@link BssEffectService} and the sweep fails. Both are
     * changes that would otherwise compile, bind and pass.
     *
     * <p><b>Three -> two, and both halves of the sweep moved.</b> The third registration in the whole
     * game package was the badge one, and it was the only one outside {@code BeeSwarmPlayer}'s
     * constructor - it had to be, because a {@code StatProvider} built from a config prefix cannot be
     * built in a constructor reached with nothing but a UUID. It went with the badge system, so the
     * total falls to two, the per-package line for the badge package is <em>gone</em> rather than
     * zeroed (see why below), and the whole-package count is what remains: it is the half a deleted
     * package cannot quietly take with it, because a new package registering a provider moves it
     * from two to three.
     */
    @Test
    void theEffectStatProviderIsRegisteredExactlyOnceAndOnlyInThePlayersConstructor() {
        String player = sourceOf("player", "BeeSwarmPlayer.java");
        assertEquals(2, count(player, "registerStatProvider("),
                "the equipment provider and the effect provider, and no more. The constructor runs "
                        + "once per player and SimulatorPlayer has no unregisterStatProvider, so a "
                        + "third registration here would be a second source that could never be "
                        + "removed.");

        assertEquals(0, countPackage("effect", "registerStatProvider("),
                "NOTHING in the effect package may register a provider. BssEffectService, "
                        + "BssFieldEffectService and the documents all reach the player's MAP and not "
                        + "the provider set; a provider per effect would accumulate for the life of "
                        + "the player.");

        assertEquals(2, countPackage("", "registerStatProvider("),
                "two in the whole game package: equipment and effect, both in the player's "
                        + "constructor. A third is a leak, and the one that used to be here - the "
                        + "badge provider, registered per login from the player initializer because "
                        + "it needed the badge catalogue - is gone with that system.");

        // There is deliberately NO `countPackage("badge", ...)` line, and its absence is the point.
        // `countPackage` falls back to the package root when the subdirectory is absent - so the
        // moment the badge directory was deleted this needle would have silently re-scoped itself
        // from seven files to the whole game package, and asserting 0 on it would have failed for a
        // reason that had nothing to do with badges. A guard whose scope is a function of whether
        // the thing it guards exists proves nothing about it. The two claims that are actually
        // checkable are above, and are named rather than numbered:
        //   BssItemWiringTest.theBadgePackageIsGoneAndNoCodeInTheTreeNamesABadge
        //       - the directory does not exist, and no file in src/main names a badge class
        //   BssConfigPrefixBindingTest.theBadgePrefixIsNoLongerRegistered
        //       - the config prefix is gone and badge.yml is not shipped
        // The badge provider being registered from the initializer is the half the whole-package
        // count above covers, and `BssItemWiringTest.noServiceThePlayerInitializerReadsAnyLonger`
        // covers the other: the initializer reads no module service, so it registers nothing.
    }

    /**
     * The effect provider specifically, named — because "two calls in the constructor" would pass
     * just as well if the second were something else. The badge slice is what a registration
     * <em>outside</em> that constructor looks like when it arrives; that system is removed, so the
     * whole-package count above is what would notice a fourth.
     */
    @Test
    void theSecondRegistrationIsTheEffectsOwnProvider() {
        String player = sourceOf("player", "BeeSwarmPlayer.java");
        assertTrue(player.contains("registerStatProvider(() -> getInventory().getEquippedStats());"),
                "the first is the equipment provider, unchanged since Wave 2");
        assertTrue(player.contains("registerStatProvider(() -> getEffects().activeStats());"),
                "and the second is the effect provider, reading the player's map lazily");
        assertTrue(player.contains("private final BssEffectMap effects = new BssEffectMap();"),
                "against a final map initialised in the field, so it exists before the constructor "
                        + "body runs and is refilled in place by the document");
    }

    /**
     * {@code BssEffectService} must not register a provider <em>and</em> must invalidate the cache on
     * every mutation. The second half is what makes the first half's single provider correct, so it
     * is asserted from the source too: a service that put a container and forgot the invalidation
     * would pass every lifecycle test here that read the stat only once.
     */
    @Test
    void theServiceInvalidatesTheStatCacheAndNeverRegistersAProvider() {
        String service = sourceOf("effect", "BssEffectService.java");
        assertFalse(service.contains("registerStatProvider"),
                "the provider is registered once, by the player's constructor");
        assertTrue(count(service, "invalidateStatCache()") >= 3,
                "start, stop and expireEnded must each drop the cache, or getStatValue keeps serving "
                        + "a pre-effect number: it is a `statValueCache.get(name)` then `return it`, "
                        + "with no invalidation of its own");
    }

    // ------------------------------------------------------------------ the composition root

    /**
     * The composition root, asserted from source because nothing can call {@code registerBeans()} or
     * {@code postInit()} without a live server — the same reason
     * {@code BssItemWiringTest.registerBeansBody()} exists.
     */
    @Test
    void theCompositionRootBuildsTheServiceAndSchedulesItThroughSafeScheduler() {
        String module = sourceOf("", "BeeSwarmSimulatorModule.java");

        int build = module.indexOf("this.effectService = new BssEffectService(");
        assertTrue(build >= 0, "registerBeans() must build it, or postInit() finds null");
        assertTrue(module.contains("System::currentTimeMillis,"),
                "production's clock is the system one; the injected LongSupplier is the test seam "
                        + "and nothing else may pass");
        assertTrue(module.contains("this::onlineBeeswarmPlayers"),
                "and the player source is the composition root's third seam of this shape, after "
                        + "findPlayer and findPosition");

        int schedule = module.indexOf("SafeScheduler.scheduleRepeating(plugin,");
        assertTrue(schedule >= 0,
                "the expiry sweep must go through SafeScheduler: Bukkit permanently cancels a "
                        + "repeating task the first time it throws, with no warning, so an unguarded "
                        + "effect loop would freeze every buff in the game in silence");
        assertTrue(module.contains("BssEffectService.TASK_NAME"),
                "and be named, because the name is the only thing a SafeScheduler log line carries");
        assertTrue(module.contains("BssEffectService.EXPIRY_PERIOD_TICKS"),
                "at the monolith's one second, which is also the size of the window in which a just-"
                        + "ended container still contributes");
    }

    /**
     * The effect service is a field of the composition root and the initializer never reads it.
     *
     * <p>Stated in two halves, because the negative is the half that matters and it moved. The old
     * assertion was "the record does not hold a {@code BssEffectService} component", which was true
     * of a carrier that has been deleted; it is now "the module holds it as a field
     * {@code effectService} AND nothing outside the module reads it" — which is the same rule in the
     * only terms the new carrier can be held to, and is the claim
     * {@link dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest#noServiceThePlayerInitializerReadsAnyLonger()}
     * enforces mechanically over the whole inventory.
     *
     * <p>The field itself is not the lie: {@code postInit()} schedules {@code expireAllOnline} off
     * it and {@code BoosterStructureService} reads {@code BssFieldEffectService}, which is built
     * over it. The lie would be a reader by the player initializer, and there is none - which is
     * what the second half of this test asserts.
     */
    @Test
    void theEffectServiceIsAPrivateFieldTheInitializerNeverReads() {
        String module = sourceOf("", "BeeSwarmSimulatorModule.java");
        assertTrue(module.contains("private BssEffectService effectService;"),
                "the expiry sweep is scheduled from postInit(), so the service is a field of the "
                        + "composition root. If it is gone, postInit() cannot schedule the sweep:\n"
                        + module);

        assertEquals(0, dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                        .initializerReadsOf("effectService"),
                "the player initializer reads the effectService field. Nothing reaches the effect "
                        + "service through it - the expiry sweep walks the online players itself - "
                        + "so a reader there would be a service the bundle exists for and the player "
                        + "does not need");
    }

    /** {@link BssFieldEffectService} is constructed and not kept, for the same reason. */
    @Test
    void theFieldEffectServiceIsAStatementWithNoAssignment() {
        String module = sourceOf("", "BeeSwarmSimulatorModule.java");
        assertTrue(module.contains("new BssFieldEffectService(this.effectService);"),
                "its three callers in the monolith were the dice and glitter use handlers, and "
                        + "neither item family is ported: item/ is frozen and "
                        + "item/usable/{boostItem,diceItem,glitter}.yml have no prefix here");
        assertFalse(module.contains("BssFieldEffectService fieldEffectService"),
                "and there is no field for it, so the next reader can see it is unreachable today");
    }

    // ------------------------------------------------------------------ the save round trip

    /**
     * An effect survives a save and comes back with the window it had, and it comes back as the
     * right container type.
     */
    @Test
    void anEffectSurvivesThePlayerDocumentRoundTrip() {
        // Begun at the REAL now, not at a fixture constant: read() prunes anything whose window has
        // closed, and a 2023 timestamp is closed. That the prune fires at all is the next test's
        // subject; here it would be a false failure.
        long now = System.currentTimeMillis();
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));

        BssStackableEffect effect = new BssStackableEffect();
        effect.setEffectId("super-smoothie");
        effect.setTexture("super-smoothie");
        effect.setDurationSeconds(1200);
        effect.setMaxAmount(1);
        FlatStat buff = new FlatStat();
        buff.setName(BeeStatNames.CAPACITY_MULTIPLIER);
        buff.setValue(0.5);
        effect.getBuffs().put(buff.getName(), buff);

        BssStackableEffectContainer container = effect.toContainer();
        container.setShouldBeSaved(true);
        container.begin(now);
        player.getEffects().put(container);

        // A field effect alongside it, so the two container shapes both round-trip.
        BssFieldEffect fieldEffect = new BssFieldEffect();
        fieldEffect.setEffectId("dice-boost");
        fieldEffect.setDurationSeconds(900);
        fieldEffect.getBuffs().put(BeeStatNames.POLLEN, buff);
        BssFieldEffectContainer diceContainer = fieldEffect.toContainer("sunflower");
        diceContainer.begin(now);
        player.getEffects().put(diceContainer);

        assertEquals(2, player.getEffects().size());
        assertEquals(2, player.getEffects().persisted().size());

        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.setId(PLAYER_ID);
        document.write(player);
        assertEquals(2, document.getEffects().size(), "the document writes the persisted half");

        BeeSwarmPlayer restored = document.read();
        assertEquals(2, restored.getEffects().size());

        BssEffectContainer smoothie = restored.getEffects().get("super-smoothie").iterator().next();
        assertEquals(BssStackableEffectContainer.class, smoothie.getClass(),
                "the classifier round-tripped, so instanceof is still meaningful after a restart");
        assertEquals(now + 1_200_000L, smoothie.getEnd(),
                "and the WINDOW did: 1200 seconds from when it started, not 1200 seconds from the "
                        + "login. The login path never calls begin(), and a document that restarted "
                        + "it would be a permanent potion.");
        assertEquals(0.5, smoothie.getBuffs().get(BeeStatNames.CAPACITY_MULTIPLIER).getValue(), 1e-9);

        BssEffectContainer dice = restored.getEffects().get("dice-boost").iterator().next();
        assertEquals(BssFieldEffectContainer.class, dice.getClass());
        assertInstanceOf(BssFieldEffectContainer.class, dice);
        assertEquals("sunflower", ((BssFieldEffectContainer) dice).getField());
        assertEquals("sunflower_field", dice.getTexture());
        assertTrue(((BssFieldEffectContainer) dice).getFieldBuffs().containsKey(BeeStatNames.POLLEN));
        assertTrue(dice.getBuffs().isEmpty(),
                "and the base buffs are still empty after the round trip - the field/player "
                        + "distinction survives serialisation");
    }

    /**
     * The stale-save case, and the reason {@link BssEffectMap#removeEnded(long)} exists: an effect
     * whose window closed while its player was offline must not be live on their first tick.
     *
     * <p>Driven through the real document so the claim is about the login path rather than about the
     * map in isolation — the prune is called from {@code read()} and that call is the thing to prove.
     */
    @Test
    void anEffectWhoseWindowClosedWhileOfflineIsNotLiveOnLogin() {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        BssEffectContainer stale = new BssEffectContainer();
        stale.setEffectId("stinger");
        stale.setDurationMillis(30_000L);
        stale.setShouldBeSaved(true);
        stale.begin(System.currentTimeMillis() - 60_000L);
        player.getEffects().put(stale);
        player.invalidateStatCache();

        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.setId(PLAYER_ID);
        document.write(player);

        BeeSwarmPlayer restored = document.read();

        assertTrue(restored.getEffects().isEmpty(),
                "the prune is in read(), after the install: a container whose window closed while "
                        + "the player was offline must not be in the map at all, because "
                        + "activeStats() has no time filter of its own to catch it");
    }

    /** A document written before this slice had no {@code effects} key at all. */
    @Test
    void aDocumentWithoutTheEffectsKeyLoadsWithNone() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.setId(PLAYER_ID);
        // The field initialiser is what covers an ABSENT key; a stored {"effects": null} is the
        // other half, because @Data generates the setter and Jackson calls it with null.
        document.setEffects(null);

        BeeSwarmPlayer restored = document.read();

        assertTrue(restored.getEffects().isEmpty(), "and a null list is not an NPE");
    }

    /** A container restored from a document keeps the class the ability buffs were: the type sweep. */
    @Test
    void aRestoredBuffIsStillTheClassItsStatIs() {
        long now = System.currentTimeMillis();
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        BssStackableEffect effect = new BssStackableEffect();
        effect.setEffectId("tropical-drink");
        effect.setDurationSeconds(600);

        PercentStat chance = new PercentStat();
        chance.setName(BeeStatNames.CRITICAL_CHANCE);
        chance.setValue(0.05);
        effect.getBuffs().put(chance.getName(), chance);
        // WHITE_POLLEN is `type: flat` in stat.yml, so a PercentStat here would be DROPPED by
        // canMerge with no exception and no log - which is why this test builds the pair from the
        // declared types rather than from the monolith's, which said `percentage` for both.
        FlatStat white = new FlatStat();
        white.setName(WHITE_POLLEN);
        white.setValue(0.25);
        effect.getBuffs().put(white.getName(), white);

        BssEffectContainer container = effect.toContainer();
        container.begin(now);
        player.getEffects().put(container);
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.setId(PLAYER_ID);
        document.write(player);

        BssEffectContainer restored =
                document.read().getEffects().get("tropical-drink").iterator().next();

        // stat.yml declares CRITICAL_CHANCE `percent` and WHITE_POLLEN `flat`. Stat.canMerge
        // compares getClass(), so the CLASS is the whole of whether a buff does anything - and
        // StatDocument keys on it too, so a wrong class is lost at save time as well as at read.
        assertInstanceOf(PercentStat.class, restored.getBuffs().get(BeeStatNames.CRITICAL_CHANCE));
        assertInstanceOf(FlatStat.class, restored.getBuffs().get(WHITE_POLLEN));
    }

    /**
     * And it still merges into the player's registry, end to end, after the round trip — which is the
     * only assertion that would notice a restored stat of the wrong class being <em>dropped</em>
     * rather than thrown.
     */
    @Test
    void aRestoredBuffStillMergesIntoThePlayersStatValue() {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        BssStackableEffect effect = new BssStackableEffect();
        effect.setEffectId("tropical-drink");
        effect.setDurationSeconds(600);
        PercentStat chance = new PercentStat();
        chance.setName(BeeStatNames.CRITICAL_CHANCE);
        chance.setValue(0.05);
        effect.getBuffs().put(chance.getName(), chance);
        BssEffectContainer container = effect.toContainer();
        container.begin(System.currentTimeMillis());
        player.getEffects().put(container);
        player.invalidateStatCache();

        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.setId(PLAYER_ID);
        document.write(player);
        BeeSwarmPlayer restored = BssTestConfigs.withRealStats(document.read());
        restored.invalidateStatCache();

        assertEquals(0.05, restored.getStatValue(BeeStatNames.CRITICAL_CHANCE).toDouble(), 1e-9,
                "CRITICAL_CHANCE is declared percent with defaultValue 0.0, and a restored "
                        + "PercentStat merges into the registered PercentStat");
    }

    // ------------------------------------------------------------------ the document row

    /** The three classifiers, as data — {@link BssEffectContainer#classifier()} is what is stored. */
    @Test
    void theThreeClassifiersAreTheMonolithsThree() {
        assertEquals(BssEffectContainer.DEFAULT, new BssEffectContainer().classifier());
        assertEquals(BssEffectContainer.STACKABLE, new BssStackableEffectContainer().classifier());
        assertEquals(BssEffectContainer.FIELD, new BssFieldEffectContainer().classifier());
        assertEquals("default", BssEffectContainer.DEFAULT);
        assertEquals("stackable", BssEffectContainer.STACKABLE);
        assertEquals("field", BssEffectContainer.FIELD);
    }

    /**
     * A stored classifier this build does not recognise degrades to a plain container with its buffs
     * intact, rather than taking the player's first login down — the same degradation
     * {@code BeeSwarmPlayerInventory.getEquipped} makes for a slot whose item left the config.
     */
    @Test
    void anUnknownClassifierBecomesAPlainContainerRatherThanThrowing() {
        BssEffectContainerDocument row = new BssEffectContainerDocument();
        row.setType("phenomenon-some-future-kind");
        row.setEffectId("draught");
        row.setBuffs(java.util.Map.of(BeeStatNames.POLLEN,
                StatDocument.from(flat(BeeStatNames.POLLEN, 0.2))));

        BssEffectContainer restored = row.toContainer();

        assertEquals(BssEffectContainer.class, restored.getClass());
        assertEquals("draught", restored.getEffectId());
        assertEquals(0.2, restored.getBuffs().get(BeeStatNames.POLLEN).getValue(), 1e-9);
    }

    /** A row with no classifier at all is {@code "default"} — the switch has to survive null. */
    @Test
    void anAbsentClassifierIsADefaultContainer() {
        BssEffectContainerDocument row = new BssEffectContainerDocument();
        row.setType(null);
        row.setEffectId("x");
        assertEquals(BssEffectContainer.class, row.toContainer().getClass());
        assertEquals(BssEffectContainer.DEFAULT, new BssEffectContainerDocument().getType(),
                "and the field initialiser covers an ABSENT key, while toContainer covers a null");
    }

    /** {@link BssEffectContainerDocument#toAll} skips a null list and a null row. */
    @Test
    void toAllToleratesNulls() {
        assertTrue(BssEffectContainerDocument.toAll(null).isEmpty());
        List<BssEffectContainerDocument> rows = new ArrayList<>();
        rows.add(null);
        BssEffectContainerDocument nameless = new BssEffectContainerDocument();
        nameless.setEffectId(null);
        rows.add(nameless);
        assertTrue(BssEffectContainerDocument.toAll(rows).isEmpty(),
                "a row with no effectId cannot be keyed, so it is dropped rather than put in a map "
                        + "under null");
    }

    /**
     * The platform's {@link StatDocument} is what serialises a {@link Stat} here, and it knows only
     * {@code flat} and {@code percent}. This asserts the round trip through <em>that</em> class, so a
     * future change to the container's stat type is caught at the seam rather than at a player's
     * save.
     */
    @Test
    void theStatTypeSurvivesTheDocumentsOwnStatDocument() {
        for (Stat stat : List.of(flat(BeeStatNames.POLLEN, 0.5), percent())) {
            StatDocument<?> document = StatDocument.from(stat);
            Stat back = StatDocument.to(document);
            assertEquals(stat.getClass(), back.getClass(),
                    "StatDocument.REGISTRY keys on Stat.REGISTRY's subtype string, so the class is "
                            + "the only thing that survives - and the only thing canMerge compares");
            assertEquals(stat.getName(), back.getName());
            assertEquals(stat.getValue(), back.getValue(), 1e-9);
        }
    }

    private static Stat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    private static Stat percent() {
        var stat = new dev.matswuuu.simulator.stat.PercentStat();
        stat.setName(BeeStatNames.CRITICAL_CHANCE);
        stat.setValue(0.05);
        return stat;
    }

    // ------------------------------------------------------------------ source reading

    /**
     * The one file in {@code dev/matswuuu/simulator/beeswarm} containing {@code needle}.
     *
     * <p>Throws rather than returning zero, because a sweep that silently finds nothing and passes
     * is the vacuity class this project has been bitten by repeatedly.
     */
    private static int countPackage(String subpackage, String needle) {
        Path root = packageRoot().resolve(subpackage);
        if (!Files.isDirectory(root)) {
            root = packageRoot();
        }
        int uses = 0;
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                uses += count(Files.readString(file), needle);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot sweep " + root + " for '" + needle
                    + "'. This test would silently find none and pass.", e);
        }
        return uses;
    }

    private static int count(String text, String needle) {
        int uses = 0;
        int at = text.indexOf(needle);
        while (at >= 0) {
            uses++;
            at = text.indexOf(needle, at + needle.length());
        }
        return uses;
    }

    private static String sourceOf(String subpackage, String fileName) {
        Path base = packageRoot().resolve(subpackage);
        if (!Files.isDirectory(base)) {
            base = packageRoot();
        }
        try (var files = Files.walk(base)) {
            Path found = files.filter(path -> path.getFileName().toString().equals(fileName))
                    .findFirst().orElse(null);
            if (found != null) {
                return Files.readString(found);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot search " + base + " for " + fileName, e);
        }
        throw new IllegalStateException("Cannot find " + fileName + " under "
                + Path.of("").toAbsolutePath()
                + " - this test reads the composition root from source because nothing can invoke "
                + "registerBeans() or postInit() without a live server. If the module moved, fix the "
                + "path here rather than skipping the assertion.");
    }

    private static Path packageRoot() {
        Path root = Path.of("plugin/src/main/java/dev/matswuuu/simulator/beeswarm");
        if (!Files.isDirectory(root)) {
            root = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm");
        }
        assertTrue(Files.isDirectory(root), "cannot find the game's own source root from "
                + Path.of("").toAbsolutePath());
        return root;
    }

    // ------------------------------------------------------------------ the seam, named

    /**
     * The expiry seam, asserted as a fact about the API rather than left implicit in a comment: the
     * service's clock is a constructor argument and every container takes the instant as a parameter.
     * Without both, a 900-second effect could only be proved by waiting 900 seconds.
     */
    @Test
    void expiryIsReachableThroughAnInjectedClock() {
        AtomicLong clock = new AtomicLong(T0);
        BssEffectService service = new BssEffectService(
                BssTestConfigs.statService(), clock::get, () -> List.of());
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));

        BssStackableEffect effect = new BssStackableEffect();
        effect.setEffectId("field-dice");
        effect.setDurationSeconds(900);
        effect.getBuffs().put(BeeStatNames.POLLEN, flat(BeeStatNames.POLLEN, 3.0));
        BssEffectContainer container = effect.toContainer();
        container.begin(clock.get());
        player.getEffects().put(container);
        player.invalidateStatCache();

        assertEquals(4.0, player.getStatValue(BeeStatNames.POLLEN).toDouble(), 1e-9,
                "the monolith's loaded dice: percent 3 on POLLEN, which stat.yml declares flat");
        assertNotNull(container.getEnd());

        clock.addAndGet(900_000L);
        assertEquals(1, service.expireEnded(player));
        assertEquals(1.0, player.getStatValue(BeeStatNames.POLLEN).toDouble(), 1e-9);
        assertNull(player.getEffects().get("field-dice").stream().findFirst().orElse(null));
    }
}