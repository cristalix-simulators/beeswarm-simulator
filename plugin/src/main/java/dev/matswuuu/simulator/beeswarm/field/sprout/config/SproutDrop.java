package dev.matswuuu.simulator.beeswarm.field.sprout.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

/**
 * One row of a sprout's drop table: the monolith's
 * {@code dev.matswuuu.beeswarm.data.reward.Reward} — {@code {name, type, min, max, probability}} —
 * minus the two fields this platform does not have a use for.
 *
 * <h2>{@code type} is gone, and it was {@code "ITEM"} on all 297 shipped rows</h2>
 *
 * <p>The monolith's {@code Reward} carried a {@link dev.matswuuu.beeswarm.field.sprout.config.SproutDefinition}'s
 * sibling enum {@code RewardType} with {@code ITEM}, {@code STAT}, {@code AMULET} and
 * {@code LEADERBOARD_DATA}, and every single row of every sprout table said {@code ITEM}. The
 * platform's reward model has exactly two kinds — {@code stat} and {@code game-object} — and
 * {@code dev.matswuuu.simulator.reward.config.GameObjectReward} is the {@code game-object} one. So
 * the discriminator is not re-keyed from {@code ITEM} to {@code game-object}; there is nothing to
 * select between, because a sprout drop is a game object by construction and
 * {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService} builds one kind of row.
 *
 * <p>Dropping it is also what lets this be one class rather than a polymorphic family. A
 * {@code @JsonTypeInfo} discriminated bean needs an annotations import {@code AGENTS.md} puts on a
 * footing it explicitly warns about, and the alternative — one concrete class and no discriminator
 * — is what {@code configs/treat.yml} already does with its {@code type: treat} rows.
 *
 * <h2>{@code min}/{@code max} stay, because the platform's row has no range</h2>
 *
 * <p>{@link dev.matswuuu.simulator.reward.config.GameObjectReward} is {@code {name, quantity}} — a
 * single quantity, not a range. The dispenser's table had {@code min == max == amount} and
 * collapsed onto {@code quantity} exactly; a sprout's rows do not, so the range is rolled
 * <em>before</em> the platform row exists rather than being carried into it.
 *
 * <h2>{@code probability} zero means ONE, and that is not a typo</h2>
 *
 * <p>The monolith's {@code AbstractReward} read:
 *
 * <pre>{@code
 *     public double getProbability() {
 *         return probability == 0 ? 1 : probability;
 *     }
 *     public boolean randomize() {
 *         return new Random().nextDouble(0, 1) <= getProbability();
 *     }
 * }</pre>
 *
 * <p>So {@code 0} was a <b>sentinel for "no probability declared"</b> and {@code 1} meant certain.
 * {@link #effectiveProbability()} is that rule verbatim. It is unreachable from the shipped table —
 * all 297 rows state a probability and the smallest is {@code 0.05} — and it is kept anyway,
 * because {@code /sim reload} editing a row's probability to {@code 0} is an obvious thing to type
 * and the monolith's answer to it was "that item now drops every time", which is not what anyone
 * would expect from the number they just wrote.
 *
 * <p>The comparison is {@code <=} rather than {@code <}, which is what makes {@code 1} exactly
 * certain: {@code nextDouble()} returns {@code [0, 1)}, so a strict {@code <} would leave a
 * {@code probability: 1} row failing once in 2<sup>53</sup> draws. Verbatim either way.
 */
@Data
public class SproutDrop {

    /**
     * The game-object definition name — the item this row hands out.
     *
     * <p>Six of the monolith's seventeen names per table and fourteen of the twenty-six distinct
     * names across all seven tables are not a {@code GameObject} in this build; see
     * {@code configs/sprout.yml}'s header for the list and for what a table naming one pays.
     */
    @NotBlank
    private String name = "";

    /**
     * The low end of the amount range, inclusive.
     *
     * <p><b>{@code min} may exceed {@code max}.</b> The monolith's {@code randomizeAmount} was
     * {@code min == max ? min : min + (max - min) * random()}, which for {@code min > max} draws
     * from the interval {@code (max, min]} — and the shipped moon sprout's top-level
     * {@code treat} row says {@code min: 30, max: 20}, which is exactly that. {@link #roll} is the
     * same expression and reproduces it, rather than normalising the pair.
     */
    private long min = 1L;

    /**
     * The high end of the amount range. See {@link #min} for why {@code min > max} is allowed and
     * why it is not a defect to fix.
     */
    private long max = 1L;

    /**
     * The chance this row drops, in {@code [0, 1]}. {@code 0} means certain — see the class comment.
     */
    @PositiveOrZero
    private double probability = 1.0D;

    /**
     * This row's probability with the monolith's zero-means-one rule applied.
     *
     * <p>Public because {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService} rolls with
     * it and the test that pins the rule needs to assert the rule rather than infer it from a
     * distribution.
     */
    public double effectiveProbability() {
        return this.probability == 0.0D ? 1.0D : this.probability;
    }

    /**
     * Whether this row drops on the given roll, which is in {@code [0, 1)} as
     * {@link java.util.Random#nextDouble()} produces it.
     *
     * <p>The monolith's {@code nextDouble(0, 1) <= probability}, inclusive, and with
     * {@link #effectiveProbability()} rather than the raw field.
     */
    public boolean drops(double roll) {
        return roll <= effectiveProbability();
    }

    /**
     * One amount from {@code [min, max]} — the monolith's
     * {@code min == max ? min : min + (max - min) * random()}, narrowed to a {@code long} exactly
     * where the monolith's caller narrowed it.
     *
     * <p>The monolith returned a {@code double} and its {@code ItemRewardHandler} then did
     * {@code (long) (randomizeAmount() * rewardMultiplier)} with a multiplier of {@code 1} from
     * every sprout caller. So the truncation happened once, at the end, and is reproduced here as
     * one truncation rather than a double cast of an already-truncated value.
     *
     * @param roll in {@code [0, 1)}; passing the same roll for every row of one pop is what makes a
     *             pop's payout reproducible from its seed
     */
    public long roll(double roll) {
        return this.min == this.max ? this.min : (long) (this.min + (this.max - this.min) * roll);
    }

}
