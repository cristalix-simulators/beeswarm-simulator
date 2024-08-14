package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.GamePlayerPacket;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.network.CorePackage;

import java.util.UUID;

public class BoosterEndPacket extends BoosterPacket {

    public BoosterEndPacket(UUID playerId, String boosterName) {
        super(playerId, boosterName);
    }

}
