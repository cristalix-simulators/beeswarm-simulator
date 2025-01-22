package dev.matswuuu.beeswarm.command.admin.realm;


import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.locate.ILocateService;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.transfer.ITransferService;

import java.util.concurrent.CompletableFuture;

@Command(
        aliases = "bss-find",
        permissions = "beeswarm.moderation.find"
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmFindPlayerCommand {

    ILocateService locateService;
    IAccountService accountService;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        String playerName) {
        accountService.getUuidByName(playerName).thenCompose(playerId -> {
            if (playerId == null) {
                sender.sendMessage("Player not found");
                return CompletableFuture.failedFuture(new RuntimeException("Player not found"));
            } else {
                return locateService.findPlayer(playerId);
            }
        }).thenAccept(realmId -> {
            if (realmId == null) {
                sender.sendMessage("Realm not found. Is player online?");
            } else if (realmId.getTypeName().equals("BSS")) {
                var message = new TextComponent("'%s' realm is %s".formatted(playerName, realmId.getRealmName()));
                message.setClickEvent(
                        new ClickEvent(
                                ClickEvent.Action.RUN_COMMAND,
                                "/bss-realm %d".formatted(realmId.getId())
                        )
                );
                message.setHoverEvent(
                        new HoverEvent(
                                HoverEvent.Action.SHOW_TEXT,
                                new ComponentBuilder("Move me there!").create()
                        )
                );
                sender.sendMessage(message);
            } else {
                sender.sendMessage("Player is not playing BeeSwarm right now!");
            }
        }).exceptionally(e -> {
            log.error(null, e);
            return null;
        });
    }

}