package dev.matswuuu.beeswarm.entity.token;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractToken {

    @Builder.Default
    UUID id = UUID.randomUUID();
    long expireAfter;
    String name;
    @JsonIgnore
    ItemStack itemTexture;

    @Builder.Default
    Set<UUID> intersected = new HashSet<>();

    @Builder.Default
    @NonFinal
    long timeCreated = System.currentTimeMillis();
    @NonFinal
    Location location;

    public boolean canCollect() {
        return true;
    }

    public static abstract class AbstractTokenBuilder<C extends AbstractToken, B extends AbstractTokenBuilder<C, B>> {

        public B name(String name) {
            this.name = name;
            this.itemTexture = Utils.getTexturedItemStack(name);
            return self();
        }

    }

}
