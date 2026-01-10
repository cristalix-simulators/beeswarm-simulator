package dev.matswuuu.beeswarm.booster.event;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BoosterStopPayload extends BoosterPayload {

    String queueId;

    @NonFinal
    String response;

}
