package dev.matswuuu.beeswarm.packets.booster;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.network.CorePackage;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerStartBoosterPacket extends CorePackage {

    UUID playerId;
    String boosterName;

}
