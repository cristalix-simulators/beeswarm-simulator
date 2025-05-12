package dev.matswuuu.beeswarm.donate;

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
public class DonateConfiguration {

    @Bean
    public Function<UUID, CompletableFuture<BalanceData>> balanceProvider(IInvoiceService invoiceService) {
        return playerId -> invoiceService.getBalanceData(playerId).thenApply(balanceData -> {
            var balanceMap = new HashMap<String, Integer>();
            balanceMap.put(Currency.DONATE.getKey(), balanceData.getCrystals() + balanceData.getCoins());
            return new BalanceData(balanceMap);
        });
    }

}
