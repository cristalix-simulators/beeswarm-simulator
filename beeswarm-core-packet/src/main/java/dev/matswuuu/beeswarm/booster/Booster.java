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

    String localizedName;
    String emoji;
    String description;

    @NonFinal
    long startTime; // 0 if scheduled
    @NonFinal
    long endTime; // If start time == 0, this represents duration

    public String getQueueId() {
        return type == Type.GLOBAL ? name : name + "-" + buyer;
    }

    public long getDuration() {
        return startTime == 0 ? endTime : endTime - startTime;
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
        return localizedName == null || localizedName.isEmpty() ?
                String.format(I18NPattern.BOOSTER_LOCALIZED_NAME_PATTERN, name): localizedName;
    }

    public String getDescription() {
        return description == null || description.isEmpty() ?
                String.format(I18NPattern.BOOSTER_DESCRIPTION_PATTERN, name) : description;
    }

    public String getEmoji() {
        return emoji == null || emoji.isEmpty() ?
                String.format(I18NPattern.BOOSTER_EMOJI_PATTERN, name) : emoji;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum Type {
        LOCAL("CYAN_LIGHT"),
        GLOBAL("BLUE_LIGHT");

        String color;
    }

}
