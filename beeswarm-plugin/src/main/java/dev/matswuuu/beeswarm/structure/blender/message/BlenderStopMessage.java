package dev.matswuuu.beeswarm.structure.blender.message;

import dev.matswuuu.sprukkit.message.Message;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderStopMessage extends Message {

    @NotBlank
    String structureName;

    public BlenderStopMessage(Player player, String structureName) {
        super(null, player);
        this.structureName = structureName;
    }

}
