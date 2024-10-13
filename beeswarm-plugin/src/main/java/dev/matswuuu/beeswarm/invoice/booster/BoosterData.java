package dev.matswuuu.beeswarm.invoice.booster;

import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BoosterData {

    String name;
    boolean global;
    Stats buff;
    String emoji;
    int hours;

    public BoosterData(String name, boolean global, String buff, String emoji, int hours) {
        this.name = name;
        this.global = global;
        this.buff = Stats.valueOf(buff);
        this.emoji = emoji;
        this.hours = hours;
    }

}
