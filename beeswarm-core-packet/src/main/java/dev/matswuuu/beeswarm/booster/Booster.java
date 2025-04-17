package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.HashSet;
import java.util.Map;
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
    Element element;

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

    public enum Type {
        LOCAL,
        GLOBAL
    }

    @Value
    public static class Element {

        String textBoost;
        String dependDescription;
        String iconEmoji;
        String color;

        public Element(String boosterName, String iconEmoji, String color) {
            this.textBoost = String.format(I18NPattern.BOOSTER_LOCALIZED_NAME_PATTERN, boosterName);
            this.dependDescription = String.format(I18NPattern.BOOSTER_LOCALIZED_NAME_PATTERN, boosterName);
            this.iconEmoji = iconEmoji;
            this.color = color;
        }

    }

}
