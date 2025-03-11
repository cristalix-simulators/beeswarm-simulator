package dev.matswuuu.beeswarm.service.amulet;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.configuration.amulet.AmuletDefinition;
import dev.matswuuu.beeswarm.configuration.amulet.AmuletProperties;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.handler.amulet.AmuletHandler;
import dev.matswuuu.beeswarm.service.donate.DonateService;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.TransactionCategory;
import ru.cristalix.core.party.BukkitPartyService;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@EnableConfigurationProperties(AmuletProperties.class)
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletService {

    Cache<UUID, Amulet> unconfirmedCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();
    StatService statService;
    DonateService donateService;
    AmuletProperties amuletProperties;
    List<AmuletHandler> handlers;

    private AmuletDefinition getAmuletDefinition(String amuletName) {
        return amuletProperties.getAmuletMap().get(amuletName);
    }

    public Amulet generate(User gamePlayer, String amuletName) {
        var amuletDefinition = getAmuletDefinition(amuletName);

        var totalBuffs = new HashMap<String, Float>();
        for (var generator : handlers) {
                generator.generate(gamePlayer, amuletDefinition)
                    .forEach((key, value) -> totalBuffs.merge(key, value, Float::sum));
        }

        return Amulet.builder()
                .type(amuletDefinition.getType())
                .name(amuletName)
                .stats(totalBuffs)
                .receivedTime(System.currentTimeMillis())
                .build();
    }

    public void equipAmulet(User gamePlayer, Amulet amulet) {
        var oldAmulet = gamePlayer.getAmulets().put(amulet.getType(), amulet);
        if (oldAmulet != null) {
            new StativeUnequippedEvent(gamePlayer, amulet).callEvent();
        }

        new StativeEquippedEvent(gamePlayer, amulet).callEvent();
        I18n.sendTranslatableMessage(gamePlayer, I18N.BEESWARM_AMULET_EQUIP_AMULET, amulet.getLocalizedName());
        ModTransferManager.get().send(ModTransferChannel.AMULET_EQUIP, gamePlayer, amulet);
    }

    public void giveAmulet(User gamePlayer, Amulet amulet) {
        var amuletMap = gamePlayer.getAmulets();
        var type = amulet.getType();

        if (amuletMap.containsKey(type)) {
            var lastAmulet = amuletMap.get(type);
            unconfirmedCache.put(gamePlayer.getId(), amulet);
            ModTransferManager.get().send(ModTransferChannel.AMULET_CONFIRMATION_SCREEN_OPEN, gamePlayer,
                    lastAmulet.getName(),
                    statService.getStats(lastAmulet.getStats()),
                    amulet.getName(),
                    statService.getStats(amulet.getStats())
            );
        } else {
            equipAmulet(gamePlayer, amulet);
        }
    }

    public void giveAmulet(User gamePlayer, String amuletName) {
        var amulet = generate(gamePlayer, amuletName);
        giveAmulet(gamePlayer, amulet);
    }

    public void confirmAmulet(User gamePlayer) {
        var playerId = gamePlayer.getId();
        var amulet = unconfirmedCache.getIfPresent(playerId);
        if (amulet != null) {
            unconfirmedCache.invalidate(playerId);
            equipAmulet(gamePlayer, amulet);
        }
    }

    public void declineAmulet(UUID playerId) {
        unconfirmedCache.invalidate(playerId);
    }

    public int getRestorationPrice(Amulet amulet) {
        var stats = amulet.getStats().values();
        var positive = stats.stream().filter(v -> v > 0).count();
        var negative = stats.size() - positive;
        return (int) (positive * 5 - negative * 2);
    }

    public void openAmuletHistory(User gamePlayer) {
        var amuletMap = gamePlayer.getAmulets();
        var lastAmulets = amuletMap.getLast();
        ModTransferManager.get().send(ModTransferChannel.AMULET_HISTORY_SCREEN_OPEN, gamePlayer, lastAmulets);
    }

    public void restoreAmulet(User gamePlayer, int amuletIndex) {
        var lastAmulets = gamePlayer.getAmulets().getLast();
        if (amuletIndex >= lastAmulets.size()) return;

        var amulet = lastAmulets.get(amuletIndex);
        var invoice = Invoice.builder()
                .price(getRestorationPrice(amulet))
                .category(TransactionCategory.GAME_ITEM)
                .allowBonuses(true)
                .description("amulet-restoration")
                .humanDescription("Восстановление амулета")
                .build();
        donateService.buy(gamePlayer, invoice).thenAccept(_ -> {
            lastAmulets.remove(amuletIndex);
            equipAmulet(gamePlayer, amulet);
        });
    }

    public boolean enhanceAmulet(Amulet amulet, int experience) {
        if (amulet.getRequired() > experience) return false;

        var stats = amulet.getStats();
        stats.replaceAll((_, value) -> value * 1.15F);
        amulet.setLevel(amulet.getLevel() + 1);

        return true;
    }

}
