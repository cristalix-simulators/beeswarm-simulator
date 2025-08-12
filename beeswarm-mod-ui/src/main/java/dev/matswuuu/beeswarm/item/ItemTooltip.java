package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.data.item.ItemData;
import gg.cristalix.enginex.color.palette.MinecraftColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.PostOverlay;
import gg.cristalix.enginex.render.tooltip.AbstractTooltip;
import gg.cristalix.enginex.render.util.GLUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemTooltip extends AbstractTooltip<VerticalLayout> {

    private static final V3 MIN_SIZE = new V3(300, 0);
    private static final ItemTooltip INSTANCE = new ItemTooltip();

    Text nameText;
    CarvedRectangle nameCarved;
    VerticalLayout characteristicsLayout;

    AbstractLayout<?> layout;
    Text descriptionText;

    @NonFinal
    ItemData itemData;

    static {
        PostOverlay.add(INSTANCE.getElement());
    }

    public ItemTooltip() {
        super(new VerticalLayout());

        nameText = new Text()
                .setUpperCase(true)
                .setBold(true)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        nameCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setColor(Palette.GREY_MIDDLE)
                .addChild(nameText);
        characteristicsLayout = new VerticalLayout()
                .setSpacing(8);
        descriptionText = new Text()
                .setColor(MinecraftColor.MINECRAFT_7);

        layout = new VerticalLayout()
                .setSpacing(14)
                .setInset(14)
                .addChild(characteristicsLayout, descriptionText);

        element.setShadowSize(36)
                .setColor(Palette.GREY_DARK)
                .setEnabled(false)
                .addChild(nameCarved, layout);
    }

    public static void update(ItemData itemData) {
        INSTANCE.setItem(itemData);
        INSTANCE.updateTooltipPosition(GLUtils.getMousePos());
    }

    private void resize() {
        descriptionText.setAutoSkip(1);
        var x = Math.max(nameText.getSize().getX(), layout.getSize().getX());
        x = Math.max(x, MIN_SIZE.getX());
        nameCarved.setSize(new V3(x + 28, nameText.getSize().getY() + 28));
        descriptionText.setAutoSkip(x);
    }

    public void setItem(ItemData itemData) {
        if (this.itemData == itemData) return;
        this.itemData = itemData;

        nameText.setValue(itemData.getLocalizedName());
        characteristicsLayout.clearChildren();
        for (val characteristic : itemData.getCharacteristics()) {
            val text = new Text(characteristic);
            characteristicsLayout.addChild(text);
        }
        characteristicsLayout.setEnabled(characteristicsLayout.getChildCount() > 0);
        descriptionText.setValue(itemData.getDescription());

        resize();
    }

}
