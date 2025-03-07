package dev.matswuuu.beeswarm.mod.screen.inventory.profile;

import dev.matswuuu.beeswarm.mod.data.equipment.Equipable;
import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.beeswarm.mod.element.PlayerRenderElement;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerProfileElement extends Container {

    public static final PlayerProfileElement INSTANCE = new PlayerProfileElement();

    private PlayerProfileElement() {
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
                .setSize(new V3(288, 410))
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

        setSize(new V3(460, 410));
        setPos(new V3(-14, 0));
        setOriginAndAlign(Relative.LEFT);
        addChild(skinBlock, equipmentLayout, amuletsLayout);
    }

    private VerticalLayout getLayout(String... keys) {
        val layout = new VerticalLayout(14);
        for (val key : keys) {
            val itemElement = new ProfileSlotElement(key);
            layout.addChild(itemElement);
        }
        return layout;
    }

    public void updateSlot(Equipable equipable) {
        val key = equipable.getKey();
        val tooltip = equipable.getTooltip();
        val itemStack = equipable.getItemStack();

        val slotElement = getElementById(key, ProfileSlotElement.class);
        slotElement.setItem(itemStack).setTooltip(tooltip);
    }

}
