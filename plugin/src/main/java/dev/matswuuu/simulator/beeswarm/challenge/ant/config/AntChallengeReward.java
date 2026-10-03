package dev.matswuuu.simulator.beeswarm.challenge.ant.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

/**
 * One row of the ant challenge's end-of-run reward table: the monolith's
 * {@code dev.matswuuu.beeswarm.data.reward.Reward} — {@code {name, type, min, max, probability}} —
 * minus the one field this platform has no use for.
 *
 * <h2>{@code type} is gone, and here it was not one value</h2>
 *
 * <p>This is the difference from
 * {@link dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutDrop}, which drops the same field
 * for the same reason but could say "all 297 shipped rows said {@code ITEM}". The ant table's
 * eighteen rows split <b>five {@code AMULET} and thirteen {@code ITEM}</b>, and the distinction does
 * not survive either:
 *
 * <ul>
 *   <li>The platform's reward model has exactly two kinds — {@code stat} and {@code game-object} —
 *       and {@link dev.matswuuu.simulator.reward.config.GameObjectReward} is the {@code game-object}
 *       one. An amulet <b>is</b> a {@code GameObject}: all five names are in {@code configs/amulet.yml}
 *       and {@code GameObjectService.registerConfig} gives them a definition and a factory.</li>
 *   <li>The monolith's {@code AmuletRewardHandler} called
 *       {@code amuletService.giveAmulet(user, Map<String, Double>)} — a weighted pick over a
 *       probability map — which for a one-entry table with no declared probability is "that amulet,
 *       certain". {@code GameObjectReward("bronze-ant-amulet", 1)} reaches the same place through
 *       the path that exists, and {@code AmuletItemFactory} is what builds it.</li>
 * </ul>
 *
 * <p>So the discriminator is dropped rather than re-keyed: there is nothing left to select between.
 * Both an amulet and an item are a game object here, and the five rows that said {@code AMULET}
 * carry no {@code min}, {@code max} or {@code probability} because the monolith's amulet rows never
 * did — {@code min == max == 1} and {@code probability == 0}, which {@link #effectiveProbability()}
 * turns into one amulet, certain.
 *
 * <h2>The three methods are {@code SproutDrop}'s, and they are not unified with it</h2>
 *
 * <p>{@link #effectiveProbability()}, {@link #drops(double)} and {@link #roll(double)} are the same
 * three expressions as that class's, for the same reason: they are the monolith's
 * {@code AbstractReward.getProbability()} ({@code probability == 0 ? 1 : probability}), its
 * {@code randomize()} ({@code nextDouble(0, 1) <= getProbability()}, inclusive) and its
 * {@code randomizeAmount()} ({@code min == max ? min : min + (max - min) * random()}, narrowed to a
 * {@code long} exactly where the monolith's {@code ItemRewardHandler} narrowed it).
 *
 * <p><b>They are duplicated rather than shared, and that is the smaller mistake.</b> The alternative
 * is a challenge config reaching into {@code field.sprout.config} for a class whose name says
 * "sprout", or a rename of a file four other slices and their tests reference. Two dozen lines of
 * pure arithmetic, each with the monolith's expression written out beside it, is cheaper than either.
 * {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService#rollRewards} is the one
 * caller and it uses them exactly as {@code SproutService.rollRewards} uses the other set.
 */
@Data
public class AntChallengeReward {

    /**
     * The game-object definition name — the thing this row hands out.
     *
     * <p><b>Three of the eight names in the shipped table are not a {@code GameObject} in this
     * build:</b> the two seeds and the pineapple are {@link
     * dev.matswuuu.simulator.beeswarm.item.treat.BssTreat}s ({@code configs/treat.yml}), while
     * {@code stinger} belongs to the monolith's {@code item.base.other} inventory family, which is
     * not ported. The five ant amulets are all real. So the two lowest bands pay in full and the
     * three upper ones are refused whole — see {@code configs/challenge.yml}'s header and {@link
     * dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService#pay}.
     */
    @NotBlank
    private String name = "";

    /**
     * The low end of the amount range, inclusive.
     *
     * <p>{@code 1} for every amulet row, because the monolith's amulet rows stated no range and
     * {@code Reward.min} defaulted to {@code 1}.
     */
    @Positive
    private long min = 1L;

    /**
     * The high end of the amount range.
     *
     * <p>{@code min > max} is allowed and is not a defect to fix — see {@link
     * dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutDrop#min} for the same argument and
     * for the shipped row that does it. No ant row does; the rule is kept because
     * {@link #roll(double)} is the monolith's expression rather than a normalisation of it.
     */
    @Positive
    private long max = 1L;

    /**
     * The chance this row drops, in {@code [0, 1]}. {@code 0} means certain — see the class comment
     * and {@link #effectiveProbability()}, and note that the five amulet rows state none, which is
     * what makes them certain rather than never.
     */
    @PositiveOrZero
    private double probability = 1.0D;

    /**
     * This row's probability with the monolith's zero-means-one rule applied.
     *
     * <p>Public because {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService}
     * rolls with it and the test that pins the rule needs to assert the rule rather than infer it
     * from a distribution.
     */
    public double effectiveProbability() {
        return this.probability == 0.0D ? 1.0D : this.probability;
    }

    /**
     * Whether this row drops on the given roll, which is in {@code [0, 1)} as
     * {@link java.util.Random#nextDouble()} produces it.
     *
     * <p>The monolith's {@code nextDouble(0, 1) <= getProbability()}, inclusive, and with
     * {@link #effectiveProbability()} rather than the raw field.
     */
    public boolean drops(double roll) {
        return roll <= effectiveProbability();
    }

    /**
     * One amount from {@code [min, max]} — the monolith's
     * {@code min == max ? min : min + (max - min) * random()}, narrowed to a {@code long}.
     *
     * @param roll in {@code [0, 1)}; the caller passes the <em>same</em> roll it tested
     *             {@link #drops(double)} with, which is what makes a seeded end-of-run reproducible
     *             from its seed alone
     */
    public long roll(double roll) {
        return this.min == this.max ? this.min : (long) (this.min + (this.max - this.min) * roll);
    }

    /**
     * One row, for a test that needs a band of its own.
     *
     * <p>The class is {@code @Data} rather than {@code @Builder} because the monolith's {@code Reward}
     * was {@code @Data} and its five fields bound straight off YAML; a builder would be a second way to
     * make the same object. This is the <em>test</em> way, and it is here rather than in the fixture so
     * the four fields and their types are visible at the call site.
     *
     * @param name        the game-object name
     * @param min         the low end of the amount range
     * @param max         the high end
     * @param probability the chance of dropping; {@code 0} means certain
     */
    public static AntChallengeReward row(String name, long min, long max, double probability) {
        AntChallengeReward reward = new AntChallengeReward();
        reward.setName(name);
        reward.setMin(min);
        reward.setMax(max);
        reward.setProbability(probability);
        return reward;
    }

}