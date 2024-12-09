package dev.matswuuu.beeswarm.data.donate.booster;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public abstract class BoosterData {

    UUID boosterId = UUID.randomUUID();
    String boosterName;
    String iconEmoji;
    BoosterType boosterType;
    long secondsDuration;

    @NonFinal
    UUID ownerId;

    @NonFinal
    long startTime;
    @NonFinal
    long endTime;

}
