package dev.matswuuu.simulator.beeswarm.egg.config;

import dev.matswuuu.simulator.beeswarm.egg.SpecificBeeEgg;
import dev.matswuuu.simulator.game.GameObject;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SpecificBeeEggDefinition extends BeeEggDefinition {

    /**
     * Name of the bee definition hatched from this egg.
     */
    @NotBlank
    private String beeName;

    @Override
    public boolean supports(GameObject object) {
        if (!(object instanceof SpecificBeeEgg)) {
            return false;
        }
        return super.supports(object);
    }

}
