package dev.matswuuu.beeswarm.settings;

import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.event.mod.ModDisabledEvent;
import dev.matswuuu.sprukkit.mod.event.mod.ModPreInitializedEvent;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.service.logger.LoggingService;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import dev.xdark.clientapi.io.ClientPath;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConfigurationService implements Manager {

    private static final ClientPath CONFIGURATION_PATH = ClientPath.of("beeswarm-settings.json");

    JsonObject json = new JsonObject();

    public ConfigurationService() {
        load();
    }

    private void load() {
        try {
            json = JsonUtils.load(CONFIGURATION_PATH, JsonObject.class, new JsonObject());
        } catch (Exception e) {
            LoggingService.error("Using default configuration file");
            json = new JsonObject();
        }
    }

    private void save() {
        try {
            JsonUtils.save(CONFIGURATION_PATH, json);
        } catch (Exception e) {
            LoggingService.error("Failed to save configuration", e);
        }
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(ModPreInitializedEvent.class, event -> load());
        eventManager.registerEventHandler(ModDisabledEvent.class, event -> save());
    }

}
