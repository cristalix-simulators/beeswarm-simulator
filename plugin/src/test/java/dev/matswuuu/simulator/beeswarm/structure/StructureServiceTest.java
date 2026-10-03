package dev.matswuuu.simulator.beeswarm.structure;

import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link StructureService}: the registry, the cooldown, and the dispatch — the two pieces of the
 * monolith's {@code StructureService} that are not the NPC placement.
 *
 * <h2>What is asserted, and why each one can fail</h2>
 *
 * <ol>
 *   <li><b>The one-second grace, from both sides.</b> The monolith's check is
 *       {@code next - current > 1_000}: a deadline 900 ms away still fires and one 1 100 ms away does
 *       not. Both boundaries are asserted here, because a port that wrote {@code >=} or dropped the
 *       constant would pass a test that only checked "pressed twice, second refused".</li>
 *   <li><b>The cooldown is charged on <em>every</em> outcome.</b> The monolith wrote the deadline in
 *       a {@code MONITOR} handler that ran after every listener, so a cancelled press still spent the
 *       cooldown. A player with no ant pass spent the ant accessor's minute. That is the easy thing
 *       to "fix" while porting, and it is asserted for all three outcomes.</li>
 *   <li><b>The deadline is the monolith's number.</b> {@code now + cooldownMillis}, read and asserted
 *       off an injected clock rather than off wall time.</li>
 *   <li><b>Five kinds answer {@code RULE_NOT_PORTED}.</b> Not {@code null}, not {@code ACTIVATED},
 *       and not silently doing nothing — the difference between a refusal a caller can log and a
 *       {@code null} return indistinguishable from success.</li>
 * </ol>
 */
class StructureServiceTest {

    private static final UUID PLAYER_ID = new UUID(37, 7);
    private static final long T0 = 1_700_000_000_000L;

    private final AtomicLong clock = new AtomicLong(T0);
    private final List<String> ruleCalls = new ArrayList<>();

    private BeeSwarmPlayer player;
    private Structure booster;
    private Structure antAccessor;
    private StructureService service;

    @BeforeEach
    void wire() {
        player = new BeeSwarmPlayer(PLAYER_ID);
        booster = new BoosterStructure(StructureType.BOOSTER, "booster-red", "booster-red",
                3_600_000L, FieldColor.RED);
        antAccessor = new Structure(StructureType.ANT_ACCESSOR, "ant-accessor", "ant-accessor",
                60_000L);

        Map<String, Structure> structures = new LinkedHashMap<>();
        structures.put(booster.getId(), booster);
        structures.put(antAccessor.getId(), antAccessor);
        service = new StructureService(structures, clock::get);
    }

    /** Registers a counting rule for the booster kind and returns nothing. */
    private void countingRule() {
        service.register(StructureType.BOOSTER, (p, s) -> {
            ruleCalls.add(s.getId());
            return StructureService.Outcome.ACTIVATED;
        });
    }

    @Test
    void aFirstPressRunsTheRuleAndChargesTheDeadlineTheMonolithsNumber() {
        countingRule();

        assertEquals(StructureService.Outcome.ACTIVATED, service.press(player, booster));

        assertEquals(T0 + 3_600_000L, player.getStructureCooldowns().get("booster-red"),
                "the deadline is now + the booster's one-hour cooldown");
        assertEquals(3_600_000L, service.remainingCooldownMillis(player, booster));
        assertEquals(1, ruleCalls.size(), "exactly one rule invocation");
    }

