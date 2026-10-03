package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * Owns the fields and every flower block in them, and answers "which flower is at this position".
 *
 * <h2>Expansion happens in the constructor</h2>
 *
 * <p>The monolith expanded from a {@code @PostConstruct init()} because Spring owned construction.
 * There is no container here: a {@code FieldService} is built by a {@code new} in the composition
 * root and handed to whoever needs it. Making expansion an explicit second step would leave an
 * object that answers "no flower here" for every position until someone remembered to call it, and
 * nothing in the compiler would say so. A constructed service is a populated one.
 *
 * <p>The random pick for a colour arrives with the structure booster, and it needed a door this
 * class did not have. The monolith drew through a {@code RandomUtil} static holding a private
 * {@code Random}, so which field came back could not be asserted — only that one of the candidates
 * did. The {@link Random} here is constructor-injected, which is the convention
 * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} and
 * {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemHandler} already follow, so a
 * seeded pick is a test rather than a hope.
 *
 * <h2>Placement</h2>
 *
 * <p>Each configured {@link FieldArea} is expanded into one flower per block, given a colour drawn
 * from the field's weights and a starting value drawn from its stage weights. Both draws are the
 * monolith's: the colour map is {@code field.yml}'s {@code colors} verbatim, and the stage map is
 * still {@code i -> i + 1.45}, so the later stages are more likely than the first exactly as they
 * were.
 *
 * <p>An {@link FieldColor#INFINITIVE} field gets {@link InfinitiveFlowerBlock}s, which is the only
 * thing that field colour decides in Wave 1.
 *
 * <h2>What is not here</h2>
 *
 * <p>The regrowth <em>schedule</em>. {@link #regrow(long)} is the sweep and it is tested; driving
 * it needs a {@code SafeScheduler} call, and a task that touches the world has to be scheduled from
 * the main thread at a point the composition root decides. The monolith's
 * {@code FieldBlockUpdateScheduled} was a Spring {@code @Scheduled(fixedRate = 1, SECONDS)}. Until
 * the task that wires this service into the module adds that, flowers regrow only when
 * {@link #regrow} is called.
 */
public class FieldService {

    /**
     * The monolith's stage weights: stage {@code i} weighs {@code i + 1.45}, so a field capped at
     * stage 2 picks 2 half the time and 0 about a twentieth. Verbatim, including the odd constant.
     */
    private static final double STAGE_WEIGHT_BASE = 1.45;

    private final Map<String, Field> fields = new LinkedHashMap<>();
    private final Map<FieldPosition, FlowerBlock> flowerBlocks = new HashMap<>();
    private final Random random;

    public FieldService(ConfigSupplier<FieldConfig> fieldConfig) {
        this(fieldConfig.get().getFieldsByName().values().stream()
                .map(FieldService::toField)
                .toList());
    }

    /**
     * Test seam: build a service over fields that were assembled in code. Duplicates are rejected
     * exactly as {@link FieldConfig#getFieldsByName()} rejects them, so the two paths cannot
     * disagree about what a repeated field name does.
     */
    public FieldService(Collection<Field> fields) {
        this(fields, new Random());
    }

    /**
     * The seeded form of the same thing, and the reason {@link #getRandomField} is assertable.
     *
     * <p>Production uses the two-argument-free path and gets an unseeded {@link Random}, which is
     * the monolith's {@code RandomUtil} behaviour exactly.
     */
    public FieldService(Collection<Field> fields, Random random) {
        this.random = Objects.requireNonNull(random, "random");
        for (Field field : fields) {
            if (this.fields.put(field.getName(), field) != null) {
                throw new IllegalStateException("Two fields are named '" + field.getName() + "'");
            }
            expand(field);
        }
    }

    private static Field toField(FieldDefinition definition) {
        return new Field(
                definition.getName(),
                definition.getBeesRequired(),
                definition.getValue(),
                definition.getFieldColor(),
                definition.getColors(),
                definition.toArea());
    }

    private void expand(Field field) {
        ProbabilityMap<Integer> stages = stagePicker(field.getValue());
        ProbabilityMap<PollenColor> colors = new ProbabilityMap<>(field.getColors());
        if (colors.size() == 0) {
            // @NotEmpty on FieldDefinition.colors admits an all-zero map, and a draw from an empty
            // picker throws IllegalArgumentException from nextDouble(0, 0) — with no field in the
            // message. Naming it here turns a boot-time crash with a stack trace into a boot-time
            // crash that says which field is wrong.
            throw new IllegalStateException("Field '" + field.getName() + "' gives every pollen "
                    + "colour a weight of zero, so no flower in it could be given a colour");
        }
        boolean infinitive = field.getFieldColor() == FieldColor.INFINITIVE;

        for (FieldPosition position : field.getArea().positions()) {
            double value = FlowerBlock.valueForStage(stages.get());
            FlowerBlock flower = infinitive
                    ? new InfinitiveFlowerBlock(field.getName(), position, colors.get(), value)
                    : new FlowerBlock(field.getName(), position, colors.get(), value);
            this.flowerBlocks.put(position, flower);
            field.addFlower(flower);
        }
    }

    /** The weighted stage picker, verbatim: stage {@code i} weighs {@code i + 1.45}. */
    private static ProbabilityMap<Integer> stagePicker(int maxStage) {
        ProbabilityMap.Builder<Integer> builder = new ProbabilityMap.Builder<>();
        for (int stage = 0; stage <= maxStage; stage++) {
            builder.put(stage + STAGE_WEIGHT_BASE, stage);
        }
        return builder.build();
    }

    /**
     * The flower at a Bukkit location, or {@code null} if none of the fields covers it.
     *
     * <p>A null location, or one with no world, is "no flower" rather than a throw — the callers
     * are event handlers that ask about whatever block a player happened to interact with.
     *
     * <p>Delegates to {@link #getFlowerBlock(FieldPosition)} rather than doing the lookup itself, so
     * there is one place that knows how a flower is keyed.
     */
    public FlowerBlock getFlowerBlock(Location location) {
        return getFlowerBlock(FieldPosition.of(location));
    }

    /**
     * The flower at a block position, or {@code null}.
     *
     * <p><b>This is the overload that exists so the sprinkler never needs a {@code Location}.</b>
     * The map is keyed by {@link FieldPosition}, which already carries a Bukkit world
     * <em>name</em>, so anything that starts from a block position can end there without
     * {@link #getFlowerBlock(Location)} ever converting one. See
     * {@link dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerConstruction} for what that
     * buys and why the alternative — resolving a {@code Location} back out of a construction —
     * would have reintroduced the world-identity mismatch slice 35 recorded.
     *
     * <p>A null position is "no flower", for the same reason the {@code Location} overload treats a
     * null location as one.
     */
    public FlowerBlock getFlowerBlock(FieldPosition position) {
        return position == null ? null : this.flowerBlocks.get(position);
    }

    public FlowerBlock getFlowerBlock(Block block) {
        return block == null ? null : getFlowerBlock(block.getLocation());
    }

    /** The field a flower belongs to, or {@code null} for a null block or one not in a field. */
    public Field getField(FlowerBlock flowerBlock) {
        return flowerBlock == null ? null : this.fields.get(flowerBlock.getField());
    }

    /** The field covering a location, or {@code null}. */
    public Field getField(Location location) {
        return getField(getFlowerBlock(location));
    }

    public Field getField(String fieldName) {
        return this.fields.get(fieldName);
    }

    public Collection<Field> getFields() {
        return Collections.unmodifiableCollection(this.fields.values());
    }

    public Collection<FlowerBlock> getFlowerBlocks() {
        return Collections.unmodifiableCollection(this.flowerBlocks.values());
    }

    /** Every field whose gate the player clears, for the given bee count. */
    public Collection<Field> getOpenFields(int beesAmount) {
        return this.fields.values().stream()
                .filter(field -> field.getBeesRequired() <= beesAmount)
                .toList();
    }

    /**
     * One field drawn from those the given bee count opens, of the given colour.
     *
     * <p>The monolith's {@code getRandomField}, filter for filter and in the same order:
     *
     * <ol>
     *   <li>an explicitly excluded field is skipped — {@code except} is a varargs the monolith used
     *       for nothing but is carried because dropping it would be a silent narrowing;</li>
     *   <li>an {@link FieldColor#INFINITIVE} field is skipped unconditionally, so a booster can
     *       never land on the ant field even though it is in the catalogue;</li>
     *   <li>a field gated above {@code beesRequired} is skipped — this is the gate, not a
     *       preference;</li>
     *   <li>the colour must match, unless the caller asked for {@link FieldColor#ANY}.</li>
     * </ol>
     *
     * <p><b>{@code null} means no candidate, and it is the monolith's
     * {@code IndexOutOfBoundsException} instead.</b> {@code RandomUtil.getRandomElement} was
     * {@code list.get(RANDOM.nextInt(list.size()))}, and on an empty list {@code nextInt(0)} returns
     * {@code 0} and {@code get(0)} throws. That was reachable out of a Bukkit right-click handler
     * for the whole of the four-field catalogue: it had no {@code fieldColor: BLUE} field, so
     * {@code booster-blue} always produced an empty candidate list, and {@code strawberry} — the
     * only RED field — is gated at five bees, so a RED booster threw for any player under five too.
     *
     * <p><b>Neither is reachable from the shipped {@code field.yml} any more.</b> All sixteen of the
     * monolith's fields ship, and each of {@link FieldColor#RED}, {@link FieldColor#BLUE} and
     * {@link FieldColor#WHITE} has an ungated member — {@code mushroom} at 0, {@code blueflower} at
     * 0, {@code sunflower} at 0 — so the filter leaves a candidate at every bee count from 0 up. The
     * {@code null} return stays for three reasons: it is the monolith's contract rather than a
     * narrow one, one edit to a gate in a config file puts the empty list back, and the callers treat
     * {@code null} as a refusal and charge the cooldown anyway. See
     * {@link dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructureService}.
     *
     * @param color the wanted colour, or {@link FieldColor#ANY} for any of them
     * @param beesRequired the bee count whose gate applies
     * @param except fields to skip; the monolith's varargs, unused there and unused here
     * @return a candidate field, or {@code null} when the filter leaves none
     */
    public Field getRandomField(FieldColor color, int beesRequired, Field... except) {
        List<Field> candidates = new ArrayList<>();
        List<Field> excluded = List.of(except);
        for (Field field : this.fields.values()) {
            if (excluded.contains(field)) {
                continue;
            }
            if (field.getFieldColor() == FieldColor.INFINITIVE) {
                continue;
            }
            if (field.getBeesRequired() > beesRequired) {
                continue;
            }
            if (color != FieldColor.ANY && field.getFieldColor() != color) {
                continue;
            }
            candidates.add(field);
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(this.random.nextInt(candidates.size()));
    }

    /** Whether a world block is a flower, by the world rather than by this service's maps. */
    public boolean isFlower(Block block) {
        return PollenBlocks.isPollen(block);
    }

    /**
     * One regrowth sweep, at wall-clock time {@code now}. Returns how many flowers grew.
     *
     * <p>The body of the monolith's {@code FieldBlockUpdateScheduled.update()}, without the Spring
     * annotation: it iterated every flower and grew the ones whose {@code nextIncrease} had passed.
     * Its {@code fixedRate = 1, SECONDS} becomes a
     * {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler#scheduleRepeating} call, scheduled
     * from the main thread.
     *
     * <p><b>Main thread only.</b> The {@code long} parameter is so a sweep can be tested, not so it
     * can be relocated: this method touches no Bukkit type, so it looks safe on the injected
     * virtual-thread {@code executor}, and it is not. It writes {@code FlowerBlock}'s {@code value}
     * — a {@code double}, and a {@code double} read is not atomic on the JVM — and
     * {@code lastIncrease} for every flower in every field, while the collection side reads and
     * writes the same two fields from the main thread. Both are {@code volatile} so a wrong call is
     * stale rather than torn, but that is damage control, not permission. {@code AGENTS.md} is
     * explicit that the {@code executor} is for I/O and database writes only.
     *
     * <p>Flowers are visited in map order, which for a {@link HashMap} is unspecified. That is
     * harmless: every flower is independent and no state is read across them.
     */
    public int regrow(long now) {
        int grown = 0;
        for (FlowerBlock flower : this.flowerBlocks.values()) {
            if (now >= flower.getNextIncrease()) {
                flower.increase();
                grown++;
            }
        }
        return grown;
    }

}
