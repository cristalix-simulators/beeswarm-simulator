package dev.matswuuu.beeswarm.mod.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.settings.option.DropDownSettingsOption;
import dev.matswuuu.beeswarm.mod.settings.option.SettingsOption;
import dev.matswuuu.beeswarm.mod.settings.option.ToggleSettingsOption;
import dev.matswuuu.beeswarm.settings.ConfigurationService;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import dev.xdark.clientapi.event.network.PluginMessage;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.selector.Toggle;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SettingsServiceImpl implements Manager, SettingsService {

    @Getter
    Map<String, SettingsOption> options = new LinkedHashMap<>();
    ConfigurationService configurationService;

    @NonFinal
    JsonObject settingsValuesJson = new JsonObject();

    private void registerOption(SettingsOption option) {
        options.put(option.getName(), option);
    }
    
    private void createOptions() {
        val particlesNames = Arrays.asList(
                I18N.BEESWARM_MOD_SETTINGS_PARTICLES_ALL,
                I18N.BEESWARM_MOD_SETTINGS_PARTICLES_LESS,
                I18N.BEESWARM_MOD_SETTINGS_PARTICLES_NO
        );

        val options = Arrays.asList(
                new ToggleSettingsOption(Settings.HIDE_PLAYERS, Toggle.Status.OFF),
                new ToggleSettingsOption(Settings.HIDE_AMULETS, Toggle.Status.OFF),
                new ToggleSettingsOption(Settings.HIDE_BEES, Toggle.Status.OFF),
                new ToggleSettingsOption(Settings.SHOW_FULL_NUMBERS, Toggle.Status.OFF),
                new ToggleSettingsOption(Settings.SHOW_BEES_LEVEL, Toggle.Status.ON),
//                new ToggleSettingsOption(Settings.MERGE_CHATS, Toggle.Status.ON),
                new ToggleSettingsOption(Settings.HIDE_ADVICES, Toggle.Status.ON),

                new ToggleSettingsOption(Settings.ENABLE_CURSOR_MESSAGE, Toggle.Status.ON),
                new ToggleSettingsOption(Settings.ENABLE_REWARD_SCREEN, Toggle.Status.ON),
                new ToggleSettingsOption(Settings.ENABLE_POLLEN_TEXT, Toggle.Status.ON),
                new ToggleSettingsOption(Settings.ENABLE_MOB_DAMAGE_TEXT, Toggle.Status.ON),
                new ToggleSettingsOption(Settings.ENABLE_TOKEN_COLLECT_ANIMATION, Toggle.Status.ON),
                new ToggleSettingsOption(Settings.ENABLE_OPEN_AND_CLOSE_SCREEN_ANIMATIONS, Toggle.Status.ON),

                new DropDownSettingsOption(Settings.GUMDROPS_PARTICLES, particlesNames),
                new DropDownSettingsOption(Settings.SPRINKLER_PARTICLES, particlesNames),
                new DropDownSettingsOption(Settings.FIELD_BOOST_PARTICLES, particlesNames),
                new DropDownSettingsOption(Settings.SEASON_PARTICLES, particlesNames),
                new DropDownSettingsOption(Settings.BOMB_PARTICLES, particlesNames)
        );

        for (val option : options) {
            registerOption(option);
        }
    }

    private void loadSettingsValues() {
        val configurationJson = configurationService.getJson();

        if (!configurationJson.has("settings")) {
            configurationJson.add("settings", new JsonObject());
        }

        settingsValuesJson = configurationJson.getAsJsonObject("settings");
        for (val e : settingsValuesJson.entrySet()) {
            val option = options.get(e.getKey());
            if (option != null) {
                option.setValue(e.getValue());
            }
        }
    }

    private void syncSettings() {
        val byteBuf = new AdvancedByteBuf();
        for (val e : options.entrySet()) {
            val v = e.getValue().getValue();
            byteBuf.writeString(e.getKey())
                    .writeInt(Settings.getSettingsType(v.getClass()))
                    .writeString(JsonUtils.GSON.toJson(v));
        }
        PluginMessage.BUS.fire(new PluginMessage() {
            public String getChannel() {
                return MessageChannel.SETTINGS_SYNC;
            }

            public ByteBuf getData() {
                return Unpooled.copiedBuffer(byteBuf);
            }
        });
//        ModTransferManager.get().sendToMod(MessageChannel.SETTINGS_SYNC, byteBuf);
    }

    @Override
    public void initialize() {
        createOptions();
        loadSettingsValues();

        Enginex.getTimerManager().every(5, self -> syncSettings());
    }

    @Override
    public void disable() {
        for (val option : options.values()) {
            settingsValuesJson.add(option.getName(), option.getValue());
        }
    }

    public JsonPrimitive getValue(String key) {
        return settingsValuesJson.has(key) ?
                settingsValuesJson.getAsJsonPrimitive(key) : null;
    }

    public void setValue(String key, JsonElement value) {
        settingsValuesJson.add(key, value);
        syncSettings();
    }

    @Override
    public boolean getBoolean(String key) {
        val value = getValue(key);
        return value != null && value.getAsBoolean();
    }

    @Override
    public int getInt(String key) {
        val value = getValue(key);
        return value == null ? 0 : value.getAsInt();
    }

}
