package dev.matswuuu.beeswarm.socket.packet.donate.booster;

import dev.matswuuu.beeswarm.CorePackageBuilderEnabler;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import dev.matswuuu.beeswarm.data.donate.booster.PollenBoosterData;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@AllArgsConstructor
public class BoosterStartPacket extends CorePackageBuilderEnabler {

    String key;
    PollenBoosterData boosterData;

}
