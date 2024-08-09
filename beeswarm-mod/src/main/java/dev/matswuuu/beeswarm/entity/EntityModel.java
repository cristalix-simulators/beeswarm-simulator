package dev.matswuuu.beeswarm.entity;

import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.opengl.RenderHelper;
import dev.xdark.clientapi.render.bedrock.BedrockModel;
import dev.xdark.clientapi.render.bedrock.BedrockModelManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.event.tick.PostTransformEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.math.V3;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EntityModel extends AbstractElement<EntityModel> {

    UUID uuid;
    BedrockModel bedrockModel;

    public EntityModel(UUID uuid, BedrockModel bedrockModel) {
        this.uuid = uuid;
        this.bedrockModel = bedrockModel;

        setScale(25);
        setPos(new V3(0, 110, 0));
        registerEvent(PreTransformEvent.class, event -> {
            GlStateManager.enableRescaleNormal();
            RenderHelper.enableStandardItemLighting();
        });
        registerEvent(PostTransformEvent.class, event -> {
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableBlend();
            GlStateManager.enableTexture2D();
            RenderHelper.disableStandardItemLighting();
        });
    }

    public EntityModel(BedrockModel bedrockModel) {
        this(UUID.randomUUID(), bedrockModel);
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        System.out.println(123);
        bedrockModel.render(uuid, (float) partialTicks);
    }

}
