package dev.matswuuu.simulator.beeswarm.instantconverter;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.notification.NotificationService;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Opens the client's instant converter menu with a preview from {@link InstantConverterService}.
 * The same menu serves converter zones and {@link InstantConverter} items.
 */
public class InstantConverterMenu {

    private final MessageService messageService;
    private final InstantConverterService instantConverterService;

    public InstantConverterMenu(MessageService messageService, InstantConverterService instantConverterService) {
        this.messageService = messageService;
        this.instantConverterService = instantConverterService;
    }

    /**
     * @param itemName the {@link InstantConverter} item used, {@code null} for a converter zone
     */
    public void open(BeeSwarmPlayer simulatorPlayer, @Nullable String itemName) {
        Optional<InstantConverterService.Offer> offer = instantConverterService.getOffer(simulatorPlayer, itemName);
        if (offer.isEmpty()) {
            NotificationService.fail(simulatorPlayer, itemName == null
                    ? "§cВы отошли от мгновенного конвертера!"
                    : "§cУ вас нет этого предмета!");
            return;
        }

        InstantConverterService.Offer preview = offer.get();
        var payload = new OpenInstantConverterMenuPayload(
                preview.itemName(),
                preview.pollen(),
                preview.honey(),
                preview.bonusHoneyPercent(),
                preview.price(),
                preview.balance(),
                preview.cooldownLeftMillis()
        );
        messageService.send(simulatorPlayer.getPlayer(), OpenInstantConverterMenuPayload.CHANNEL, payload);
    }

}
