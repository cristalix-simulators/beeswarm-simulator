package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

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
 * were. The drawer is simulator-core's {@link WeightedRandomPicker}; see {@link #expand(Field)} for
 * why the two filter rules it applies are not the monolith's defaults.
 *
 * <p>An {@link FieldColor#INFINITIVE} field gets {@link InfinitiveFlowerBlock}s, which is the only
 * thing that field colour decides in Wave 1.
 *
 * <h2>The flower set is mutable again</h2>
 *
 * <p>It was immutable after construction, which was a consequence rather than a decision: the
 * monolith's {@code addFlowerBlock}/{@code removeFlowerBlock} pair was among the methods the Wave 1
 * port left out, and nothing else writes either map. Both are back —
 * {@link #addFlowerBlock(FlowerBlock)} and {@link #removeFlowerBlock(FlowerBlock)} — with the
 * monolith's two-sided bookkeeping (position map <em>and</em> the owning field's flower list), and
 * {@link #getFlowerBlocks(Collection)} is the batch lookup the triangulation ability needs. The
 * methods that are <b>still</b> out, and why each is out, are named under "What is not here".
 *
 * <h2>What is not here</h2>
 *
 * <p>The regrowth <em>schedule</em>. {@link #regrow(long)} is the sweep and it is tested;
 * {@link #removeExpiredStates(long)} is now scheduled beside the other nine tasks and {@code regrow}
 * is not, which is a pre-existing gap this slice did not close — see {@code FieldService.regrow}.
 * The monolith scheduled both, each at {@code @Scheduled(fixedRate = 1, SECONDS)}: this one as its
 * own {@code FieldBlockUpdateScheduled}, the state sweep as its own
 * {@code FlowerStateUpdateScheduled}, which is the one ported.
 *
 * <p>Three of the monolith's dropped methods are <b>not</b> coming back, and each is named rather
 * than left as a gap for the next reader to rediscover:
 *
 * <ul>
 *   <li>{@code getFlowerBlocks0(Collection<Location>)} — live in the monolith, read by its
 *       {@code FlameService}. Superseded here rather than missing: {@code FlameService} walks its own
 *       disc and resolves each position through {@link #getFlowerBlock(FieldPosition)}, because
 *       {@code PatchUtil.getSurroundingPatches} is {@code sprukkit} and absent. Porting the wrapper
 *       would add a second way to say the same thing.</li>
 *   <li>{@code verifyOnField(User)} — live in the monolith, four callers. Superseded here: it was
 *       "is the player standing on a field, and tell them if not", and every one of those four now
 *       asks its own question and logs its own refusal — {@code BssSpecialItemHandler.useGumdrops}
 *       on an empty candidate set, for instance.</li>
 *   <li>{@code getField(Block)} and {@code isFlower(Location)} — <b>dead in the monolith</b>, with
 *       zero callers outside their own file. {@code getField(Block)}'s two internal callers are
 *       {@code getField(Location)} and {@code getField(Player)}, both of which are here; the
 *       {@code isFlower} callers that exist ({@code BubbleService}, {@code ToolManager}) both pass a
 *       {@code Block}, so the {@code Location} overload was never reached.</li>
 * </ul>
 */
public class FieldService {

    /**
     * The monolith's stage weights: stage {@code i} weighs {@code i + 1.45}, so a field capped at
     * stage 2 picks 2 half the time and 0 about a twentieth. Verbatim, including the odd constant.
     */
    private static final double STAGE_WEIGHT_BASE = 1.45;

    /**
     * The only pollen colours a flower may be planted in: the monolith's
     * {@code Field.FlowerColor}, minus the {@code ANY} wildcard no {@code field.yml} entry uses.
     *
     * <p><b>The monolith declared a second, narrower enum for exactly this map.</b> Its
     * {@code Field} held {@code Map<FlowerColor, Double> colors}, and {@code FlowerColor} was
     * {@code RED(0,1,2), BLUE(3,4,5), WHITE(6,7,8), ANY} — three real colours and one
     * no-config filter constant. {@link PollenColor} is this platform's composition of the monolith's
     * {@code StatName} prefix list, so it has five more: {@code BOMB}, {@code BEE}, {@code TOOL},
     * {@code FLAME} and {@code BUBBLE}. Those are <b>pollen stat families</b>, not flower colours —
     * the monolith never grew a bomb-coloured flower, and nothing here can render one.
     *
     * <p>So a {@code BOMB: 1} weight binds, validates and is drawn, and the flower it produces has a
     * colour no block, texture or stat-driven readout in this game knows. The monolith made that a
     * compile error by typing the map; the same thing is enforced as a boot failure by
     * {@link #drawableColors(Field)}, because narrowing {@link FieldDefinition}'s key type would
     * change {@link Field#getColors()}'s public type for every reader of the whole catalogue.
     */
    public static final Set<PollenColor> FLOWER_COLOURS =
            Set.of(PollenColor.WHITE, PollenColor.RED, PollenColor.BLUE);

    private final Map<String, Field> fields = new LinkedHashMap<>();
    private final Map<FieldPosition, FlowerBlock> flowerBlocks = new HashMap<>();
    private final Random random;
    private final WorldIds worldIds;

    /**
     * The production constructor, and the only one that reads a shipped config.
     *
     * <p>{@code worldIds} is first because it is a collaborator and the argument after it is data —
     * {@link WorldIds} says why the composition root supplies it rather than this class reaching for
     * {@link dev.matswuuu.simulator.world.SimulatorWorldService}.
     */
    public FieldService(WorldIds worldIds, ConfigSupplier<FieldConfig> fieldConfig) {
        this(worldIds, fieldConfig.get().getFieldsByName().values().stream()
                .map(FieldService::toField)
                .toList());
    }

    /**
     * Test seam: build a service over fields that were assembled in code. Duplicates are rejected
     * exactly as {@link FieldConfig#getFieldsByName()} rejects them, so the two paths cannot
     * disagree about what a repeated field name does.
     *
     * <p><b>The seam is required here too.</b> A test that asks a {@link Location} question has to
     * say what its Bukkit world is called, which is the whole point: the fields say
     * {@code FieldArea.world} and the location says something else, and it is the service's job to
     * reconcile them rather than the test's job to make them equal by using one literal for both.
     */
    public FieldService(WorldIds worldIds, Collection<Field> fields) {
        this(worldIds, fields, new Random());
    }

    /**
     * The seeded form of the same thing, and the reason {@link #getRandomField} is assertable.
     *
     * <p>Production uses the unseeded path and gets an unseeded {@link Random}, which is the
     * monolith's {@code RandomUtil} behaviour exactly.
     */
    public FieldService(WorldIds worldIds, Collection<Field> fields, Random random) {
        this.worldIds = Objects.requireNonNull(worldIds, "worldIds");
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
        WeightedRandomPicker<Integer> stages =
                new WeightedRandomPicker<>(stageWeights(field.getValue()));
        WeightedRandomPicker<PollenColor> colors =
                new WeightedRandomPicker<>(drawableColors(field));
        boolean infinitive = field.getFieldColor() == FieldColor.INFINITIVE;

        for (FieldPosition position : field.getArea().positions()) {
            double value = FlowerBlock.valueForStage(stages.pick());
            FlowerBlock flower = infinitive
                    ? new InfinitiveFlowerBlock(field.getName(), position, colors.pick(), value)
                    : new FlowerBlock(field.getName(), position, colors.pick(), value);
            this.flowerBlocks.put(position, flower);
            field.addFlower(flower);
        }
    }

    /**
     * A field's colour weights, narrowed to the two things a draw can be handed.
     *
     * <p>Both checks are boot failures naming the field, and both used to be either absent or a
     * stack trace. They are here rather than inside the picker for the same reason
     * {@link dev.matswuuu.simulator.beeswarm.ability.AbilityService#select} filters before
     * constructing one: {@link WeightedRandomPicker} is <b>stricter</b> than the monolith's picker in
     * the two ways that matter here. It <b>rejects a negative weight from its constructor</b>, where
     * the monolith's dropped every non-positive weight at build time, and it <b>throws on an empty
     * map</b>, where the monolith deferred the failure to the draw — and "this field has nothing
     * drawable" is a state a {@code field.yml} edit produces, not an exception a boot should
     * discover as a bare {@code nextDouble(0, 0)}.
     *
     * <p>The colour-set check runs first and is new: see {@link #FLOWER_COLOURS} for why a
     * {@link PollenColor} that is not one of the monolith's three is a defect even when its weight is
     * positive.
     *
     * @throws IllegalStateException naming the field and the offending colour or weight
     */
    private static Map<PollenColor, Double> drawableColors(Field field) {
        Map<PollenColor, Double> drawable = new LinkedHashMap<>();
        for (Map.Entry<PollenColor, Double> weight : field.getColors().entrySet()) {
            if (!FLOWER_COLOURS.contains(weight.getKey())) {
                throw new IllegalStateException("Field '" + field.getName() + "' gives the pollen "
                        + "colour " + weight.getKey() + " a weight of " + weight.getValue() + ", and "
                        + "the monolith's fields only ever grew " + FLOWER_COLOURS + " - a "
                        + weight.getKey() + " flower has no block, texture or readout in this game");
            }
            // WeightedRandomPicker skips a literal 0.0 at DRAW time, so a zero needs no filter for
            // the behaviour to be right; it is dropped here so an all-zero map is caught below with
            // the field's name on it rather than by the picker's constructor.
            if (weight.getValue() != null && weight.getValue() > 0) {
                drawable.put(weight.getKey(), weight.getValue());
            }
        }
        if (drawable.isEmpty()) {
            // @NotEmpty on FieldDefinition.colors admits an all-zero map, and a draw from an empty
            // picker is an IllegalArgumentException from WeightedRandomPicker's constructor - with
            // no field in the message. Naming it here turns a boot-time crash with a stack trace into
            // a boot-time crash that says which field is wrong.
            throw new IllegalStateException("Field '" + field.getName() + "' gives every pollen "
                    + "colour a weight of zero, so no flower in it could be given a colour");
        }
        return drawable;
    }

    /**
     * The weighted stage weights, verbatim: stage {@code i} weighs {@code i + 1.45}.
     *
     * <p>A map rather than a picker, so {@link #expand} builds the drawer. The monolith built one
     * {@code ProbabilityMap} per field from the same literal; every weight here is positive by
     * construction — the lowest is {@code STAGE_WEIGHT_BASE} itself — so this map needs neither of
     * the two filters {@link #drawableColors(Field)} applies.
     */
    private static Map<Integer, Double> stageWeights(int maxStage) {
        Map<Integer, Double> weights = new LinkedHashMap<>();
        for (int stage = 0; stage <= maxStage; stage++) {
            weights.put(stage, stage + STAGE_WEIGHT_BASE);
        }
        return weights;
    }

    /**
     * The flower at a Bukkit location, or {@code null} if none of the fields covers it.
     *
     * <p>A null location, one with no world, or one in a world this platform does not manage, is
     * "no flower" rather than a throw — the callers are event handlers that ask about whatever block
     * a player happened to interact with.
     *
     * <p>Delegates to {@link #getFlowerBlock(FieldPosition)} rather than doing the lookup itself, so
     * there is one place that knows how a flower is keyed, and reaches the id through
     * {@link #worldIds} so there is one place that knows how a Bukkit world is named. See
     * {@link WorldIds} for why that is a seam and not a {@code World#getName()} read.
     */
    public FlowerBlock getFlowerBlock(Location location) {
        return getFlowerBlock(
                FieldPosition.inWorld(worldId(location == null ? null : location.getWorld()),
                        location));
    }

    /**
     * The id of the world {@code world} is, or {@code null} when there is no such world.
     *
     * <p>Null-safe on the seam so the three {@code Location}/{@code Block}/{@code Player} overloads
     * that funnel through here do not each have to ask.
     */
    private String worldId(World world) {
        return world == null ? null : this.worldIds.idOf(world);
    }

    /**
     * The flower at a block position, or {@code null}.
     *
     * <p><b>This is the overload that exists so the sprinkler never needs a {@code Location}.</b>
     * The map is keyed by {@link FieldPosition}, which already carries a {@code SimulatorWorld}
     * <em>id</em>, so anything that starts from a block position can end there without
     * {@link #getFlowerBlock(Location)} ever converting one. See
     * {@link dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerConstruction} for what that
     * buys and why the alternative — resolving a {@code Location} back out of a construction —
     * would need a translation in the wrong direction, from an id this service cannot resolve on its
     * own.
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

    /**
     * Registers a flower at its position and in its own field's list — the monolith's
     * {@code addFlowerBlock}, verbatim in both halves.
     *
     * <p><b>This is what makes the flower set mutable.</b> The monolith's pair existed for one
     * caller, {@code GamePlayerCollectTsunamiTokenEventListener}: the flower-tornado ability lifts a
     * flower's {@code value} for a duration by replacing the block at its position with a
     * {@code TsunamiFlowerBlock}, then putting the original back. It called
     * {@code removeFlowerBlock(flowerBlock)} then {@code addFlowerBlock(tsunamiBlock)} at the start
     * and the same pair in reverse when the timer ran out, so a swap is two removals and two
     * additions rather than a mutation.
     *
     * <p>That ability's listener is not ported — {@link
     * dev.matswuuu.simulator.beeswarm.ability.flowertsunami.FlowerTsunamiAbility} is config and
     * arithmetic only — so nothing calls this yet. It is here because its reader is named and its
     * absence is a hole in the port, not a design.
     *
     * <p><b>An unknown field name is refused rather than dereferenced.</b> The monolith did
     * {@code getField(flowerBlock).getArea().add(flowerBlock)}, which throws a bare
     * {@code NullPointerException} on a flower whose field is not in the catalogue — a real
     * possibility for the tsunami case, since {@code fromInstance} copies the field name off whatever
     * it was handed.
     *
     * @throws IllegalArgumentException if {@code flower} is null, or names a field this service does
     *                                  not hold — the flower would then be in the position map with
     *                                  no field holding it, which is the half-updated state the
     *                                  monolith could produce
     */
    public void addFlowerBlock(FlowerBlock flower) {
        Field field = requireFieldOf(flower, "add");
        this.flowerBlocks.put(flower.getPosition(), flower);
        field.addFlower(flower);
    }

    /**
     * Unregisters a flower from its position and from its own field's list — the monolith's
     * {@code removeFlowerBlock}, verbatim in both halves.
     *
     * <p><b>Both halves or neither.</b> Removing from the position map alone would leave the flower
     * in {@link Field#getFlowers()}, where anything that collects from a <em>field</em> rather than
     * from a position would still find it; removing from the list alone would leave it occupying a
     * block in the world. The monolith kept them together for the same reason.
     *
     * <p>Removal is by identity, not equality: {@link FlowerBlock} has no {@code equals}, so a
     * position can only ever be vacated by the very instance that held it.
     *
     * @throws IllegalArgumentException if {@code flower} is null or names an unknown field, for
     *                                  {@link #addFlowerBlock(FlowerBlock)}'s reason
     */
    public void removeFlowerBlock(FlowerBlock flower) {
        Field field = requireFieldOf(flower, "remove");
        this.flowerBlocks.remove(flower.getPosition(), flower);
        field.removeFlower(flower);
    }

    private Field requireFieldOf(FlowerBlock flower, String operation) {
        if (flower == null) {
            throw new IllegalArgumentException("Cannot " + operation + " a null flower block");
        }
        Field field = getField(flower);
        if (field == null) {
            throw new IllegalArgumentException("Cannot " + operation + " a flower of field '"
                    + flower.getField() + "': this service holds no such field, so the flower would "
                    + "be in the position map with no field holding it");
        }
        return field;
    }

    // ---------------------------------------------------------------- lookup

    /** The field a flower belongs to, or {@code null} for a null block or one not in a field. */
    public Field getField(FlowerBlock flowerBlock) {
        return flowerBlock == null ? null : this.fields.get(flowerBlock.getField());
    }

    /** The field covering a location, or {@code null}. */
    public Field getField(Location location) {
        return getField(getFlowerBlock(location));
    }

    /**
     * The field a Bukkit player is standing in, or {@code null}. The monolith's
     * {@code getField(Player)}, and the delegate its {@code getField(GamePlayer)} was built on.
     *
     * <p><b>Null-guarded, unlike the monolith.</b> It did {@code getField(player.getLocation())} and
     * would throw on a null player or one with no world; every other {@code getField} overload here
     * answers null for a null argument, and one that threw would be the odd one out in a family of
     * six. An offline player is "not on a field" here, which is the answer its four callers want.
     */
    public Field getField(Player player) {
        return player == null ? null : getField(player.getLocation());
    }

    /**
     * The field a game player is standing in, or {@code null}. The monolith's
     * {@code getField(GamePlayer)} — which was {@code getField(gamePlayer.getPlayer())}, because its
     * {@code User extends GamePlayer} and {@code getPlayer()} unwrapped to the Bukkit player.
     *
     * <p><b>Live in the monolith: four callers</b>, and they are what makes this worth porting rather
     * than naming. {@code GamePlayerCollectBeamStormTokenListener} (beamstorm — it refuses a token
     * whose player is off-field), {@code ServerBeeAbilityHandler.getAbilityType} (POLLEN versus
     * ATTACK is decided by whether the player is on a field), {@code JellyBeansManager} and
     * {@code GamePlayerPlaceSprinklerFieldEventListener}. None of those listeners is ported; the
     * beamstorm ability is config and arithmetic here, as
     * {@link dev.matswuuu.simulator.beeswarm.ability.beamstorm.BeamStorm} says.
     */
    public Field getField(BeeSwarmPlayer gamePlayer) {
        return gamePlayer == null ? null : getField(gamePlayer.getPlayer());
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

    /**
     * Every flower in the given blocks, and the monolith's {@code getFlowerBlocks(Collection<Block>)}.
     *
     * <p>A block in no field contributes nothing: the monolith's {@code .filter(Objects::nonNull)} over
     * a map that answers null, kept as a filter rather than a skip so a null <em>block</em> in the
     * collection is also absorbed rather than throwing.
     *
     * <p><b>Live in the monolith: one caller</b>, {@code TriangulationManagerImpl}, which hands the
     * result straight to {@code PollenManager.collectPollen} as the flower set of the triangle a
     * triangulation ability fires over. That ability is config and arithmetic here too
     * ({@link dev.matswuuu.simulator.beeswarm.ability.triangulate.TriangulationAbility}), so nothing
     * calls this yet.
     *
     * @return the resolved flowers, de-duplicated, in the order the blocks were given. A
     *         {@link Collection} rather than the monolith's {@code Set<FlowerBlock>} because this
     *         implementation's de-duplication is what the {@code Collectors.toSet()} was for —
     *         {@link FlowerBlock} has no {@code equals}, so the set de-duplicates by identity and
     *         cannot collapse two different flowers — and returning the interface leaves that an
     *         implementation detail
     */
    public Collection<FlowerBlock> getFlowerBlocks(Collection<Block> blocks) {
        if (blocks == null) {
            return List.of();
        }
        Set<FlowerBlock> flowers = new LinkedHashSet<>();
        for (Block block : blocks) {
            FlowerBlock flower = getFlowerBlock(block);
            if (flower != null) {
                flowers.add(flower);
            }
        }
        return flowers;
    }

    /** Every field whose gate the player clears, for the given bee count. */
    public Collection<Field> getOpenFields(int beesAmount) {
        return this.fields.values().stream()
                .filter(field -> field.getBeesRequired() <= beesAmount)
                .toList();
    }

    /**
     * Every field this player's bee count opens — the monolith's {@code getOpenFields(User)}, which
     * read {@code gamePlayer.getBees().getAmount()} off its argument.
     *
     * <p><b>Live in the monolith: two callers</b>, {@code FieldPollenQuestRequirementProvider} and
     * {@code GooQuestRequirementProvider}, both of which count the fields a player may collect in and
     * scale a requirement by that number. Neither quest requirement is ported.
     *
     * <p>The count is {@code player.getBees().size()}, and that is the monolith's own number:
     * {@code getAmount()} was {@code getNotNullBees().size()}. It is the same expression
     * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} applies the gate with, which is the
     * claim worth making — the quest provider and the collection funnel must agree on what "enough
     * bees" is or a requirement scales against a different number than the one it is checked with.
     * It is deliberately <b>not</b> {@code BEES_AMOUNT}, which is "how many fly out at once".
     */
    public Collection<Field> getOpenFields(BeeSwarmPlayer player) {
        if (player == null) {
            return List.of();
        }
        return getOpenFields(player.getBees().size());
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

    /**
     * Whether a world block is a flower, by the world rather than by this service's maps.
     *
     * <p><b>The monolith had a second overload, {@code isFlower(Location)}, and it was dead</b> — the
     * two callers that exist ({@code BubbleService}, {@code ToolManager}) both pass a {@code Block},
     * so the {@code Location} overload was never reached from anywhere in the tree. It is named here
     * rather than ported, because a wrapper that only {@code BlockUtils.getBlock} could implement
     * would be a second way to ask the same question with a {@code sprukkit} dependency underneath.
     */
    public boolean isFlower(Block block) {
        return PollenBlocks.isPollen(block);
    }

    /**
     * One regrowth sweep, at wall-clock time {@code now}. Returns how many flowers grew.
     *
     * <p>The body of the monolith's {@code FieldBlockUpdateScheduled.update()}, without the Spring
     * annotation: it iterated every flower and grew the ones whose {@code nextIncrease} had passed.
     *
     * <p><b>One clock, not two.</b> It used to compare {@code now} against
     * {@code flower.getNextIncrease()} and then call {@code flower.increase()}, which re-read a wall
     * clock of its own to stamp {@code lastIncrease}. Those were two independent clocks: the sweep
     * could decide at {@code T} and the flower would record a time from {@code T'} with no relation
     * to it, and pinning the pair in a test meant pinning a {@code public static} in the frozen
     * {@code commons} module — {@code TimeUtil.currentTimeMillis} — for one of the two and nothing at
     * all for the other. The stamp now comes from this method's own argument, via
     * {@link FlowerBlock#increaseAt(long)}, so a regrowth cycle is decided and recorded by one value
     * and a test drives the whole cycle through it.
     *
     * <p><b>Not scheduled, and that is pre-existing.</b> The monolith ran this at
     * {@code @Scheduled(fixedRate = 1, SECONDS)}; nothing in this repository schedules it, so on a
     * live server flowers regrow only when something calls this directly. {@link #removeExpiredStates(long)}
     * <em>is</em> scheduled, beside the other nine tasks, because a state's deadline is honoured by
     * nothing else — see that method for the defect that left it that way. Closing this one is a
     * balance act (it starts pollen appearing on a live server where there is none today), so it is
     * left named rather than done.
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
                flower.increaseAt(now);
                grown++;
            }
        }
        return grown;
    }

    /**
     * One state-removal sweep, at wall-clock time {@code now}. Returns how many states were dropped.
     *
     * <p>The monolith's {@code FlowerStateUpdateScheduled.update()}, flattened onto the service that
     * owns the flowers: it took {@code fieldService.getFlowerBlocks()} and walked every flower's
     * state map, dropping the entries whose {@code isExpired()} was true. Same pass, same order, same
     * one-second period — see {@link #STATE_SWEEP_PERIOD_TICKS}.
     *
     * <p><b>What this closes is a live defect, not a missing feature.</b> Nothing consulted
     * {@link FlowerStateData#getRemoveTime()} at all, so a flower that had ever been watered kept
     * {@link FlowerWaterStateData#INCREASE_BOOST}'s 3 000 ms off its regrowth period for the rest of
     * the flower's life — 10 000 ms became 7 000 ms and stayed there. The rain handler made that
     * global rather than incidental: it watered <em>every flower in the game</em> for the whole
     * declared duration, and the phenomenon picker was due five seconds after boot, so the first
     * rain made every flower regrow about 43% more often, permanently — invisible to any test that
     * does not run two cycles.
     *
     * <p><b>This sweep is what closed that, and it is still what closes it.</b> Removing the
     * phenomenon system took away the wide producer but changed nothing here: the sweep is generic
     * over {@link FlowerStateKey}, it is scheduled independently of any producer, and it judges each
     * state on the deadline its own writer stamped. So {@link FlowerStateKey#WET} is now written by
     * {@link dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService} alone, on its own
     * two-second deadline, and a sprinkler-visited flower's boosted period still ends rather than
     * lasting for the flower's life.
     *
     * <p><b>No duration is known here.</b> Each state is judged on the deadline its own producer
     * wrote, which is what keeps {@link FlowerStateKey#WET}'s two seconds and
     * {@link FlowerStateKey#GOO}'s four from being confused: see
     * {@link FlowerBlock#removeExpiredStates(long)}.
     *
     * <p><b>Main thread only, for the same reason as {@link #regrow(long)}</b> and with more force:
     * this one mutates a {@link java.util.EnumMap} per flower, and a concurrent
     * {@code put}/{@code remove} on an {@code EnumMap} loses entries rather than going stale.
     */
    public int removeExpiredStates(long now) {
        int removed = 0;
        for (FlowerBlock flower : this.flowerBlocks.values()) {
            removed += flower.removeExpiredStates(now);
        }
        return removed;
    }

    /**
     * The sweep's period in ticks: 20, which is one second.
     *
     * <p>The monolith's {@code @Scheduled(fixedRate = 1, TimeUnit.SECONDS)} on
     * {@code FlowerStateUpdateScheduled}, and the resolution at which a state's deadline is honoured.
     * A state is therefore spent on the first sweep at or after its deadline — at worst one second
     * late, exactly as the monolith's was.
     */
    public static final long STATE_SWEEP_PERIOD_TICKS = 20L;

    /** {@link dev.matswuuu.simulator.beeswarm.util.SafeScheduler}'s task name for this sweep. */
    public static final String STATE_SWEEP_TASK_NAME = "beeswarm:flower-state-expiry";

}
