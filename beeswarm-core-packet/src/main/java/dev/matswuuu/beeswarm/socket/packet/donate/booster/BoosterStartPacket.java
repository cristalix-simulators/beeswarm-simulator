package dev.matswuuu.beeswarm.socket.packet.donate.booster;

import dev.matswuuu.beeswarm.CorePackageBuilderEnabler;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterStartPacket<T extends BoosterData> extends CorePackageBuilderEnabler {

    T boosterData;

}
