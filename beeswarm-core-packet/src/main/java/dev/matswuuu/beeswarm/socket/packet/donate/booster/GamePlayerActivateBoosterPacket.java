package dev.matswuuu.beeswarm.socket.packet.donate.booster;

import dev.matswuuu.beeswarm.CorePackageBuilderEnabler;
import dev.matswuuu.beeswarm.GamePlayerPacket;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GamePlayerActivateBoosterPacket extends GamePlayerPacket {

    String boosterName;

    public GamePlayerActivateBoosterPacket(UUID playerId, String boosterName) {
        super(playerId);
        this.boosterName = boosterName;
    }

}
