package dev.matswuuu.simulator.beeswarm.sproutbean.config;

import dev.matswuuu.simulator.beeswarm.sproutbean.SproutBean;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutReward;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NonNull;

import java.util.Set;

@Data
public class SproutBeanDefinition implements GameObjectDefinition<SproutBean> {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;
    @NotBlank
    private String description;
    @Valid
    @NotNull
    private TextureDisplay textureDisplay;
    @Valid
    @NotEmpty
    private Set<@NotNull SproutReward> rewards;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}
