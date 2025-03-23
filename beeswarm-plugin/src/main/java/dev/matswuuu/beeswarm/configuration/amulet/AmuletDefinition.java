package dev.matswuuu.beeswarm.configuration.amulet;

import dev.matswuuu.beeswarm.utils.Range;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.IntegerRange;
import org.springframework.validation.annotation.Validated;

import java.util.*;

@Validated
@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletDefinition {

    @NotBlank
    String type;
    @NotBlank
    String name;
    List<Buff> guaranteedBuffs;
    List<Buff> possibleBuffs;
    Range stardustAmount;
    int buffsAmount;
    List<Map<String, Long>> upgradeItems;

    public double getBuffsAmount() {
        return buffsAmount == 0 ? Math.ceil(possibleBuffs.size() / 2D) : buffsAmount;
    }

    public List<Buff> getGuaranteedBuffs() {
        return guaranteedBuffs == null ? List.of() : guaranteedBuffs;
    }

    public List<Buff> getPossibleBuffs() {
        return possibleBuffs == null ? List.of() : possibleBuffs;
    }

    public record Buff(String name, float min, float max) {
    }

}
