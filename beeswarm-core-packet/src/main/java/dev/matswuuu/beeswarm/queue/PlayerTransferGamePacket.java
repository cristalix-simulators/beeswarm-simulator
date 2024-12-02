package dev.matswuuu.beeswarm.queue;

import dev.matswuuu.beeswarm.CorePackageBuilderEnabler;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerTransferGamePacket extends CorePackageBuilderEnabler {
    
    UUID playerId;

}
