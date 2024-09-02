package dev.matswuuu.beeswarm.sound;

import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.Packet;
import net.minecraft.server.v1_12_R1.PacketPlayOutNamedSoundEffect;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.Set;

@ConfigurationProperties("sound")
@Component
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SoundManager {

    Set<String> disable;

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var rand = new Random();
        var connection = PlayerUtil.getConnection(event.getPlayer());
        var pipeline = connection.networkManager.channel.pipeline();
        pipeline.addAfter("encoder", "entity_" + rand.nextInt(1_000_000), new MessageToMessageEncoder<Packet<?>>() {

            @Override
            public void encode(ChannelHandlerContext channelHandlerContext, Packet<?> packet, List<Object> list) {
                if (packet instanceof PacketPlayOutNamedSoundEffect packetPlayOutNamedSoundEffect) {
                    var name = packetPlayOutNamedSoundEffect.a.b.b;
                    if (disable.contains(name)) packetPlayOutNamedSoundEffect.f = 0;
                }
                list.add(packet);
            }

        });
    }

}
