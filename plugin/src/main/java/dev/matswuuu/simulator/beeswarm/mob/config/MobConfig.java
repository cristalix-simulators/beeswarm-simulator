package dev.matswuuu.simulator.beeswarm.mob.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
public class MobConfig {

    @NotNull
    private List<@Valid @NotNull MobDefinition> mobs = new ArrayList<>();

    @AssertTrue(message = "Mob ids must be unique")
    public boolean isMobIdsUnique() {
        Set<String> ids = new HashSet<>();
        return mobs.stream().allMatch(definition -> definition == null || ids.add(definition.getId()));
    }

}
