package dev.matswuuu.beeswarm.mod.player.data;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class BeeSwarmGamePlayer {

    final UUID playerId;

    long vipUntil;
    List<String> perks = new ArrayList<>();

    public boolean isVip() {
        return vipUntil > System.currentTimeMillis();
    }

}
