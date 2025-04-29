package dev.matswuuu.beeswarm.message.glossary;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeGlossaryRequestLoad extends Message {

    @NotBlank
    String beeName;

    public BeeGlossaryRequestLoad(AdvancedByteBuf byteBuf, Player player,
                                  String beeName) {
        super(byteBuf, player);
        this.beeName = beeName;
    }

}
