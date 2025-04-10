package dev.matswuuu.beeswarm.service.booster.event;

import dev.matswuuu.beeswarm.booster.Booster;
import lombok.Value;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class PlayerBuyBoosterEvent extends BoosterEvent {

    Booster booster;

}
