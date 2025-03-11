package dev.matswuuu.beeswarm.service.donate;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import ru.cristalix.core.coupons.ICouponsService;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.InvoiceResult;

import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DonateService {

    private static final String BYPASS = "beeswarm.admin.donate-bypass";
    private static final String PROD_PROFILE = "prod";

    IInvoiceService invoiceService;
    ICouponsService couponsService;
    Environment environment;

    public int applyDiscount(User gamePlayer, int price) {
        var playerId = gamePlayer.getId();
        return couponsService.priceWithDiscountInt(playerId, price);
    }

    public CompletableFuture<InvoiceResult> buy(User gamePlayer, Invoice invoice) {
        var price = applyDiscount(gamePlayer, invoice.getPrice());
        var description = invoice.getDescription();
        invoice = Invoice.builder()
                .price(price)
                .category(invoice.getCategory())
                .allowBonuses(invoice.isAllowBonuses())
                .description(invoice.getDescription())
                .humanDescription(invoice.getHumanDescription())
                .build();

        var player = gamePlayer.getPlayer();
        var playerId = player.getUniqueId();
        var isProd = ArrayUtils.contains(environment.getActiveProfiles(), PROD_PROFILE);

        if (player.hasPermission(BYPASS)) {
            log.info("{} bypassing price for {}, {}", playerId, description, price);
            return CompletableFuture.completedFuture(null);
        }

        if (!isProd) {
            log.info("TEST: {} bypassing price for {}, {}", playerId, description, price);
            return CompletableFuture.completedFuture(null);
        }

        return invoiceService.bill(playerId, invoice).thenCompose(result -> {
            var error = result.getError();
            if (error == null && result.getErrorMessage() == null) {
                I18n.sendTranslatableMessage(gamePlayer, "beeswarm.success");
                log.info("{} bought {} with price {}", playerId, description, price);
                return CompletableFuture.completedFuture(result);
            } else {
                return CompletableFuture.failedFuture(new IllegalStateException(error));
            }
        });
    }

}
