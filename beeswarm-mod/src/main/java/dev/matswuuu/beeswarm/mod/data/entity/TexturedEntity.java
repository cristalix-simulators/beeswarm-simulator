package dev.matswuuu.beeswarm.mod.data.entity;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TexturedEntity implements ClientEntity {

    Entity entity;

    public TexturedEntity(Entity entity) {
        this.entity = entity;

        val nbt = entity.getCustomNbt();
        val texture = ResourceLocation.of(nbt.getString("bss-texture"));
        entity.setRenderTexture(texture);
    }

    @Override
    public void remove() {

    }

}
