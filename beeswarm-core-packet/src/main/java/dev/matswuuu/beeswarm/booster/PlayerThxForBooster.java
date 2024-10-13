package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.GamePlayerPacket;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerThxForBooster extends GamePlayerPacket {

    Collection<String> boosters;

    public PlayerThxForBooster(UUID playerId, String playerName,
                               Collection<String> boosters) {
        super(playerId, playerName);
        this.boosters = boosters;
    }

}
