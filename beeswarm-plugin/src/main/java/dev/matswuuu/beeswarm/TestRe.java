package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.command.SocialLinkCommand;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.wada.WadaAddons;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.*;
import net.md_5.bungee.chat.ComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.wada.Wada;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TestRe {

    SocialLinkCommand linkCommand;

    @SneakyThrows
    @GenericEventHandler
    public void msg(PlayerJoinEvent event) {
        linkCommand.execute(event.getPlayer(), null);

        IPermissionService.get().setPlayerPermissions(playerId -> {
            return List.of(
                    "beeswarm.item.*",
                    "beeswarm.booster.*",
                    "beeswarm.donate.fake-balance",
                    "beeswarm.honey",
                    "beeswarm.pollen",

                    DonateService.BYPASS_PERMISSION
            );
        });
    }

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.MINUTES)
    public void b() {
        for (var p : Bukkit.getOnlinePlayers()) {
            linkCommand.execute(p, null);
        }
    }

}
