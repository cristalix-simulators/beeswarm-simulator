package dev.matswuuu.beeswarm.mod.element.reward;

import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.text.DecimalFormat;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RewardItem extends Container implements Comparable<RewardItem> {

    Image image;
    Text text;
    CarvedRectangle rootElement;

    @NonFinal
    Color rarityColor = Palette.GREY_DARK;

    @NonFinal
    double probability;

    public RewardItem() {
        image = new Image()
                .setSize(new V3(56, 56))
                .setOriginAndAlign(Relative.CENTER);
        text = new Text()
                .setOriginAndAlign(Relative.BOTTOM)
                .setPos(new V3(0, 22));
        rootElement = new CarvedRectangle()
                .setSize(new V3(72, 72))
                .setColor(Palette.GREY_DARK_62)
                .setOutline(2)
                .setOutlineGradientColor(rarityColor)
                .setOutlineGradientHeight(0.2)
                .addChild(image, text);

        setSize(new V3(72, 94));
        addChild(rootElement);
    }

    public RewardItem setProbability(double probability) {
        this.probability = probability;

        val decimalFormat = new DecimalFormat("#.##");
        text.setValue(decimalFormat.format(probability * 100) + "%");
        return this;
    }

    public RewardItem setTexture(String texture) {
        ImageUtil.setTexture(image, texture);
        return this;
    }

    @Override
    public int compareTo(RewardItem o) {
        return Double.compare(probability, o.probability);
    }

}
