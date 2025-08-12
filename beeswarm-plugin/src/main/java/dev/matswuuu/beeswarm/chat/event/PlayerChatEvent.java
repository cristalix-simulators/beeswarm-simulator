package dev.matswuuu.beeswarm.chat.event;

import gg.cristalix.wada.common.world.holder.MetadataHolder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;
import net.md_5.bungee.chat.BaseComponentSerializer;

import java.util.Map;
import java.util.UUID;

@Jacksonized
@Builder
@Value
@AllArgsConstructor
public class PlayerChatEvent implements MetadataHolder {

    UUID playerId;
    UUID chatId;
    String message;
    Map<String, Object> metadata;

    String json;

    @Override
    public Map<String, Object> getMetadata() {
        return metadata;
    }

    @Override
    public void putMetadata(String key, Object value) {
        metadata.put(key, value);
    }

}
