package dev.matswuuu.beeswarm.service.booster.event;

import lombok.Value;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@Jacksonized
@SuperBuilder
public class BoosterStopEvent extends BoosterEvent {

    String boosterName;
    UUID buyer;

}
