package dev.matswuuu.beeswarm.socket.packet.donate.booster;

import dev.matswuuu.beeswarm.CorePackageBuilderEnabler;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterEndPacket extends CorePackageBuilderEnabler {

    String boosterName;

}
