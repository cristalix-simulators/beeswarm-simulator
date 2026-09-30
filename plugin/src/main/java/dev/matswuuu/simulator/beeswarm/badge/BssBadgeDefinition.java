package dev.matswuuu.simulator.beeswarm.badge;

import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * One badge: what it counts, the seven thresholds it climbs through, and the stat bonus it holds at
 * each rank. The monolith's {@code dev.matswuuu.beeswarm.badge.configuration.Badge} record, with
 * two re-keyings and one addition.
 *
 * <h2>The re-keyings, and the one that is not a rename</h2>
 *
 * <table>
 *   <caption>monolith → here</caption>
 *   <tr><th>monolith</th><th>here</th><th>why</th></tr>
 *   <tr>
 *     <td>{@code name}</td><td>{@code name}</td>
 *     <td>unchanged; it is the key of the player's badge map and of a stored document</td>
 *   </tr>
 *   <tr>
 *     <td>{@code localizedName}</td><td>dropped</td>
 *     <td>this project has no i18n layer — user-facing strings are hardcoded literals, so a
 *         {@code beeswarm.badges.x.localizedname} key names a localisation entry nothing reads.
 *         The text a menu would draw belongs with the menu.</td>
 *   </tr>
 *   <tr>
 *     <td>{@code imagePath: "honey"}</td><td>{@code textureDisplay: {path: ...}}</td>
 *     <td>the platform's own display type, so the same shape {@code stat.yml} already uses for
 *         every stat. The monolith's <em>values</em> ({@code honey}, {@code quests},
 *         {@code defeat-bosses}, …) are the texture names it shipped under
 *         {@code resources/textures/gui/badge/}, and they are carried over verbatim after the
 *         {@code simulator:textures/} prefix every other file in {@code configs/} uses.</td>
 *   </tr>
 *   <tr>
 *     <td>{@code requirement}, {@code requirementValue}</td>
 *     <td>{@code requirement}, {@code progressKey}</td>
 *     <td>{@code requirement} is now the {@link BssBadgeRequirement} enum rather than a raw string,
 *         so a typo is a bind failure at {@code reload()} instead of a badge that never matches.
 *         {@code requirementValue} is renamed because "value" already means two other things in
 *         this class.</td>
 *   </tr>
 *   <tr>
 *     <td>{@code buff: CONVERT_RATE}<br>{@code buffValues: [0.3, 0.6, …]}</td>
 *     <td><b>added:</b> {@code buffs: [{name, type, value}, …]}</td>
 *     <td>see below — this is the one that is not a rename</td>
 *   </tr>
 * </table>
 *
 * <h2>Why the monolith's {@code buff} + {@code buffValues} became a list of {@link Stat}</h2>
 *
 * <p>The monolith declared a stat <em>name</em> and seven numbers, and no type at all: the type came
 * from the player's stat registry at merge time, which is why its own catalogue could call
 * {@code CONVERT_RATE} a {@code percentage} while the number was being read as a bare multiplier.
 * Reproducing that shape here would bind a config in which a wrong type cannot be expressed and
 * therefore cannot be checked, and the resulting bonus is <b>silently dropped</b> —
 * {@code Stat.canMerge} compares {@code getClass()} and {@code SimulatorPlayer.getStatValue} skips
 * a provider stat that does not merge, with no exception and no log.
 *
 * <p>So the buff is a {@code List<Stat>}, one entry per promotion, each carrying the platform's own
 * {@code type:} discriminator. That costs seven repetitions of the stat name per badge and buys:
 *
 * <ul>
 *   <li>{@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} sees all
 *       {@code 24 × 7 = 168} of them, because it stops at a {@code Stat} leaf exactly as it stops
 *       at a {@code StatRange} leaf for the amulet;</li>
 *   <li>the value is a {@code Stat} rather than a bare {@code double}, so the value the provider
 *       hands {@code getStatValue} is the same object the config declared and there is no
 *       construction step where the class could be picked wrongly.</li>
 * </ul>
 *
 * <h2>Why the values are the monolith's, with nothing subtracted</h2>
 *
 * <p>Three Wave 2 slices had to convert a value: the boosters' {@code multiplier - 1.0} and the
 * bear abilities' {@code defaultValue * (m - 1)}, both because the monolith <em>multiplied</em> and
 * this platform <em>adds</em>. A badge buff does neither conversion, and the reason is in the
 * monolith's own {@code StatUtil}:
 *
 * <pre>{@code
 *     public Stat merge(User user, String name, float value) { merge(user, name, value, 1); }
 *     public Stat merge(User user, String name, float value, int multiplier) {
 *         user.getStatMap().get(name).sum(value * multiplier);   // multiplier is 1
 *     }
 *     // Stat.sum: this.value += value
 * }</pre>
 *
 * <p>So the monolith summed the badge value straight onto the player's stat and read the result as
 * {@code value * stat.multiplier} with that multiplier still at its default {@code 1}. This
 * platform's {@code SimulatorPlayer.getStatValue} computes
 * {@code baseStat.getValue() + Σ providerStat.getValue()} over every {@code canMerge} match. Same
 * operands, same operation, so every one of the 168 numbers below is the monolith's unchanged.
 * The same arithmetic also shows the ladder is <b>additive on the base</b>: a JUNIOR player with a
 * fresh {@code scooper} reads {@code CONVERT_RATE = 1.0}, and a CADET one reads {@code 1.3}.
 *
 * <h2>What is not here: the reward</h2>
 *
 * <p>The monolith's {@code BadgeService.reward} also called
 * {@code guideService.completeRequirement(user, "complete-badge", 1)} and
 * {@code playerService.addItem(user, ItemName.TICKET, 10)}. Neither survives: {@code GuideService}
 * has no {@code completeRequirement} method at all, and {@code ticket} is not a registered
 * {@code GameObject} — {@code BssShopTest}'s omission list already names it as one of the thirty
 * monolith items this platform has no definition for, so
 * {@code GameObjectService.create("ticket")} throws. {@link BssBadgeService} documents the
 * omission where the reward would have been, and {@code BssBadgeWiringTest} pins that the throw is
 * real rather than merely asserted in a comment.
 */
