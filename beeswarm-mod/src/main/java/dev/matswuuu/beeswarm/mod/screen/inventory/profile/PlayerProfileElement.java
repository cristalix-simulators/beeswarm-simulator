package dev.matswuuu.beeswarm.mod.screen.inventory.profile;

import dev.matswuuu.beeswarm.mod.data.equipment.Equipable;
import dev.matswuuu.beeswarm.mod.element.event.GamePlayerUpdateEvent;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.render.util.GLUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.util.EntityUtil;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.player.PlayerModel;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerProfileElement extends Container {

    public static final PlayerProfileElement INSTANCE = new PlayerProfileElement();

    HorizontalLayout perksLayout;

    @NonFinal
    EntityPlayer playerEntity = null;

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

        val playerModel = new PlayerModel()
                .setScaleModel(144)
                .setCursorFocused(true)
                .setPos(new V3(0, -28))
                .setOriginAndAlign(Relative.BOTTOM);

        playerModel.registerEvent(PreTickEvent.class, event -> {
            if (playerModel.getEntityPlayer() == null) {
                try {
                    playerEntity = EntityUtil.createFakePlayer();
                    playerModel.setEntityPlayer(playerEntity);
                } catch (Exception ignored) {
                    return;
                }
            }

            val player = Enginex.getPlayer();
            setItem(playerEntity, player, EntityEquipmentSlot.HEAD);
            setItem(playerEntity, player, EntityEquipmentSlot.CHEST);
            setItem(playerEntity, player, EntityEquipmentSlot.LEGS);
            setItem(playerEntity, player, EntityEquipmentSlot.FEET);
            setItem(playerEntity, player, EntityEquipmentSlot.OFFHAND);
            setItem(playerEntity, player, EntityEquipmentSlot.MAINHAND);
        });

        perksLayout = new HorizontalLayout()
                .setSpacing(14)
                .setPos(new V3(0, 14))
                .setOrigin(Relative.TOP_LEFT)
                .setAlign(Relative.BOTTOM_LEFT);
        val skinBlock = new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .setSize(new V3(288, 410))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(nickBlock, playerModel, perksLayout);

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

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(GamePlayerUpdateEvent.class, event -> {
            val gamePlayer = event.getGamePlayer();
            updatePerks(gamePlayer.getPerks());
        });
    }

    private VerticalLayout getLayout(String... keys) {
        val layout = new VerticalLayout(14);
        for (val key : keys) {
            val itemElement = new ProfileSlotElement(key);
            layout.addChild(itemElement);
        }
        return layout;
    }

    private void updatePerks(Collection<String> perks) {
        perksLayout.clearChildren();
        for (val perk : perks) {
            val perkImage = new Image(perk)
                    .setSize(new V3(32, 32))
                    .setInteractive(true);

            val tooltip = ItemTooltip.of(perk);
            registerEvent(PreRenderEvent.class, event -> {
                if (perkImage.isHover()) {
                    tooltip.updateTooltipPosition(GLUtils.getMousePos());
                }
            });

            perksLayout.addChild(perkImage);
        }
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
