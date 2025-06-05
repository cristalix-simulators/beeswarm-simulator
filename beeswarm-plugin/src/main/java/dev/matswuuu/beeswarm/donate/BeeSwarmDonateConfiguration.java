package dev.matswuuu.beeswarm.donate;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.core.DiscountFunction;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.Currency;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.coupons.ICouponsService;
import ru.cristalix.core.invoice.IInvoiceService;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

@ConfigurationProperties("beeswarm.donate")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeSwarmDonateConfiguration {

    double globalDiscount;

    @Bean
    public DiscountFunction discountFunction(ICouponsService couponsService) {
        return ((playerId, _, originalPrice) -> {
            var discount = couponsService.getDiscount(playerId) / 100D + globalDiscount;
            return (int) (originalPrice * (1 - discount));
        });
    }

    @Bean
    public Function<UUID, CompletableFuture<BalanceData>> balanceProvider(IInvoiceService invoiceService) {
        return playerId -> {
            var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
            var purchasedItems = gamePlayer.getPurchasedDonateItems();
            var fakeBalance = gamePlayer.getFakeBalance();

            var balanceData = new BalanceData()
                    .setPurchasedItems(purchasedItems);

            if (fakeBalance.isEmpty()) {
                return invoiceService.getBalanceData(playerId).thenApply(balance ->
                        balanceData.setBalance(Currency.CRYSTALS.getKey(), balance.getCrystals())
                                .setBalance(Currency.COINS.getKey(), balance.getCoins())
                );
            } else {
                for (var e : fakeBalance.entrySet()) {
                    balanceData.setBalance(e.getKey(), e.getValue());
                }
                return CompletableFuture.completedFuture(balanceData);
            }
        };
    }

}
