package dev.matswuuu.beeswarm.hud.passiveabilities;

import dev.matswuuu.beeswarm.screen.inventory.ItemTooltip;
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
    ItemTooltip tooltip;

    public PassiveAbility(String name, String localizedName,
                          List<String> characteristics, ItemStack texture) {
        super(2);
        this.name = name;
        this.texture = texture;
        this.tooltip = new ItemTooltip(localizedName, characteristics, "");

        val itemRender = new ItemRender(texture, false, false)
                .setSize(new V3(24, 24))
                .setOriginAndAlign(Relative.CENTER)
                .setInteractive(false);

        setInteractive(true);
        setSize(new V3(32, 32));
        setColor(Palette.BLACK.alpha(0.62));
        addChild(itemRender);
    }

}
