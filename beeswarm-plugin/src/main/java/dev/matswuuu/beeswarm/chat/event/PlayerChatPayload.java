package dev.matswuuu.beeswarm.chat.event;

import gg.cristalix.wada.common.world.holder.MetadataHolder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;
import ru.cristalix.core.network.CorePackage;

import java.util.Map;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Jacksonized
@Builder
@Value
@AllArgsConstructor
public class PlayerChatPayload extends CorePackage implements MetadataHolder {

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
