package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.wada.event.donate.PlayerDonateEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.multiarena.MultiArenaService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDonateEventListener
        implements BukkitEventListener<PlayerDonateEvent> {

    DonateService donateService;

    @Override
    public void onEvent(PlayerDonateEvent event) {
        var player = event.getPlayer();
        var itemKey = event.getKey();
        var amount = event.getAmount();

        var resultFuture = donateService.buy(player, itemKey, amount)
                .thenApply(invoiceResult -> invoiceResult == null || invoiceResult.isSuccess() ?
                        PlayerDonateEvent.Result.SUCCESS : PlayerDonateEvent.Result.FAIL);
        event.setResult(resultFuture);
    }

}
