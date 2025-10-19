package dev.matswuuu.beeswarm.item.inventory.profile;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
import java.util.List;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProfileSlotElement extends Button {

    final Image itemImage;

    String localizedName = "";
    List<List<String>> characteristics = Collections.emptyList();
    String description = "";

    public ProfileSlotElement() {
        this.itemImage = new Image()
                .setSize(new V3(42, 42))
                .setOriginAndAlign(Relative.CENTER);

        setButtonColor(ButtonColor.GREY_62);
        setSize(new V3(56, 56));
        addChild(itemImage);
    }

    public ProfileSlotElement(String id) {
        this();

        setId(id);
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                ItemTooltip._update(localizedName, characteristics, description);
            }
        });
    }

    public ProfileSlotElement(EquipmentKey equipmentKey, EquipmentModal equipmentModal) {
        this();

        setId(equipmentKey.name());
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                ItemTooltip._update(localizedName, characteristics,
                        I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_CHANGE_EQUIPMENT);
            }
        });
        registerEvent(ButtonLeftActionEvent.class, event -> equipmentModal.open(equipmentKey));
    }

    public ProfileSlotElement setItem(String texture) {
        ImageUtil.setTexture(itemImage, texture);
        return this;
    }

}
