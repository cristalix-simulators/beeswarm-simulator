package dev.matswuuu.beeswarm.settings.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsServiceImpl;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import dev.xdark.clientapi.event.network.PluginMessage;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SettingsValueUpdateMessageListener implements MessageListener<AdvancedByteBuf> {

    SettingsServiceImpl settingsService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.SETTINGS_SYNC;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        while (object.isReadable()) {
            val key = object.readString();
            val jsonClass = Settings.getSettingJson(object.readInt());
            val json = JsonUtils.GSON.fromJson(object.readString(), jsonClass);
            settingsService.updateValue(key, json);
        }
    }

}
