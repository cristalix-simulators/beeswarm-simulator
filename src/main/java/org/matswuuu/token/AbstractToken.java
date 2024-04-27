package org.matswuuu.token;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.utils.Utils;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractToken {

    String name;
    ItemStack texture;

    protected AbstractToken(String name) {
        this.name = name;
        this.texture = Utils.getTexturedItemStack(name);
    }

}
