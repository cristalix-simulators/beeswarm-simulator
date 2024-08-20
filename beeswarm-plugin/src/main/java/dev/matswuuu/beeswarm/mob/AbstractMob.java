package dev.matswuuu.beeswarm.mob;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.beeswarm.mob.enemymob.EntityEnemyMob;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import io.netty.handler.codec.MessageToMessageEncoder;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.springframework.data.annotation.Transient;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.healthdisplay.IHealthDisplayModule;

import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractMob<T extends Entity> {

    UUID uuid = UUID.randomUUID();
    String name;
    String localizedName;
    String description;
    double speed;
    float width;
    float height;

    @JsonIgnore
    @Transient
    @NonFinal
    T entity;

    abstract public T createEntity(Location spawnLocation);

    public String getOriginalName() {
        return name;
    }

    public String getName() {
        return name.contains("%") ? name.substring(0, name.length() - 2) : name;
    }

}
