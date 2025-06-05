package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Jacksonized
@SuperBuilder
@ToString
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Booster {

    String name;
    Type type;
    UUID buyer;
    @Builder.Default
    Set<UUID> thxPlayers = new HashSet<>();
    String buff;
    float value;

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
        thxPlayers.add(buyer);
        startTime = System.currentTimeMillis();
        endTime += startTime;
    }

    public void extend(long extendTime) {
        endTime += extendTime;
        thxPlayers.clear();
        thxPlayers.add(buyer);
    }

    public String getLocalizedName() {
        return String.format(I18NPattern.BOOSTER_LOCALIZED_NAME_PATTERN, name);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum Type {
        LOCAL("LIGHT_CIAN"),
        GLOBAL("LIGHT_BLUE");

        String color;
    }

}
