package dev.matswuuu.beeswarm.mod.screen.shop.large;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PreviewShopItemElement extends CarvedRectangle {

    String name;
    String localizedName;

    @NonFinal
    FullShopItemElement fullShopItemElement;

    public PreviewShopItemElement(String name, String localizedName,
                                  String type) {
        this.name = name;
        this.localizedName = localizedName;

        val nameText = new Text(localizedName)
                .setScale(1.16)
                .setOriginAndAlign(Relative.CENTER);
        val nameMask = new Mask()
                .setSize(new V3(340, 42))
                .setPos(new V3(0, 10))
                .setOutlineColor(new Color("#FFA900"))
                .setOriginAndAlign(Relative.TOP)
                .addChild(nameText);

        if (!type.isEmpty()) {
            val typeTooltip = TooltipData.builder()
                    .autoSkip(400)
                    .linesArray(String.format(I18NPattern.ITEM_TYPE_DESCRIPTION_PATTERN, type))
                    .build();
            val typeImage = new Image(type)
                    .setSize(new V3(32, 32))
                    .setOriginAndAlign(Relative.CENTER);
            val typeMask = new Mask()
                    .setSize(new V3(48, 48))
                    .setOutlineColor(new Color("#FFA900"))
                    .setPos(new V3(24, 66))
                    .setOriginAndAlign(Relative.TOP_LEFT)
                    .addChild(typeImage)
                    .setTooltip(typeTooltip);
            addChild(typeMask);
        }

        val itemImagePosY = nameMask.getSize().getY() + 14;
        val itemImage = new Image(name)
                .setSize(new V3(190, 190))
                .setPosY(itemImagePosY)
                .setOriginAndAlign(Relative.TOP);

        setSizeX(340);
        setSizeY(itemImage.getSize().getY() + itemImage.getPos().getY() + 36);
        setColor(new Color("#3A170F"));
        setOutline(10);
        setCarveSize(10);
        setOutlineColor(new Color("#FFA900"));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameMask, itemImage);
    }

    public boolean isFullLoaded() {
        return fullShopItemElement != null;
    }

}