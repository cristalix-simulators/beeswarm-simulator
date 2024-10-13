package dev.matswuuu.beeswarm.item.special.jellybeans;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Bean {

    String name;
    Map<Stats, Float> buffs;

    @JsonCreator
    public Bean(@JsonProperty("name") String name,
                @JsonProperty("buffs") Map<Stats, Float> buffs) {
        this.name = name;
        this.buffs = buffs;
    }

}
