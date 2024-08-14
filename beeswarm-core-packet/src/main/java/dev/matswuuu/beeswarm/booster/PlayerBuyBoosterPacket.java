package dev.matswuuu.beeswarm.booster;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.network.CorePackage;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerBuyBoosterPacket extends BoosterPacket {

    long duration;

    public PlayerBuyBoosterPacket(UUID playerId, String boosterName, long duration) {
        super(playerId, boosterName);
        this.duration = duration;
    }

}
