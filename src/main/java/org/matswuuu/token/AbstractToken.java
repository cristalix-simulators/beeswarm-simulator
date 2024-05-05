package org.matswuuu.token;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.utils.Utils;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractToken {

    UUID uuid = UUID.randomUUID();
    long timeCreated = System.currentTimeMillis();
    String name;
    ItemStack texture;

    protected AbstractToken(String name) {
        this.name = name;
        this.texture = Utils.getTexturedItemStack(name);
    }

}
