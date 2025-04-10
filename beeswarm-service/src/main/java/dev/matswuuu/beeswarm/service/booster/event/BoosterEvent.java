package dev.matswuuu.beeswarm.service.booster.event;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.springframework.context.ApplicationEvent;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = PlayerBuyBoosterEvent.class, name = "buy"),
        @JsonSubTypes.Type(value = PlayerThxBoosterEvent.class, name = "thx"),
        @JsonSubTypes.Type(value = BoosterStopEvent.class, name = "stop")
})
@SuperBuilder
public abstract class BoosterEvent {

}
