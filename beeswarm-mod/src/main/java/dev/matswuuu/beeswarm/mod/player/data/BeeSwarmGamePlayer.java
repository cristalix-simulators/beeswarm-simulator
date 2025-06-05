package dev.matswuuu.beeswarm.mod.player.data;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class BeeSwarmGamePlayer {

    final UUID playerId;

    Map<String, Float> statMap = new HashMap<>();
    List<String> perks = new ArrayList<>();
    long vipUntil;

    public boolean isVip() {
        return vipUntil > System.currentTimeMillis();
    }

}
