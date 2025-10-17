package dev.matswuuu.beeswarm.data.reward;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class P13nReward extends AbstractReward {

    UUID modelId;

    @Override
    public String getLocalizedName() {
        return String.format("p13n.model.%s.name", modelId.toString().toLowerCase());
    }

}
