package dev.matswuuu.simulator.beeswarm.treat.config;

import dev.matswuuu.simulator.beeswarm.treat.Treat;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TreatDefinition implements GameObjectDefinition<Treat> {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;
    @NotBlank
    private String description;
    @Valid
    @NotNull
    private TextureDisplay textureDisplay;
    @NotNull
    private BigNumber xp;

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
    public List<String> getExtraDescription() {
        List<String> description = new ArrayList<>();
        description.add(String.format("Опыт пчелы §a%s", xp.getFormatted()));
        return description;
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}
