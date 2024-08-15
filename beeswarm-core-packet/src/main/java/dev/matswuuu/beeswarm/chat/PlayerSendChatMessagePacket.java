package dev.matswuuu.beeswarm.chat;

import dev.matswuuu.beeswarm.GamePlayerPacket;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.network.CorePackage;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class PlayerSendChatMessagePacket extends CorePackage {

    UUID playerId;
    String playerName;
    int realmId;
    String message;

}
