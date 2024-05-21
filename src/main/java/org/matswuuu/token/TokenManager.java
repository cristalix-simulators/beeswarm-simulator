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
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Flow;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class TokenManager implements Manager {

    Map<AbstractToken, Pair<UUID, Location>> active = new HashMap<>();
    FieldManager fieldManager;

    public void add(AbstractToken token, UUID uuid, Location location) {
        active.put(token, new Pair<>(uuid, location));
    }

    @EventHandler
    public void onUserCollectsToken(UserCollectTokenEvent event) {
        val token = event.getToken();

        active.remove(token);
        if (token instanceof PublicToken publicToken) publicToken.remove();
    }

    @RepeatingTask(period = 1)
    public class Updater extends BukkitRunnable {

        @Override
        public void run() {
            for (val e : Map.copyOf(active).entrySet()) {
                val token = e.getKey();
                val pair = e.getValue();
                val ownerUuid = pair.getFirst();
                val loc = pair.getSecond();
                val player = Bukkit.getOnlinePlayers().stream()
                        .filter(p -> p.getWorld().equals(loc.getWorld()) &&
                                (p.getLocation().distanceSquared(loc) <= 3))
                        .findFirst()
                        .orElse(null);

                System.out.println(player);
                System.out.println(ownerUuid);
                if (player != null) {
                    if ((ownerUuid != null) && ownerUuid.equals(player.getUniqueId())) return;

                    User user = player.getBungeePlayer();
                    val fb = fieldManager.getFlowerBlock(loc.getBlock());
                    new UserCollectTokenEvent(user, token, fb).callEvent();
                }

                if (token.getTimeCreated() > System.currentTimeMillis() - token.getExpireAfter()) {
                    if (token instanceof PublicToken publicToken) publicToken.rotate();
                } else {
                    active.remove(token);
                    if (token instanceof PublicToken publicToken) publicToken.remove();
                }
            }
        }

    }

}
