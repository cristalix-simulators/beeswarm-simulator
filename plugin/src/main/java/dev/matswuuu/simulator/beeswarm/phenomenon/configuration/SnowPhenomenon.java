package dev.matswuuu.simulator.beeswarm.phenomenon.configuration;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The snow's declaration, and <b>nothing but the two keys {@link Phenomenon} declares</b>: it lasts
 * five minutes and it cannot run beside a draught or a rain. The monolith's
 * {@code dev.matswuuu.beeswarm.phenomenon.configuration.SnowPhenomenon}, which was equally empty —
 * the class existed so {@code @EnableConfigurationProperties(SnowPhenomenon.class)} had something to
 * name.
 *
 * <h2>Why this class exists at all when no phenomenon handler does</h2>
 *
 * <p>Because {@code simulator.beeswarm.phenomenon.snow} is a <b>registered prefix</b>. That is the
 * convention three earlier prefixes in this repository already follow without a consumer —
 * {@code simulator.beeswarm.mob} (nine definitions, no spawn path),
 * {@code simulator.beeswarm.structure} (ten NPCs) and {@code simulator.beeswarm.bee.feed} — and the
 * reason is worth keeping: a config file that <em>binds and validates at boot</em> is a file whose
 * typo is a startup failure, whereas the same file sitting unread is a file nobody has ever looked
 * at. So {@code snow.yml}'s {@code duration} and {@code conflictingPhenomenons} are checked at every
 * boot even though the two effects that made snow mean anything are not ported.
 *
 * <p>The excluded effects, and the precise link missing for each:
 *
 * <ul>
 *   <li><b>The biome rewrite.</b> {@code BiomeUtil.changeBiome(world, Biome.TAIGA_COLD, -250, 250,
 *       -250, 250)} is an NMS {@code v1_12_R1} {@code Chunk.getBiomeIndex()} array write plus a
 *       {@code refreshChunk} per chunk. {@link PhenomenonService} records why it was refused: the
 *       Bukkit equivalent is 250 000 individual calls, the monolith's stop half overwrote the region
 *       with {@code PLAINS} — destroying whatever biome the map shipped with — and no test in this
 *       repository can exercise it.</li>
 *   <li><b>The freeze.</b> {@code waterStateService.setInstantFreeze(true)} and
 *       {@code iceStateService.freeze(flowerBlock, duration)} over every flower. {@code Ice} is
 *       already a {@link dev.matswuuu.simulator.beeswarm.field.FlowerStateKey}, but the only two keys
 *       that have a data class are {@code Goo} and {@code Wet}, and
 *       {@link dev.matswuuu.simulator.beeswarm.field.FlowerStateKey}'s own rule is "do not add a key
 *       without the data class that writes it". Writing one means adding a class to the frozen
 *       {@code field/} package, which slices 37 and 38 refused rather than unfreeze to reach a
 *       producer.</li>
 * </ul>
 *
 * <p><b>Neither of those is why snow is undrawable today.</b> Even with both ported, snow's only
 * remaining line would be {@code world.setStorm(true)}, and vanilla renders <em>rain</em> for a storm
 * on a temperate biome — the snow particles need the cold biome the first exclusion removes. A
 * phenomenon announced as {@code snow} that rains is worse than one that does not happen, so snow has
 * <b>no handler</b> and is filtered out of the picker. See {@link PhenomenonService#undrawablePhenomenonIds()}.
 *
 * <p>It is still registered, still validated and still carried in the probability map at its
 * monolith weight of {@code 0.25}, so the wave that ports the freeze finds the entry already waiting
 * and does not have to edit a config file to add it.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SnowPhenomenon extends Phenomenon {

    /** The monolith's {@code "snow"}, and the key it has in {@code probability}. */
    public static final String ID = "snow";
}