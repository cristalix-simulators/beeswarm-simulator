package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.command.SocialLinkCommand;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.guide.GuideServiceImpl;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.sprukkit.core.donate.DonateServiceImpl;
import dev.matswuuu.sprukkit.guide.configuration.GuideConfiguration;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.patharrow.data.PathArrow;
import gg.cristalix.wada.component.target.data.TargetInfo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.apache.commons.lang.ArrayUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.Set;
import java.util.concurrent.TimeUnit;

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
                        "beeswarm.donate.fake-balance"
                );
            }

            return Set.of();
        });
    }

}
