package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.element.reward.ItemReward;
import dev.matswuuu.beeswarm.mod.element.reward.ItemRewardScreen;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.chat.Chat;
import dev.xdark.clientapi.event.chat.ChatSend;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class Test implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
            Item carved = new Item();

            new ItemRewardScreen()
                    .setTitle("test")
                    .addItem(carved)
                    .addItem(carved.clone())
                    .addItem(carved.clone())
                    .addItem(carved.clone())
                    .addItem(carved.clone())
                    .addItem(carved.clone())
                    .addItem(carved.clone())
                    .addItem(carved.clone())
                    .open();
        });
    }

    public static class Item extends Container implements ItemReward {

        public Item() {
            val text = new Text("0.014%")
                    .setOriginAndAlign(Relative.BOTTOM)
                    .setPos(new V3(0, 18));

            val carved = new CarvedRectangle()
                    .setSize(new V3(72, 72))
                    .setColor(Palette.GREY_DARK_62)
                    .setOutline(2)
                    .setOutlineGradientColor(Palette.PURPLE)
                    .setOutlineGradientHeight(0.2)
                    .addChild(text);

            setSize(new V3(72, 90));
            addChild(carved);
        }

    }

}
