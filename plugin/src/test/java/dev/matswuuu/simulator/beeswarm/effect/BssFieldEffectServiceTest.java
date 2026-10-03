package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.beeswarm.utils.CalculationUtil;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.beeswarm.util.SafeScheduler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link BssFieldEffectService} — the monolith's {@code FieldEffectManager} — and the two claims
 * that make a field effect different from every other effect.
 *
 * <h2>1. One id, N fields, and the previous roll is <em>replaced</em> not refreshed</h2>
 *
 * <p>The monolith's {@code execute} stopped every container of the effect's id and then started one
 * per drawn field. All three dice share {@code "dice-boost"} (the monolith's {@code DiceItem}
 * constructor sets it), which is what makes the replacement work across all three. The observable
 * consequence is the test: a second roll removes the first one's boost on the fields it happened to
 * land on.
 *
 * <h2>2. A field effect contributes <b>nothing</b> to {@code getStatValue}</h2>
 *
 * <p>This is the negative that matters, and it is asserted from both ends — the container's
 * {@code buffs} is empty and the player's stat is unchanged. A field boost is scoped to one field,
 * so filling the base {@code buffs} would make a dice on the sunflower field double that player's
 * pollen on the clover too, permanently, for as long as the container lived.
 *
 * <p><b>What still has no consumer, and is named rather than skipped:</b> the boost is read by
 * {@link BssEffectMap#fieldBoost(String, String)}, which is the monolith's
 * {@code PollenManager.collectPollen} expression transcribed. The <em>call</em> lives in
 * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager}, whose package is frozen for this wave,
 * and that class's own "What is not here" section already points at
 * {@link CalculationUtil#applyMultipliers} as the seam it returns through. So the number is
 * produced, reachable and asserted here; the one frozen line that would apply it is not this
 * slice's to write. {@link #theBoostIsReachableThroughTheSeamTheFrozenLineWouldUse()} drives that
 * seam so the value a {@code PollenManager} would read is known rather than assumed.
 *
 * <h2>The fields are built in code, not from {@code field.yml}</h2>
 *
 * <p>{@code Field}'s constructor takes its seven values directly and {@code field/} is frozen, so a
 * test names the fields it needs rather than depending on the shipped catalogue's four entries. Only
 * {@link Field#getName()} is read here, and the {@link FieldService} is built to make the fields
 * reachable by name exactly as production does it.
 */
class BssFieldEffectServiceTest {

    private static final UUID PLAYER_ID = new UUID(33, 5);
    private static final double EPSILON = 1e-9;
    private static final long T0 = 1_700_000_000_000L;

    private static final String WORLD = "world";

    private final AtomicLong clock = new AtomicLong(T0);

    private FieldService fieldService;
    private BssEffectService effectService;
    private BssFieldEffectService service;
    private BeeSwarmPlayer player;

    @BeforeEach
    void wire() {
        fieldService = new FieldService(TestWorldIds.NAMED, List.of(
                field("sunflower"),
                field("clover"),
                field("dandelion")));
        effectService = new BssEffectService(BssTestConfigs.statService(), clock::get, () -> List.of(player));
        service = new BssFieldEffectService(effectService);
        player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
    }

    private static Field field(String name) {
        return new Field(name, 5, 1, FieldColor.RED,
                Map.of(PollenColor.RED, 100.0), new FieldArea(WORLD, new V3(0, 64, 0), 2, 0));
    }

    /** The monolith's {@code loaded-dice}: {@code duration: 900}, {@code percent: 3}. */
    private static BssFieldEffect loadedDice() {
        BssFieldEffect effect = new BssFieldEffect();
        effect.setEffectId("dice-boost");
        effect.setDurationSeconds(900);
        FlatStat buff = new FlatStat();
        buff.setName(BeeStatNames.POLLEN);
        buff.setValue(3.0);
        effect.getBuffs().put(buff.getName(), buff);
        return effect;
    }

    private double value(String statName) {
        return player.getStatValue(statName).toDouble();
    }

    // ------------------------------------------------------------------ the execution

    /**
     * The monolith's loop: one container per drawn field, all under one effect id, and every field in
     * the collection gets one.
     */
    @Test
    void oneContainerPerField() {
        int started = service.execute(player, fieldService.getFields(), loadedDice());

        assertEquals(3, started);
        assertEquals(3, player.getEffects().size());
        assertEquals(3, player.getEffects().ofType(BssFieldEffectContainer.class).size());
        for (BssFieldEffectContainer container :
                player.getEffects().ofType(BssFieldEffectContainer.class)) {
            assertEquals("dice-boost", container.getEffectId());
            assertEquals(BssEffect.UNBOUNDED, container.getMaxAmount(),
                    "the monolith's FieldEffect.getMaxAmount() returned -1, so all three start");
            assertEquals(T0 + 900_000L, container.getEnd(), "duration 900 seconds");
        }
    }

    /** The texture is {@code field + "_field"} — the monolith's {@code getContainer}'s last line. */
    @Test
    void eachContainerIsTexturedAfterItsOwnField() {
        service.execute(player, fieldService.getFields(), loadedDice());

        assertEquals("sunflower_field", textureOf("sunflower"));
        assertEquals("clover_field", textureOf("clover"));
        assertEquals("dandelion_field", textureOf("dandelion"));
    }

    /**
     * The replacement, which is the part that is easy to get wrong: a second roll of the same
     * effect id removes the first roll entirely, including on fields the second roll did not touch.
     */
    @Test
    void aSecondRollReplacesTheFirst() {
        service.execute(player, fieldService.getFields(), loadedDice());
        assertEquals(3, player.getEffects().size());

        service.execute(player, List.of(fieldService.getField("sunflower")), loadedDice());

        assertEquals(1, player.getEffects().size(), "one id, and it was cleared first");
        assertEquals(1, player.getEffects().ofType(BssFieldEffectContainer.class).size());
        assertEquals("sunflower", containerFor("sunflower").getField());
        assertEquals(3.0, player.getEffects().fieldBoost("sunflower", BeeStatNames.POLLEN), EPSILON);
        assertEquals(0.0, player.getEffects().fieldBoost("clover", BeeStatNames.POLLEN), EPSILON,
                "the first roll's clover boost went with it, which is the monolith's behaviour and "
                        + "the reason this is a replacement rather than a refresh");
    }

    /** A {@code null} entry is skipped rather than throwing — the caller drew them and a draw can come back empty. */
    @Test
    void aNullFieldIsSkippedRatherThanThrown() {
        java.util.Collection<Field> fields = new java.util.ArrayList<>();
        fields.add(fieldService.getField("sunflower"));
        fields.add(null);

        assertEquals(1, service.execute(player, fields, loadedDice()));
        assertEquals(1, player.getEffects().size());
    }

    /** The service refuses to be built without the effect service it delegates to. */
    @Test
    void theServiceRefusesToBeBuiltWithoutAnEffectService() {
        assertThrows(NullPointerException.class, () -> new BssFieldEffectService(null));
        assertThrows(NullPointerException.class,
                () -> service.execute(player, List.of(), null));
    }

    // ------------------------------------------------------------------ the two claims

    /**
     * A field effect contributes <b>nothing</b> to {@code getStatValue}. From both ends, because
     * either half alone would pass with the other broken.
     */
    @Test
    void aFieldEffectContributesNothingToThePlayersStatValue() {
        assertEquals(1.0, value(BeeStatNames.POLLEN), EPSILON, "simulator.stat's POLLEN default");

        service.execute(player, fieldService.getFields(), loadedDice());

        BssFieldEffectContainer container = containerFor("sunflower");
        assertTrue(container.getBuffs().isEmpty(),
                "the base buffs are empty - the monolith's FieldEffect.getContainer never set them");
        assertTrue(container.getStats().isEmpty(),
                "so HasStats hands the stat provider nothing at all");
        assertEquals(1.0, value(BeeStatNames.POLLEN), EPSILON,
                "and the player's POLLEN is unchanged: a sunflower dice must not double pollen on "
                        + "the clover, or everywhere");
    }

    /**
     * The boost is reachable through exactly the expression a ported {@code PollenManager} would
     * use, and through {@link CalculationUtil#applyMultipliers} — the seam that class's own "What is
     * not here" section names. Without this, "the field boost is inert" would be indistinguishable
     * from "the field boost is missing".
     */
    @Test
    void theBoostIsReachableThroughTheSeamTheFrozenLineWouldUse() {
        service.execute(player, fieldService.getFields(), loadedDice());
        double boost = player.getEffects().fieldBoost("sunflower", BeeStatNames.POLLEN);

        // The monolith: `var fieldBoost = 1 + <the sum>; CalculationUtil.calculate(..., Set.of(fieldBoost), ...)`
        double multiplier = 1 + boost;
        assertEquals(4.0, multiplier, EPSILON,
                "the monolith's own expression: 1 + 3.0 for a loaded dice on the sunflower field");

        // And the seam itself, so "the boost is produced but unread" is distinguishable from
        // "the boost is missing": PollenManager's "What is not here" names applyMultipliers as where
        // the term comes back through, and it is on this platform already.
        BigNumber scaled = CalculationUtil.applyMultipliers(new BigNumber(10), List.of(multiplier));
        assertEquals(40.0, scaled.toDouble(), EPSILON,
                "ten pollen on the boosted field is forty. Only the frozen call site in "
                        + "PollenManager.collectPollen is missing.");
    }

    /** Per-field, summed, and it expires with the container that carried it. */
    @Test
    void theBoostIsPerFieldAndItExpires() {
        service.execute(player, fieldService.getFields(), loadedDice());
        assertEquals(3.0, player.getEffects().fieldBoost("sunflower", BeeStatNames.POLLEN), EPSILON);
        assertEquals(3.0, player.getEffects().fieldBoost("clover", BeeStatNames.POLLEN), EPSILON);

        clock.addAndGet(900_000L);
        SafeScheduler.guard(effectService::expireAllOnline, BssEffectService.TASK_NAME).run();

        assertTrue(player.getEffects().isEmpty(), "a 900-second dice is over after 900 seconds");
        assertEquals(0.0, player.getEffects().fieldBoost("sunflower", BeeStatNames.POLLEN), EPSILON,
                "and the boost is gone with it - it was never in the stat value to begin with, so "
                        + "this is the whole of what expiry has to restore");
    }

    /** The restoring-duration refresh is field-local, which is what the per-field texture buys. */
    @Test
    void aRefreshingRollIsScopedToItsOwnField() {
        BssFieldEffect restoring = loadedDice();
        restoring.setRestoringDuration(true);

        service.execute(player, fieldService.getFields(), restoring);
        BssFieldEffectContainer clover = containerFor("clover");
        assertEquals(T0 + 900_000L, clover.getEnd());

        clock.addAndGet(800_000L);
        service.execute(player, List.of(fieldService.getField("sunflower")), restoring);

        assertEquals(T0 + 800_000L + 900_000L, containerFor("sunflower").getEnd(),
                "the new container begins now");
        assertEquals(T0 + 900_000L, clover.getEnd(),
                "the clover's is untouched: same effectId, different texture, and the refresh "
                        + "matches on texture");
    }

    // ------------------------------------------------------------------ helpers

    private String textureOf(String fieldName) {
        return containerFor(fieldName).getTexture();
    }

    private BssFieldEffectContainer containerFor(String fieldName) {
        return player.getEffects().ofType(BssFieldEffectContainer.class).stream()
                .filter(container -> container.isOnField(fieldName))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no container for " + fieldName));
    }

    /**
     * The enrichment of a field container's per-field stats, which goes through
     * {@link BssEffectContainer#allStats()} rather than {@code getStats()} — and is the one place
     * the two questions differ.
     */
    @Test
    void aFieldContainerIsEnrichedThroughAllStats() {
        service.execute(player, fieldService.getFields(), loadedDice());
        BssFieldEffectContainer container = containerFor("sunflower");

        assertNotNull(container.getFieldBuffs().get(BeeStatNames.POLLEN).getDisplayName(),
                "StatService.enrich reached the per-field stat, so a stat screen naming it does not "
                        + "render the literal string \"null +3\"");
        assertNull(container.getBuffs().get(BeeStatNames.POLLEN),
                "and there is nothing on the base side, because there is nothing there");
        assertFalse(container.getFieldBuffs().isEmpty());
    }
}