package dev.matswuuu.beeswarm.configuration.amulet;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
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
    @Builder.Default
    List<Buff> guaranteedBuffs = List.of();
    @NotNull
    List<Buff> possibleBuffs;
    @Builder.Default
    int buffsAmount = -1;

    public int getBuffsAmount() {
        return buffsAmount == -1 ? possibleBuffs.size() / 2 : buffsAmount;
    }

    public record Buff(String name, float min, float max) {
    }

}
