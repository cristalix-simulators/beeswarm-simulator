package dev.matswuuu.beeswarm.element.shop;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.utils.ElementJsonUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.TriConsumer;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemElement extends CarvedRectangle {

    @Getter
    String itemName;
    Text text;
    Image image;

    static {
//        ElementJsonUtil.addElement("item-element", new ItemElement("", 0));
        Enginex.addComponent("item-element", new ItemElement("", 0));
    }

    public ItemElement(String itemName, long amount) {
        this.itemName = itemName;

        text = new Text(String.valueOf(amount))
                .setPos(new V3(0, 18))
                .setOriginAndAlign(Relative.BOTTOM);
        image = new Image(itemName)
                .setSize(new V3(42, 42))
                .setOriginAndAlign(Relative.CENTER);

        setId(itemName + "-carved");
        setColor(Palette.GREY_DARK.alpha(0.62));
        setSize(new V3(58, 58));
        setOutlineColor(Palette.GREEN_LIGHT.alpha(0.62));
        addChild(text, image);

        playItemAnimation();
    }

    private void playItemAnimation() {
        TriConsumer<Color, Color, Double> consumer = (color1, color2, progress) -> {
            if (outlineColor != null && !outlineColor.equals(Palette.GREEN_LIGHT.alpha(0.62)))
                setOutlineColor(color1.progressTo(color2, progress).setAlpha(0.62));
        };

        Animation.play(this, "scale", 1.2, x -> x, (e, progress) ->
                consumer.accept(Palette.RED_LIGHT, Palette.RED, progress)
        ).playAfter(this, "scale", 1.2, x -> x, (e, progress) ->
                consumer.accept(Palette.RED, Palette.RED_LIGHT, progress)
        ).onComplete(__ -> playItemAnimation());
    }

    public void updateAmount(long amount) {
        text.setValue(String.valueOf(amount));
    }

    @Override
    public void parseFromJson(JsonObject json) {
        text.setValue(String.valueOf(json.get("amount").getAsInt()));
        image.setTexture(json.get("itemName").getAsString());
    }

}
