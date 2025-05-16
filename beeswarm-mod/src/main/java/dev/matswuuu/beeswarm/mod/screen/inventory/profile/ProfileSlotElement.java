package dev.matswuuu.beeswarm.mod.screen.inventory.profile;

import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProfileSlotElement extends Button {

    ItemRender itemRender;

    @NonFinal
    ItemTooltip tooltip;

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
            if (tooltip != null && isHover) {
                tooltip.updateTooltipPosition(GLUtils.getMousePos());
            }
        });
    }

    public ProfileSlotElement setItem(ItemStack item) {
        itemRender.setItem(item);
        return this;
    }

}
