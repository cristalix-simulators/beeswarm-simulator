package dev.matswuuu.beeswarm.booster.event;

import dev.matswuuu.beeswarm.booster.Booster;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.Set;
import java.util.UUID;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class PlayerRewardForBoosterThxEvent extends BoosterEvent {

    UUID target;
    Set<Booster> boosters;

}
