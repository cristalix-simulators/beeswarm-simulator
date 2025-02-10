package dev.matswuuu.beeswarm.mod.service.configuration;

import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.event.mod.ModDisabledEvent;
import dev.matswuuu.sprukkit.mod.event.mod.ModPreInitializedEvent;
import dev.matswuuu.sprukkit.mod.module.Manager;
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

    JsonObject json;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(ModPreInitializedEvent.class,
                event -> json = JsonUtils.load(CONFIGURATION_PATH, JsonObject.class, new JsonObject()));
        eventManager.registerEventHandler(ModDisabledEvent.class,
                event -> JsonUtils.save(CONFIGURATION_PATH, json));
    }

}
