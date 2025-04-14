package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.command.SocialLinkCommand;
import dev.matswuuu.beeswarm.structure.blender.message.BlenderCraftMessage;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.core.addon.DMaterial;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Validator;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.map.BukkitWorldLoader;
import ru.cristalix.core.map.MapService;
import ru.cristalix.wada.Wada;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TestRe {

    SocialLinkCommand linkCommand;
    Wada wada;

    @PostConstruct
    public void init() {
//        var itemStack =
//        wada.getAlertManager().sendItemTitle(Bukkit.getOnlinePlayers(), "booster name", "thx <player>");

        wada.getCustomNameTag().enable(false, true);
    }

    @SneakyThrows
    @GenericEventHandler
    public void msg(PlayerJoinEvent event) {
        linkCommand.execute(event.getPlayer(), null);
    }

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.MINUTES)
    public void b() {
        for (var p : Bukkit.getOnlinePlayers()) {
            linkCommand.execute(p, null);
        }
    }

}
