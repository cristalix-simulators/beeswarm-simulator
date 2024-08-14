package dev.matswuuu.beeswarm.booster;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.network.CorePackage;

import java.util.UUID;

public class BoosterStartPacket extends BoosterPacket {

    public BoosterStartPacket(UUID playerId, String boosterName) {
        super(playerId, boosterName);
    }

}
