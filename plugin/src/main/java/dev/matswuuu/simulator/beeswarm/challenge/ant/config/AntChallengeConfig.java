package dev.matswuuu.simulator.beeswarm.challenge.ant.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * The {@code simulator.beeswarm.challenge.ant} config: how long a challenge runs, how much pollen a
 * round wants, which ants each round brings, and what finishing is worth. The monolith's
 * {@code dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration}, with its two
 * {@code @Autowired} setters gone.
 *
 * <h2>The prefix is the tool's own reserved string, used verbatim</h2>
 *
 * <p>{@code tools/migrate-configs} derives a target from a file's key path, and
 * {@code challenge.ant} is what {@code e08774ee:beeswarm-plugin/src/main/resources/configs/beeswarm/
 * challenge/ant.yml} declares — so the reserved string is
 * {@code simulator.beeswarm.challenge.ant} and this bean takes it. That makes it a <b>child</b>
 * prefix with no parent, the same shape as {@code simulator.beeswarm.phenomenon.draught}: the
 * monolith's own key was {@code challenge.ant} with nothing above it but {@code challenge}, and
 * {@code configs/challenge.yml} declares this prefix and nothing else.
 *
 * <h2>Three of the monolith's eight members are not here, each for a different reason</h2>
 *
 * <ul>
 *   <li><b>{@code antsJson}</b> — {@code Map<String, Map.Entry<Class<?>, JsonObject>>}, filled by a
 *       {@code @Autowired} method that read {@code propertiesReader.getJsonElement("mob", "ant")}
 *       and did {@code Class.forName(obj.get("class").getAsString())} on each entry. Two
 *       independent blocks: {@code Class.forName} over entity classes this platform does not have
 *       (the ant family is five {@code NMS EntityMonster} subclasses plus a
 *       {@code LawnmowerEntity}, none of them ported), and a raw GSON {@code JsonObject} carried as
 *       a config value, which is the shape {@link
 *       dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutTables} exists to dissolve. The
 *       <em>names</em> it keyed are the six ant kinds in {@link #waves}, and those are carried.</li>
 *   <li><b>{@code antField}</b> — an {@code @Autowired setAntField(FieldService)} that resolved
 *       {@code fieldService.getField("ant")} and threw at boot on a miss. Here the field is resolved
 *       through {@link dev.matswuuu.simulator.beeswarm.field.FieldService#getField(String)} where it
 *       is used, by {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService}, and a
 *       miss is a warn rather than a startup failure — the same choice
 *       {@code StructurePlacements.resolve} and {@code HiveZone} make, and the same one
 *       {@code BssEnemyMobWiringTest} records as a claim it cannot test.</li>
 *   <li><b>{@code lawnmowerArea}</b> — computed in the same setter as
 *       {@code new CylinderBB(fieldBoundingBox.getMid(), fieldBoundingBox.getRadius() - 2, 0)}, and
 *       read only by the lawnmower task, which is not ported. It is two numbers off a
 *       {@link dev.matswuuu.simulator.beeswarm.field.FieldArea} the service already has.</li>
 * </ul>
 *
 * <h2>Two members are carried with no reader, and both say who theirs was</h2>
 *
 * <p>{@link #waves} was read by {@code AntChallengeStartRoundMobEventListener} and {@link
 * #lawnmowerRound} by {@code LawnmowerMovementScheduled}; neither listener nor task is ported, because
 * the ant entity family is not. They are carried anyway, for the argument slice 32 gave
 * {@code boundingBox} and {@code spawnArea}: the round ladder and the lawnmower threshold are the two
 * numbers the mob-entity wave needs <em>verbatim</em>, and dropping them would lose the monolith's
 * own values from the repository to save two fields. Each field's javadoc names its one reader.
 */
@Data
public class AntChallengeConfig {

    /**
     * How long one challenge runs, and the countdown the client shows.
     *
     * <p>{@code PT5M}, re-keyed from Spring's {@code "5m"} because Jackson reads {@link Duration} as
     * ISO-8601 — the same spelling change {@code configs/sprout.yml} and
     * {@code configs/phenomenon.yml} record. Written to the payload in milliseconds, which is what
     * the monolith's mod handler read as a bare {@code long}.
     */
    @NotNull
    private Duration duration = Duration.ofMinutes(5);

    /**
     * The round at which the lawnmower starts crossing the arena.
     *
     * <p>Its one reader in the monolith was {@code LawnmowerMovementScheduled}, whose condition is
     * {@code round < lawnmowerRound - 4} — so the lawnmower appears at round <b>2</b>, four rounds
     * before the configured six. That subtraction is the task's, not this field's, and it is named
     * here because a reader who takes {@code 6} as "round six" would be off by four.
     */
    @PositiveOrZero
    private int lawnmowerRound = 6;

    /**
     * How much more pollen each new round asks for.
     *
     * <p>The requirement is a running sum and not a fixed target: the monolith's listener called
     * {@code data.startRound(required + requirementPerRound)}, passing the requirement the round it
     * just finished was worth. So round one wants {@code 2000}, round two {@code 4000}, round three
     * {@code 6000}, and a five-minute challenge at this rate is over long before the lawnmower's
     * round-40 wave of giant ants arrives.
     *
     * <p>Read by {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService}, which is
     * the ported half of {@code GamePlayerCollectPollenAntChallengeEventListener}.
     */
    @Positive
    private long requirementPerRound = 2000L;

    /**
     * The round ladder: every {@code N} rounds, the ants and how many of each.
     *
     * <p>The monolith's shape exactly, including the way it is keyed: a wave fires on
     * {@code round % N == 0}, so {@code 1} fires every round and {@code 40} fires on rounds 40, 80
     * and 120. {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService} does not
     * read this and says so in its own javadoc; the wave arithmetic the ported service would need is
     * stated here so the next reader does not have to go back to the monolith for it.
     *
     * <p>{@code @Positive} on the key, because {@code round % 0} throws an
     * {@link ArithmeticException} out of a round start, and the monolith would have thrown it from
     * inside a pollen-collection listener.
     */
    @NotEmpty
    private Map<@Positive Integer, Map<String, @Positive Integer>> waves = new TreeMap<>();

    /**
     * What finishing is worth, by the lowest score that earns it.
     *
     * <p><b>A {@link NavigableMap}, not a {@code Map}, and that is load-bearing.</b> The monolith held
     * this as a {@code TreeMap<Integer, Collection<Reward>>} and read it with
     * {@code floorEntry(score + 1)} — the highest band whose key is at or below one above the score.
     * A {@code LinkedHashMap} would have silently answered with the wrong band for every score above
     * the first, and {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService}
     * depends on the ordering rather than re-sorting.
     *
     * <p><b>A key {@code K} is reached at {@code K - 1} kills, not {@code K}.</b> The caller asks for
     * {@code floorEntry(score + 1)}, so the band keyed 25 covers scores 24 to 48 and the band keyed 0
     * covers 0 to 23. {@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService#rollRewards(int)}
     * is the one reader and its javadoc has the full table; this is stated here because a key of
     * {@code 25} that reads as "from 25 kills" is the obvious misreading of a {@code TreeMap} like this
     * one.
     */
    @NotEmpty
    private NavigableMap<@PositiveOrZero Integer, List<@Valid AntChallengeReward>> rewards = new TreeMap<>();

}