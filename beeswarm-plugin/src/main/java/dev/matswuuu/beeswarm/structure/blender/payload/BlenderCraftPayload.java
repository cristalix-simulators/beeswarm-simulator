package dev.matswuuu.beeswarm.structure.blender.payload;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.message.annotations.BufferPayload;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.validation.annotation.Validated;

@BufferPayload
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlenderCraftPayload {

    @NotBlank
    String structureName;
    @NotBlank
    String itemName;
    @Min(1)
    long amount;

}
