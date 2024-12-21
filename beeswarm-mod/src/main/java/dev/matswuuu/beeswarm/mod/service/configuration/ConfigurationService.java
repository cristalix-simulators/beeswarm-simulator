package dev.matswuuu.beeswarm.mod.service.configuration;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.event.mod.ModDisabledEvent;
import dev.matswuuu.sprukkit.mod.event.mod.ModPreInitializedEvent;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.utils.JsonUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConfigurationService implements Manager {

    private static final Path CONFIGURATION_PATH = Paths.get("beeswarm-settings.json");

    JsonObject json;

    private void loadJson() {
        try {
            json = JsonUtils.loadFromPath(CONFIGURATION_PATH);
            if (json == null) json = new JsonObject();
        } catch (Exception e) {
            json = new JsonObject();
            e.printStackTrace();
        }
    }

    private void saveJson() {
        try {
            if (!Files.exists(CONFIGURATION_PATH)) Files.createFile(CONFIGURATION_PATH);
            val stringJson = new Gson().toJson(json);
            Files.write(CONFIGURATION_PATH, stringJson.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(ModPreInitializedEvent.class, event -> loadJson());
        eventManager.registerEventHandler(ModDisabledEvent.class, event -> saveJson());
    }

}
