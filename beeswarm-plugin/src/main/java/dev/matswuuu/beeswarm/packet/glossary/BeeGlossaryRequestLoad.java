package dev.matswuuu.beeswarm.packet.glossary;

import dev.matswuuu.sprukkit.library.message.Message;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeGlossaryRequestLoad extends Message {

    String beeName;

    public BeeGlossaryRequestLoad(AdvancedByteBuf byteBuf, Player player,
                                  String beeName) {
        super(byteBuf, player);
        this.beeName = beeName;
    }

}
