package dev.matswuuu.simulator.beeswarm.structure.sproutsummoner;

import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.sprout.SproutName;
import dev.matswuuu.simulator.beeswarm.field.sprout.SproutService;
import dev.matswuuu.simulator.beeswarm.structure.Structure;
import dev.matswuuu.simulator.beeswarm.structure.StructureService;
import dev.matswuuu.simulator.util.WeightedRandomPicker;

import java.util.Map;
import java.util.Objects;

/**
 * The press rule for the sprout summoner NPC: draw a kind that is <em>not</em> the common one, pick
 * a field this player's bees open, and put a sprout on it. The monolith's
 * {@code dev.matswuuu.beeswarm.service.structure.sproutsummoner.SproutSummonerService.summon},
 * whole, and the third {@link StructureService.StructureRule} in this repository.
 *
 * <pre>{@code
 *     var sproutName = new ProbabilityMap.Builder<String>()
 *             .put(0.5, SproutName.RARE_SPROUT)
 *             .put(0.3, SproutName.EPIC_SPROUT)
 *             .put(0.2, SproutName.LEGENDARY_SPROUT)
 *             .put(0.1, SproutName.EMERALD_SPROUT)
 *             .put(0.25, SproutName.GUMMY_SPROUT)
 *             .build().get();
 *     var beesAmount = gamePlayer.getBees().getAmount();
 *     var field = fieldService.getRandomField(Field.FieldColor.ANY, beesAmount);
 *     sproutService.spawnSprout(sproutName, gamePlayer, field);
 * }</pre>
 *
 * <h2>Five kinds and no common one, and the weights sum to 1.35</h2>
 *
 * <p>{@link #SUMMONER_WEIGHTS} is the monolith's five pairs verbatim, so a reader has to divide: a
 * rare sprout is drawn 37% of the time, a gummy 18.5%, an epic 22%, a legendary 14.8% and an emerald
 * 7.4%. <b>Neither the common sprout nor the moon one is in the table</b>, which is the point of
 * this NPC: pressing it is the way to get a good sprout on purpose, where the once-a-fifteen-minutes
 * random spawn draws the common one 62% of the time. The moon substitution in
 * {@link SproutService#randomSproutName()} is likewise not reached from here, because this rule
 * names the kind outright and never calls the draw.
 *
 * <p>The picker is simulator-core's {@link WeightedRandomPicker}, which is what
 * {@code ProbabilityMap} became in Task 46 — the same class {@code FieldService} and
 * {@code PhenomenonService} draw with. It normalises by the total, which is exactly what
 * {@code ProbabilityMap}'s cumulative axis did, so the distribution is unchanged.
 *
 * <p><b>A new picker per press</b>, for the monolith's reason and one more: the monolith built its
 * {@code ProbabilityMap} inside {@code summon} and {@code ProbabilityMap}'s constructor was where a
 * non-positive weight was dropped. {@code WeightedRandomPicker}'s captures a {@code ThreadLocalRandom}
 * at construction, so a picker built at boot would be a long-lived object whose randomness is
 * whatever that thread had at boot; building it per press keeps that out of the question for the
 * cost of five map entries.
 *
 * <h2>The bee gate is the same number the collection funnel uses</h2>
 *
 * <p>The monolith read {@code gamePlayer.getBees().getAmount()}, which was
 * {@code getNotNullBees().size()} — a count. {@link #getBees()} is that count; it is deliberately
 * <b>not</b> {@code BEES_AMOUNT}, which is "how many fly out at once". See
 * {@link FieldService#getOpenFields(dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer)}, whose
 * javadoc is the long form.
 *
 * <h2>A null field is {@link StructureService.Outcome#NO_FIELD}, not a throw</h2>
 *
 * <p>{@link FieldService#getRandomField(FieldColor, int, Field...)} answers null when its filter
 * leaves nothing, and the monolith passed that null straight into {@code spawnSprout}, which did
 * {@code field.getSprout()} — a bare {@code NullPointerException} out of a Bukkit right-click
 * callback, after the NPC's four-hour cooldown had already been charged. It is unreachable from the
 * shipped catalogue for the reason {@code getRandomField} documents in full (every colour has an
 * ungated member and {@link FieldColor#ANY} matches all sixteen minus the infinitive one), and it is
 * still a value rather than a crash: {@code NO_FIELD} is a value a caller can log and a test can
 * assert, and it is what the booster rule has returned since the structure slice.
 *
 * <p><b>No cast, and no check that this is the right kind.</b> {@code StructureType} gives the
 * rule its kind by dispatch, so {@code SPROUT_SUMMONER} cannot arrive at this method; the booster
 * rule casts because it reads a subclass field and this one reads none.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>{@link #getRandomField} reads the field catalogue and {@link SproutService#spawnSprout} writes
 * {@link Field#setSprout}, sends a payload and announces to chat. The sole production caller is
 * {@code StructureNpcPlacer}'s NPC right-click callback, a Bukkit packet handler.
 */
public class SproutSummonerStructureService implements StructureService.StructureRule {

    /**
     * The five kinds this NPC summons and their weights, verbatim from the monolith's builder.
     *
     * <p>A {@link Map} literal rather than a builder chain, and the insertion order is the monolith's
     * declaration order. It matters only for {@link WeightedRandomPicker}'s walk, which returns the
     * last entry when the draw lands exactly on the total — a {@code ThreadLocalRandom} double never
     * does — so the order is cosmetic and the map is unmodifiable because nothing changes it.
     */
    public static final Map<String, Double> SUMMONER_WEIGHTS = Map.of(
            SproutName.RARE_SPROUT, 0.5D,
            SproutName.EPIC_SPROUT, 0.3D,
            SproutName.LEGENDARY_SPROUT, 0.2D,
            SproutName.EMERALD_SPROUT, 0.1D,
            SproutName.GUMMY_SPROUT, 0.25D);

    private final FieldService fieldService;
    private final SproutService sproutService;

    public SproutSummonerStructureService(FieldService fieldService, SproutService sproutService) {
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        this.sproutService = Objects.requireNonNull(sproutService, "sproutService");
    }

    @Override
    public StructureService.Outcome apply(
            dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer player, Structure structure) {
        if (player == null) {
            return StructureService.Outcome.COOLDOWN;
        }
        Field field = this.fieldService.getRandomField(FieldColor.ANY, player.getBees().size());
        if (field == null) {
            return StructureService.Outcome.NO_FIELD;
        }
        String sproutName = new WeightedRandomPicker<>(SUMMONER_WEIGHTS).pick();
        this.sproutService.spawnSprout(sproutName, player, field);
        return StructureService.Outcome.ACTIVATED;
    }

}
