package dev.matswuuu.beeswarm.mob;

import dev.matswuuu.beeswarm.Mob;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.springframework.data.annotation.Transient;

import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractMob {

    UUID uuid = UUID.randomUUID();
    String name;
    String localizedName;
    String description;
    double speed;
    float width;
    float height;

    @Transient
    @NonFinal
    Entity entity;

    public void spawn(Collection<User> users, Location location) {
        var nmsWorld = ((CraftWorld) location.getWorld()).world;

//        entity = new Mob(nmsWorld);
        entity = new Mob(location.getWorld());
        entity.setLocation(location.getX(), location.getY(), location.getZ(),
                location.getYaw(), location.getPitch());

        nmsWorld.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);

        for (var user : users) {
            var connection = PlayerUtil.getConnection(user);
            var pipeline = connection.networkManager.channel.pipeline();
            pipeline.addAfter("encoder", "entity_" + new Random().nextInt(1_000_000), new MessageToMessageEncoder<Packet<?>>() {

                @Override
                public void encode(ChannelHandlerContext channelHandlerContext, Packet<?> packet, List<Object> list) {
                    System.out.println(packet.getClass().getName());;
                    list.add(packet);
                }

            });
        }
    }

}
