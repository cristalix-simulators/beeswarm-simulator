package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.mod.element.PlayerRenderElement;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Arrays;

public class PlayerProfileElement extends Container {

    public PlayerProfileElement() {
        val nickText = new Text()
                .setScale(1.16);
        nickText.registerEvent(PreTickEvent.class, event -> {
            val playerInfo = Enginex.getClientConnection().getPlayerInfo(Enginex.getPlayer().getUniqueID());
            if (playerInfo != null) {
                val playerName = playerInfo.getDisplayName().getFormattedText();
                nickText.setValue(playerName);
            }
        });

        val nickBlock = new HorizontalLayout()
                .setInset(14)
                .setPos(new V3(0, 14))
                .setSize(new V3(100, 32))
                .setOriginAndAlign(Relative.TOP)
                .addChild(nickText);

        val playerRender = new PlayerRenderElement()
                .setScaleFactor(144)
                .setPos(new V3(0, -28))
                .setSize(new V3(128, 384))
                .setOriginAndAlign(Relative.BOTTOM);

        val skinBlock = new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .setSize(new V3(288, 416)) // 414 + 2
                .setOriginAndAlign(Relative.CENTER)
                .addChild(nickBlock, playerRender);

        val equipmentLayout = getLayout(
                EntityEquipmentSlot.HEAD.getName(),
                EntityEquipmentSlot.CHEST.getName(),
                EntityEquipmentSlot.LEGS.getName(),
                EntityEquipmentSlot.FEET.getName(),
                EntityEquipmentSlot.MAINHAND.getName()
        );
        equipmentLayout.setOriginAndAlign(Relative.LEFT);
        val amuletsLayout = getLayout("1", "2", "3", "4", "5")
                .setOriginAndAlign(Relative.RIGHT);

        setSize(new V3(460, 414));
        setPos(new V3(-14, 0));
        setOriginAndAlign(Relative.LEFT);
        addChild(skinBlock, equipmentLayout, amuletsLayout);

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(PostTickEvent.class, event -> {
            updateSlot(EntityEquipmentSlot.HEAD);
            updateSlot(EntityEquipmentSlot.CHEST);
            updateSlot(EntityEquipmentSlot.LEGS);
            updateSlot(EntityEquipmentSlot.FEET);
            updateSlot(EntityEquipmentSlot.MAINHAND);
        });
    }

    private AbstractElement<?> getItemElement(String id) {
        val itemRender = new ItemRender()
                .setId(id)
                .setSize(new V3(56, 56))
                .setOriginAndAlign(Relative.CENTER);
        return new Button(ButtonColor.GREY_62)
//                .setColor(Palette.GREY_DARK_62)
                .setSize(new V3(72, 72))
                .addChild(itemRender);
    }

    private VerticalLayout getLayout(String... ids) {
        val layout = new VerticalLayout(14);
        for (val id : ids) {
            val itemElement = getItemElement(id);
            layout.addChild(itemElement);
        }
        return layout;
    }

    public void updateSlot(String id, ItemStack itemStack) {
        getElementById(id, ItemRender.class).setItem(itemStack);
    }

    public void updateSlot(EntityEquipmentSlot slot) {
        val player = Enginex.getPlayer();
        val itemStack = player.getItemStackFromSlot(slot);
        updateSlot(slot.getName(), itemStack);
    }

}
