package dev.matswuuu.beeswarm.token;

import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractToken extends WorldObject {

    UUID uuid = UUID.randomUUID();
    long expireAfter;
    String name;
    ItemStack texture;

    @Setter
    @NonFinal
    long timeCreated = System.currentTimeMillis();

    protected AbstractToken(String name, long expireAfter, TimeUnit unit) {
        this.name = name;
        this.texture = Utils.getTexturedItemStack(name);
        this.expireAfter = unit.toMillis(expireAfter);
    }

}
