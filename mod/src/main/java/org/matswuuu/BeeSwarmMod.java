package org.matswuuu;

import dev.xdark.clientapi.math.AxisAlignedBB;
import gg.cristalix.particle.system.ParticleSystem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.ModuleManager;
import org.matswuuu.structure.blender.BlenderCraft;
import org.matswuuu.structure.blender.BlenderStart;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.AxisAlignedBBDrawer;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.Enginex;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeSwarmMod extends JavaMod {

    boolean guideEnabled;

    @Override
    public void onLoad() {
    }

    @Override
    public void asyncOnLoad() {
        ParticleSystem.initialize();

        val moduleManager = new ModuleManager();
        moduleManager.loadModules();
        moduleManager.initializeModules();

        AdvancedModTransfer.registerChannel("bss:blender_start", BlenderStart::new);
        AdvancedModTransfer.registerChannel("bss:blender_craft", BlenderCraft::new);

        AdvancedModTransfer.registerChannel("bss:guide", data ->
                guideEnabled = data.readBoolean());

        new AdvancedModTransfer().send("bss:loaded");
    }

}
