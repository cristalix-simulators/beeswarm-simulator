package dev.matswuuu.beeswarm.mod.screen.inventory.profile;

import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.beeswarm.mod.data.item.equipment.EquipmentItem;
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
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.gl.GLUtils;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerProfileElement extends Container {

    Map<EntityEquipmentSlot, String> equipment = new HashMap<>();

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

    private VerticalLayout getLayout(String... ids) {
        val layout = new VerticalLayout(14);
        for (val id : ids) {
            val itemElement = new ProfileSlotElement(id);
            layout.addChild(itemElement);
        }
        return layout;
    }

    public void updateSlot(String id, ItemStack itemStack, AbstractItem item) {
        val slotElement = getElementById(id, ProfileSlotElement.class);
        val tooltip = new ItemTooltip(
                item.getName(), item.getCharacteristics(), item.getDescription());
        slotElement.setItem(itemStack).setTooltip(tooltip);
    }

    public void updateSlot(EntityEquipmentSlot slot) {
        val itemStack = Enginex.getPlayer().getItemStackFromSlot(slot);
        val itemName = itemStack.getTagCompound().getString("beeswarm");
        if (equipment.getOrDefault(slot, "").equals(itemName)) return;

        val itemService = BeanInjector.getInstance().get(ItemService.class);
        val item = itemService.getItemMap().get(itemName);
        if (item != null) {
            updateSlot(slot.getName(), itemStack, item);
            equipment.put(slot, itemName);
        }
    }

}
