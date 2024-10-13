package dev.matswuuu.beeswarm.structure.dispenser;

import com.fasterxml.jackson.annotation.JsonCreator;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.structure.Structure;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

import java.time.Duration;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Dispenser extends Structure {

    Map<String, Long> items;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public Dispenser(String id, Location location,
                     Duration cooldown, Map<String, Long> items) {
        super("dispenser",
                id,
                I18N.BEESWARM_STRUCTURE_ANSWER_USE,
                location,
                cooldown.toMillis()
            );
        this.items = items;
    }

}
