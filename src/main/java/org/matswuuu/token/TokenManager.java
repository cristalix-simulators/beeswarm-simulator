package org.matswuuu.token;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class TokenManager implements InitializableManager {

    Map<UUID, AbstractToken> active = new HashMap<>();
    FieldManager fieldManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerUserChannel("bss:collect_token", (u, data) -> {
            val tokenUuid = data.readUUID();
            val token = active.get(tokenUuid);
            if (token == null) return;

            val x = data.readDouble();
            val y = data.readDouble();
            val z = data.readDouble();

            val player = u.getPlayer();
            val loc = new Location(player.getWorld(), x, y, z);
            val fb = fieldManager.getFlowerBlock(loc.getBlock());

            new UserCollectTokenEvent(u, token, fb).callEvent();
        });
    }

    public void add(AbstractToken token) {
        active.put(token.getUuid(), token);
    }

    @EventHandler
    public void onUserCollectsToken(UserCollectTokenEvent event) {
        val token = event.getToken();

        active.remove(token.getUuid());
        if (token instanceof PublicToken publicToken)
            publicToken.remove();
    }

    @RepeatingTask(period = 1)
    public class Updater extends BukkitRunnable {

        @Override
        public void run() {
            val current = System.currentTimeMillis();

            for (val token : new HashSet<>(active.values())) {
                if (token.getTimeCreated() > current - token.getExpireAfter()) {
                    if (token instanceof PublicToken publicToken) {
                        publicToken.rotate();

                        val loc = publicToken.getEntity().getLocation();
                        val player = Bukkit.getOnlinePlayers().stream()
                                .filter(p -> p.getWorld().equals(loc.getWorld()) && p.getLocation().distanceSquared(loc) <= 2)
                                .findFirst()
                                .orElse(null);

                        if (player != null) {
                            User user = player.getBungeePlayer();
                            new UserCollectTokenEvent(user, token, null).callEvent();
                        }
                    }
                } else {
                    active.remove(token.getUuid());

                    if (token instanceof PublicToken publicToken)
                        publicToken.remove();
                }
            }
        }

    }

}
