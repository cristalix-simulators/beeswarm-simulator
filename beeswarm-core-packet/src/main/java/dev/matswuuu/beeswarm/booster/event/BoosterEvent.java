package dev.matswuuu.beeswarm.booster.event;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = PlayerBuyBoosterEvent.class, name = "buy"),
        @JsonSubTypes.Type(value = PlayerThxBoosterEvent.class, name = "thx"),
        @JsonSubTypes.Type(value = BoosterStopEvent.class, name = "stop"),

        @JsonSubTypes.Type(value = BoosterStartEvent.class, name = "start"),
        @JsonSubTypes.Type(value = BoosterEndEvent.class, name = "end"),
        @JsonSubTypes.Type(value = BoosterExtendEvent.class, name = "extend"),
        @JsonSubTypes.Type(value = PlayerRewardForBoosterThxEvent.class, name = "thx-reward")
})
@SuperBuilder
@NoArgsConstructor
public abstract class BoosterEvent {

}
