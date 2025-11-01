package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.command.SocialLinkCommand;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang.ArrayUtils;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.violation.IViolationService;
import ru.cristalix.core.violation.ViolationService;

import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TestRe {

    SocialLinkCommand linkCommand;
    Environment environment;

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

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        IPermissionService.get().setPlayerPermissions(playerId -> {
            if (ArrayUtils.contains(environment.getActiveProfiles(), "test") ||
                    ArrayUtils.contains(environment.getActiveProfiles(), "dev")) {
                return Set.of(
                        "sprukkit.donate.bypass",
                        "beeswarm.item.add-all",
                        "beeswarm.item.add",
                        "beeswarm.item.clear",
                        "beeswarm.item.clear-all",
                        "beeswarm.honey",
                        "beeswarm.honey.add",
                        "beeswarm.honey.direct-set",
                        "beeswarm.honey.get",
                        "beeswarm.pollen",
                        "beeswarm.pollen.set",
                        "beeswarm.pollen.get",
                        "beeswarm.phenomenon",
                        "beeswarm.donate.fake-balance"
                );
            }

            return Set.of();
        });
    }

}
