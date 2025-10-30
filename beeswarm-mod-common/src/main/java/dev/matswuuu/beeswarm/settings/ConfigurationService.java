package dev.matswuuu.beeswarm.settings;

import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.event.mod.ModDisabledEvent;
import dev.matswuuu.sprukkit.mod.event.mod.ModPreInitializedEvent;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import dev.xdark.clientapi.io.ClientPath;
import gg.cristalix.enginex.Enginex;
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

    public static ConfigurationService get() {
        return BeanInjector.getInstance().get(ConfigurationService.class);
    }

    private void load() {
        try {
            json = JsonUtils.load(CONFIGURATION_PATH, JsonObject.class, new JsonObject());
            if (json == null) json = new JsonObject();
        } catch (Exception e) {
            Enginex.log("Using default configuration file");
            json = new JsonObject();
        }
    }

    private void save() {
        try {
            JsonUtils.save(CONFIGURATION_PATH, json);
        } catch (Exception e) {
            Enginex.log("Failed to save configuration file");
            e.printStackTrace();
        }
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(ModPreInitializedEvent.class, event -> load());
        eventManager.registerEventHandler(ModDisabledEvent.class, event -> save());
    }

}
