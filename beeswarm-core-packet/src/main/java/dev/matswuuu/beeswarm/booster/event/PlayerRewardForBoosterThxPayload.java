package dev.matswuuu.beeswarm.booster.event;

import dev.matswuuu.beeswarm.booster.Booster;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.Set;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerRewardForBoosterThxPayload extends BoosterPayload {

    UUID target;
    Set<Booster> boosters;

}
