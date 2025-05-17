package dev.matswuuu.beeswarm.perk;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.PlayerData;
import dev.matswuuu.beeswarm.perk.configuration.PerkConfiguration;
import dev.matswuuu.beeswarm.perk.configuration.PerkProperties;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.DefaultHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PerkService {

    BeeSwarmGamePlayerService playerService;
    PerkConfiguration perkConfiguration;

    @Nullable
    public PerkProperties getPerkProperties(String perkName) {
        return perkConfiguration.getPerks().stream()
                .filter(perkProperties -> perkProperties.name().equals(perkName))
                .findFirst()
                .orElse(null);
    }

    public void addPerk(User gamePlayer, String perkName) {
        Objects.requireNonNull(getPerkProperties(perkName), "Perk '%s' not found".formatted(perkName));

        var purchasedDonateItems = gamePlayer.getPurchasedDonateItems();
        if (purchasedDonateItems.contains(perkName)) return;

        var perks = gamePlayer.getSubscriptions();
        var perk = new Perk(perkName);
        perks.put(perkName, perk);
        purchasedDonateItems.add(perkName);
    }

    public void updatePerks(User gamePlayer) {
        playerService.updatePlayerData(gamePlayer, PlayerData.PERKS);
    }

}
