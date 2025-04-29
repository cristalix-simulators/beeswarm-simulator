package dev.matswuuu.beeswarm.booster.event;

import dev.matswuuu.beeswarm.booster.Booster;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class PlayerBuyBoosterEvent extends BoosterEvent {

    Booster booster;

}
