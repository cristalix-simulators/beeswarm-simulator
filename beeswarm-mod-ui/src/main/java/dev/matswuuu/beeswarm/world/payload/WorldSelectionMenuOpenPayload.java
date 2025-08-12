package dev.matswuuu.beeswarm.world.payload;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
public class WorldSelectionMenuOpenPayload {

    List<WorldData> worlds;

    @Builder
    @Value
    public static class WorldData {

        String name;
        String localizedName;
        String description;
        boolean unlocked;

    }

}