    @Test
    void theOneThousandMillisecondGraceIsTheMonolithsAndItIsStrictlyGreaterThan() {
        countingRule();
        service.press(player, booster);
        long deadline = player.getStructureCooldowns().get("booster-red");
        assertEquals(T0 + 3_600_000L, deadline);

        // 900 ms left: `deadline - now` is 900, and 900 > 1_000 is false, so it fires - and firing
        // resets the deadline, which is why the next step re-reads it rather than assuming.
        clock.set(deadline - 900L);
        assertEquals(StructureService.Outcome.ACTIVATED, service.press(player, booster),
                "a deadline 900ms away is inside the grace and must still fire");
        deadline = player.getStructureCooldowns().get("booster-red");
        assertEquals(clock.get() + 3_600_000L, deadline, "the fired press reset the deadline");

        // 1 100 ms left: 1_100 > 1_000, so it is refused.
        clock.set(deadline - 1_100L);
        assertEquals(StructureService.Outcome.COOLDOWN, service.press(player, booster),
                "a deadline 1_100ms away is outside the grace and must be refused");
        assertEquals(2, ruleCalls.size(), "the refused press must not have reached the rule");
        assertEquals(deadline, player.getStructureCooldowns().get("booster-red"),
                "and a refused press must not have moved the deadline");
    }

    @Test
    void exactlyOneThousandMillisecondsIsStillInsideTheGrace() {
        // The boundary itself. The monolith compared `> 1_000`, so `deadline - now == 1_000` fires;
        // a `>=` port would refuse here and this is the assertion that catches it.
        countingRule();
        service.press(player, booster);
        long deadline = player.getStructureCooldowns().get("booster-red");

        clock.set(deadline - StructureService.COOLDOWN_GRACE_MILLIS);
        assertEquals(StructureService.Outcome.ACTIVATED, service.press(player, booster),
                "deadline - now == exactly COOLDOWN_GRACE_MILLIS must fire");

        deadline = player.getStructureCooldowns().get("booster-red");
        clock.set(deadline - StructureService.COOLDOWN_GRACE_MILLIS - 1L);
        assertEquals(StructureService.Outcome.COOLDOWN, service.press(player, booster),
                "one millisecond further out and the same comparison refuses");
    }

    @Test
    void theCooldownIsChargedEvenWhenTheRuleRefuses() {
        service.register(StructureType.BOOSTER, (p, s) -> StructureService.Outcome.NO_FIELD);

        assertEquals(StructureService.Outcome.NO_FIELD, service.press(player, booster));
        assertEquals(T0 + 3_600_000L, player.getStructureCooldowns().get("booster-red"),
                "the monolith's MONITOR handler charged the cooldown whatever the listeners did, "
                        + "so a refusal spends it too");

        // And a second press is refused by the cooldown rather than reaching the rule again.
        assertEquals(StructureService.Outcome.COOLDOWN, service.press(player, booster));
    }

    @Test
    void theCooldownIsChargedEvenWhenThereIsNoRuleAtAll() {
        // No rule registered for ANT_ACCESSOR, which is the state five of six kinds ship in.
        assertEquals(StructureService.Outcome.RULE_NOT_PORTED, service.press(player, antAccessor));
        assertEquals(T0 + 60_000L, player.getStructureCooldowns().get("ant-accessor"),
                "a kind whose rule is not ported still spends its cooldown, exactly as the "
                        + "monolith's MONITOR handler did for a cancelled event");
        assertEquals(StructureService.Outcome.COOLDOWN, service.press(player, antAccessor));
    }

    @Test
    void fiveOfTheSixKindsHaveNoRuleAndSaySoRatherThanSucceedingQuietly() {
        Map<String, Structure> all = new LinkedHashMap<>();
        for (StructureType type : StructureType.values()) {
            if (type == StructureType.BOOSTER) {
                all.put("booster-red", booster);
                continue;
            }
            String id = "only-" + type.name().toLowerCase();
            all.put(id, new Structure(type, id, id, 60_000L));
        }
        StructureService allService = new StructureService(all, clock::get);

        for (StructureType type : StructureType.values()) {
            if (type == StructureType.BOOSTER) {
                continue;
            }
            Structure structure = allService.getStructure("only-" + type.name().toLowerCase());
            assertEquals(StructureService.Outcome.RULE_NOT_PORTED, allService.press(player, structure),
                    type + " has no ported rule and must refuse by name");
            assertTrue(StructureService.missingRule(type).length() > 80,
                    "missingRule(" + type + ") must name the subsystem it is waiting on");
        }
    }

