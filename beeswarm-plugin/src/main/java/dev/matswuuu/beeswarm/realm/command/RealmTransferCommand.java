package dev.matswuuu.beeswarm.realm.command;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.queue.Constants;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.transfer.ITransferService;

import java.util.Map;
import java.util.concurrent.TimeUnit;


@Command(
        aliases = "realm-go",
        description = I18N.BEESWARM_REALM_COMMAND_GO_DESCRIPTION
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RealmTransferCommand {

    private static final String ID = "realm-go";

    CooldownService cooldownService;
    ITransferService transferService;

    @Cooldown(value = 1, id = ID)
    @CommandHandler
    public void execute(@Sender User sender, int id) {
        if (!sender.isVip()) {
            if (cooldownService.hasCooldown(sender, ID)) {
                var millis = cooldownService.getCooldown(sender, ID);
                var timeLeft = TimeFormatter.ofMilliseconds(millis)
                        .with(TimeFormatter.TimeField.MINUTE)
                        .with(TimeFormatter.TimeField.SECOND)
                        .get();
                MessageUtil.sendMessage(sender, I18N.BEESWARM_REALM_COMMAND_GO_VIP, timeLeft);
                return;
            }

            cooldownService.setCooldown(sender, ID, 2, TimeUnit.MINUTES);
        }

        var metadata = Map.of(
                Constants.ALLOW_TIME, String.valueOf(System.currentTimeMillis() + 4_000),
                Constants.TARGET_REALM, RealmId.of("BSS", id).getRealmName()
        );
        var playerId = sender.getId();
        transferService.transfer(playerId, RealmId.of("BSSQ", 1), metadata);
        log.info("{} moved to bss-{}", playerId, id);
    }

}
