package dev.matswuuu.beeswarm;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang.ArrayUtils;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TestRe {

    Environment environment;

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
