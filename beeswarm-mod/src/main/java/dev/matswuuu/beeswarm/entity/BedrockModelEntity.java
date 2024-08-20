package dev.matswuuu.beeswarm.entity;

import dev.xdark.clientapi.render.bedrock.BedrockModel;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.SneakyThrows;
import lombok.var;
import ru.cristalix.enginex.Enginex;

public interface BedrockModelEntity {

//    @SneakyThrows
//    public T setModel(String resourceLocation) {
//        var bedrockModelManager = Enginex.getClientApi().bedrockModelManager();
//        model = bedrockModelManager.parse(ResourceLocation.of(resourceLocation));
//        return genericThis;
//    }

    default BedrockModel getBedrockModel() {
        return null;
    }

    default void render(double partialTicks) {

    }


}
