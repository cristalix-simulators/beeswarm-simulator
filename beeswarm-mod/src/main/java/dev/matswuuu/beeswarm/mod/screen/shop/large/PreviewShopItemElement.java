package dev.matswuuu.beeswarm.mod.screen.shop.large;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.Relative;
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
                .setScale(1.24)
                .setOriginAndAlign(Relative.CENTER);
        val nameCarved = new CarvedRectangle()
                .setSize(new V3(324, 42))
                .setColor(Palette.GREY_MIDDLE.alpha(0.28))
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
                    .setOutlineColor(Palette.GREY_MIDDLE.alpha(0.28))
                    .setPos(new V3(14, 56))
                    .setOriginAndAlign(Relative.TOP_LEFT)
                    .addChild(typeImage)
                    .setTooltip(typeTooltip);
            addChild(typeMask);
        }

        val image = new Image(name)
                .setSize(new V3(204, 204))
                .setPos(new V3(0, nameCarved.getSize().getY() + 36))
                .setOriginAndAlign(Relative.TOP);

        setSize(new V3(324, image.getSize().getY() + image.getPos().getY() + 36));
        setColor(Palette.GREY_DARK.alpha(0.28));
        setOutlineColor(Palette.GREY.alpha(0.28));
        setOrigin(Relative.CENTER);
        addChild(nameCarved, image);
    }

    public boolean isFullLoaded() {
        return fullShopItemElement != null;
    }

}