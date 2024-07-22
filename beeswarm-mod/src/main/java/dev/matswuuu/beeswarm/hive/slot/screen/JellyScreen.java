package dev.matswuuu.beeswarm.hive.slot.screen;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JellyScreen extends GuiScreen {

    Toggle rarityToggle = (Toggle) new Toggle()
            .setScale(new V3(1.05, 1.05))
            .setPos(new V3(-60, 80))
            .setOriginAndAlign(Relative.TOP_RIGHT);
    DropDownList dropDown = (DropDownList) new DropDownList(
            "beeswarm.bee.rarity.rare.localizedname",
            "beeswarm.bee.rarity.epic.localizedname",
            "beeswarm.bee.rarity.legendary.localizedname"
    )
            .setScale(new V3(1.05, 1.05))
            .setColor(Palette.BLUE_DARK)
            .setSize(new V3(180, 30))
            .setPos(new V3(-60, 30))
            .setOriginAndAlign(Relative.TOP_RIGHT)
            .setInteractive(false);
    Toggle giftednessToggle = (Toggle) new Toggle()
            .setScale(new V3(1.05, 1.05))
            .setPos(new V3(-60, 175))
            .setOriginAndAlign(Relative.TOP_RIGHT);
    AbstractElement bgRectangle = new CarvedRectangle(5, 3)
            .setSize(new V3(670, 320))
            .setColor(Palette.GREY_DARK.alpha(0.45))
            .setOriginAndAlign(Relative.CENTER)
            .addChild(createRarityComponents())
            .addChild(createGiftednessComponents());

    public JellyScreen() {
        addChild(bgRectangle);
    }

    private AbstractElement[] createRarityComponents() {
        val label = new Text("beeswarm.bee.rarity")
                .setScale(new V3(1.01, 1.01))
                .setPos(new V3(60, 30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val description = new Text("beeswarm.bee.slot.screen.jelly.useuntil")
                .setAutoSkip(350)
                .setColor(Palette.GREY_LIGHT)
                .setPos(new V3(60, 55))
                .setOriginAndAlign(Relative.TOP_LEFT);

        dropDown.getLayout().setOutline(1);

        rarityToggle.onToggle((e, state) -> {
            dropDown.setInteractive(state);
            dropDown.setColor(state ? Palette.BLUE : Palette.BLUE_DARK);
        });

        return new AbstractElement[]{label, description, dropDown, rarityToggle};
    }

    private AbstractElement[] createGiftednessComponents() {
        val label = new Text("beeswarm.bee.giftedness")
                .setScale(new V3(1.01, 1.01))
                .setPos(new V3(60, 150))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val description = new Text("beeswarm.bee.slot.screen.jelly.useuntilgifted")
                .setAutoSkip(350)
                .setColor(Palette.GREY_LIGHT)
                .setPos(new V3(60, 175))
                .setOriginAndAlign(Relative.TOP_LEFT);

        return new AbstractElement[]{label, description, giftednessToggle};
    }

    public void open(int total, String itemName, int beeIndex, boolean alreadyGifted) {
        super.open();

        val inputConfirmRectangle = (InputConfirmRectangle) new InputConfirmRectangle(total)
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.BOTTOM);
        inputConfirmRectangle.onConfirm(amount -> {
            new ModTransfer()
                    .writeInt(beeIndex)
                    .writeString(itemName)
                    .writeInt(amount)
                    .writeBoolean(rarityToggle.getStatus())
                    .writeInt(dropDown.getSelected().getIndex())
                    .writeBoolean(giftednessToggle.getStatus())
                    .send("bss:slot_item_use");

            close();
        });

        giftednessToggle.setActive(!alreadyGifted).setStatus(alreadyGifted);
        bgRectangle.addChild(inputConfirmRectangle);

        val scale = bgRectangle.getScale();
        Animation.play(bgRectangle, "show", 0.2, (e, progress) -> {
            e.setAlpha(progress);
            scale.set(0.75 + 0.25 * progress);
        });
    }

    @Override
    public void close() {
        val scale = bgRectangle.getScale();
        val clip = Animation.play(bgRectangle, "close", 0.15, (e, progress) -> {
            e.setAlpha(1 - progress);
            scale.set(1 - 0.3 * progress);
        });

        clip.onComplete(element -> super.close());
    }

}
