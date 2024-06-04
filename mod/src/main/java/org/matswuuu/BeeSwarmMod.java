package org.matswuuu;

import gg.cristalix.particle.system.ParticleSystem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.ModuleManager;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.Enginex;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeSwarmMod extends JavaMod {

//    boolean guideEnabled;

    @Override
    public void onLoad() {}

    @Override
    public void asyncOnLoad() {
        Enginex.getCustomTooltip().setEnableCustomTooltip(true);
        ParticleSystem.initialize();

        loadTextures();

        val moduleManager = new ModuleManager(this);
        moduleManager.loadModules();
        moduleManager.initializeModules();

//        AdvancedModTransfer.registerChannel("bss:guide", data ->
//                guideEnabled = data.readBoolean());

        new AdvancedModTransfer().send("bss:loaded");
    }

    private void loadTextures() {
        val jsonObject = Enginex.loadJsonFromJar("textures.json");
        val textureManager = Enginex.getTextureManager();

        for (val e : jsonObject.entrySet())
            textureManager.loadTextureFromUrl(e.getValue().getAsString(), e.getKey());
    }

}
