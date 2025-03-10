package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.element.carved.button.DonateButton;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.ItemRender;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class RestorableAmuletElement extends VerticalLayout {

    public RestorableAmuletElement(Amulet amulet, int price) {
        val texture = ItemBuilder.builder(Item.of(337))
                .tagInfo("beeswarm", "moon-amulet")
                .get();

        val itemRender = new ItemRender()
                .setItem(texture)
                .setSize(new V3(92, 92));

        val restoreButton = new DonateButton()
                .setPrice(price)
                .setSizeX(92);

        setInset(14);
        setSpacing(14);
        setSize(new V3(120, 120));
        setColor(Palette.GREY_DARK_62);
        addChild(itemRender, restoreButton);
    }

}
