package org.matswuuu.item.special.jellybeans;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.user.data.Stats;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Bean {

    String name;
    Map<Stats, Double> buffs;

    @JsonCreator
    public Bean(@JsonProperty("name") String name,
                @JsonProperty("buffs") Map<Stats, Double> buffs) {
        this.name = name;
        this.buffs = buffs;
    }

}
