package org.matswuuu.item.special.jellybeans;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.item.PlayerActivateUsableItemEvent;
import org.matswuuu.events.token.PlayerCollectTokenEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.token.TokenManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class JellyBeansManager implements Listener {
    FieldManager fieldManager;
    TokenManager tokenManager;

    @EventHandler
    public void onPlayerActivateUsableItem(PlayerActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof JellyBeans jellyBeans)) return;

        val player = event.getPlayer();
        val location = player.getLocation().clone().subtract(0, 1, 0);

        val field = fieldManager.getField(location.getBlock());
        if (field == null) {
            Anime.killboardMessage(player, "beeswarm.field.notification");
            return;
        }

        val amount = jellyBeans.getAmount();
        val area = new ArrayList<>(field.getArea());
        Collections.shuffle(area);

        val blocks = area.stream().limit(amount).toList();
        val beans = new ArrayList<>(jellyBeans.getBeans());
        Collections.shuffle(beans);

        for (int i = 0; i < amount; i++) {
            val bean = beans.get(i);
            val block = blocks.get(i);

            val uuid = UUID.randomUUID();
            new ModTransfer()
                    .writeItem(bean.getTexture())
                    .writeUUID(uuid)
                    .writeDouble(block.getX())
                    .writeDouble(block.getY())
                    .writeDouble(block.getZ())
                    .send("bss:spawn_token", player);

            tokenManager.put(uuid, bean);
        }

        User user = player.getBungeePlayer();
        user.changeItemAmount(jellyBeans, -1);
    }

    @EventHandler
    public void onPlayerCollectToken(PlayerCollectTokenEvent event) {
        if (!(event.getToken() instanceof Bean bean)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();
        updateStats(user, bean.getBuffs(), 1);
    }

    private void updateStats(User user, Map<Stats, Double> buffs, int m) {
        val entries = buffs.entrySet();
        for (val e : entries)
            user.changeStats(e.getKey(), e.getValue() * m);
    }
}
