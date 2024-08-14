package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.GamePlayerPacket;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.core.network.CorePackage;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerThxForBoosterPacket extends GamePlayerPacket {

    // players names who bought boosters and bonus amount of honey for thanked
    Map<String, Long> honey = new HashMap<>();
    // players who bought boosters and bonus amount of honey from thanked
    Map<UUID, Long> players = new HashMap<>();

    public PlayerThxForBoosterPacket(UUID playerId) {
        super(playerId);
    }
}
