package dev.matswuuu.beeswarm.booster;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Booster {

    UUID initiator;
    String initiatorName;
    String name;
    boolean global;
    long duration;
    Set<UUID> thxPlayers = new HashSet<>();

    @NonFinal
    boolean started;
    @NonFinal
    long endTime;

    public void start() {
        this.started = true;
        this.endTime = System.currentTimeMillis() + duration;
    }

    public boolean isEnded() {
        return System.currentTimeMillis() >= endTime;
    }

}
