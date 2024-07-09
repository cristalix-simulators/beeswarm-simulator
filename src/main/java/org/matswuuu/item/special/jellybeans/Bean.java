package org.matswuuu.item.special.jellybeans;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.matswuuu.user.data.Stats;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class Bean {

    String name;
    Map<Stats, Double> buffs;

}
