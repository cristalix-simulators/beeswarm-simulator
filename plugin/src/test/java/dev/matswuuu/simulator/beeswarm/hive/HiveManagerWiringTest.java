package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The composition root's two hive trigger statements, read from source.
 *
 * <p><b>Why this is a source-reading test and not a behavioural one.</b>
 * {@code registerBeans()} cannot be invoked without a live {@code Plugin} and a completed
 * {@code preInit()} — it reads nineteen {@code protected} fields that only
 * {@code SimulatorModule.preInit()} assigns — so no unit test can call it and observe what it built.
 * {@code BssItemWiringTest.registerBeansBody()} is the existing seam for that, and the wiring tests
 * for every other family in this repository read the composition root the same way. A missing file
 * here is a <b>failure</b>, not a skip: a skip on the one test that can see the composition root is
 * the same vacuity the rest of this class is written against.
 *
 * <p>What is asserted is the wiring, not the behaviour. {@code HiveManagerTest} proves that a
 * manager over a zone starts and stops a hive; these prove that the manager the server builds is
 * wired to the <em>real</em> zone and handed to the <em>platform's</em> service, which is the part
 * no fixture can reach — a fixture that built its own {@code HiveManager} would pass every
 * behavioural test in the repository while the live server had no trigger at all. That is precisely
 * the failure slice 12 recorded: {@code setConverting} had a proven payout and no caller.
 */
class HiveManagerWiringTest {

    /**
     * The manager is handed to the platform's zone service, which is the only door into it.
     *
     * <p>Verified in the resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar:
     * {@code ZoneIntersectionService.addListener} is a {@code Set.add} over a private set, and
     * nothing in simulator-core calls it. A manager that was constructed and never added would be a
     * class that looks wired and never fires — no log line, no error, no hive.
     */
    @Test
    void theTriggerIsRegisteredWithThePlatformsZoneService() {
        String registerBeans = BssItemWiringTest.registerBeansBody();

        assertTrue(registerBeans.contains("zoneIntersectionService.addListener("),
                "BeeSwarmSimulatorModule.registerBeans() no longer registers the hive trigger. "
                        + "addListener is the ONLY way into ZoneIntersectionService, so without it a "
                        + "player standing on the hiveconvert zone converts nothing and nothing says "
                        + "why:\n" + registerBeans);
    }

    /**
     * The registration is <b>after</b> the hive handler, and the order is load-bearing.
     *
     * <p>{@link HiveManager#onEnter} and {@link #onExit} read the chain back through
     * {@code beeEntityController.getHandler(BeeHiveHandler.class)}, and the chain is populated as a
     * side effect of {@code ServerBeeHiveHandler}'s constructor. Built before the handler, a player
     * who walked onto the zone in the first four ticks after {@code registerBeans()} would find no
     * handler, take the warn-and-return branch, and stay unconverted until they left and came back.
     *
     * <p>This is the same constraint the two statements above it already carry — controller, then
     * {@code PollenConversionService}, then {@code ServerBeeHiveHandler} — and it is asserted from
     * source because the ordering is invisible at runtime: both orders compile, both construct
     * cleanly, and both leave a class that looks correct.
     */
    @Test
    void theTriggerIsBuiltAfterTheHiveHandlerItLooksUp() {
        String registerBeans = BssItemWiringTest.registerBeansBody();

        int handler = registerBeans.indexOf("new ServerBeeHiveHandler(");
        int trigger = registerBeans.indexOf("new HiveManager(");
        assertTrue(handler >= 0,
                "the hive handler is gone from registerBeans():\n" + registerBeans);
        assertTrue(trigger > handler,
                "new HiveManager( must come AFTER new ServerBeeHiveHandler( in registerBeans(). "
                        + "HiveManager reads the chain back through getHandler(BeeHiveHandler.class) "
                        + "from onEnter and onExit, and the chain is populated as a side effect of "
                        + "the handler's own constructor - so a trigger built first would find no "
                        + "handler and silently never convert:\n" + registerBeans);
    }

    /**
     * The manager is given the real {@link HiveZone} and not a hand-made one.
     *
     * <p>The zone is the map read, and a hand-made one would be a class that answers for a
     * coordinate nobody chose. {@code new HiveZone(worldService)} is the production constructor;
     * anything else in that argument position is either a fixed point (a balance decision made in the
     * composition root) or {@code null} (a plugin that boots and never converts).
     */
    @Test
    void theTriggerIsGivenTheZoneTheWorldMapDeclares() {
        String registerBeans = BssItemWiringTest.registerBeansBody();

        assertTrue(registerBeans.contains("new HiveZone(worldService)"),
                "HiveManager must be given new HiveZone(worldService), the constructor that reads the "
                        + "hiveconvert point out of the world map. A literal coordinate here is a "
                        + "balance decision taken in the composition root, and null is a plugin that "
                        + "boots and never converts:\n" + registerBeans);
    }

