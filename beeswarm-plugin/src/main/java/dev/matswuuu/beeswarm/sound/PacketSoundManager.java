package dev.matswuuu.beeswarm.sound;

import dev.matswuuu.sprukkit.library.event.packet.AsyncGamePlayerSendPacketEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PacketPlayOutNamedSoundEffect;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Set;

@ConfigurationProperties("sound")
@Component
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PacketSoundManager {

    Set<String> disable;

    @GenericEventHandler
    public void onEvent(AsyncGamePlayerSendPacketEvent<PacketPlayOutNamedSoundEffect> event) {
        var packet = event.getPacket();
        var name = packet.a.b.b;
        if (disable.contains(name)) packet.f = 0;
    }

}
