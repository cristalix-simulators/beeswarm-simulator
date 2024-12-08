package dev.matswuuu.beeswarm.data.world.hidearea;

import lombok.Value;
import ru.cristalix.core.math.V3;

public record HideArea(String worldName, V3 pos1, V3 pos2) {

}
