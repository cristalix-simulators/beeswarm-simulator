package dev.matswuuu.beeswarm.mod.element.hud.passiveability;

import dev.matswuuu.beeswarm.mod.element.AbstractTooltip;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PassiveAbility extends CarvedRectangle {

    String name;
    int itemId;

    public PassiveAbility(String name, int itemId, String localizedName,
                          List<String> characteristics) {
        super(2);
        this.name = name;
        this.itemId = itemId;

        val image = new Image(name)
                .setSize(new V3(24, 24))
                .setOriginAndAlign(Relative.CENTER)
                .setInteractive(false);

        setInteractive(true);
        setSize(new V3(32, 32));
        setColor(Palette.BLACK.alpha(0.62));
        setOutlineColor(Palette.GREY.alpha(0.28));
        addChild(image);

        val tooltip = new ItemTooltip(localizedName, characteristics, "")
                .setRenderState(AbstractTooltip.RenderState.ALWAYS);
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover()) tooltip.render();
        });
    }

}
