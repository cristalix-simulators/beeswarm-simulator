package dev.matswuuu.beeswarm.structures.dispenser;

import dev.matswuuu.beeswarm.structures.Structure;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Dispenser extends Structure {

    Map<String, Integer> items;

    public Dispenser(String id, Location location, long cooldown,
                     TimeUnit timeUnit, Map<String, Integer> items) {
        super(id,
                "beeswarm.structure.dispenser.localizedname",
                location,
                cooldown,
                timeUnit,
                BaseAnswer.USE,
                "beeswarm.structure.dispenser.information",
                "beeswarm.structure.dispenser.dialogue");
        this.items = items;
    }

}
