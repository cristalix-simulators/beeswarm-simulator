package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.field.sprout.Sprout;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A flower field: a name, a gate on how many bees the player needs, and the flowers themselves.
 *
 * <h2>{@link #getBeesRequired()} is load-bearing</h2>
 *
 * <p>It is the gate {@code PollenManager} applies before it will collect from any block in this
 * field: a player with fewer bees than the field requires is refused, and the monolith logged it
 * as a reachable-field violation. It is not a display value and not a hint — a change here changes
 * what the game will pay out.
 *
 * <h2>{@code getArea()} is not the monolith's {@code getArea()}</h2>
 *
 * <p>The monolith's {@code Field.area} was the {@code List<FlowerBlock>} the field was made of, read
 * with {@code getArea()}. This renames that to {@link #getFlowers()} and <b>reuses the name
 * {@link #getArea()} for the new {@link FieldArea} geometry</b>, which is the stand-in for the
 * monolith's {@code CylinderBB} and is likewise per field.
 *
 * <p>That is a silent break, not a compile break, and it is the worst kind for a port. A
 * mechanically-ported {@code for (var f : field.getArea())} still compiles: {@code getArea()} now
 * returns a {@link FieldArea}, the loop variable becomes a {@link FieldPosition}, and
 * {@code f.getValue()} or {@code f.getColor()} fails to resolve at the far end — or, if the body
 * only used coordinates, quietly iterates positions where it meant to iterate flowers and produces
 * no error at all. Anything coming from the monolith that iterated {@code getArea()} wants
 * {@link #getFlowers()}.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li>{@code itemDrop} — the monolith's {@code Collection<Reward>}, which is the reward and item
 *       system. Wave 2 or later.</li>
 *   <li>{@code localizedName} — there is no i18n layer in this project; user-facing strings are
 *       hardcoded literals.</li>
 *   <li>{@code getRandomFlowerBlock()} — its five callers are the beam-storm and mark abilities,
 *       jelly beans, the slime-spawning event and the rogue bee, all later waves. It needs a random
 *       picker over the flower list, which nothing in Wave 1 does.</li>
 * </ul>
 *
 * <h2>{@code sprout} is here, and what came with it</h2>
 *
 * <p>{@link #getSprout()} and {@link #setSprout(Sprout)} are the monolith's pair, whole: at most one
 * sprout per field, set by {@code SproutService.spawnSprout} and cleared by
 * {@code SproutService.removeSprout}. They arrived with the sprout slice, and the
 * {@code sprout} bullet that used to sit here — "Wave 3, with the construction and world-text
 * machinery it needs" — is gone because two thirds of that sentence turned out to be unnecessary
 * and the third does not exist here.
 *
 * <p>Specifically: a sprout <b>does</b> need to be reachable from a pollen collection, which it is
 * through {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutCollectPollenListener} resolving
 * the field off the flower; a sprout does <b>not</b> need a world text (a Wada hologram only the
 * client draws) and it does <b>not</b> need a construction (the block offsets came from a Wada
 * {@code uniqueBoundingBoxes} registry that this platform does not have — the same absent geometry
 * this class's own {@link #getArea()} stands in for). So the two fields were not "later work", they
 * were a second copy of a geometry problem that is recorded once, in {@code configs/field.yml}.
 */
public class Field {

    private final String name;
    private final int beesRequired;
    private final int value;
    private final FieldColor fieldColor;
    private final Map<PollenColor, Double> colors;
    private final FieldArea area;
    private final List<FlowerBlock> flowers = new ArrayList<>();

    /**
     * The sprout growing on this field, or {@code null}. At most one, and the field's own single
     * mutable slot rather than a collection: the monolith's {@code Field.sprout}, and its
     * {@code if (field.getSprout() != null) removeSprout(field)} at the top of every spawn is what
     * makes "one" true.
     *
     * <p>Written only by {@code SproutService}, which is the only class that spawns or removes one,
     * and read by {@code SproutService}'s own sweep and by
     * {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutCollectPollenListener} — which
     * reaches it through {@link #getField(FlowerBlock)}, so it never holds a {@code Field} to ask.
     */
    private Sprout sprout;

    /**
     * @param value the highest growth stage {@link FieldService} may place here, verbatim from
     *              {@code field.yml}. The monolith used it as an index into a flower's three
     *              block-data ids; here it caps the weighted stage pick and becomes a starting
     *              value through {@link FlowerBlock#valueForStage(int)}.
     * @param colors how likely each pollen colour is, as the raw weights {@code field.yml} gives.
     *               Copied, and never mutated after construction.
     */
    public Field(String name,
                 int beesRequired,
                 int value,
                 FieldColor fieldColor,
                 Map<PollenColor, Double> colors,
                 FieldArea area) {
        this.name = name;
        this.beesRequired = beesRequired;
        this.value = value;
        this.fieldColor = fieldColor;
        this.colors = Collections.unmodifiableMap(new LinkedHashMap<>(colors));
        this.area = area;
    }

    public String getName() {
        return name;
    }

    /** The bee count below which collection from this field is refused. See the class comment. */
    public int getBeesRequired() {
        return beesRequired;
    }

    /** The highest growth stage a flower in this field may be placed at. */
    public int getValue() {
        return value;
    }

    public FieldColor getFieldColor() {
        return fieldColor;
    }

    public Map<PollenColor, Double> getColors() {
        return colors;
    }

    /**
     * The cylinder this field occupies.
     *
     * <p><b>Not</b> the monolith's {@code getArea()}, which returned the field's
     * {@code List<FlowerBlock>}. That is {@link #getFlowers()} now. See the class comment.
     */
    public FieldArea getArea() {
        return area;
    }

    /**
     * The flowers of this field, in placement order. Grown by {@link FieldService}.
     *
     * <p>This is the monolith's {@code Field.area}, renamed — see the class comment.
     */
    public List<FlowerBlock> getFlowers() {
        return Collections.unmodifiableList(flowers);
    }

    void addFlower(FlowerBlock flower) {
        this.flowers.add(flower);
    }

    /**
     * Drops a flower from this field's own list, and reports whether it was here.
     *
     * <p>The other half of {@link FieldService#addFlowerBlock(FlowerBlock)}'s pair, and it exists
     * because the monolith's {@code removeFlowerBlock} did the same thing to the same list:
     * {@code getField(flowerBlock).getArea().remove(flowerBlock)}. A flower removed from the position
     * map but left in the field's list would still be reported by {@link #getFlowers()} and would
     * still be iterated by anything that collects from a field rather than from a position.
     */
    boolean removeFlower(FlowerBlock flower) {
        return this.flowers.remove(flower);
    }

    /**
     * The sprout growing here, or {@code null}. See {@link #sprout}.
     *
     * <p>Every field answers {@code null} rather than a stub, and that is the load-bearing half of
     * the pollen listener's two-line guard: a collection on a field with no sprout has to be
     * distinguishable from a collection that should have grown one.
     */
    public Sprout getSprout() {
        return sprout;
    }

    /**
     * Puts a sprout on this field, or clears it with {@code null}. See {@link #sprout}.
     *
     * <p>Not package-private and not private: {@code SproutService} lives one package down and is
     * the only writer, and a setter narrowed below {@code public} would have to be widened for it
     * anyway.
     */
    public void setSprout(Sprout sprout) {
        this.sprout = sprout;
    }

    @Override
    public String toString() {
        return "Field[" + name + ", beesRequired=" + beesRequired + ", flowers=" + flowers.size() + "]";
    }

}