    @Test
    void missingRuleNamesTheMonolithSubsystemForEveryKindThatHasNotShipped() {
        // Not a tautology: the strings are the report's content, and a slice that quietly removed
        // one of these links would otherwise leave a refusal with no stated cause.
        assertTrue(StructureService.missingRule(StructureType.ANT_ACCESSOR).contains("challenge/ant/"),
                "the ant accessor waits on the ant challenge subsystem");
        assertTrue(StructureService.missingRule(StructureType.INSTANT_CONVERTER)
                .contains("instantConvert"), "the converter waits on a shared instant conversion");
        assertTrue(StructureService.missingRule(StructureType.BLENDER).contains("payload"),
                "the blender has no server-side rule; its whole path was client payloads");
        assertTrue(StructureService.missingRule(StructureType.SPROUT_SUMMONER).contains("SproutService"),
                "the sprout summoner waits on a sprout service that does not exist here");
        assertTrue(StructureService.missingRule(StructureType.BOOSTER).contains("wiring bug"),
                "the booster is ported, so its absence is a bug and not a missing subsystem");
    }

    /**
     * The dispenser's refusal was rewritten by Task 53, and this is what pins the rewrite.
     *
     * <p>Before it, {@code missingRule(DISPENSER)} said the reward service "does not exist here".
     * That was a false statement about the platform — {@code SimulatorModule.preInit()} builds
     * {@code dev.matswuuu.simulator.reward.RewardService} and registers its own
     * {@code GameObjectRewardHandler} — and a stale comment claiming a service is absent when it is
     * not is exactly the failure this project keeps paying for. So the string is asserted on both
     * sides: it must <em>not</em> claim the service is missing, and it must name the thing that
     * actually is missing.
     *
     * <p>It is also the one kind whose rule is registered <em>and</em> whose press still pays
     * nothing, so the two must be stated differently from a rule that was never written: this one
     * reads as a wiring bug, and the runtime refusal is {@code Outcome.NO_REWARD}.
     */
    @Test
    void theDispensersRefusalNamesTheMissingItemAndNoLongerClaimsTheRewardServiceIsAbsent() {
        String dispenser = StructureService.missingRule(StructureType.DISPENSER);

        assertFalse(dispenser.contains("does not exist here"),
                "the reward service exists: SimulatorModule builds it in preInit() and registers "
                        + "GameObjectRewardHandler on it. A refusal that says otherwise is stale "
                        + "and would send the next slice looking for a service it already has: "
                        + dispenser);
        assertFalse(dispenser.contains("blocked on RewardService"),
                "and it must not name the reward system as the missing link either: "
                        + dispenser);
        assertTrue(dispenser.contains("ant-pass"),
                "what IS missing is the item the shipped table names: " + dispenser);
        assertTrue(dispenser.contains("Outcome.NO_REWARD"),
                "and the runtime refusal is NO_REWARD, not RULE_NOT_PORTED - the rule ran: "
                        + dispenser);
        assertTrue(dispenser.contains("wiring bug"),
                "seeing this string at all means the composition root stopped registering the rule, "
                        + "which is a bug and not a missing subsystem: " + dispenser);
    }

    @Test
    void theRegistryIsReadableByIdAndReturnsNullForAnUnknownOne() {
        assertSame(booster, service.getStructure("booster-red"));
        assertSame(antAccessor, service.getStructure("ant-accessor"));
        assertNull(service.getStructure("booster-blue"), "a structure this server does not place");
        assertNull(service.getStructure(null));
        assertEquals(List.of("booster-red", "ant-accessor"),
                service.getStructures().stream().map(Structure::getId).toList(),
                "declaration order is what the placer walks");
    }

    @Test
    void registeringARuleReplacesAnEarlierOneForTheSameKind() {
        StructureService.Outcome[] answers = {StructureService.Outcome.NO_FIELD,
                StructureService.Outcome.ACTIVATED};
        int[] calls = {0};
        service.register(StructureType.BOOSTER, (p, s) -> answers[calls[0]++]);

        assertEquals(StructureService.Outcome.NO_FIELD, service.press(player, booster));
        service.register(StructureType.BOOSTER, (p, s) -> answers[calls[0]++]);
        clock.set(clock.get() + 3_600_000L);
        assertEquals(StructureService.Outcome.ACTIVATED, service.press(player, booster));
    }

