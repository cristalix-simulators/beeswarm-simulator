package dev.matswuuu.simulator.beeswarm.treat;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Treat implements GameObject, CountableItem {

    public static final String TYPE = "treat";

    @SerializedName("name")
    private String name;
    @SerializedName("displayName")
    private String displayName;
    @SerializedName("description")
    private String description;
    @SerializedName("textureDisplay")
    private TextureDisplay textureDisplay;
    /**
     * Experience granted to a bee per single treat.
     */
    @SerializedName("xp")
    private BigNumber xp;
    @SerializedName("quantity")
    private BigNumber quantity;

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

    @Override
    public BigNumber getQuantity() {
        return quantity;
    }

    @Override
    public void setQuantity(BigNumber quantity) {
        this.quantity = quantity;
    }

}
