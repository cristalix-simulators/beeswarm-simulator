package org.matswuuu.item.special.jellybeans;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.item.PlayerActivateUsableItemEvent;
import org.matswuuu.events.token.PlayerCollectTokenEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;
import org.matswuuu.token.TokenManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class JellyBeansManager implements Listener {
    FieldManager fieldManager;
    TokenManager tokenManager;
    BoostItemManager boostItemManager;
    Bean sharingBonusBean;

    @Inject
    public JellyBeansManager(FieldManager fieldManager, TokenManager tokenManager, BoostItemManager boostItemManager) {
        this.fieldManager = fieldManager;
        this.tokenManager = tokenManager;
        this.boostItemManager = boostItemManager;

        val sharingBonusBeanName = "sharing_bonus";
        val sharingBonusBeanBuffs = new EnumMap<Stats, Double>(Stats.class){{
            put(Stats.CONVERT_RATE, 1.0);
            put(Stats.WHITE_POLLEN, 0.1);
            put(Stats.RED_POLLEN, 0.1);
            put(Stats.BLUE_POLLEN, 0.1);
        }};
        val sharingBonusBeanTexture = Utils.getTexturedItemStack(sharingBonusBeanName);

        sharingBonusBean = new Bean(sharingBonusBeanName, sharingBonusBeanTexture, sharingBonusBeanBuffs);
    }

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
        val beans = new ArrayList<>(jellyBeans.getBeans());
        Collections.shuffle(beans);

        for (int i = 0; i < amount; i++) {
            val bean = beans.get(i);
            val block = field.getRandomFlowerBlock().getBlock();

            val tokenUuid = UUID.randomUUID();
            new ModTransfer()
                    .writeUUID(tokenUuid)
                    .writeString(field.getWorld())
                    .writeItem(bean.getTexture())
                    .writeUUID(player.getUniqueId())
                    .writeDouble(block.getX())
                    .writeDouble(block.getY())
                    .writeDouble(block.getZ())
                    .send("bss:spawn_token");

            tokenManager.put(tokenUuid, bean);
        }

        User user = player.getBungeePlayer();
        user.changeItemAmount(jellyBeans, -1);
    }

    @EventHandler
    public void onPlayerCollectToken(PlayerCollectTokenEvent event) {
        if (!(event.getToken() instanceof Bean bean)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val ownerPlayer = Bukkit.getPlayer(event.getOwnerUuid());
        if (ownerPlayer.isOnline() && !player.equals(ownerPlayer)) {
            User ownerUser = ownerPlayer.getBungeePlayer();
            boostItemManager.execute(ownerUser, sharingBonusBean);
        }

        boostItemManager.execute(user, bean);
    }
}
