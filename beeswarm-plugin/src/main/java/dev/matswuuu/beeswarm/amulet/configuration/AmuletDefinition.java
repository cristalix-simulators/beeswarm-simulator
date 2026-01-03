package dev.matswuuu.beeswarm.amulet.configuration;

import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.util.range.IntRange;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Map;

@Validated
@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletDefinition {

    @NotBlank
    EquipmentKey key;
    @NotBlank
    String name;
    List<Buff> buffs;
    IntRange stardustAmount;
    int buffsAmount;
    List<Map<String, Long>> upgradeItems;

    public int getBuffsAmount() {
        return buffsAmount == 0 ? (int) Math.ceil(buffs.size() / 2D) : buffsAmount;
    }

    @FieldDefaults(level = AccessLevel.PRIVATE)
    @Data
    public static class Buff {

        String name;
        float min;
        float max;
        double probability;

    }

}
