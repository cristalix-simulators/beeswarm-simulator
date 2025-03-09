package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.element.carved.button.DonateButton;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.ItemRender;
import ru.cristalix.enginex.util.color.Palette;

public class RestorableAmuletElement extends CarvedRectangle {

    public RestorableAmuletElement(int price) {
        val itemRender = new ItemRender();

        val restoreButton = new DonateButton();

        setColor(Palette.GREY_DARK_62);
        addChild(restoreButton);
    }

}
