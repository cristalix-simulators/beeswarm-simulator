package dev.matswuuu.beeswarm.booster.event;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerThxBoosterPayload extends BoosterPayload {

    UUID playerId;

    @NonFinal
    String response;

}
