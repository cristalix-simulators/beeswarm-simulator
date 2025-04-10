package dev.matswuuu.beeswarm.service.booster.event;

import lombok.AccessLevel;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@Jacksonized
@SuperBuilder
public class PlayerThxBoosterEvent extends BoosterEvent {

    UUID playerId;

}
