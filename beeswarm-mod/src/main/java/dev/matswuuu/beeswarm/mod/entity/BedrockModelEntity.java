package dev.matswuuu.beeswarm.mod.entity;

import dev.xdark.clientapi.render.bedrock.BedrockModel;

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
