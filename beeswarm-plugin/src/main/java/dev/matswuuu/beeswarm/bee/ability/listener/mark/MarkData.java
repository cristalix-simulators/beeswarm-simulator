package dev.matswuuu.beeswarm.bee.ability.listener.mark;

import dev.matswuuu.beeswarm.hive.bee.ability.mark.Mark;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.util.Vector;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class MarkData {

    Mark mark;
    long removeTime;
    Vector posMin;
    Vector posMax;

    @NonFinal
    boolean intersected;

}
