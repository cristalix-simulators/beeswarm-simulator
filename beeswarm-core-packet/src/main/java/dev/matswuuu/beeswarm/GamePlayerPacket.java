package dev.matswuuu.beeswarm;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.cristalix.core.network.CorePackage;

import java.util.UUID;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@AllArgsConstructor
public class GamePlayerPacket extends CorePackageBuilderEnabler {

    UUID playerId;
    String playerName;

    public GamePlayerPacket(UUID playerId) {
        this(playerId, null);
    }

}