@Data
public class BssBadgeDefinition {

    /** The badge's identifier, and the key of {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer#getBadges()}. */
    @NotBlank
    private String name;

    /**
     * The texture a badge menu would draw. The monolith's {@code imagePath}, carried into the
     * platform's own display type.
     *
     * <p><b>Nothing reads it yet</b>, and that is the honest state rather than a stub: the badge
     * menu is client code and the {@code mod} module in this repository is a twelve-line entrypoint
     * with no UI. The values are here so that a menu slice is a rendering job and not a
     * transcription job.
     */
    @NotNull
    private TextureDisplay textureDisplay;

    /** What this badge counts. */
    @NotNull
    private BssBadgeRequirement requirement;

    /**
     * Which counter, when the requirement counts more than one thing:
     * {@link BssBadgeRequirement#VALUE_KEY} for the eight badges that count a single quantity, a
     * field name for the sixteen that count one field's pollen.
     */
    @NotBlank
    private String progressKey;

    /**
     * The amount of progress needed to leave each rank, indexed by
     * {@link BssBadgeRank#ordinal()}. Seven entries for eight ranks; {@link BssBadgeRank#ARCHON}
     * has none because it is where a badge stops.
     *
     * <p>Consumed by a promotion, not accumulated across them — see {@link BssBadgeRank#next()}.
     */
    @NotEmpty
    private List<@NotNull Double> requirementValues;

    /**
     * The stat bonus held at each rank, indexed by {@link BssBadgeRank#buffIndex()}. Seven entries
     * for eight ranks; {@link BssBadgeRank#JUNIOR} has none because it holds none.
     *
     * <p>Every entry must name the <b>same</b> stat — a badge grants one bonus, at seven sizes —
     * which {@link BssBadgeConfig} checks at boot, because a second name in the list would be a
     * bonus the monolith never had and one nothing would know to display.
     */
    @NotEmpty
    private List<@Valid @NotNull Stat> buffs;

}
