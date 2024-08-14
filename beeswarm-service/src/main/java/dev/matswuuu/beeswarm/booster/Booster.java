package dev.matswuuu.beeswarm.booster;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Booster {

    UUID playerId;
    String name;
    long duration;
    Set<UUID> thxPlayers = new HashSet<>();

    @NonFinal
    long endTime;

    public void start() {
        this.endTime = System.currentTimeMillis() + duration;
    }

    public boolean isEnded() {
        return System.currentTimeMillis() >= endTime;
    }

}
