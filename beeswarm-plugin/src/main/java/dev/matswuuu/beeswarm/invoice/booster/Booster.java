package dev.matswuuu.beeswarm.invoice.booster;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

import java.util.UUID;

public record Booster(UUID initiator,
                      String initiatorName,
                      String name,
                      ru.cristalix.wada.module.booster.Booster booster) {

    public void send(Player player) {
        booster.send(player);
    }

    public boolean thxPlayer(UUID playerId) {
        return booster.thxPlayer(playerId);
    }

}
