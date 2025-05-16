package dev.matswuuu.beeswarm.mod.screen.shop.large;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.layout.SizedVerticalLayout;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.Image;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PreviewShopItemElement extends SizedVerticalLayout {

    String name;
    String type;

    @NonFinal
    FullShopItemElement fullShopItemElement;

    public PreviewShopItemElement(String name, String type) {
        this.name = name;
        this.type = type;

        val nameText = new Text(getLocalizedName())
                .setUpperCase(true)
                .setBold(true)
                .setAutoSkip(200)
                .setScale(1.16)
                .setOriginAndAlign(Relative.CENTER);
        val nameLayout = new SizedVerticalLayout()
                .setMinSize(new V3(330, 0))
                .setInset(new V3(0, 14))
                .setCarveOutlines(false, false, true, false)
                .setCarveSize(0)
                .setOutlineColor(new Color("#FFA900"))
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.TOP)
                .addChild(nameText);

        if (!type.isEmpty()) {
            val typeTooltip = TooltipData.builder()
                    .autoSkip(400)
                    .linesArray(String.format(I18NPattern.ITEM_TYPE_DESCRIPTION_PATTERN, type))
                    .build();
            nameText.setTooltip(typeTooltip);
        }

        val itemImage = new Image(name)
                .setSize(new V3(220, 220))
                .setOriginAndAlign(Relative.TOP);

        setMinSize(new V3(330, 0));
        setInset(new V3(0, 24));
        setSpacing(14);
        setOutline(10);
        setCarveSize(10);
        setColor(new Color("#3A170F"));
        setOutlineColor(new Color("#FFA900"));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameLayout, itemImage);
    }

    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
    }

    public boolean isFullLoaded() {
        return fullShopItemElement != null;
    }

}
