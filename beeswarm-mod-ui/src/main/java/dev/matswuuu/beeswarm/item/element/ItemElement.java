package dev.matswuuu.beeswarm.item.element;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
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
                .addChild(image);

        setId(itemName + "-item");
        setSpacing(4);
        addChild(imageLayout, text);
        setOriginAndAlign(Relative.TOP);
    }

    public ItemElement(String itemName, long amount) {
        this(itemName);
        setAmount(amount);
        setTooltip(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName));
    }

    public ItemElement(AbstractItem item) {
        this(item.getName());

        setAmount(item.getAmount());
        setInteractive(true);
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                ItemTooltip.update(item);
            }
        });
    }

    public ItemElement setEnough(boolean enough) {
        imageLayout.setOutlineColor(enough ? Palette.GREEN_LIGHT_62 : Palette.RED_LIGHT_62);
        return this;
    }

    public ItemElement setAmount(long amount) {
        text.setValue(String.format("num(%s)", amount));
        return this;
    }

}
