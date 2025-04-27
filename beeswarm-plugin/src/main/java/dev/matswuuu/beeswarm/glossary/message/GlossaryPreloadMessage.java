package dev.matswuuu.beeswarm.glossary.message;

import dev.matswuuu.sprukkit.message.Message;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlossaryPreloadMessage extends Message {

    @NotBlank
    String page;

    public GlossaryPreloadMessage(Player player, String page) {
        super(null, player);
        this.page = page;
    }

}
