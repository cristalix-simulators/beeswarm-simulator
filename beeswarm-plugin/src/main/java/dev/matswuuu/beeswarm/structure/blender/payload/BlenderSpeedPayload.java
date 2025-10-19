package dev.matswuuu.beeswarm.structure.blender.payload;

import dev.matswuuu.sprukkit.message.annotations.BufferPayload;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@BufferPayload
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlenderSpeedPayload {

    @NotBlank
    String structureName;

}
