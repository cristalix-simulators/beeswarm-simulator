package dev.matswuuu.beeswarm.message.donate;

import dev.matswuuu.sprukkit.message.Message;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GamePlayerDonateBuyPacket extends Message {

    @NotBlank
    String keyName;
    @Min(1)
    int amount;

    public GamePlayerDonateBuyPacket(Player player, String keyName, int amount) {
        super(null, player);
        this.keyName = keyName;
        this.amount = amount;
    }

}
