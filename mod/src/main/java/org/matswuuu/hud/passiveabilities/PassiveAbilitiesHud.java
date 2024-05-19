package org.matswuuu.hud.passiveabilities;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PassiveAbilitiesHud {

    AbstractElement flex = new Flex(LayoutPriority.HORIZONTAL, 500, 5, 5)
            .setOriginAndAlign(Relative.BOTTOM_LEFT)
            .setPos(new V3(5, -5))
            .setEnabled(false);
    PassiveAbilitiesManager passiveAbilitiesManager;

    public PassiveAbilitiesHud(PassiveAbilitiesManager passiveAbilitiesManager) {
        this.passiveAbilitiesManager = passiveAbilitiesManager;

        Overlay.add(flex);
    }

    public PassiveAbilityContainer add(String name, String localizedName, Collection<String> description, ItemStack texture) {
        if (!flex.isEnabled())
            flex.setEnabled(true);

        val tooltip = TooltipData.builder()
                .title(localizedName)
                .lines(description)
                .build();

        val itemRender = new ItemRender(texture, false, false)
                .setSize(new V3(27, 27))
                .setOriginAndAlign(Relative.CENTER)
                .setTooltip(tooltip);

        val bgRectangle = new CarvedRectangle(2, 0)
                .setSize(new V3(35, 35))
                .setColor(Palette.BLACK.alpha(0.62))
                .addChild(itemRender);

        return new PassiveAbilityContainer(name, texture, bgRectangle);
    }

    public void update() {
        flex.clearChilds();

        val sortedItems = new ArrayList<>(passiveAbilitiesManager.getAbilities().values());
        val comparator = Comparator.comparing(o ->
                ((PassiveAbilityContainer) o).getTexture().getItem().getId());
        sortedItems.sort(comparator);

        for (val i : sortedItems)
            flex.addChild(i.getBgRectangle());
    }

    public void remove(PassiveAbilityContainer container) {
        if (container == null) return;

        flex.removeChild(container.getBgRectangle());

        if (flex.getChilds().isEmpty())
            flex.setEnabled(false);
    }

}
