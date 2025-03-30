package dev.matswuuu.beeswarm.mod.element.shop;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.TriConsumer;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemElement extends VerticalLayout {

    @Getter
    VerticalLayout imageLayout;
    Text text;
    @Getter
    String itemName;

    public ItemElement(String itemName, long amount) {
        this.itemName = itemName;

        text = new Text();
        text.addFormatter(NumberTextFormatter.numberFormatter(text));
        updateAmount(amount);
        val image = new Image(itemName)
                .setSize(new V3(42, 42));
        imageLayout = new VerticalLayout()
                .setInset(8)
                .setId(itemName + "-carved")
                .setColor(Palette.GREY_DARK_62)
                .setOutlineColor(Palette.GREEN_LIGHT_62)
                .addChild(image);

        setId(itemName + "-item");
        setSpacing(4);
        addChild(imageLayout, text);
        setOriginAndAlign(Relative.TOP);
        setTooltip(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName));

        playItemAnimation();
    }

    private void playItemAnimation() {
        TriConsumer<Color, Color, Double> consumer = (color1, color2, progress) -> {
            val outlineColor = imageLayout.getOutlineColor();
            if (outlineColor != null && !outlineColor.equals(Palette.GREEN_LIGHT_62))
                imageLayout.setOutlineColor(color1.progressTo(color2, progress).setAlpha(0.62));
        };

        Animation.play(this, "scale", 1.2, x -> x, (e, progress) ->
                consumer.accept(Palette.RED_LIGHT, Palette.RED, progress)
        ).playAfter(this, "scale", 1.2, x -> x, (e, progress) ->
                consumer.accept(Palette.RED, Palette.RED_LIGHT, progress)
        ).onComplete(__ -> playItemAnimation());
    }

    public void updateAmount(long amount) {
        text.setValue(String.format("num(%s)", amount));
    }

}
