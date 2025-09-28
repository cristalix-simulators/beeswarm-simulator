package dev.matswuuu.beeswarm.ald.inventory.profile;

import dev.matswuuu.beeswarm.ald.inventory.ItemTooltip;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.Collections;
import java.util.List;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProfileSlotElement extends Button {

    final ItemRender itemRender;

    String localizedName = "";
    List<List<String>> characteristics = Collections.emptyList();
    String description = "";

    public ProfileSlotElement(String id) {
        itemRender = new ItemRender()
                .setSize(new V3(56, 56))
                .setOriginAndAlign(Relative.CENTER);

        setId(id);
        setButtonColor(ButtonColor.GREY_62);
        setSize(new V3(70, 70));
        addChild(itemRender);

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                ItemTooltip._update(localizedName, characteristics, description);
            }
        });
    }

    public ProfileSlotElement setItem(ItemStack item) {
        itemRender.setItem(item);
        return this;
    }

}
