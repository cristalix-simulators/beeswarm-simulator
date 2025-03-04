package dev.matswuuu.beeswarm.data.amulet;

import dev.matswuuu.beeswarm.user.data.Stat;
import lombok.Builder;
import lombok.Value;

import java.util.Map;

@Builder
@Value
public class Amulet {

    String type;
    String name;
    Map<String, Float> buffs;

}
