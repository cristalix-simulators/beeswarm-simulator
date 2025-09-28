package dev.matswuuu.beeswarm.structure.blender;

import com.fasterxml.jackson.annotation.JsonCreator;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.structure.blender.BlenderRecipe;
import dev.matswuuu.beeswarm.structure.Structure;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

import java.util.List;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public class Blender extends Structure {

    List<BlenderRecipe> items;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public Blender(Location location, List<BlenderRecipe> items) {
        super("blender",
                "blender",
                I18N.BEESWARM_STRUCTURE_ANSWER_OPEN,
                location,
                TimeUnit.SECONDS.toMillis(3)
          );
        this.items = items;
    }

}
