package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.GamePlayerPacket;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.network.CorePackage;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BonusForBoosterInitiatorPacket extends GamePlayerPacket {

    UUID thankedPlayer;
    long honey;

    public BonusForBoosterInitiatorPacket(UUID playerId, UUID thankedPlayer, long honey) {
        super(playerId);
        this.thankedPlayer = thankedPlayer;
        this.honey = honey;
    }

}
