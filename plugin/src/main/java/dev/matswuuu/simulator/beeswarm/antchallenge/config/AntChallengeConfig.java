package dev.matswuuu.simulator.beeswarm.antchallenge.config;

import dev.matswuuu.simulator.number.BigNumber;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.*;

/**
 * The ant challenge: a minigame on its own field. A try costs an ant pass and lasts
 * {@link #duration}, or until the player leaves the field. Collecting the pollen a round asks for
 * starts the next one, which asks for more, see {@link #getRequiredPollen}. Rounds summon
 * {@link #waves} of ants, which score points when killed, and from the lawnmower's activation round
 * on lawnmowers drive out of randomly picked {@link #doors} across the field. The points scored pick the {@link #rewards} tier.
 */
@Data
public class AntChallengeConfig {

    /** The name of the field the challenge takes place on. */
    @NotBlank
    private String field;
    /** The name of the item a try costs one of. */
    @NotBlank
    private String antPass = "ant-pass";
    @NotNull
    @DurationMin(seconds = 1)
    private Duration duration;
    /**
     * {@code N}: the pollen the first round asks for. Round {@code r} asks for {@code N * r}, see
     * {@link #getRequiredPollen}.
     */
    @NotNull
    private BigNumber requiredPollen;
    @NotEmpty
    private List<@Valid @NotNull AntDefinition> ants;
    /**
     * key = {@code n}: the wave comes every round that is a multiple of {@code n}
     * value = key = ant id, value = how many of the ant the wave summons
     */
    @NotEmpty
    private Map<@Positive Integer, @NotNull Map<@NotBlank String, @Positive Integer>> waves;
    @Valid
    @NotNull
    private LawnmowerDefinition lawnmower;
    @NotEmpty
    private List<@Valid @NotNull AntDoorDefinition> doors;
    @NotEmpty
    private List<@Valid @NotNull AntChallengeRewardTier> rewards;
    /**
     * The name of the map point the board of a try floats at, at its adjusted location.
     */
    @NotBlank
    private String boardPoint = "ant-ch-board";

    /**
     * @return {@code requiredPollen * round}: the pollen the round asks for
     */
    public BigNumber getRequiredPollen(int round) {
        return requiredPollen.multiply(Math.max(1, round));
    }

    public Optional<AntDefinition> getAnt(String id) {
        return ants.stream()
                .filter(definition -> definition.getId().equals(id))
                .findFirst();
    }

    /**
     * @return the tier with the most points that {@code points} reaches, or empty if it reaches none
     */
    public Optional<AntChallengeRewardTier> getRewardTier(int points) {
        return rewards.stream()
                .filter(tier -> tier.getPoints() <= points)
                .max(Comparator.comparingInt(AntChallengeRewardTier::getPoints));
    }

    @AssertTrue(message = "requiredPollen must be positive")
    public boolean isRequiredPollenPositive() {
        return requiredPollen == null || requiredPollen.greaterThan(BigNumber.ZERO);
    }

    @AssertTrue(message = "Ant ids must be unique")
    public boolean isAntIdsUnique() {
        Set<String> ids = new HashSet<>();
        return ants.stream().allMatch(definition -> definition == null || ids.add(definition.getId()));
    }

    @AssertTrue(message = "Every ant of a wave must be one of the ants")
    public boolean isWaveAntsKnown() {
        Set<String> ids = new HashSet<>();
        ants.forEach(definition -> {
            if (definition != null) ids.add(definition.getId());
        });
        return waves.values().stream()
                .filter(Objects::nonNull)
                .map(Map::keySet)
                .flatMap(Collection::stream)
                .allMatch(ids::contains);
    }

    @AssertTrue(message = "Reward tier points must be unique")
    public boolean isRewardTierPointsUnique() {
        Set<Integer> points = new HashSet<>();
        return rewards.stream().allMatch(tier -> tier == null || points.add(tier.getPoints()));
    }

    @AssertTrue(message = "Door zones must be unique")
    public boolean isDoorZonesUnique() {
        Set<String> zones = new HashSet<>();
        return doors.stream().allMatch(door -> door == null || zones.add(door.getZone()));
    }

}
