package dev.matswuuu.beeswarm.service.event;

import dev.matswuuu.beeswarm.socket.packet.donate.GamePlayerBuyDonatePacket;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEvent;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GamePlayerBuyDonateEvent extends ApplicationEvent {

    String donateKey;
    int amount;
    TransactionCategory category;

    public GamePlayerBuyDonateEvent(UUID playerId, String donateKey,
                                    int amount, TransactionCategory category) {
        super(playerId);
        this.donateKey = donateKey;
        this.amount = amount;
        this.category = category;
    }

    public UUID getPlayerId() {
        return (UUID) source;
    }

    public static GamePlayerBuyDonateEvent fromPacket(GamePlayerBuyDonatePacket packet) {
        return new GamePlayerBuyDonateEvent(
                packet.getPlayerId(),
                packet.getDonateKey(),
                packet.getAmount(),
                packet.getCategory()
        );
    }

}
