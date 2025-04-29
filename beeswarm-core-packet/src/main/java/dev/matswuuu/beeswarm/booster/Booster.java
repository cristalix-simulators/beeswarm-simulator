package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Booster {

    String name;
    Type type;
    UUID buyer;
    Set<UUID> thxPlayers = new HashSet<>();

    @NonFinal
    long startTime; // 0 if scheduled
    @NonFinal
    long endTime; // If start time == 0, this represents duration

    public String getQueueId() {
        return type == Type.GLOBAL ? name : name + "-" + buyer;
    }

    public long getDuration() {
        return endTime - startTime;
    }

    public boolean isFinished() {
        return System.currentTimeMillis() > endTime;
    }

    public void start() {
        this.startTime = System.currentTimeMillis();
        this.endTime += startTime;
    }

    public void extend(long extendTime) {
        this.endTime += extendTime;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum Type {
        LOCAL("#18D4D4"),
        GLOBAL("#4A8CEC");

        String color;
    }

}