    @Test
    void anUnresolvablePlayerIsRefusedAndNothingIsWritten() {
        // The NPC's right-click callback resolves the player through the composition root, and a
        // player can quit between the packet arriving and that lookup running. It must be a refusal
        // rather than an NPE from inside a packet handler.
        assertEquals(StructureService.Outcome.COOLDOWN, service.press(null, booster));
        assertTrue(player.getStructureCooldowns().isEmpty(),
                "a press with no player must not charge the deadline");
        assertEquals(StructureService.Outcome.COOLDOWN, service.press(player, null));
    }

    @Test
    void theRemainingCooldownIsZeroOnceTheDeadlineHasPassed() {
        service.register(StructureType.BOOSTER, (p, s) -> StructureService.Outcome.ACTIVATED);
        service.press(player, booster);
        assertEquals(3_600_000L, service.remainingCooldownMillis(player, booster));

        clock.set(T0 + 3_600_001L);
        assertEquals(0L, service.remainingCooldownMillis(player, booster),
                "a lapsed deadline is not a cooldown, which is why the map is never pruned");
        assertEquals(StructureService.Outcome.ACTIVATED, service.press(player, booster),
                "and a lapsed deadline does not refuse");

        assertEquals(0L, service.remainingCooldownMillis(null, booster));
        assertEquals(0L, service.remainingCooldownMillis(player,
                new Structure(StructureType.BLENDER, "never-pressed", "blender", 3_000L)));
    }

    @Test
    void theCooldownIsPersistedSoAReloginCannotResetAnHourlyBooster() {
        // The cheapest exploit in this game if the map were in-session: press booster-red, log out,
        // log in, press it again. The monolith's cooldownMap was a Mongo field on its @Document
        // User, and the assertion here is the in-memory half of that guarantee; the document half is
        // StructureCooldownPersistenceTest.
        service.register(StructureType.BOOSTER, (p, s) -> StructureService.Outcome.ACTIVATED);
        service.press(player, booster);

        Map<String, Long> saved = new LinkedHashMap<>(player.getStructureCooldowns());
        BeeSwarmPlayer reloaded = new BeeSwarmPlayer(PLAYER_ID);
        reloaded.getStructureCooldowns().putAll(saved);

        StructureService afterReload = new StructureService(
                Map.of("booster-red", booster), clock::get);
        clock.set(T0 + 1_000L);
        assertEquals(StructureService.Outcome.COOLDOWN,
                afterReload.press(reloaded, booster),
                "one second after the press the deadline is an hour away and survives a reload");
        assertFalse(reloaded.getStructureCooldowns().isEmpty());
        assertNotNull(reloaded.getStructureCooldowns().get("booster-red"));
    }

    @Test
    void aStructureInAnotherKindIsNotAffectedByThisOnesDeadline() {
        // The cooldown map is keyed by id, not by kind, and the three boosters have three ids for
        // exactly this reason: the monolith's effectId was per colour and its cooldown key was the
        // structure id, so pressing booster-blue never shortened booster-red's hour.
        service.register(StructureType.BOOSTER, (p, s) -> StructureService.Outcome.ACTIVATED);
        service.press(player, booster);

        Structure blue = new BoosterStructure(StructureType.BOOSTER, "booster-blue", "booster-blue",
                3_600_000L, FieldColor.BLUE);
        service.register(StructureType.BOOSTER, (p, s) -> StructureService.Outcome.ACTIVATED);
        assertEquals(StructureService.Outcome.ACTIVATED, service.press(player, blue),
                "booster-blue is a different id and starts on its own clock");
        assertEquals(2, player.getStructureCooldowns().size());
    }

    @Test
    void theOneSecondGraceIsExposedAsAConstantAndIsTheMonolithsNumber() {
        assertEquals(1_000L, StructureService.COOLDOWN_GRACE_MILLIS,
                "the monolith's literal `next - current > 1_000`");
    }
}