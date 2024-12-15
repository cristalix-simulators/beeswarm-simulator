package dev.matswuuu.beeswarm.socket.packet.donate.booster;

import dev.matswuuu.beeswarm.CorePackageBuilderEnabler;
import dev.matswuuu.beeswarm.data.donate.booster.StatBoosterData;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@AllArgsConstructor
public class BoosterStartPacket extends CorePackageBuilderEnabler {

    String key;
    StatBoosterData boosterData;

}
