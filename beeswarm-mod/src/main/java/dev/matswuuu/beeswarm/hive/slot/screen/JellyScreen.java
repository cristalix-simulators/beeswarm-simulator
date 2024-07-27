package dev.matswuuu.beeswarm.hive.slot.screen;

import dev.matswuuu.beeswarm.element.AdvancedGuiScreen;
import dev.matswuuu.beeswarm.element.InputConfirmRectangle;
import dev.matswuuu.beeswarm.event.element.InputConfirmEvent;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ToggleUpdateEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JellyScreen extends GuiScreen {

    GuiModal guiModal;
    Toggle rarityToggle;
    DropDownList dropDown;
    Toggle giftednessToggle;
    CarvedRectangle backgroundElement;

    public JellyScreen() {
        rarityToggle = new Toggle()
                .setScale(new V3(1.05, 1.05))
                .setPos(new V3(-60, 80))
                .setOriginAndAlign(Relative.TOP_RIGHT);
        dropDown = new DropDownList(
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
        dropDown.getLayout().setOutline(1);
        giftednessToggle = new Toggle()
                .setScale(new V3(1.05, 1.05))
                .setPos(new V3(-60, 175))
                .setOriginAndAlign(Relative.TOP_RIGHT);
        backgroundElement = new CarvedRectangle()
                .setSize(new V3(670, 320))
                .setColor(Palette.GREY_DARK.alpha(0.45))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(createRarityComponents())
                .addChild(createGiftednessComponents());

        guiModal = new GuiModal()
                .setCloseOnEsc(true)
                .addChild(backgroundElement);
//                .setOpenAnimation(0.2,  (e, progress) -> {
//                    val scale = 0.75 + 0.25 * progress;
//                    e.setAlpha(alpha).setScale(scale);
//                })
//                .setCloseAnimation(0.15, (e, progress) -> {
//                    val alpha = 1 - progress;
//                    val scale = 1 - 0.3 * progress;
//                    e.setAlpha(alpha).setScale(scale);
//                });
        addModal(guiModal);
    }

    private AbstractElement<?>[] createRarityComponents() {
        val label = new Text("beeswarm.bee.rarity")
                .setScale(new V3(1.01, 1.01))
                .setPos(new V3(60, 30))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val description = new Text("beeswarm.bee.slot.screen.jelly.useuntil")
                .setAutoSkip(350)
                .setColor(Palette.GREY_LIGHT)
                .setPos(new V3(60, 55))
                .setOriginAndAlign(Relative.TOP_LEFT);

        rarityToggle.registerEvent(ToggleUpdateEvent.class, event -> {
            val state = event.getStatus() == Toggle.Status.ON;
            dropDown.setInteractive(state);
            dropDown.setColor(state ? Palette.BLUE : Palette.BLUE_DARK);
        });

        return new AbstractElement[]{label, description, dropDown, rarityToggle};
    }

    private AbstractElement<?>[] createGiftednessComponents() {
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
        val inputConfirmRectangle = new InputConfirmRectangle(total)
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.BOTTOM);
        inputConfirmRectangle.registerEvent(InputConfirmEvent.class, event -> {
            ModTransferManager.get().send("bss:slot_item_use",
                    beeIndex,
                    itemName,
                    event.getAmount(),
                    rarityToggle.getStatus() == Toggle.Status.ON,
                    dropDown.getSelected().getIndex(),
                    giftednessToggle.getStatus() == Toggle.Status.ON
            );
            close();
        });

        giftednessToggle.setActive(!alreadyGifted)
                .setStatus(alreadyGifted ? Toggle.Status.ON : Toggle.Status.OFF);
        backgroundElement.addChild(inputConfirmRectangle);

        super.open();
        guiModal.open();
    }

}
