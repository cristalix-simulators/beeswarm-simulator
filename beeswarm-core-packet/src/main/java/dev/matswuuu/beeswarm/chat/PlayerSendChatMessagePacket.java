package dev.matswuuu.beeswarm.chat;

import dev.matswuuu.beeswarm.GamePlayerPacket;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.network.CorePackage;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerSendChatMessagePacket extends GamePlayerPacket {

    String message;

    public PlayerSendChatMessagePacket(UUID playerId, String message) {
        super(playerId);
        this.message = message;
    }

}
