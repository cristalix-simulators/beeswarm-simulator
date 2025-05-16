package dev.matswuuu.beeswarm.donate;

import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.Currency;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.invoice.IInvoiceService;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

@Configuration
public class BeeSwarmDonateConfiguration {

    @Bean
    public Function<UUID, CompletableFuture<BalanceData>> balanceProvider(IInvoiceService invoiceService) {
        return playerId -> invoiceService.getBalanceData(playerId).thenApply(balanceData -> {
            var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
            var player = gamePlayer.getPlayer();
            var purchasedItems = gamePlayer.getPurchasedDonateItems();
            var crystals = player.hasPermission(DonateService.BYPASS_PERMISSION) ? 1_000_000 : balanceData.getCrystals();
            return new BalanceData()
                    .setBalance(Currency.CRYSTALS.getKey(), crystals)
                    .setBalance(Currency.COINS.getKey(), balanceData.getCoins())
                    .setPurchasedItems(purchasedItems);
        });
    }

}
