package dev.matswuuu.beeswarm.mod.element.reward;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RewardItem extends Container {

    Image image;
    Text text;
    CarvedRectangle rootElement;

    @NonFinal
    Color rarityColor = Palette.GREY_DARK;

    public RewardItem() {
        image = new Image()
                .setSize(new V3(56, 56))
                .setOriginAndAlign(Relative.CENTER);
        text = new Text()
                .setOriginAndAlign(Relative.BOTTOM)
                .setPos(new V3(0, 18));
        rootElement = new CarvedRectangle()
                .setSize(new V3(72, 72))
                .setColor(Palette.GREY_DARK_62)
                .setOutline(2)
                .setOutlineGradientColor(rarityColor)
                .setOutlineGradientHeight(0.2)
                .addChild(image, text);

        setSize(new V3(72, 90));
        addChild(rootElement);
    }

    @Override
    public RewardItem setTooltip(String tooltip) {
        rootElement.setTooltip(tooltip);
        return this;
    }

    @Override
    public RewardItem setTooltip(TooltipData tooltip) {
        rootElement.setTooltip(tooltip);
        return this;
    }

    public RewardItem setPercent(double percent) {
        text.setValue(percent * 100 + "%");
        return this;
    }

    public RewardItem setTexture(String texture) {
        image.setTexture(texture);
        return this;
    }

}