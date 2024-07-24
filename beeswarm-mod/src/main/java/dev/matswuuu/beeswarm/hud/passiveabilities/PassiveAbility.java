package dev.matswuuu.beeswarm.hud.passiveabilities;

import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.ItemRender;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PassiveAbility extends CarvedRectangle {

    String name;
    ItemStack texture;

    public PassiveAbility(String name, String localizedName,
                          List<String> description, ItemStack texture) {
        super(2, 0);
        this.name = name;
        this.texture = texture;

        val tooltip = TooltipData.builder()
                .title(localizedName)
                .lines(description)
                .build();

        val itemRender = new ItemRender(texture, false, false)
                .setSize(new V3(27, 27))
                .setOriginAndAlign(Relative.CENTER)
                .setTooltip(tooltip);

        setSize(new V3(35, 35));
        setColor(Palette.BLACK.alpha(0.62));
        addChild(itemRender);
    }

}
