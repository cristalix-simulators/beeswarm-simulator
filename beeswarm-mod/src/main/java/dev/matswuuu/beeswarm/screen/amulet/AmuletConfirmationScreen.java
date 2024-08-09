package dev.matswuuu.beeswarm.screen.amulet;

import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.time.Duration;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletConfirmationScreen extends GuiScreen {

    long closeTIme = System.currentTimeMillis() + Duration.ofMinutes(5).toMillis();

    @NonFinal
    double animationStep;

    public AmuletConfirmationScreen() {
        val keepOldButton = new Button("beeswarm.amulet.keepold", ButtonColor.RED)
                .setPos(new V3(0, 60))
                .setOriginAndAlign(Relative.BOTTOM);

        registerEvent(PostTickEvent.class, event -> {
            if (System.currentTimeMillis() >= closeTIme) close();
        });

        addAmulet("a");
    }

    public void addAmulet(String amuletName) {
        amuletName = "ant_amulet";
        val item = ItemBuilder.builder(Item.of(337))
                .count(1)
                .tagInfo("beeswarm", amuletName)
                .get();

        val itemRender = new ItemRender(item)
                .setSize(new V3(150, 150))
                .setOriginAndAlign(new V3(0.5, -1));
        itemRender.registerEvent(PreRenderEvent.class, event -> {
            if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;
            else animationStep += 0.05;
            itemRender.setPosY(Math.sin(animationStep / 3) * 0.2 * 116);
        });

        val backgroundElement = new CarvedRectangle()
                .setSize(new V3(228, 342))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(new V3(0.44, 0.5))
                .addChild(itemRender);

        addChild(backgroundElement);
    }

}
