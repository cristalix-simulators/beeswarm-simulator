package dev.matswuuu.beeswarm.item.inventory.profile;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.tutorial.TutorialHintElement;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.player.PlayerModel;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.util.EntityUtil;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerProfileElement extends Container {

    private static EntityPlayer playerEntity;

    TutorialHintElement equipmentTutorial;
    TutorialHintElement equipmentSlotTutorial;
    TutorialHintElement amuletTutorial;

    HorizontalLayout perksLayout;

    public PlayerProfileElement(EquipmentModal equipmentModal) {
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
                if (playerEntity != null) {
                    playerModel.setEntityPlayer(playerEntity);
                } else {
                    try {
                        playerEntity = EntityUtil.createFakePlayer();
                        playerModel.setEntityPlayer(playerEntity);
                    } catch (Exception ignored) {
                        return;
                    }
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

        val equipmentLayout = new VerticalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.LEFT);
        equipmentTutorial = new TutorialHintElement(equipmentLayout)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_HINT_VIEW_EQUIPMENT)
                .setTextOriginAndAlign(Relative.TOP, Relative.BOTTOM);

        val equipmentKeys = Arrays.asList(
                EquipmentKey.HAT,
                EquipmentKey.BELT,
                EquipmentKey.BOOTS,
                EquipmentKey.TOOL,
                EquipmentKey.SPRINKLER
        );
        for (val key : equipmentKeys) {
            val itemElement = new ProfileSlotElement(
                    I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_EQUIPMENT_MODAL_TITLE, key, equipmentModal);
            equipmentLayout.addChild(itemElement);
        }

        val bagSlotElement = new ProfileSlotElement(
                I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_EQUIPMENT_MODAL_TITLE, EquipmentKey.BAG, equipmentModal);
        equipmentSlotTutorial = new TutorialHintElement(bagSlotElement)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_HINT_CHANGE_EQUIPMENT)
                .setTextOriginAndAlign(Relative.RIGHT, Relative.LEFT);
        equipmentLayout.addChild(1, equipmentSlotTutorial);

        val amuletLayout = new VerticalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.RIGHT);
        amuletTutorial = new TutorialHintElement(amuletLayout)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_HINT_VIEW_AMULET)
                .setTextOriginAndAlign(Relative.TOP, Relative.BOTTOM);

        val amuletKeys = Arrays.asList(
                EquipmentKey.KING_BEETLE_AMULET,
                EquipmentKey.VICIOUS_AMULET,
                EquipmentKey.MOON_AMULET,
                EquipmentKey.SHELL_AMULET,
                EquipmentKey.ANT_AMULET,
                EquipmentKey.STAR_AMULET
        );
        for (val key : amuletKeys) {
            val itemElement = new ProfileSlotElement(
                    I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_EQUIPMENT_MODAL_TITLE2, key, equipmentModal);
            amuletLayout.addChild(itemElement);
        }

        setSize(new V3(422, 410));
        setPos(new V3(-14, 0));
        setOriginAndAlign(Relative.LEFT);
        addChild(skinBlock, equipmentTutorial, amuletTutorial);
    }

    private void setItem(EntityPlayer target, EntityPlayer player, EntityEquipmentSlot slot) {
        target.setItemInSlot(slot, player.getItemStackFromSlot(slot));
    }

    public void updatePerks(long vipUntil, Collection<String> perks) {
        perksLayout.clearChildren();
        for (val perk : perks) {
            val perkElement = new PerkElement(perk);
            perksLayout.addChild(perkElement);
        }

        if (vipUntil > 0 && vipUntil > System.currentTimeMillis()) {
            val characteristics = CollectionUtils.listOf(
                    I18n.of(I18N.BEESWARM_VIP_VALID_UNTIL, TimeUtil.getMoscowTime(vipUntil))
            );
            val vipElement = new PerkElement("vip", characteristics);
            perksLayout.addChild(vipElement);
        }
    }

    public void updateSlot(String key,
                           String localizedName,
                           List<List<String>> characteristics,
                           String texture) {
        val slotElement = getElementById(key, ProfileSlotElement.class);
        if (slotElement != null) {
            slotElement.setItem(texture)
                    .setLocalizedName(localizedName)
                    .setCharacteristics(characteristics);
        }
    }

}
