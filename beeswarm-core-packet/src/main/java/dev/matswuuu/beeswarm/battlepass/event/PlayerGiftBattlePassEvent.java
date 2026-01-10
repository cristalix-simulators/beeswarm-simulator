package dev.matswuuu.beeswarm.battlepass.event;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import ru.cristalix.core.network.CorePackage;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerGiftBattlePassEvent extends CorePackage {

    String giverName;
    UUID target;

    @NonFinal
    boolean given;

}
