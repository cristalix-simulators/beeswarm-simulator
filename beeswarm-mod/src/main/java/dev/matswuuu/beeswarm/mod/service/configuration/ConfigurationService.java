package dev.matswuuu.beeswarm.mod.service.configuration;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.event.mod.ModDisabledEvent;
import dev.matswuuu.sprukkit.mod.event.mod.ModPreInitializedEvent;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import dev.xdark.clientapi.io.ClientPath;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.checkerframework.checker.units.qual.C;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConfigurationService implements Manager {

    private static final ClientPath CONFIGURATION_PATH = ClientPath.of("beeswarm-settings.json");

    JsonObject json;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(ModPreInitializedEvent.class,
                event -> json = JsonUtils.load(CONFIGURATION_PATH, JsonObject.class, new JsonObject()));
        eventManager.registerEventHandler(ModDisabledEvent.class,
                event -> JsonUtils.save(CONFIGURATION_PATH, json));
    }

}
