package dev.matswuuu.beeswarm.entity.token;

import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractToken {

    UUID id = UUID.randomUUID();
    long expireAfter;
    String name;
    ItemStack itemTexture;

    Set<UUID> intersected = new HashSet<>();

    @NonFinal
    long timeCreated = System.currentTimeMillis();
    @NonFinal
    Location location;

    protected AbstractToken(String name, long expireAfter, TimeUnit unit) {
        this.name = name;
        this.itemTexture = Utils.getTexturedItemStack(name);
        this.expireAfter = unit.toMillis(expireAfter);
    }

}
