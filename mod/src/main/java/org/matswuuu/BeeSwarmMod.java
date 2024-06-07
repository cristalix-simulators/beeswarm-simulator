package org.matswuuu;

import com.google.gson.JsonParser;
import gg.cristalix.particle.system.ParticleSystem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.ModuleManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.TextureUtil;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Objects;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeSwarmMod extends JavaMod {

//    boolean guideEnabled;

    @Override
    public void onLoad() {
        loadTextures();
    }

    @Override
    public void asyncOnLoad() {
        Enginex.getCustomTooltip().setEnableCustomTooltip(true);
        ParticleSystem.initialize();

        val moduleManager = new ModuleManager(this);
        moduleManager.loadModules();
        moduleManager.initializeModules();

//        AdvancedModTransfer.registerChannel("bss:guide", data ->
//                guideEnabled = data.readBoolean());

        new AdvancedModTransfer().send("bss:loaded");
    }

    private void loadTextures() {
        val stream = JavaMod.class.getResourceAsStream("/textures.json");
        Objects.requireNonNull(stream, "Missing textures.json");

        val content = new BufferedReader(new InputStreamReader(stream))
                .lines().collect(Collectors.joining("\n"));
        val array = JsonParser.parseString(content).getAsJsonArray();
        for (val j : array)
            TextureUtil.loadTextures(j);
    }

}
