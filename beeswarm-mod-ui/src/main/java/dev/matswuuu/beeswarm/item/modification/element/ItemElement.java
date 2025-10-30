package dev.matswuuu.beeswarm.item.modification.element;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.util.function.TriConsumer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemElement extends VerticalLayout {

    @Getter
    VerticalLayout imageLayout;
    Text text;
    @Getter
    String itemName;

    private ItemElement(String itemName) {
        this.itemName = itemName;
        this.text = NumberTextFormatter.newText();

        val image = new Image()
                .setSize(new V3(42, 42));
        ImageUtil.setTexture(image, itemName);
        this.imageLayout = new VerticalLayout()
                .setInset(8)
                .setId(itemName + "-carved")
                .setColor(Palette.GREY_DARK_62)
                .setOutlineColor(Palette.GREEN_LIGHT_62)
                .addChild(image);

        setId(itemName + "-item");
        setSpacing(4);
        addChild(imageLayout, text);
        setOriginAndAlign(Relative.TOP);

        playItemAnimation();
    }

    public ItemElement(String itemName, long amount) {
        this(itemName);
        setAmount(amount);
        setTooltip(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName));
    }

    public ItemElement(AbstractItem item) {
        this(item.getName());

        setInteractive(true);
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                ItemTooltip.update(item);
            }
        });
    }

    private void playItemAnimation() {
        TriConsumer<Color, Color, Double> consumer = (color1, color2, progress) -> {
            val outlineColor = imageLayout.getOutlineColor();
            if (outlineColor != null && !outlineColor.equals(Palette.GREEN_LIGHT_62)) {
                imageLayout.setOutlineColor(color1.progressTo(color2, progress).setAlpha(0.62));
            }
        };

        Animation.play(this, "scale", 1.2, x -> x, (e, progress) ->
                consumer.accept(Palette.RED_LIGHT, Palette.RED, progress)
        ).playAfter(this, "scale", 1.2, x -> x, (e, progress) ->
                consumer.accept(Palette.RED, Palette.RED_LIGHT, progress)
        ).onComplete(__ -> playItemAnimation());
    }

    public ItemElement setAmount(long amount) {
        text.setValue(String.format("num(%s)", amount));
        return this;
    }

}