    /**
     * No channel was added, and no task was scheduled.
     *
     * <p>Both halves of "the platform owns the mechanism". {@code ZoneIntersectionService} is built
     * and scheduled by {@code SimulatorModule.preInit()} and registered as a Bukkit {@code Listener}
     * by {@code SimulatorModule.registerEventListeners()}, so a game-side tick here would be a
     * second, differently-cadenced copy of the same diff — and a game-side quit listener would
     * duplicate a handler the platform already routes to {@code onExit}.
     *
     * <p>The channel check is the same assertion {@code BssBoosterWiringTest} makes about the
     * platform's booster registration, for the same reason: {@code BssChannel} is frozen and adding
     * one silently would be a claim about the protocol that nothing else in this repository could
     * see.
     */
    @Test
    void theTriggerAddsNeitherAChannelNorATaskOfItsOwn() {
        String registerBeans = BssItemWiringTest.registerBeansBody();
        int trigger = registerBeans.indexOf("new HiveManager(");
        assertTrue(trigger >= 0, "the hive trigger is gone from registerBeans():\n" + registerBeans);
        String statement = registerBeans.substring(trigger,
                registerBeans.indexOf(";", trigger) + 1);

        assertFalse(statement.contains("ModTransfer") || statement.contains("BssChannel"),
                "the hive trigger must not push a packet of its own. The only client notification the "
                        + "hive has is ServerBeeHiveHandler.notifyClient on the frozen "
                        + "BssChannel.HIVE_CONVERT, and a second one here would be a channel added "
                        + "silently:\n" + statement);
        assertFalse(statement.contains("scheduleRepeating") || statement.contains("Bukkit.getScheduler"),
                "and it must not schedule anything: ZoneIntersectionService.updateStates is already "
                        + "a runTaskTimer the platform owns, and a second tick here would be a "
                        + "differently-cadenced copy of the same JOIN/LEAVE diff:\n" + statement);
    }

    /**
     * The trigger is <b>not</b> one of the services the composition root hands out.
     *
     * <p>Asserted from source because the <em>claim</em> is a negative, and a negative is only
     * meaningful if it is checked where the positive would have gone. The positive for this rule is
     * {@code BssItemWiringTest.theModuleIsTheBundleAndHoldsExactlyTheThreeServicesTheRecordHeld},
     * which enumerates the inventory this test checks {@link HiveManager} is absent from.
     *
     * <p>The composition root exists so that a service with no reader is visible, and
     * {@link HiveManager}'s only reader is the platform's {@code ZoneIntersectionService}, which
     * holds registered listeners in a private set of its own. A field there would be a service
     * nothing outside the root reads — the third such, after {@code BssEquipment} (documented) and
     * {@code BssEggHatchService} (recorded in the composition root as a local). The same rule is why
     * {@code PollenConversionService} is reachable only through
     * {@code beeController.getHandler} and is a local rather than a field either.
     *
     * <p>Two checks, and the second is the one that would catch a real mistake: a substring test on
     * the {@code registerBeans()} body passes when the constructor is spelled
     * {@code new HiveManager(}, while an inventory check fails for the field whatever it is called.
     */
    @Test
    void theTriggerIsNotAFieldOfTheCompositionRoot() {
        // Asserted against the module's declared FIELD TYPES rather than against the three services
        // it hands out: that list is filtered to three types and could never contain HiveManager
        // under any edit, so asserting its absence there would pass whatever the composition root
        // did. This is the one mechanism that can see a field of a type nothing here has seen.
        List<String> types = BssItemWiringTest.declaredFieldTypes();
        assertFalse(types.contains("HiveManager"),
                "HiveManager must not be a field of the composition root. Its only reader is the "
                        + "platform's ZoneIntersectionService, which holds registered listeners in a "
                        + "set of its own, so a field would be a service with no reader - the lie the "
                        + "composition root exists to prevent. The module's declared field types are: "
                        + types);
        assertFalse(registerBeansBody().contains("hiveManager"),
                "and nothing assigns it either - it is handed straight to ZoneIntersectionService, "
                        + "which is the shape the token, ability and passive registries all take:\n"
                        + registerBeansBody());
    }

    private static String registerBeansBody() {
        return BssItemWiringTest.registerBeansBody();
    }

}
