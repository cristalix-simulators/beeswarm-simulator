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
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@ConfigurationProperties("sound")
@Component
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PacketSoundManager {

    Set<String> disable;

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var connection = PlayerUtil.getConnection(event.getPlayer());
        var pipeline = connection.networkManager.channel.pipeline();
        pipeline.addAfter("encoder", "entity_" + RandomUtils.nextInt(0, 1_000_000), new MessageToMessageEncoder<Packet<?>>() {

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
