package dev.matswuuu.beeswarm.socket.packet.donate;

import dev.matswuuu.beeswarm.CorePackageBuilderEnabler;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.UUID;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GamePlayerBuyDonatePacket extends CorePackageBuilderEnabler {

    UUID playerId;
    String donateKey;
    int amount;
    TransactionCategory category;

}
