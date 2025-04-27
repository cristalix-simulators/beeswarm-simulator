package dev.matswuuu.beeswarm.mod.screen.inventory.profile;

import dev.matswuuu.beeswarm.mod.data.equipment.Equipable;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.entity.EntityUtil;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerProfileElement extends Container {

    public static final PlayerProfileElement INSTANCE = new PlayerProfileElement();

    private void setItem(EntityPlayer target, EntityPlayer player, EntityEquipmentSlot slot) {
        target.setItemInSlot(slot, player.getItemStackFromSlot(slot));
    }

    private PlayerProfileElement() {
        val nickText = new Text()
                .setScale(1.16)
                .setOriginAndAlign(Relative.CENTER);
        nickText.registerEvent(PreTickEvent.class, event -> {
            val playerId = Enginex.getPlayer().getUniqueID();
            val playerInfo = Enginex.getClientConnection().getPlayerInfo(playerId);
            if (playerInfo != null) {
                val playerName = playerInfo.getDisplayName();
                if (playerName != null) nickText.setValue(playerName.getFormattedText());
            }
        });

        val nickBlock = new Mask()
                .setSize(new V3(288, 32))
                .setPos(new V3(0, 28))
                .setOriginAndAlign(Relative.TOP)
                .addChild(nickText);

        val playerInfo = Enginex.getClientConnection().getPlayerInfo(Enginex.getPlayer().getUniqueID());
        val playerEntity = EntityUtil.createFakeEntityPlayer();
        EntityUtil.updateProperties(playerEntity, playerInfo.getGameProfile());

        val playerModel = new PlayerModel()
                .setScaleModel(144)
                .setYaw(35)
                .setRotationYawHead(35)
                .setEntityPlayer(playerEntity)
                .setPos(new V3(0, -28))
                .setOriginAndAlign(Relative.BOTTOM);
        playerModel.registerEvent(PreTickEvent.class, event -> {
            val player = Enginex.getPlayer();
            setItem(playerEntity, player, EntityEquipmentSlot.HEAD);
            setItem(playerEntity, player, EntityEquipmentSlot.CHEST);
            setItem(playerEntity, player, EntityEquipmentSlot.LEGS);
            setItem(playerEntity, player, EntityEquipmentSlot.FEET);
            setItem(playerEntity, player, EntityEquipmentSlot.OFFHAND);
            setItem(playerEntity, player, EntityEquipmentSlot.MAINHAND);
        });

        val skinBlock = new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .setSize(new V3(288, 410))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(nickBlock, playerModel);

        val equipmentLayout = getLayout(
                EntityEquipmentSlot.HEAD.getName(),
                EntityEquipmentSlot.CHEST.getName(),
                EntityEquipmentSlot.LEGS.getName(),
                EntityEquipmentSlot.FEET.getName(),
                EntityEquipmentSlot.MAINHAND.getName()
        );
        equipmentLayout.setOriginAndAlign(Relative.LEFT);
        val amuletsLayout = getLayout("0", "1", "2", "3", "4")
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
        val slotElement = getElementById(key, ProfileSlotElement.class);

        if (slotElement != null) {
            val tooltip = equipable.getTooltip();
            val itemStack = equipable.getItemStack();
            slotElement.setItem(itemStack).setTooltip(tooltip);
        }
    }

}
