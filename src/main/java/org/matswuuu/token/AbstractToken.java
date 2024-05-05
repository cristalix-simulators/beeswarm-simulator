package org.matswuuu.token;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.utils.Utils;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractToken {

    UUID uuid = UUID.randomUUID();
    long timeCreated = System.currentTimeMillis();
    long expireAfter;
    String name;
    ItemStack texture;

    protected AbstractToken(String name, long expireAfter, TimeUnit unit) {
        this.name = name;
        this.texture = Utils.getTexturedItemStack(name);
        this.expireAfter = unit.toMillis(expireAfter);
    }

}
