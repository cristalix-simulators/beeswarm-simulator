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
import ru.cristalix.enginex.element.ItemRender3d;
import ru.cristalix.enginex.element.Model3D;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeSwarmMod extends JavaMod {

    boolean guideEnabled;

    @Override
    public void onLoad() {
        Enginex.getClientApi().modelManager().getModel().
    }

    @Override
    public void asyncOnLoad() {
        ParticleSystem.initialize();

        val moduleManager = new ModuleManager();
        moduleManager.loadModules();
        moduleManager.initializeModules();

        AdvancedModTransfer.registerChannel("bss:guide", data ->
                guideEnabled = data.readBoolean());

        new AdvancedModTransfer().send("bss:loaded");
    }

}
