package org.matswuuu.hud.passiveabilities;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public class PassiveAbilityContainer {

    String name;
    ItemStack texture;
    CarvedRectangle bgRectangle;

}