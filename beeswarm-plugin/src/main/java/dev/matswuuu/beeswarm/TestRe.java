package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.command.SocialLindCommand;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.BukkitCorePlugin;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.wada.Wada;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TestRe {

    SocialLindCommand lindCommand;
    Wada wada;

    @PostConstruct
    public void init() {
        wada.getCustomNameTag().enable(false, true);
    }

    @SneakyThrows
    @GenericEventHandler
    public void msg(PlayerJoinEvent event) {
        lindCommand.execute(event.getPlayer(), null);
    }

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.MINUTES)
    public void b() {
        for (var p : Bukkit.getOnlinePlayers()) {
            lindCommand.execute(p, null);
        }
    }

}
