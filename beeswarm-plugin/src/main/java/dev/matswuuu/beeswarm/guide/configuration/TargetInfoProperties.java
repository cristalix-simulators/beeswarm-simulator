package dev.matswuuu.beeswarm.guide.configuration;

import gg.cristalix.wada.component.target.data.TargetInfo;
import gg.cristalix.wada.component.target.data.TargetType;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class TargetInfoProperties {

    TargetType type;
    String description;
    int steps = -1;
    int required = 1;

    public TargetInfo getTargetInfo() {
        return TargetInfo.builder()
                .type(type)
                .description(description)
                .steps(steps)
                .build();
    }

}
