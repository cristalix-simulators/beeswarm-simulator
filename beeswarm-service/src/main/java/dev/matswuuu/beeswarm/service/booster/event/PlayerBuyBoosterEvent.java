package dev.matswuuu.beeswarm.service.booster.event;

import dev.matswuuu.beeswarm.booster.Booster;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class PlayerBuyBoosterEvent extends BoosterEvent {

    Booster booster;

}
