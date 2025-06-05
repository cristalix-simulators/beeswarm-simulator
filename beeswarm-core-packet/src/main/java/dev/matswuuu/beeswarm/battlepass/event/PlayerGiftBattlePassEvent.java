package dev.matswuuu.beeswarm.battlepass.event;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@Jacksonized
@SuperBuilder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerGiftBattlePassEvent {

    String giverName;
    UUID target;

    @NonFinal
    boolean given;

}
