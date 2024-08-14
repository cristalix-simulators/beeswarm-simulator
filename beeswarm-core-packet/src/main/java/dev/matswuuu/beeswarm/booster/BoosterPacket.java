package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.GamePlayerPacket;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class BoosterPacket extends GamePlayerPacket {

    String boosterName;

    public BoosterPacket(UUID playerId, String boosterName) {
        super(playerId);
        this.boosterName = boosterName;
    }

}
