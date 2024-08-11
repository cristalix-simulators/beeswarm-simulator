package dev.matswuuu.beeswarm.screen.shop;

import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.ItemRender;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShopPreviewItemElement extends CarvedRectangle {

    int itemId;
    String nbt;
    String name;
    String localizedName;

    public ShopPreviewItemElement(int itemId,
                                  String nbt,
                                  String name,
                                  String localizedName
    ) {
        this.itemId = itemId;
        this.nbt = nbt;
        this.name = name;
        this.localizedName = localizedName;

        val item = ItemBuilder.builder(Item.of(itemId))
                .tagInfo("beeswarm", nbt)
                .get();
        val itemRender = new ItemRender(item)
                .setSize(new V3(236, 236))
                .setOriginAndAlign(Relative.CENTER);

        val nameText = new Text(localizedName)
                .setAutoSkip(150)
                .setScale(1.24)
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.TOP);

        setColor(Palette.GREY_DARK.alpha(0.62));
        setSize(new V3(260, 430));
        addChild(nameText, itemRender);

        registerEvent(HoverEvent.class, event -> {
            Animation.stop(itemRender, "scale");
            if (event.isHover()) {
                smoothChangeColor(Palette.GREY_MIDDLE.alpha(0.62), 0.15);
                Animation.play(itemRender, "scale", 0.15, (e, progress) ->
                        itemRender.setScale(1 + 0.04 * progress));
            } else {
                smoothChangeColor(Palette.GREY_DARK.alpha(0.62), 0.15);
                Animation.play(itemRender, "scale", 0.15, (e, progress) ->
                        itemRender.setScale(1 + 0.04 * (1 - progress)));
            }
        });
    }

}
