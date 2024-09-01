package dev.matswuuu.beeswarm.structure.booster;

import com.fasterxml.jackson.annotation.JsonCreator;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.structure.Structure;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;


@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Booster extends Structure {

    Field.FieldColor color;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public Booster(String id, Location location,
                   Field.FieldColor color) {
        super("booster",
                id,
                I18N.BEESWARM_STRUCTURE_ANSWER_USE,
                location,
                TimeUnit.HOURS.toMillis(1)
        );
        this.color = color;
    }

}
