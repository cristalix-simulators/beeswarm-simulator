package org.matswuuu;

import gg.cristalix.particle.system.ParticleSystem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.ModuleManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.line.Line;
import org.matswuuu.utils.line.LineDrawer;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeSwarmMod extends JavaMod {

    boolean guideEnabled;

    @Override
    public void onLoad() {}

    @Override
    public void asyncOnLoad() {
        ParticleSystem.initialize();

        val moduleManager = new ModuleManager(this);
        moduleManager.loadModules();
        moduleManager.initializeModules();

        AdvancedModTransfer.registerChannel("bss:guide", data ->
                guideEnabled = data.readBoolean());

        new AdvancedModTransfer().send("bss:loaded");
    }

}
