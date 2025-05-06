package dev.matswuuu.beeswarm.chat.event;

import dev.matswuuu.sprukkit.data.MetadataContainer;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;
import java.util.UUID;

@Jacksonized
@Builder
@Value
@AllArgsConstructor
public class PlayerChatEvent implements MetadataContainer {

    UUID playerId;
    UUID chatId;
    String message;
    Map<String, Object> metadata;

    @Override
    public Map<String, Object> getMetadata() {
        return metadata;
    }

    @Override
    public void putMetadata(String key, Object value) {
        metadata.put(key, value);
    }

}
